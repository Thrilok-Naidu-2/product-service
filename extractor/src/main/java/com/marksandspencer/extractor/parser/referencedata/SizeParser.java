package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.utils.middleware.service.M030Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

//TODO may be composition is a better choice here. See at the end when is ready.
public abstract class SizeParser<T extends SizeCategory> implements ReferenceDataParser<T> {

	private final M030Service m030Service;

	private final Supplier<T> sizeCategoryCreator;

	public SizeParser(final M030Service m030Service, final Supplier<T> sizeCategoryCreator) {
		this.m030Service = m030Service;
		this.sizeCategoryCreator = sizeCategoryCreator;
	}

	@Override
	public List<T> parse(final I0022Message i0022Message) {
		List<T> sizeCategories = new ArrayList<>();
		T sizeCategory = sizeCategoryCreator.get();
		sizeCategories.add(sizeCategory);

		Class<T> sizeCategoryClass = null;

		return sizeCategories;
	}
}
