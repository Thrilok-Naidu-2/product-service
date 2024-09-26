package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ColoursDeltaUpdater implements ReferenceDataDeltaUpdater<ColoursDelta> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final ProductRepository productRepository;

    private final ColourCache colourCache;

    @Autowired
    public ColoursDeltaUpdater(final ProductRepository productRepository, ColourCache colourCache) {
        this.productRepository = productRepository;
        this.colourCache = colourCache;
    }

    @Override
    public void updateDelta(final ColoursDelta delta) {
        String traceMessage = "Updating products with colours delta.";

        try {
            tracer.start(traceMessage);
            colourCache.refresh();
            productRepository.updateProductColours(delta);
            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }
}
