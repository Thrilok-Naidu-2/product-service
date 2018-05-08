package com.marksandspencer.extractor.referencedata.cache;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.junit.Ignore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@EnableAutoConfiguration
@Ignore
public class PrimarySizeCacheAcceptanceTest extends AbstractSizeCacheAcceptanceTest<PrimarySizeCategory> {

    @Autowired
    private PrimarySizeCache primarySizeCache;

    @Autowired
    private PrimarySizeRepository primarySizeRepository;

    @Override
    protected MongoRepository<PrimarySizeCategory, String> getRepository() {
        return primarySizeRepository;
    }

    @Override
    protected List<PrimarySizeCategory> getCategories() {
        return  ReferenceDataFactory.getDefaultPrimarySizeCategories();
    }

    @Override
    protected PrimarySizeCache getCache() {
        return  primarySizeCache;
    }
}
