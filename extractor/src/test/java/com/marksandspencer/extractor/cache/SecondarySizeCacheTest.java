package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.repository.MongoRepository;

@ExtendWith(MockitoExtension.class)
public class SecondarySizeCacheTest extends AbstractSizeCacheTest<SecondarySizeCategory> {

    @Mock
    private SecondarySizeRepository secondarySizeRepository;

    @Override
    protected MongoRepository<SecondarySizeCategory, String> getRepository() {
        return secondarySizeRepository;
    }

    @Override
    protected SecondarySizeCache createCache(SizesLookupDataExtractor lookupDataExtractor) {
        return new SecondarySizeCache(secondarySizeRepository, lookupDataExtractor);
    }

}

