package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants.LANGUAGE_EN;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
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
		return null;
	}

	private Map<SizeCacheKey, Size> extractAddedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return null;
	}

	private Map<SizeCacheKey, Size> extractRemovedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return null;
	}

	private Map<SizeCacheKey, Size> extractChangedSizes(final Map<SizeCacheKey, Size> currentSizes, final Map<SizeCacheKey, Size> newSizes) {
		return null;
	}

	private <T> List<T> listOf(List<T> list) {
		return Optional.of(list).orElse(emptyList());
	}

}
