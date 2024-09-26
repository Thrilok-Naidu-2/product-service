package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.FlexibleAttributeCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import com.marksandspencer.extractor.domain.referencedata.delta.FlexibleAttributesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.FlexibleAttributesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.FlexibleAttributesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ReferenceDataDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.FlexibleAttributesUpdater;
import com.marksandspencer.extractor.handler.referencedata.update.ReferenceDataUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.FlexibleAttributesChangeValidator;
import com.marksandspencer.extractor.handler.referencedata.validate.ReferenceDataChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.FlexibleAttributeParser;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import com.marksandspencer.extractor.repository.referencedata.FlexibleAttributeRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.mongodb.repository.MongoRepository;

public class FlexibleAttributesDataProcessorTest extends AbstractReferenceDataProcessorTest<FlexibleAttributesDelta, FlexibleAttribute> {

    @Mock
    private FlexibleAttributesDelta delta;

    @Mock
    private FlexibleAttributeRepository repository;

    @Mock
    private FlexibleAttributeParser parser;

    @Mock
    private FlexibleAttributesUpdater updater;

    @Mock
    private FlexibleAttributeCache cache;

    @Mock
    private FlexibleAttributesDeltaProcessor deltaProcessor;

    @Mock
    private FlexibleAttributesDeltaExtractor deltaExtractor;

    @Mock
    private FlexibleAttributesChangeValidator changeValidator;

    @InjectMocks
    private FlexibleAttributesDataProcessor processor;


    @Override
    protected MongoRepository<FlexibleAttribute, String> repository() {
        return repository;
    }

    @Override
    protected ReferenceDataParser<FlexibleAttribute> parser() {
        return parser;
    }

    @Override
    protected ReferenceDataUpdater<FlexibleAttribute> updater() {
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
    protected ReferenceDataDeltaProcessor<FlexibleAttributesDelta> deltaProcessor() {
        return deltaProcessor;
    }

    @Override
    protected DeltaExtractor<FlexibleAttributesDelta, FlexibleAttribute> deltaExtractor() {
        return deltaExtractor;
    }

    @Override
    protected ReferenceDataChangeValidator<FlexibleAttributesDelta> changeValidator() {
        return changeValidator;
    }

    @Override
    protected FlexibleAttributesDelta getDelta() {
        return delta;
    }
}