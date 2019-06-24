package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductSecondarySizesBulkUpdater;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesChangeValidator extends ReferenceDataChangeValidator<SizesDelta> {

	@Autowired
	public SecondarySizesChangeValidator(
			@Value("${referenceDataDelta.maxChangePercentage.secondarySize}") Integer maxChangePercentage,
			@Value("${referenceDataDelta.maxProductChangePercentage}") Integer maxProductChangePercentage,
			final MongoTemplate mongoTemplate,
			final ProductSecondarySizesBulkUpdater productSecondarySizesBulkUpdater,
			final ProductBulkUpdateCount productBulkUpdateCount) {
		super(maxChangePercentage, maxProductChangePercentage, mongoTemplate, productSecondarySizesBulkUpdater, productBulkUpdateCount);
	}

	@Override
	protected int getChangeCount(final DeltaWithStats<SizesDelta> deltaWithStats) {
		return deltaWithStats.getDelta().getSizesAdded().size() + deltaWithStats.getDelta().getSizesRemoved().size();
	}
}