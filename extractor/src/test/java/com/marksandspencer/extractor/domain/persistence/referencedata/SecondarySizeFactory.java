package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;
import java.util.List;

public class SecondarySizeFactory {

    public static SecondarySizeCategory secondarySizeCategory(Instant lastUpdatedSource, String messageId, String categoryId, String categoryName, List<SizeCategoryDescription> categoryDescriptions, List<SizeRange> ranges) {
        return new SecondarySizeCategory(categoryId, categoryName, categoryDescriptions, ranges, lastUpdatedSource, messageId);
    }

}