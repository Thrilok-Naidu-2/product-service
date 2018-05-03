package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.ReferenceDataDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.SecondarySizesDeltaUpdater;
import com.marksandspencer.extractor.handler.referencedata.update.ReferenceDataUpdater;
import com.marksandspencer.extractor.handler.referencedata.update.SecondarySizesUpdater;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import com.marksandspencer.extractor.parser.referencedata.SecondarySizeParser;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.mongodb.repository.MongoRepository;

public class SecondarySizesDataProcessorTest extends AbstractReferenceDataProcessorTest<SecondarySizeCategory> {

	@Mock
	private SecondarySizeRepository repository;

	@Mock
	private SecondarySizeParser parser;

	@Mock
	private SecondarySizesUpdater updater;

	@Mock
	private SecondarySizeCache cache;

	@Mock
	private SecondarySizesDeltaUpdater deltaUpdater;

	@InjectMocks
	private SecondarySizesDataProcessor processor;

	@Override
	protected MongoRepository<SecondarySizeCategory, String> repository() {
		return repository;
	}

	@Override
	protected ReferenceDataParser<SecondarySizeCategory> parser() {
		return parser;
	}

	@Override
	protected ReferenceDataUpdater<SecondarySizeCategory> updater() {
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
	protected ReferenceDataDeltaUpdater<SecondarySizeCategory> deltaUpdater() {
		return deltaUpdater;
	}

}