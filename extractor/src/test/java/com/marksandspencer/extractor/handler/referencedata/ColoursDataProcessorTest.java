package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.parser.referencedata.ColourParser;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class ColoursDataProcessorTest extends AbstractReferenceDataProcessorTest<ColourGroup> {

	@Mock
	private ColourParser parser;

	@Mock
	private ColoursUpdater updater;

	@Mock
	private ColourCache cache;

	@InjectMocks
	private ColoursDataProcessor processor;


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
}