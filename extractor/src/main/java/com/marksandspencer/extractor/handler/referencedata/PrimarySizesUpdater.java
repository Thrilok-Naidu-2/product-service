package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.repository.PrimarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesUpdater extends AbstractReferenceDataUpdater<PrimarySizeCategory> {

	@Autowired
	public PrimarySizesUpdater(final PrimarySizeRepository repository) {
		super(repository);
	}
}
