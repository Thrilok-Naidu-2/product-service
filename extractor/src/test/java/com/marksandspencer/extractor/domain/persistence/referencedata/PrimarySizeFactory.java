package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;
import java.util.List;

public class PrimarySizeFactory {

    public static PrimarySizeCategory primarySizeCategory(Instant lastUpdatedSource, String messageId, String categoryId, String categoryName, List<SizeCategoryDescription> categoryDescriptions, List<SizeRange> ranges) {
        return new PrimarySizeCategory(categoryId, categoryName, categoryDescriptions, ranges, lastUpdatedSource, messageId);
    }

}