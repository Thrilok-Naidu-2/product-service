package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.utils.middleware.service.M030Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizeParser extends SizeParser<PrimarySizeCategory> {

	@Autowired
	public PrimarySizeParser(final M030Service m030Service) {
		super(m030Service, PrimarySizeCategory::new);
	}

}
