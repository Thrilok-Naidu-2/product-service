package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.repository.ReferenceDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ColoursUpdater extends AbstractReferenceDataUpdater<List<ColourGroup>> {

	@Autowired
	public ColoursUpdater(final ReferenceDataRepository repository) {
		super(repository);
	}

	@Override
	protected void updatePart(final ProductReferenceData referenceData, final List<ColourGroup> referenceDataPart) {
		referenceData.setColours(referenceDataPart);
	}
}
