package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants.LANGUAGE_EN;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.changedItems;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.itemsNotInOther;
import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.listOf;
import static java.util.Arrays.asList;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Component
public class SizesDeltaExtractor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public <T extends SizeCategory> SizesDelta getDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {

		Map<SizeCacheKey, Size> currentSizes = getAllSizes(currentReferenceData);

		Map<SizeCacheKey, Size> newSizes = getAllSizes(newReferenceData);

		Map<SizeCacheKey, Size> added = extractAddedSizes(currentSizes, newSizes);

		Map<SizeCacheKey, Size> removed = extractRemovedSizes(currentSizes, newSizes);

		Map<SizeCacheKey, Size> changed = extractChangedSizes(currentSizes, newSizes);

		return new SizesDelta(added, removed, changed);
	}

	private <T extends SizeCategory> Map<SizeCacheKey, Size> getAllSizes(final List<T> currentReferenceData) {

		Map<String, Map<SizeCacheKey, Size>> sizesPerCategory = new HashMap<>();

		listOf(currentReferenceData).stream().filter(this::validCategoryName).forEach(category -> sizesPerCategory.put(category.getCategoryName(), getSizesForCategory(category)));

		Map<SizeCacheKey, Size> allSizes = mergeSizesFromCategories(sizesPerCategory);

		return allSizes;
	}

	private boolean validCategoryName(SizeCategory category) {
		if (isBlank(category.getCategoryName())) {
			//In this case the data is corrupt and the algorithm likely will not work as expected so need to alert.
			logger.error("Blank category name '" + category.getCategoryName() + "' with category ID: '" + category.getCategoryId() + "' and descriptions: '" + category.getCategoryDescriptions() + "'.");
		}

		//But if there is only one of these errors the algorithm may be able to recover from it so let it continue.
		return true;
	}

	private <T extends SizeCategory> Map<SizeCacheKey, Size> getSizesForCategory(T category) {

		Map<SizeCacheKey, Size> sizesForCategory = new HashMap<>();

		listOf(category.getRanges()).stream().filter(this::validRangeCode).forEach(range -> sizesForCategory.putAll(getSizesForRange(range)));

		return sizesForCategory;
	}

	/**
	 * We cannot create size key without range code so we filter out those ranges.
	 */
	private boolean validRangeCode(SizeRange range) {
		if (isBlank(range.getRangeCode())) {
			logger.error("Blank range code with range ID: '" + range.getRangeId() + "'.");
			return false;
		}

		return true;
	}

	private Map<SizeCacheKey, Size> getSizesForRange(SizeRange range) {
		String rangeCode = range.getRangeCode();

		Map<SizeCacheKey, Size> sizesForRange = new HashMap<>();

		listOf(range.getSizes()).forEach(size -> sizesForRange.putAll(getSizesPerIndex(rangeCode, size)));

		return sizesForRange;
	}

	private Map<SizeCacheKey, Size> getSizesPerIndex(String rangeCode, Size size) {

		Map<SizeCacheKey, Size> sizesPerIndex = new HashMap<>();

		listOf(size.getDescriptions()).stream().filter(this::english).filter(this::hasIndex).forEach(description -> addSizeForDescription(sizesPerIndex, rangeCode, size, description));

		return sizesPerIndex;
	}

	/**
	 * At the moment we set the EN description to the product only so this is also what we extract only to avoid bulk update if irrelevant description is changing.
	 */
	private boolean english(SizeDescription description) {
		return LANGUAGE_EN.equalsIgnoreCase(description.getLanguage());
	}

	/**
	 * We cannot create size key without description index so we filter out those descriptions.
	 */
	private boolean hasIndex(SizeDescription description) {
		String index = description.getId();
		if (isBlank(index)) {
			logger.error("Blank size description index for description: " + description);
			return false;
		}

		return true;
	}

	private void addSizeForDescription(Map<SizeCacheKey, Size> sizesPerIndex, String rangeCode, Size size, SizeDescription description) {

		String index = description.getId();

		SizeCacheKey sizeKey = new SizeCacheKey(rangeCode, index);

		if (sizesPerIndex.containsKey(sizeKey)) {
			logger.error("Ignoring duplicate '" + description.getLanguage() + "' language size description for range '" + rangeCode + "'. Size being processed: " + size + ". Size kept in map: " + sizesPerIndex.get(sizeKey));
			return;
		}

		Size extractedSize = new Size(index, size.getPosition(), asList(description));

		sizesPerIndex.put(sizeKey, extractedSize);
	}

	private Map<SizeCacheKey, Size> mergeSizesFromCategories(final Map<String, Map<SizeCacheKey, Size>> sizesPerCategory) {

		Map<SizeCacheKey, List<SizeWithCategory>> allSizesForAllCategories = new HashMap<>();

		sizesPerCategory.entrySet().forEach(sizePerCategory -> mergeSizesPerCategory(allSizesForAllCategories, sizePerCategory.getKey(), sizePerCategory.getValue()));

		Map<SizeCacheKey, Size> allSizes = allSizesForAllCategories.entrySet().stream().filter(this::noDuplicateSize).map(this::toSingleSizePerKey).filter(Objects::nonNull).collect(Collectors.toMap(Entry::getKey, Entry::getValue));

		return allSizes;
	}

	private void mergeSizesPerCategory(Map<SizeCacheKey, List<SizeWithCategory>> allSizes, String category, Map<SizeCacheKey, Size> sizesForCategory) {

		if (sizesForCategory == null) {
			logger.error("No sizes were found for category: " + category);
			return;
		}

		sizesForCategory.entrySet().forEach(sizeForCategory -> addSize(allSizes, category, sizeForCategory.getKey(), sizeForCategory.getValue()));
	}

	private void addSize(Map<SizeCacheKey, List<SizeWithCategory>> allSizes, String category, SizeCacheKey key, Size size) {

		if (!allSizes.containsKey(key)) {
			allSizes.put(key, new ArrayList<>(1));
		}

		List<SizeWithCategory> sizesWithCategory = allSizes.get(key);

		sizesWithCategory.add(new SizeWithCategory(category, size));
	}

	private boolean noDuplicateSize(Entry<SizeCacheKey, List<SizeWithCategory>> sizesPerKey) {

		List<SizeWithCategory> sizesWithCategory = sizesPerKey.getValue();

		if (sizesWithCategory.size() > 1) {
			for (SizeWithCategory sizeWithCategory : sizesWithCategory) {
				logger.error("Multiple sizes were for the same key. Key:  " + sizesPerKey.getKey() + ", Category: " + sizeWithCategory.getCategory() + ", size: " + sizeWithCategory.getSize());
			}
			return false;
		} else {
			return true;
		}
	}

	private Entry<SizeCacheKey, Size> toSingleSizePerKey(Entry<SizeCacheKey, List<SizeWithCategory>> sizeWithCategory) {
		SizeCacheKey key = sizeWithCategory.getKey();
		List<SizeWithCategory> values = sizeWithCategory.getValue();

		if (values.size() < 1) {
			logger.error("No size was found for key: " + key);
			return null;
		}

		return new SimpleEntry<>(key, values.get(0).getSize());
	}

	private Map<SizeCacheKey, Size> extractAddedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return itemsNotInOther(newSizes, currentSizes);
	}

	private Map<SizeCacheKey, Size> extractRemovedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return itemsNotInOther(currentSizes, newSizes);
	}

	private Map<SizeCacheKey, Size> extractChangedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return changedItems(currentSizes, newSizes);
	}

	private static class SizeWithCategory {

		private final String category;

		private final Size size;

		public SizeWithCategory(final String category, final Size size) {
			this.category = category;
			this.size = size;
		}

		public String getCategory() {
			return category;
		}

		public Size getSize() {
			return size;
		}
	}

}
