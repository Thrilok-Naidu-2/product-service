package com.marksandspencer.extractor.cache;


import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;
import static java.util.stream.Collectors.toList;

@Component
public class ColourCache implements ApplicationListener<ApplicationReadyEvent>, ReferenceDataCache {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ColourRepository colourRepository;

    private volatile Map<String, Colour> colourDetails;

    @Autowired
    public ColourCache(ColourRepository colourRepository) {
        this.colourRepository = colourRepository;
    }


    public Colour getColour(final String colourCode) {
        if (colourDetails == null) {
            refresh();
        }

        return colourDetails != null ? colourDetails.get(colourCode) : null;
    }

    @Override
    public void refresh() {
        logger.info("Refreshing cache.");

        try {
            List<ColourGroup> colourGroups = colourRepository.findAll();
            if (notEmptyCollection(colourGroups)) {
                List<Colour> colours = colourGroups.parallelStream().flatMap(this::getColourInfo).collect(toList());

                HashMap<String, Colour> colourInfo = new HashMap<>();
                colours.forEach(colour -> colourInfo.put(colour.getCode(), colour));
                colourDetails = colourInfo;

                logger.info("Cache refreshed.");
            } else {
                logger.error("No Colour Group data is found to load/reload the cache");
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

    private Stream<Colour> getColourInfo(final ColourGroup colourGroup) {

        return colourGroup.getColours().stream();
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }

}
