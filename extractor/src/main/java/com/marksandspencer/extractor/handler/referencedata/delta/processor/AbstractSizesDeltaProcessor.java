package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.event.ReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.logging.Tracer;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractSizesDeltaProcessor implements ReferenceDataDeltaProcessor<SizesDelta> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final ReferenceDataDeltasEventHandler productSizeDeltasEventHandler;

    public AbstractSizesDeltaProcessor(final ReferenceDataDeltasEventHandler referenceDataDeltasEventHandler) {
        this.productSizeDeltasEventHandler = referenceDataDeltasEventHandler;
    }

    @Override
    public void processDelta(final SizesDelta delta) {
        String traceMessage = "Processing sizes delta.";

        try {
            tracer.start(traceMessage);

            if (shouldSendDeltaEvents(delta)) {
                productSizeDeltasEventHandler.process(delta);
            }

            tracer.end(traceMessage);

        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private boolean shouldSendDeltaEvents(SizesDelta delta) {
        return MapUtils.isNotEmpty(delta.getSizesAdded()) || MapUtils.isNotEmpty(delta.getSizesRemoved()) || MapUtils.isNotEmpty(delta.getSizesChanged());
    }
}