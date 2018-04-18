package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ColoursDeltaExtractor {

	public ColoursDelta getDelta(final List<ColourGroup> currentReferenceData, final List<ColourGroup> newReferenceData) {
		return null;
	}

}
