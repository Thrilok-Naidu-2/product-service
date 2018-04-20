package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.SizesBulkUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;

import java.util.List;

public abstract class AbstractSizesDeltaUpdater<T extends SizeCategory> implements ReferenceDataDeltaUpdater<T> {

	private final SizesDeltaExtractor deltaExtractor;

	private final SizesBulkUpdater bulkUpdater;

	public AbstractSizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final SizesBulkUpdater bulkUpdater) {
		this.deltaExtractor = deltaExtractor;
		this.bulkUpdater = bulkUpdater;
	}

	@Override
	public void updateDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {

		SizesDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

		bulkUpdater.update(delta);
	}
}
