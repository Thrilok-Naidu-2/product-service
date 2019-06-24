package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductPrimarySizesBulkUpdater;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesChangeValidator extends ReferenceDataChangeValidator<SizesDelta> {

	@Autowired
	public PrimarySizesChangeValidator(
			@Value("${referenceDataDelta.maxChangePercentage.primarySize}") int maxChangePercentage,
			@Value("${referenceDataDelta.maxProductChangePercentage}") Integer maxProductChangePercentage,
			final MongoTemplate mongoTemplate,
			final ProductPrimarySizesBulkUpdater productPrimarySizesBulkUpdater,
			final ProductBulkUpdateCount productBulkUpdateCount) {
		super(maxChangePercentage, maxProductChangePercentage, mongoTemplate, productPrimarySizesBulkUpdater, productBulkUpdateCount);
	}

	@Override
	protected int getChangeCount(final DeltaWithStats<SizesDelta> deltaWithStats) {
		return deltaWithStats.getDelta().getSizesAdded().size() + deltaWithStats.getDelta().getSizesRemoved().size();
	}
}