package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;
import java.util.List;

import static com.google.common.collect.Lists.newArrayList;

public class SizeFactory {
	
	public static SizeCategory sizeCategory(Instant lastUpdatedSource, String messageId, String categoryId, String categoryName, List<SizeCategoryDescription> categoryDescriptions, List<SizeRange> ranges) {
		return new SizeCategory(categoryId, categoryName, categoryDescriptions, ranges, lastUpdatedSource, messageId);
	}
	
	public static SizeCategoryDescription categoryDescription(String language, String description) {
		return new SizeCategoryDescription(language, description);
	}
	
	public static SizeRange range(String rangeId, String rangeCode, Size... sizes) {
		return new SizeRange(rangeId, rangeCode, newArrayList(sizes));
	}
	
	public static Size size(String index, String position, SizeDescription... descriptions) {
		return 	new Size(index, position, newArrayList(descriptions));
	}
	
	public static SizeDescription sizeDescription(String language, String description, String id) {
		return new SizeDescription(language, description, id);
	}
	
}
