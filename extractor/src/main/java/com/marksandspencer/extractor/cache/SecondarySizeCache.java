package com.marksandspencer.extractor.cache;


import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizeCache extends SizeCache<SecondarySizeCategory>  {

    @Autowired
    public SecondarySizeCache(SecondarySizeRepository secondarySizeRepository) {
        super(secondarySizeRepository);
    }
}