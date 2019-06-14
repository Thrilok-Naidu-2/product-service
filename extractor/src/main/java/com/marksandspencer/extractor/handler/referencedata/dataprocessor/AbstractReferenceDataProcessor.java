package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ReferenceDataDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.ReferenceDataUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.ReferenceDataChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public abstract class AbstractReferenceDataProcessor<R extends ReferenceDataDelta, T extends ProductReferenceData> implements ReferenceDataProcessor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final MongoRepository<T, String> repository;

	private final ReferenceDataParser<T> parser;

	private final ReferenceDataUpdater updater;

	private final ReferenceDataCache cache;

	private final ReferenceDataDeltaProcessor<R> deltaProcessor;

	private final DeltaExtractor<R, T> deltaExtractor;

	private final ReferenceDataChangeValidator<R> changeValidator;

	public AbstractReferenceDataProcessor(
			final MongoRepository<T, String> repository,
			final ReferenceDataParser<T> parser,
			final ReferenceDataUpdater updater,
			final ReferenceDataCache cache,
			final ReferenceDataDeltaProcessor<R> deltaProcessor,
			final DeltaExtractor<R, T> deltaExtractor,
			final ReferenceDataChangeValidator<R> changeValidator) {
		this.repository = repository;
		this.parser = parser;
		this.updater = updater;
		this.cache = cache;
		this.deltaProcessor = deltaProcessor;
		this.deltaExtractor = deltaExtractor;
		this.changeValidator = changeValidator;
	}

	@Override
	public void processData(final I0022Message i0022Message) {
		// !!! The processing order of the different stages is important. !!!

		//We need the get the current reference data before we save the new one.
		List<T> currentReferenceData = repository.findAll();

		List<T> newReferenceData = parser.parse(i0022Message);

		DeltaWithStats<R> deltaWithStats = deltaExtractor.getDeltaWithStats(currentReferenceData, newReferenceData);

		changeValidator.validate(deltaWithStats);

		//We should persist the new data only if the changes are passed validation
		updater.update(newReferenceData);

		//The cache should be refresh after the new reference data is saved.
		cache.refresh();

		//Update should happen only after the data is persisted and the cache is refreshed, to avoid/minimize potential race conditions between bulk update and SAP message processing.
		processDelta(deltaWithStats);
	}

	private void processDelta(final DeltaWithStats<R> deltaWithStats) {
		if (deltaWithStats == null || deltaWithStats.getDelta() == null) {
			//TODO: This need to be handled somewhere else. Left here only for the current phase of refactoring. Probably should go to validator
			logger.error("Skipping delta update because could not extract delta. Unexpected state of data.");
			return;
		}

		if (deltaWithStats.getNewCount() == 0) {
			//TODO: This case check may not needed any more, cause the change validation should cover it. Remove if proved that is not needed
			//We would like to avoid removing all reference data from all products because of any unexpected data error.
			// It would be expensive to set it back.
			logger.error("Skipping delta update because no new reference data was found. Unexpected state of data.");
			return;
		}

		if (deltaWithStats.getOrigCount() == 0) {
			//This is the case of initial load, when we would like to persist the data but do not do bulk update.
			// We do not calculate and update delta for initial loads.
			// This is to avoid the situation of bulk update of all products at initial load, because it would be very expensive and unnecessary.
			logger.info("Skipping delta update because no existing reference data was found. Avoiding full update.");
			return;
		}

		deltaProcessor.processDelta(deltaWithStats.getDelta());
	}

}
