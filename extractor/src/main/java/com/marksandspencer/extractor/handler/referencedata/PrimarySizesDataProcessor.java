package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.parser.referencedata.PrimarySizeParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesDataProcessor extends AbstractReferenceDataProcessor<PrimarySizeCategory> {

	@Autowired
	public PrimarySizesDataProcessor(final PrimarySizeParser parser, final PrimarySizesUpdater updater, final PrimarySizeCache cache) {
		super(parser, updater, cache);
	}
}
