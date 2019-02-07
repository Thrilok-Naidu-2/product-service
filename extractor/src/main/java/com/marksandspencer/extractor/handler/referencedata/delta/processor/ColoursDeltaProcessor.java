package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.ColourDeltasEventHandler;
import com.marksandspencer.extractor.logging.Tracer;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ColoursDeltaProcessor implements ReferenceDataDeltaProcessor<ColourGroup> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final ColoursDeltaExtractor deltaExtractor;

	private ColourDeltasEventHandler colourDeltasEventHandler;

	@Autowired
	public ColoursDeltaProcessor(final ColoursDeltaExtractor deltaExtractor, final ColourDeltasEventHandler colourDeltasEventHandler) {
		this.deltaExtractor = deltaExtractor;
		this.colourDeltasEventHandler = colourDeltasEventHandler;
	}

	@Override
	public void processDelta(final List<ColourGroup> currentReferenceData, final List<ColourGroup> newReferenceData) {
		String traceMessage = "Processing colours delta.";

		try {
			tracer.start(traceMessage);

			ColoursDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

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
