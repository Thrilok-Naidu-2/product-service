package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.ReferenceDataDeltaUpdater;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public abstract class AbstractReferenceDataProcessor<T> implements ReferenceDataProcessor {

	private final MongoRepository<T, String> repository;

	private final ReferenceDataParser<T> parser;

	private final com.marksandspencer.extractor.handler.referencedata.ReferenceDataUpdater updater;

	private final ReferenceDataCache cache;

	private final ReferenceDataDeltaUpdater<T> deltaUpdater;

	public AbstractReferenceDataProcessor(final MongoRepository<T, String> repository, final ReferenceDataParser<T> parser, final com.marksandspencer.extractor.handler.referencedata.ReferenceDataUpdater updater, final ReferenceDataCache cache, final ReferenceDataDeltaUpdater<T> deltaUpdater) {
		this.repository = repository;
		this.parser = parser;
		this.updater = updater;
		this.cache = cache;
		this.deltaUpdater = deltaUpdater;
	}

	@Override
	public void processData(final I0022Message i0022Message) {

		List<T> currentReferenceData = repository.findAll();

		List<T> newReferenceData = parser.parse(i0022Message);

		updater.update(newReferenceData);

		cache.refresh();

		deltaUpdater.updateDelta(currentReferenceData, newReferenceData);
	}
}
