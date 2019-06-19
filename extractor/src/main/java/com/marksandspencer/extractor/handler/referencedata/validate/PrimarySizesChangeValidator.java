package com.marksandspencer.extractor.handler.referencedata.validate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductPrimarySizesBulkUpdater;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesChangeValidator extends ReferenceDataChangeValidator<SizesDelta> {

	@Autowired
	public PrimarySizesChangeValidator(@Value("${referenceDataDelta.maxChangePercentage.primarySize}") int primarySizesMaxChangePercentage, @Value("${referenceDataDelta.maxChangePercentage.productCutOff}") Integer maxProductChangeCutOff, final MongoTemplate mongoTemplate, final ProductPrimarySizesBulkUpdater productPrimarySizesBulkUpdater) {
		super(primarySizesMaxChangePercentage, maxProductChangeCutOff, mongoTemplate, productPrimarySizesBulkUpdater);
	}
}