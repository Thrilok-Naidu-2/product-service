package com.marksandspencer.extractor.handler.referencedata.delta.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesDeltaExtractor extends SizesDeltaExtractor<PrimarySizeCategory> {

    @Autowired
    public PrimarySizesDeltaExtractor(final SizesLookupDataExtractor lookupDataExtractor) {
        super(lookupDataExtractor);
    }
}
