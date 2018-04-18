package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDeltaUpdater extends AbstractSizesDeltaUpdater<SecondarySizeCategory> {

	@Autowired
	public SecondarySizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final SecondarySizesBulkUpdater bulkUpdater) {
		super(deltaExtractor, bulkUpdater);
	}
}
