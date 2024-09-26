package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.logging.Tracer;
import com.mongodb.bulk.BulkWriteResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.data.util.Pair;

import java.util.List;

public abstract class AbstractProductAttributeBulkUpdater {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    protected final Tracer tracer = new Tracer(logger);

    protected final MongoTemplate mongoTemplate;

    public abstract List<Pair<Query, UpdateDefinition>> createUpdateOperations(ReferenceDataDelta delta);

    public AbstractProductAttributeBulkUpdater(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    protected void updateProductAttributes(ReferenceDataDelta delta, String attributeType) {
        String traceMessage = "Bulk update of product " + attributeType;

        try {
            tracer.start(traceMessage);

            bulkUpdate(createUpdateOperations(delta));

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    protected void bulkUpdate(List<Pair<Query, UpdateDefinition>> updateOperations) {

        if (updateOperations.isEmpty()) {
            logger.info("Nothing to update.");
            return;
        }

        BulkOperations bulkUpdate = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, Product.class);

        bulkUpdate.updateMulti(updateOperations);

        BulkWriteResult bulkUpdateResult = bulkUpdate.execute();

        MDC.put(ProductLoggingConstants.MODIFIED_COUNT, Integer.toString(bulkUpdateResult.getModifiedCount()));

        if (!bulkUpdateResult.wasAcknowledged()) {
            logger.error("Bulk updates were not acknowledged.");
        }

        logger.info("Matched count: " + bulkUpdateResult.getMatchedCount());
        logger.info("Modified count: " + bulkUpdateResult.getModifiedCount());

        MDC.remove(ProductLoggingConstants.MODIFIED_COUNT);
    }
}
