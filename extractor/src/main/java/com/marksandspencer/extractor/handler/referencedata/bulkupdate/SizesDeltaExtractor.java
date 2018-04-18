package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SizesDeltaExtractor {

	public <T extends SizeCategory> SizesDelta getDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {
		return null;
	}

}
