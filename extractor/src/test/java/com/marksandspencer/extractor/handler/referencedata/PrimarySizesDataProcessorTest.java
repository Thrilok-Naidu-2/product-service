package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.parser.referencedata.PrimarySizeParser;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class PrimarySizesDataProcessorTest extends AbstractReferenceDataProcessorTest<PrimarySizeCategory> {

	@Mock
	private PrimarySizeParser parser;

	@Mock
	private PrimarySizesUpdater updater;

	@Mock
	private PrimarySizeCache cache;

	@InjectMocks
	private PrimarySizesDataProcessor processor;

	@Override
	protected ReferenceDataParser<PrimarySizeCategory> parser() {
		return parser;
	}

	@Override
	protected ReferenceDataUpdater<PrimarySizeCategory> updater() {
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