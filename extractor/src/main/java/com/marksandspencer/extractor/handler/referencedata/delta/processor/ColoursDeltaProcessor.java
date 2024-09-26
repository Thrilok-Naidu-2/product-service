package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.event.ColourDeltasEventHandler;
import com.marksandspencer.extractor.logging.Tracer;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ColoursDeltaProcessor implements ReferenceDataDeltaProcessor<ColoursDelta> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private ColourDeltasEventHandler colourDeltasEventHandler;

    @Autowired
    public ColoursDeltaProcessor(final ColourDeltasEventHandler colourDeltasEventHandler) {
        this.colourDeltasEventHandler = colourDeltasEventHandler;
    }

    @Override
    public void processDelta(final ColoursDelta delta) {
        String traceMessage = "Processing colours delta.";

        try {
            tracer.start(traceMessage);

            if (shouldSendDeltaEvents(delta)) {
                colourDeltasEventHandler.process(delta);
            }

            tracer.end(traceMessage);

        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private boolean shouldSendDeltaEvents(ColoursDelta delta) {
        return MapUtils.isNotEmpty(delta.getColoursAdded()) || MapUtils.isNotEmpty(delta.getColoursRemoved()) || MapUtils.isNotEmpty(delta.getColoursChanged());
    }
}
