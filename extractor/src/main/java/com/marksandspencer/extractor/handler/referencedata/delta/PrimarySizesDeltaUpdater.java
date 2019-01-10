package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.PrimarySizeDeltasEventHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesDeltaUpdater extends AbstractSizesDeltaUpdater<PrimarySizeCategory> {

	@Autowired
	public PrimarySizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final ProductRepository productRepository, final PrimarySizeDeltasEventHandler primarySizeDeltasEventHandler) {
		super(deltaExtractor, productRepository::updateProductPrimarySizes, primarySizeDeltasEventHandler);
	}
}
