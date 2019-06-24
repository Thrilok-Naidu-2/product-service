package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductColoursBulkUpdater;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class ColoursChangeValidator extends ReferenceDataChangeValidator<ColoursDelta> {

	@Autowired
	public ColoursChangeValidator(
			@Value("${referenceDataDelta.maxChangePercentage.colour}") Integer maxChangePercentage,
			@Value("${referenceDataDelta.maxProductChangePercentage}") Integer maxProductChangePercentage,
			final MongoTemplate mongoTemplate,
			final ProductColoursBulkUpdater productColoursBulkUpdater,
			final ProductBulkUpdateCount productBulkUpdateCount) {
		super(maxChangePercentage, maxProductChangePercentage, mongoTemplate, productColoursBulkUpdater, productBulkUpdateCount);
	}

	@Override
	protected int getChangeCount(final DeltaWithStats<ColoursDelta> deltaWithStats) {
		return deltaWithStats.getDelta().getColoursAdded().size() + deltaWithStats.getDelta().getColoursRemoved().size();
	}
}