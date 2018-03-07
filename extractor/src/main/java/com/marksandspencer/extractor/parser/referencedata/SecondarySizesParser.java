package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.utils.middleware.service.M030Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesParser extends SizesParser {

	@Autowired
	public SecondarySizesParser(final M030Service m030Service) {
		super(m030Service);
	}
}
