package com.marksandspencer.extractor.domain.persistence.referencedata;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "ProductSecondarySizeCategory")
public class SecondarySizeCategory extends SizeCategory {
}
