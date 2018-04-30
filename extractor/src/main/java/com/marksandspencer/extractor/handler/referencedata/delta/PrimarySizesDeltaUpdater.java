package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.PrimarySizesBulkUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesDeltaUpdater extends AbstractSizesDeltaUpdater<PrimarySizeCategory> {

	@Autowired
	public PrimarySizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final PrimarySizesBulkUpdater bulkUpdater) {
		super(deltaExtractor, bulkUpdater);
	}
}
