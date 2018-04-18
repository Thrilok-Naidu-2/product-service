package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ColoursDeltaUpdater implements ReferenceDataDeltaUpdater<ColourGroup> {

	private final ColoursDeltaExtractor deltaExtractor;

	private final ColoursBulkUpdater bulkUpdater;

	@Autowired
	public ColoursDeltaUpdater(final ColoursDeltaExtractor deltaExtractor, final ColoursBulkUpdater bulkUpdater) {
		this.deltaExtractor = deltaExtractor;
		this.bulkUpdater = bulkUpdater;
	}

	@Override
	public void updateDelta(final List<ColourGroup> currentReferenceData, final List<ColourGroup> newReferenceData) {

		ColoursDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

		bulkUpdater.update(delta);
	}
}
