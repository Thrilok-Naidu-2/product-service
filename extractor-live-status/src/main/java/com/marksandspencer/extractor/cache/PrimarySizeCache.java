package com.marksandspencer.extractor.cache;


import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizeCache extends SizeCache<PrimarySizeCategory>  {

    @Autowired
    public PrimarySizeCache(PrimarySizeRepository primarySizeRepository, SizesLookupDataExtractor lookupDataExtractor) {
        super(primarySizeRepository, lookupDataExtractor);
    }

}
