package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.PrimarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.PrimarySizesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ReferenceDataDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.PrimarySizesUpdater;
import com.marksandspencer.extractor.handler.referencedata.update.ReferenceDataUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.PrimarySizesChangeValidator;
import com.marksandspencer.extractor.handler.referencedata.validate.ReferenceDataChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.PrimarySizeParser;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.mongodb.repository.MongoRepository;

public class PrimarySizesDataProcessorTest extends AbstractReferenceDataProcessorTest<SizesDelta, PrimarySizeCategory> {

    @Mock
    private SizesDelta delta;

    @Mock
    private PrimarySizeRepository repository;

    @Mock
    private PrimarySizeParser parser;

    @Mock
    private PrimarySizesUpdater updater;

    @Mock
    private PrimarySizeCache cache;

    @Mock
    private PrimarySizesDeltaProcessor deltaProcessor;

    @Mock
    private PrimarySizesDeltaExtractor deltaExtractor;

    @Mock
    private PrimarySizesChangeValidator changeValidator;

    @InjectMocks
    private PrimarySizesDataProcessor processor;

    @Override
    protected MongoRepository<PrimarySizeCategory, String> repository() {
        return repository;
    }

    @Override
    protected ReferenceDataParser<PrimarySizeCategory> parser() {
        return parser;
    }

    @Override
    protected ReferenceDataUpdater<PrimarySizeCategory> updater() {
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
    protected DeltaExtractor<SizesDelta, PrimarySizeCategory> deltaExtractor() {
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