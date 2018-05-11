package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.factory.ReferenceDataFactory;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class PrimarySizeCacheTest extends AbstractSizeCacheTest<PrimarySizeCategory> {

    @Mock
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
    protected PrimarySizeCache createCache() {
        return new PrimarySizeCache(primarySizeRepository, new SizesLookupDataExtractor());
    }

}

