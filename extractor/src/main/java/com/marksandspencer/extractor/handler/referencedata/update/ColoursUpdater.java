package com.marksandspencer.extractor.handler.referencedata.update;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ColoursUpdater extends AbstractReferenceDataUpdater<ColourGroup> {

    @Autowired
    public ColoursUpdater(final ColourRepository repository) {
        super(repository);
    }
}
