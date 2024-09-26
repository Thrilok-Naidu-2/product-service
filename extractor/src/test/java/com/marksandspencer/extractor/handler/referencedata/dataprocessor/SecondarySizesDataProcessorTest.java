package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SecondarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ReferenceDataDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.SecondarySizesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.ReferenceDataUpdater;
import com.marksandspencer.extractor.handler.referencedata.update.SecondarySizesUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.ReferenceDataChangeValidator;
import com.marksandspencer.extractor.handler.referencedata.validate.SecondarySizesChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import com.marksandspencer.extractor.parser.referencedata.SecondarySizeParser;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.mongodb.repository.MongoRepository;

public class SecondarySizesDataProcessorTest extends AbstractReferenceDataProcessorTest<SizesDelta, SecondarySizeCategory> {

    @Mock
    private SizesDelta delta;

    @Mock
    private SecondarySizeRepository repository;

    @Mock
    private SecondarySizeParser parser;

    @Mock
    private SecondarySizesUpdater updater;

    @Mock
    private SecondarySizeCache cache;

    @Mock
    private SecondarySizesDeltaProcessor deltaProcessor;

    @Mock
    private SecondarySizesDeltaExtractor deltaExtractor;

    @Mock
    private SecondarySizesChangeValidator changeValidator;

    @InjectMocks
    private SecondarySizesDataProcessor processor;

    @Override
    protected MongoRepository<SecondarySizeCategory, String> repository() {
        return repository;
    }

    @Override
    protected ReferenceDataParser<SecondarySizeCategory> parser() {
        return parser;
    }

    @Override
    protected ReferenceDataUpdater<SecondarySizeCategory> updater() {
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
    protected ReferenceDataDeltaProcessor<SizesDelta> deltaProcessor() {
        return deltaProcessor;
    }

    @Override
    protected DeltaExtractor deltaExtractor() {
        return deltaExtractor;
    }

    @Override
    protected ReferenceDataChangeValidator<SizesDelta> changeValidator() {
        return changeValidator;
    }

    @Override
    protected SizesDelta getDelta() {
        return delta;
    }

}