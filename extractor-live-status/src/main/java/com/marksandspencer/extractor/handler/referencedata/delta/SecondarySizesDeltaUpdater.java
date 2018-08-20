package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDeltaUpdater extends AbstractSizesDeltaUpdater<SecondarySizeCategory> {

	@Autowired
	public SecondarySizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final ProductRepository productRepository) {
		super(deltaExtractor, productRepository::updateProductSecondarySizes);
	}
}
