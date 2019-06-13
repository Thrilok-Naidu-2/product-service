package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SecondarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.SecondarySizeDeltasEventHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDeltaProcessor extends AbstractSizesDeltaProcessor<SecondarySizeCategory> {

	@Autowired
	public SecondarySizesDeltaProcessor(final SecondarySizesDeltaExtractor deltaExtractor, final SecondarySizeDeltasEventHandler secondarySizeDeltasEventHandler) {
		super(deltaExtractor, secondarySizeDeltasEventHandler);
	}
}