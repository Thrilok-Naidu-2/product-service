package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ColoursDeltaUpdater implements ReferenceDataDeltaUpdater<ColourGroup> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final ColoursDeltaExtractor deltaExtractor;

	private final ProductRepository productRepository;

	@Autowired
	public ColoursDeltaUpdater(final ColoursDeltaExtractor deltaExtractor, final ProductRepository productRepository) {
		this.deltaExtractor = deltaExtractor;
		this.productRepository = productRepository;
	}

	@Override
	public void updateDelta(final List<ColourGroup> currentReferenceData, final List<ColourGroup> newReferenceData) {
		String traceMessage = "Updating products with colours delta.";

		try {
			tracer.start(traceMessage);

			ColoursDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

			//TODO: switching off the actual update until the minimum performance tests are finished, to enable review but to ensure bulk update does not cause too much load on prod db, if the code is deployed with other codes in the meantime
//			productRepository.updateProductColours(delta);

			tracer.end(traceMessage);

		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}
}
