package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ColoursDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.ColoursUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.ColoursChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.ColourParser;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!asyncTest")
public class ColoursDataProcessor extends AbstractReferenceDataProcessor<ColoursDelta, ColourGroup> {

    @Autowired
    public ColoursDataProcessor(
            final ColourRepository repository,
            final ColourParser parser,
            final ColoursUpdater updater,
            final ColourCache cache,
            final ColoursDeltaProcessor deltaProcessor,
            final ColoursDeltaExtractor deltaExtractor,
            final ColoursChangeValidator changeValidator) {
        super(repository, parser, updater, cache, deltaProcessor, deltaExtractor, changeValidator);
    }
}
