package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.utils.middleware.service.M030Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizeParser extends SizeParser<SecondarySizeCategory> {

	@Autowired
	public SecondarySizeParser(final M030Service m030Service) {
		super(m030Service, SecondarySizeCategory::new);
	}

}
