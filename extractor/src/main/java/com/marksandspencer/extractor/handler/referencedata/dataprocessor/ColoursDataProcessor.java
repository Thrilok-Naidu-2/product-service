package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.handler.referencedata.update.ColoursUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.ColoursDeltaUpdater;
import com.marksandspencer.extractor.parser.referencedata.ColourParser;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ColoursDataProcessor extends AbstractReferenceDataProcessor<ColourGroup> {

	@Autowired
	public ColoursDataProcessor(final ColourRepository repository, final ColourParser parser, final ColoursUpdater updater, final ColourCache cache, final ColoursDeltaUpdater deltaUpdater) {
		super(repository, parser, updater, cache, deltaUpdater);
	}
}
