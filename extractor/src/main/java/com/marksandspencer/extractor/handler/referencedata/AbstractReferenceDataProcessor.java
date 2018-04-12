package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;

import java.util.List;

public abstract class AbstractReferenceDataProcessor<T> implements ReferenceDataProcessor {

	private final ReferenceDataParser<T> parser;

	private final ReferenceDataUpdater<T> updater;

	private final ReferenceDataCache cache;

	public AbstractReferenceDataProcessor(final ReferenceDataParser<T> parser, final ReferenceDataUpdater<T> updater, final ReferenceDataCache cache) {
		this.parser = parser;
		this.updater = updater;
		this.cache = cache;
	}

	@Override
	public void processData(final I0022Message i0022Message) {

		List<T> referenceData = parser.parse(i0022Message);

		updater.update(referenceData);

		cache.refresh();
	}
}
