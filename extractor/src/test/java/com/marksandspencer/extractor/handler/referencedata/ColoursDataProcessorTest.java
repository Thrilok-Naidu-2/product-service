package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.ColoursDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.ReferenceDataDeltaUpdater;
import com.marksandspencer.extractor.parser.referencedata.ColourParser;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import com.marksandspencer.extractor.repository.ColourRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.mongodb.repository.MongoRepository;

public class ColoursDataProcessorTest extends AbstractReferenceDataProcessorTest<ColourGroup> {

	@Mock
	private ColourRepository repository;

	@Mock
	private ColourParser parser;

	@Mock
	private ColoursUpdater updater;

	@Mock
	private ColourCache cache;

	@Mock
	private ColoursDeltaUpdater deltaUpdater;

	@InjectMocks
	private ColoursDataProcessor processor;


	@Override
	protected MongoRepository<ColourGroup, String> repository() {
		return repository;
	}

	@Override
	protected ReferenceDataParser<ColourGroup> parser() {
		return parser;
	}

	@Override
	protected ReferenceDataUpdater<ColourGroup> updater() {
		return updater;
	}

	@Override
	protected ReferenceDataCache cache() {
		return cache;
	}

	@Override
	protected ReferenceDataProcessor processor() {
		return processor;
	}

	@Override
	protected ReferenceDataDeltaUpdater<ColourGroup> deltaUpdater() {
		return deltaUpdater;
	}
}