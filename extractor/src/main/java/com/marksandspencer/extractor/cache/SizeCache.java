package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Map;

import static org.apache.commons.collections.CollectionUtils.isNotEmpty;

public abstract class SizeCache<T extends SizeCategory>  implements ApplicationListener<ApplicationReadyEvent>, ReferenceDataCache {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final MongoRepository<T, String> sizeRepository;

    private final SizesLookupDataExtractor lookupDataExtractor;

    private volatile Map<SizeLookupKey, Size> sizeDetails;

    public SizeCache(MongoRepository<T, String> sizeRepository, SizesLookupDataExtractor lookupDataExtractor) {
        this.sizeRepository = sizeRepository;
        this.lookupDataExtractor = lookupDataExtractor;
    }

    Map<SizeLookupKey, Size> getCachedData() {
        return sizeDetails;
    }

    public Size getSize(final SizeLookupKey sizeLookupKey) {
        if (sizeDetails == null) {
            try {
                refresh();
            } catch (Exception exception) {
                //If refresh failed with exception we do not want to propagate it to the client only return null object, but it is handled automatically by the following code.
            }
        }
        return sizeDetails != null ? sizeDetails.get(sizeLookupKey) : null;

    }

    @Override
    public void refresh() {
        logger.info("Refreshing cache.");

        try {
            List<T> sizeCategories = sizeRepository.findAll();
            if (isNotEmpty(sizeCategories)) {
                sizeDetails = lookupDataExtractor.extractLookupData(sizeCategories);

                logger.info("Cache refreshed.");
            } else {
                logger.error("No Size data was found to load/reload the cache");
            }
        } catch (Exception e) {
            logger.error("Error occurred while refreshing the Size Cache.", e);
            throw e;
        }
    }

    @Override
    public void clear() {
        sizeDetails = null;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }

}

