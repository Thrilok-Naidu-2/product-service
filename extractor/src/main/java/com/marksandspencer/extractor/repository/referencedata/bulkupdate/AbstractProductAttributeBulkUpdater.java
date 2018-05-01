package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.logging.Tracer;
import com.mongodb.BulkWriteResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;

import java.util.List;

public abstract class AbstractProductAttributeBulkUpdater {

	protected final Logger logger = LoggerFactory.getLogger(this.getClass());

	protected final Tracer tracer = new Tracer(logger);

	protected final MongoTemplate mongoTemplate;

	protected abstract List<Pair<Query, Update>> createUpdateOperations(ReferenceDataDelta delta);

	public AbstractProductAttributeBulkUpdater(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	protected void updateProductAttributes(ReferenceDataDelta delta, String attributeType) {
		String traceMessage = "Bulk update of product " + attributeType;

		try {
			tracer.start(traceMessage);

			logger.info("Product " + attributeType + " delta: " + delta);

			bulkUpdate(createUpdateOperations(delta));

			tracer.end(traceMessage);
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	protected void bulkUpdate(List<Pair<Query, Update>> updateOperations) {

		if (updateOperations.isEmpty()) {
			logger.info("Nothing to update.");
			return;
		}

		BulkOperations bulkUpdate = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, Product.class);

		bulkUpdate.updateMulti(updateOperations);

		BulkWriteResult bulkUpdateResult = bulkUpdate.execute();

		if (!bulkUpdateResult.isAcknowledged()) {
			logger.error("Bulk updates were not acknowledged.");
		}

		logger.info("Matched count: " + bulkUpdateResult.getMatchedCount());
		logger.info("Inserted count: " + bulkUpdateResult.getInsertedCount());
		logger.info("Removed count: " + bulkUpdateResult.getRemovedCount());
		logger.info("Modified count: " + bulkUpdateResult.getModifiedCount());
	}

}
