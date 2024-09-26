package com.marksandspencer.extractor.referencedata.processingorder.testclass;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.handler.referencedata.dataprocessor.PrimarySizesDataProcessor;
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
@Profile("asyncTest")
public class PrimarySizesDataProcessorTestClass extends PrimarySizesDataProcessor implements DelayableDataProcessor {

    private DecrementingDelay decrementingDelay;

    @Autowired
    public PrimarySizesDataProcessorTestClass(
            final PrimarySizeRepository repository,
            final PrimarySizeParser parser,
            final PrimarySizesUpdater updater,
            final PrimarySizeCache cache,
            final PrimarySizesDeltaProcessor deltaProcessor,
            final PrimarySizesDeltaExtractor deltaExtractor,
            final PrimarySizesChangeValidator changeValidator) {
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
