package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesDeltaUpdater implements ReferenceDataDeltaUpdater<SizesDelta> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final ProductRepository productRepository;

    private final PrimarySizeCache primarySizeCache;

    @Autowired
    public PrimarySizesDeltaUpdater(final ProductRepository productRepository, PrimarySizeCache primarySizeCache) {
        this.productRepository = productRepository;
        this.primarySizeCache = primarySizeCache;
    }

    @Override
    public void updateDelta(final SizesDelta delta) {
        String traceMessage = "Updating products with primary sizes delta.";

        try {
            tracer.start(traceMessage);
            primarySizeCache.refresh();
            productRepository.updateProductPrimarySizes(delta);
            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }
}
