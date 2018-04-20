package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.ColoursBulkUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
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
