package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "ProductPrimarySize")
public class PrimarySizeCategory extends SizeCategory {

    public PrimarySizeCategory() {
    }

    public PrimarySizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges) {
        super(categoryId, categoryName, categoryDescriptions, ranges);
    }

    public PrimarySizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges, final Instant lastUpdatedSource, final String messageId) {
        super(categoryId, categoryName, categoryDescriptions, ranges, lastUpdatedSource, messageId);
    }
}
