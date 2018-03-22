package com.marksandspencer.extractor.cache;


import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.repository.ColourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static java.util.Collections.unmodifiableList;
import static java.util.stream.Collectors.toList;

@Component
public class ColourGroupCache  implements ApplicationListener<ApplicationReadyEvent> {

    private final ColourRepository colourRepository;

    private volatile Map<String, List<ColourDescription>> colourDescriptions;

    @Autowired
    public ColourGroupCache(ColourRepository colourRepository) {
        this.colourRepository = colourRepository;
    }


    public List<ColourDescription> getColourDescriptions(final String colourCode) {
        if (colourDescriptions == null) {
            refresh();
        }

        List<ColourDescription> colourDescs =  colourDescriptions.get(colourCode);

        return colourDescs != null ? unmodifiableList(colourDescs) : null;

    }

    public void refresh() {

        List<ColourGroup> colourGroups = colourRepository.findAll();

        List<Colour> colours = colourGroups.parallelStream().flatMap(this::getColourInfo).collect(toList());

        HashMap<String, List<ColourDescription>>  colourDescs = new HashMap<>();
        colours.forEach(colour -> colourDescs.put(colour.getCode(), colour.getDescriptions()));
        colourDescriptions = colourDescs;
    }

    private Stream<Colour> getColourInfo(final ColourGroup colourGroup) {

        return colourGroup.getColours().stream();
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }

}
