package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.utils.middleware.service.M030Service;

import java.util.List;

//TODO may be composition is a better choice here. See at the end when is ready.
public abstract class SizesParser implements ReferenceDataParser<List<SizeCategory>> {

	private final M030Service m030Service;

	public SizesParser(final M030Service m030Service) {
		this.m030Service = m030Service;
	}

	@Override
	public List<SizeCategory> parse(final I0022Message i0022Message) {
		return null;
	}
}
