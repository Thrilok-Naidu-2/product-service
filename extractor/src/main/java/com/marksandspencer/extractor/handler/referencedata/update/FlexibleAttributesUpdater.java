package com.marksandspencer.extractor.handler.referencedata.update;

import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import com.marksandspencer.extractor.repository.referencedata.FlexibleAttributeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributesUpdater extends AbstractReferenceDataUpdater<FlexibleAttribute> {

    @Autowired
    public FlexibleAttributesUpdater(final FlexibleAttributeRepository repository) {
        super(repository);
    }
}
