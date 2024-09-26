package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDeltaExtractor extends SizesDeltaExtractor<SecondarySizeCategory> {

    @Autowired
    public SecondarySizesDeltaExtractor(final SizesLookupDataExtractor lookupDataExtractor) {
        super(lookupDataExtractor);
    }
}
