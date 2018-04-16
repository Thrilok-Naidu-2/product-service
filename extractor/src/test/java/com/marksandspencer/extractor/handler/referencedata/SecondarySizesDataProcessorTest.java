package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import com.marksandspencer.extractor.parser.referencedata.SecondarySizeParser;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class SecondarySizesDataProcessorTest extends AbstractReferenceDataProcessorTest<SecondarySizeCategory> {

	@Mock
	private SecondarySizeParser parser;

	@Mock
	private SecondarySizesUpdater updater;

	@Mock
	private SecondarySizeCache cache;

	@InjectMocks
	private SecondarySizesDataProcessor processor;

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

}