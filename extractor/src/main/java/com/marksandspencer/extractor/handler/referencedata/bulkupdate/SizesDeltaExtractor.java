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
import java.util.function.Function;

import static com.marksandspencer.extractor.handler.referencedata.ReferenceDataConstants.LANGUAGE_EN;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Component
public class SizesDeltaExtractor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public <T extends SizeCategory> SizesDelta getDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {

		Map<SizeCacheKey, Size> currentSizes = getAllSizesWithEnglishDescriptionOnly(currentReferenceData);

		Map<SizeCacheKey, Size> newSizes = getAllSizesWithEnglishDescriptionOnly(newReferenceData);

		Map<SizeCacheKey, Size> added = extractAddedSizes(currentSizes, newSizes);

		Map<SizeCacheKey, Size> removed = extractRemovedSizes(currentSizes, newSizes);

		Map<SizeCacheKey, Size> changed = extractChangedSizes(currentSizes, newSizes);

		return new SizesDelta(added, removed, changed);
	}

	/**
	 * At the moment we set the EN description to the product only so this is also what we extract only to avoid bulk update if irrelevant description is changing.
	 */
	private <T extends SizeCategory> Map<SizeCacheKey, Size> getAllSizesWithEnglishDescriptionOnly(final List<T> currentReferenceData) {

		Map<SizeCacheKey, Size> allSizes = getAllSizes(currentReferenceData);

		Map<SizeCacheKey, Size> allSizesWithEnglishDescriptionOnly = filterEnglishDescriptions(allSizes);

		return allSizesWithEnglishDescriptionOnly;
	}

	private <T extends SizeCategory> Map<SizeCacheKey, Size> getAllSizes(final List<T> currentReferenceData) {

		Map<String, Map<SizeCacheKey, Size>> sizesPerCategory = new HashMap<>();

		currentReferenceData.forEach(category -> sizesPerCategory.put(category.getCategoryName(), getSizesForCategory(category)));

		Map<SizeCacheKey, Size> allSizes = mergeSizesFromCategories(sizesPerCategory);

		return allSizes;
	}

	private <T extends SizeCategory> Map<SizeCacheKey, Size> getSizesForCategory(T category) {

		Map<SizeCacheKey, Size> sizesForCategory = new HashMap<>();

		Optional.of(category.getRanges()).orElse(emptyList()).forEach(range -> sizesForCategory.putAll(getSizesForRange(range)));

		return sizesForCategory;
	}

	private Map<SizeCacheKey, Size> getSizesForRange(SizeRange range) {
		return Optional.of(range.getSizes()).orElse(emptyList()).stream().collect(toMap(size -> createKey(range, size), Function.identity()));
	}

	private SizeCacheKey createKey(SizeRange range, Size size) {
		return new SizeCacheKey(range.getRangeCode(), size.getIndex());
	}


	private Map<SizeCacheKey, Size> filterEnglishDescriptions(final Map<SizeCacheKey, Size> allSizes) {

		return null;
	}


	private Map<SizeCacheKey, Size> getSizesPerIndex(String rangeCode, Size size) {

		Map<SizeCacheKey, Size> sizesPerIndex = new HashMap<>();

		Optional.of(size.getDescriptions()).orElse(emptyList()).forEach(desc -> {
			String index = desc.getId();
			SizeCacheKey sizeCacheKey = new SizeCacheKey(rangeCode, index);
			Size sizeForIndex = sizesPerIndex.get(sizeCacheKey);
			if (sizeForIndex == null) {
				sizeForIndex = new Size(index, size.getPosition(), asList(desc));
				sizesPerIndex.put(sizeCacheKey, sizeForIndex);
			}

//			if (sizesPerIndex.containsKey(sizeCacheKey)) {
//
//			}
		}

		);

//		SizeCacheKey sizeCacheKey = new SizeCacheKey(rangeCode, sizeIndex);

		List<SizeDescription> englishDescription = getEnglishDescription(size);

		Optional.of(size.getDescriptions()).orElse(emptyList()).stream().filter(description -> LANGUAGE_EN.equalsIgnoreCase(description.getLanguage())).collect(toList());



//		Optional.of(size.getDescriptions();

		return null;

	}

	private void addSizeForDescription(Map<SizeCacheKey, Size> sizesPerIndex, String rangeCode, Size size, SizeDescription description) {

		//At the moment we set the EN description to the product only so this is also what we extract only to avoid bulk update if irrelevant description is changing.
		if (!LANGUAGE_EN.equalsIgnoreCase(description.getLanguage())) {
			return;
		}

		String index = description.getId();
		if (isBlank(index)) {
			logger.error("Could not get description index for description: " + description + " of size: " + size + " of range: " + rangeCode);
			return;
		}

		SizeCacheKey sizeKey = new SizeCacheKey(rangeCode, index);

		if (sizesPerIndex.containsKey(sizeKey)) {
			logger.error("Ignoring duplicate '" + description.getLanguage() + "' language size description for range '" + rangeCode + "'. Size being processed: " + size + ". Size kept in map: " + sizesPerIndex.get(sizeKey));
			return;
		}

		Size extractedSize = new Size(index, size.getPosition(), asList(description));

		sizesPerIndex.put(sizeKey, extractedSize);
	}




	private List<SizeDescription> getEnglishDescription(Size size) {

		List<SizeDescription> englishDescriptions = Optional.of(size.getDescriptions()).orElse(emptyList()).stream().filter(description -> LANGUAGE_EN.equalsIgnoreCase(description.getLanguage())).collect(toList());

		if (englishDescriptions.isEmpty()) {
			logger.error("Could not find English description for ");
		}

		return null;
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

}
