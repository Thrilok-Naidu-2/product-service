package com.marksandspencer.extractor.cache;


import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.handler.referencedata.lookup.extractor.ColoursLookupDataExtractor;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static org.apache.commons.collections.CollectionUtils.isNotEmpty;

@Component
public class ColourCache implements ApplicationListener<ApplicationReadyEvent>, ReferenceDataCache {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ColourRepository colourRepository;

    private final ColoursLookupDataExtractor lookupDataExtractor;

    private volatile Map<String, Colour> colourDetails;

    @Autowired
    public ColourCache(ColourRepository colourRepository, ColoursLookupDataExtractor lookupDataExtractor) {
        this.colourRepository = colourRepository;
        this.lookupDataExtractor = lookupDataExtractor;
    }

    Map<String, Colour> getCachedData() {
        return colourDetails;
    }

    public Colour getColour(final String colourCode) {
        if (colourDetails == null) {
            try {
                refresh();
            } catch (Exception exception) {
                //If refresh failed with exception we do not want to propagate it to the client only return null object, but it is handled automatically by the following code.
            }
        }

        return colourDetails != null ? colourDetails.get(colourCode) : null;
    }

    @Override
    public void refresh() {
        logger.info("Refreshing cache.");

        try {
            List<ColourGroup> colourGroups = colourRepository.findAll();
            if (isNotEmpty(colourGroups)) {
                colourDetails = lookupDataExtractor.extractLookupData(colourGroups);

                logger.info("Cache refreshed.");
            } else {
                logger.error("No Colour Group data was found to load/reload the cache");
            }
        } catch (Exception e) {
            logger.error("Error occurred while refreshing the Colour Cache.", e);
            throw e;
        }
    }

    @Override
    public void clear() {
        colourDetails = null;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }

}
