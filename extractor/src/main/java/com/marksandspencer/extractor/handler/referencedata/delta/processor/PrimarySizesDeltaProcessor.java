package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.PrimarySizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.PrimarySizeDeltasEventHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesDeltaProcessor extends AbstractSizesDeltaProcessor<PrimarySizeCategory> {

	@Autowired
	public PrimarySizesDeltaProcessor(final PrimarySizesDeltaExtractor deltaExtractor, final PrimarySizeDeltasEventHandler primarySizeDeltasEventHandler) {
		super(deltaExtractor, primarySizeDeltasEventHandler);
	}
}