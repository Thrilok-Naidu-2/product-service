package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.parser.referencedata.SecondarySizeParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDataProcessor extends AbstractReferenceDataProcessor<SecondarySizeCategory> {

	@Autowired
	public SecondarySizesDataProcessor(final SecondarySizeParser parser, final SecondarySizesUpdater updater, final SecondarySizeCache cache) {
		super(parser, updater, cache);
	}
}
