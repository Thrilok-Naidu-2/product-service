package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;

public abstract class AbstractReferenceDataProcessor<T> implements ReferenceDataProcessor {

	private final ReferenceDataParser<T> parser;

	private final ReferenceDataUpdater<T> updater;

	public AbstractReferenceDataProcessor(final ReferenceDataParser<T> parser, final ReferenceDataUpdater<T> updater) {
		this.parser = parser;
		this.updater = updater;
	}

	@Override
	public void processData(final I0022Message i0022Message) {

		//TODO error handling an all the stuff

		T referenceDataPart = parser.parse(i0022Message);

		updater.update(referenceDataPart);
	}
}
