package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDeltaUpdater implements ReferenceDataDeltaUpdater<SizesDelta> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final ProductRepository productRepository;

    private final SecondarySizeCache secondarySizeCache;

    @Autowired
    public SecondarySizesDeltaUpdater(final ProductRepository productRepository, SecondarySizeCache secondarySizeCache) {
        this.productRepository = productRepository;
        this.secondarySizeCache = secondarySizeCache;
    }

    @Override
    public void updateDelta(final SizesDelta delta) {
        String traceMessage = "Updating products with primary sizes delta.";

        try {
            tracer.start(traceMessage);
            secondarySizeCache.refresh();
            productRepository.updateProductSecondarySizes(delta);
            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }
}
