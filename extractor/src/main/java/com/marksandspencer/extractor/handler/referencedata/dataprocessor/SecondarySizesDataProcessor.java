package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.SecondarySizesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.SecondarySizesUpdater;
import com.marksandspencer.extractor.parser.referencedata.SecondarySizeParser;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizesDataProcessor extends AbstractReferenceDataProcessor<SecondarySizeCategory> {

	@Autowired
	public SecondarySizesDataProcessor(final SecondarySizeRepository repository, final SecondarySizeParser parser, final SecondarySizesUpdater updater, final SecondarySizeCache cache, final SecondarySizesDeltaProcessor deltaProcessor) {
		super(repository, parser, updater, cache, deltaProcessor);
	}
}
