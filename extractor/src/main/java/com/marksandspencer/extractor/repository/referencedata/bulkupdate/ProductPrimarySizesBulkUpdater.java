package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import org.springframework.stereotype.Component;

@Component("ProductPrimarySizesBulkUpdater")
public class ProductPrimarySizesBulkUpdater implements ProductPrimarySizesUpdater {

	@Override
	public void updateProductPrimarySizes(SizesDelta delta) {

	}
}
