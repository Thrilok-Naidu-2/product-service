package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "ProductSecondarySize")
public class SecondarySizeCategory extends SizeCategory {

    public SecondarySizeCategory() {
    }

    public SecondarySizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges) {
        super(categoryId, categoryName, categoryDescriptions, ranges);
    }

    public SecondarySizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges, final Instant lastUpdatedSource, final String messageId) {
        super(categoryId, categoryName, categoryDescriptions, ranges, lastUpdatedSource, messageId);
    }
}
