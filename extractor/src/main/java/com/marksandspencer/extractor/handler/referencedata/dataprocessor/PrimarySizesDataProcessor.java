package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.PrimarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.PrimarySizesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.PrimarySizesUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.PrimarySizesChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.PrimarySizeParser;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!asyncTest")
public class PrimarySizesDataProcessor extends AbstractReferenceDataProcessor<SizesDelta, PrimarySizeCategory> {

    @Autowired
    public PrimarySizesDataProcessor(
            final PrimarySizeRepository repository,
            final PrimarySizeParser parser,
            final PrimarySizesUpdater updater,
            final PrimarySizeCache cache,
            final PrimarySizesDeltaProcessor deltaProcessor,
            final PrimarySizesDeltaExtractor deltaExtractor,
            final PrimarySizesChangeValidator changeValidator) {
        super(repository, parser, updater, cache, deltaProcessor, deltaExtractor, changeValidator);
    }
}
