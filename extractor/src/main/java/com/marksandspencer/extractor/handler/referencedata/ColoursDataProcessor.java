package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.parser.referencedata.ColourParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ColoursDataProcessor extends AbstractReferenceDataProcessor<ColourGroup> {

	@Autowired
	public ColoursDataProcessor(final ColourParser parser, final ColoursUpdater updater, final ColourCache cache) {
		super(parser, updater, cache);
	}
}
