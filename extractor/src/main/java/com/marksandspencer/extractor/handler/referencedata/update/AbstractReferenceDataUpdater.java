package com.marksandspencer.extractor.handler.referencedata.update;

import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public abstract class AbstractReferenceDataUpdater<T> implements ReferenceDataUpdater<T> {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected final Tracer tracer = new Tracer(logger);

    protected final MongoRepository<T, String> repository;

    public AbstractReferenceDataUpdater(final MongoRepository<T, String> repository) {
        this.repository = repository;
    }

    /**
     * TODO this is simplified implementation for the first iteration. Removes all documents and adds the new ones. Could be improved later to remove only the not needed ones, to allow data availability at any point of time.
     * TODO If the Product update will be from cache, that delete improvement is not that high priority/necessary, however could be still a more resilient solution.
     */
    @Override
    public void update(final List<T> referenceData) {
        String traceMessage = "Updating reference data to current I0022 values.";

        try {
            tracer.start(traceMessage);

            repository.deleteAll();

            repository.saveAll(referenceData);

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }
}
