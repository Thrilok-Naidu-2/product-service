package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.repository.SecondarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesUpdater extends AbstractReferenceDataUpdater<SecondarySizeCategory> {

	@Autowired
	public SecondarySizesUpdater(final SecondarySizeRepository repository) {
		super(repository);
	}
}
