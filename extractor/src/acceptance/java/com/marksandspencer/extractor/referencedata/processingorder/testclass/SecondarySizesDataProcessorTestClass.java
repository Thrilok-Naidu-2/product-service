package com.marksandspencer.extractor.referencedata.processingorder.testclass;

import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.handler.referencedata.dataprocessor.SecondarySizesDataProcessor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SecondarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.SecondarySizesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.SecondarySizesUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.SecondarySizesChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.SecondarySizeParser;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("asyncTest")
public class SecondarySizesDataProcessorTestClass extends SecondarySizesDataProcessor implements DelayableDataProcessor {

    private DecrementingDelay decrementingDelay;

    @Autowired
    public SecondarySizesDataProcessorTestClass(
            final SecondarySizeRepository repository,
            final SecondarySizeParser parser,
            final SecondarySizesUpdater updater,
            final SecondarySizeCache cache,
            final SecondarySizesDeltaProcessor deltaProcessor,
            final SecondarySizesDeltaExtractor deltaExtractor,
            final SecondarySizesChangeValidator changeValidator) {
        super(repository, parser, updater, cache, deltaProcessor, deltaExtractor, changeValidator);
    }

    @Override
    public void processData(final I0022Message i0022Message) {

        try {
            Thread.sleep(decrementingDelay.getDelayInMs());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        super.processData(i0022Message);
    }

    @Override
    public void setDecrementingDelay(final DecrementingDelay decrementingDelay) {
        this.decrementingDelay = decrementingDelay;
    }

}
