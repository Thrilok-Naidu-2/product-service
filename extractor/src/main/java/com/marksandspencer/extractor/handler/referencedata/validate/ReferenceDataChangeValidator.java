package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.AbstractProductAttributeBulkUpdater;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;

import java.util.List;

public abstract class ReferenceDataChangeValidator<T extends ReferenceDataDelta> {

	/*Keeping maxChangePercentage as a public member because we need to set it using ReflectionUtils in the acceptance tests*/
	public int maxChangePercentage;

	public int maxProductChangePercentage;

	private MongoTemplate mongoTemplate;

	private AbstractProductAttributeBulkUpdater productAttributeBulkUpdater;

	private ProductBulkUpdateCount productBulkUpdateCount;

	public ReferenceDataChangeValidator(final int maxChangePercentage,
										final int maxProductChangePercentage,
										final MongoTemplate mongoTemplate,
										final AbstractProductAttributeBulkUpdater productAttributeBulkUpdater,
										final ProductBulkUpdateCount productBulkUpdateCount) {
		this.maxChangePercentage = maxChangePercentage;
		this.maxProductChangePercentage = maxProductChangePercentage;
		this.mongoTemplate = mongoTemplate;
		this.productAttributeBulkUpdater = productAttributeBulkUpdater;
		this.productBulkUpdateCount = productBulkUpdateCount;
	}

	public void validate(DeltaWithStats<T> deltaWithStats) {
		if (deltaWithStats == null || deltaWithStats.getDelta() == null || deltaWithStats.getNewCount() == 0) {
			throw new ReferenceDataProcessingException("No change in reference data to process");
		}
		if (deltaWithStats.getOrigCount() == 0) {
			return;
		}
		if (exceededMaxChangePercentage(deltaWithStats)) {
			throw new ReferenceDataProcessingException("Reference data delta has exceeded the threshold percentage");
		}
		if (exceedMaxProductChangePercentage(deltaWithStats)) {
			throw new ReferenceDataProcessingException("Reference data bulk update of product has exceeded the threshold percentage");
		}
	}

	private boolean exceedMaxProductChangePercentage(final DeltaWithStats<T> deltaWithStats) {
		Long productUpdateCount;
		Long totalProductsCount = productBulkUpdateCount.getTheCountInDB();
		if (totalProductsCount == 0) {
			return false;
		}
		List<Pair<Query, Update>> updateOperations = productAttributeBulkUpdater.createUpdateOperations(deltaWithStats.getDelta());
		productUpdateCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
		Long percentageToUpdate = (productUpdateCount * 100) / totalProductsCount;
		return percentageToUpdate >= maxProductChangePercentage;
	}

	private boolean exceededMaxChangePercentage(DeltaWithStats<T> deltaWithStats) {
		return ((getChangeCount(deltaWithStats) * 100) / deltaWithStats.getOrigCount()) >= maxChangePercentage;
	}

	protected abstract int getChangeCount(DeltaWithStats<T> deltaWithStats);
}