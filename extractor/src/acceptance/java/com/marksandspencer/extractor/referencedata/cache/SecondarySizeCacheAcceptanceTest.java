package com.marksandspencer.extractor.referencedata.cache;

import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.junit.Ignore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@EnableAutoConfiguration
@Ignore
public class SecondarySizeCacheAcceptanceTest extends AbstractSizeCacheAcceptanceTest<SecondarySizeCategory> {

    @Autowired
    private SecondarySizeCache secondarySizeCache;

    @Autowired
    private SecondarySizeRepository secondarySizeRepository;

    @Override
    protected MongoRepository<SecondarySizeCategory, String> getRepository() {
        return secondarySizeRepository;
    }

    @Override
    protected List<SecondarySizeCategory> getCategories() {
        return  ReferenceDataFactory.getDefaultSecondarySizeCategories();
    }

    @Override
    protected SecondarySizeCache getCache() {
        return  secondarySizeCache;
    }
}
