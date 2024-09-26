package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ColoursDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ReferenceDataDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.ColoursUpdater;
import com.marksandspencer.extractor.handler.referencedata.update.ReferenceDataUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.ColoursChangeValidator;
import com.marksandspencer.extractor.handler.referencedata.validate.ReferenceDataChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.ColourParser;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.mongodb.repository.MongoRepository;

public class ColoursDataProcessorTest extends AbstractReferenceDataProcessorTest<ColoursDelta, ColourGroup> {

    @Mock
    private ColoursDelta delta;

    @Mock
    private ColourRepository repository;

    @Mock
    private ColourParser parser;

    @Mock
    private ColoursUpdater updater;

    @Mock
    private ColourCache cache;

    @Mock
    private ColoursDeltaProcessor deltaProcessor;

    @Mock
    private ColoursDeltaExtractor deltaExtractor;

    @Mock
    private ColoursChangeValidator changeValidator;

    @InjectMocks
    private ColoursDataProcessor processor;


    @Override
    protected MongoRepository<ColourGroup, String> repository() {
        return repository;
    }

    @Override
    protected ReferenceDataParser<ColourGroup> parser() {
        return parser;
    }

    @Override
    protected ReferenceDataUpdater<ColourGroup> updater() {
        return updater;
    }

    @Override
    protected ReferenceDataCache cache() {
        return cache;
    }

    @Override
    protected ReferenceDataProcessor processor() {
        return processor;
    }

    @Override
    protected ReferenceDataDeltaProcessor<ColoursDelta> deltaProcessor() {
        return deltaProcessor;
    }

    @Override
    protected DeltaExtractor<ColoursDelta, ColourGroup> deltaExtractor() {
        return deltaExtractor;
    }

    @Override
    protected ReferenceDataChangeValidator<ColoursDelta> changeValidator() {
        return changeValidator;
    }

    @Override
    protected ColoursDelta getDelta() {
        return delta;
    }
}