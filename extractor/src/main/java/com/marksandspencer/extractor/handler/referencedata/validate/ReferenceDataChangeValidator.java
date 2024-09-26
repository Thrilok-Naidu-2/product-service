package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.AbstractProductAttributeBulkUpdater;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.data.util.Pair;

import java.util.List;

public abstract class ReferenceDataChangeValidator<T extends ReferenceDataDelta> {

    private int maxChangePercentage;

    private int maxProductChangePercentage;

    private String referenceData;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void setMaxChangePercentage(final int maxChangePercentage) {
        this.maxChangePercentage = maxChangePercentage;
    }

    public void setMaxProductChangePercentage(final int maxProductChangePercentage) {
        this.maxProductChangePercentage = maxProductChangePercentage;
    }

    private AbstractProductAttributeBulkUpdater productAttributeBulkUpdater;

    private ProductBulkUpdateCount productBulkUpdateCount;

    public ReferenceDataChangeValidator(final int maxChangePercentage,
                                        final int maxProductChangePercentage,
                                        final AbstractProductAttributeBulkUpdater productAttributeBulkUpdater,
                                        final ProductBulkUpdateCount productBulkUpdateCount, final String referenceData) {
        this.maxChangePercentage = maxChangePercentage;
        this.maxProductChangePercentage = maxProductChangePercentage;
        this.productAttributeBulkUpdater = productAttributeBulkUpdater;
        this.productBulkUpdateCount = productBulkUpdateCount;
        this.referenceData = referenceData;
    }

    public void validate(DeltaWithStats<T> deltaWithStats) {
        if (deltaWithStats == null || deltaWithStats.getDelta() == null || deltaWithStats.getNewCount() == 0) {
            throw new ReferenceDataValidationException("No change in reference data to process");
        }
        if (deltaWithStats.getOrigCount() == 0) {
            return;
        }
        if (exceededMaxChangePercentage(deltaWithStats)) {
            throw new ReferenceDataValidationException("Reference data delta has exceeded the threshold percentage");
        }
        if (exceedMaxProductChangePercentage(deltaWithStats)) {
            throw new ReferenceDataValidationException("Reference data bulk update of product has exceeded the threshold percentage");
        }
    }

    private boolean exceedMaxProductChangePercentage(final DeltaWithStats<T> deltaWithStats) {
        long totalProductsCount = productBulkUpdateCount.getTheCountInDB();
        logger.info("Total products count: " + totalProductsCount);
        if (totalProductsCount == 0) {
            return false;
        }
        List<Pair<Query, UpdateDefinition>> updateOperations = productAttributeBulkUpdater.createUpdateOperations(deltaWithStats.getDelta());
        long productUpdateCount = productBulkUpdateCount.calculateBulkUpdateCount(updateOperations);
        logger.info("Product update count: " + productUpdateCount);

        long percentageToUpdate = (productUpdateCount * 100) / totalProductsCount;
        logger.info("Percentage to update: " + percentageToUpdate);

        logger.info("Product update percentage threshold: " + maxProductChangePercentage);

        if (percentageToUpdate > maxProductChangePercentage) {
            logger.warn("{} Reference data bulk update of product has exceeded the threshold percentage. Product update count: {}", referenceData, productUpdateCount);
            return true;
        } else {
            return false;
        }
    }

    private boolean exceededMaxChangePercentage(DeltaWithStats<T> deltaWithStats) {
        int origCount = deltaWithStats.getOrigCount();
        logger.info("Original reference data count: " + origCount);

        int changeCount = getChangeCount(deltaWithStats);
        logger.info("Changed reference data count: " + changeCount);

        logger.info("Reference data change threshold percentage: " + maxChangePercentage);

        if (((changeCount * 100) / origCount) > maxChangePercentage) {
            logger.warn("{} Reference data delta has exceeded the threshold percentage. Reference data update count: {}", referenceData, changeCount);
            return true;
        } else {
            return false;
        }

    }

    protected abstract int getChangeCount(DeltaWithStats<T> deltaWithStats);
}