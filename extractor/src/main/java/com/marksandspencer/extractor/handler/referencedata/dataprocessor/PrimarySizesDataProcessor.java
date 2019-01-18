package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.PrimarySizesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.PrimarySizesUpdater;
import com.marksandspencer.extractor.parser.referencedata.PrimarySizeParser;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrimarySizesDataProcessor extends AbstractReferenceDataProcessor<PrimarySizeCategory> {

	@Autowired
	public PrimarySizesDataProcessor(final PrimarySizeRepository repository, final PrimarySizeParser parser, final PrimarySizesUpdater updater, final PrimarySizeCache cache, final PrimarySizesDeltaProcessor deltaProcessor) {
		super(repository, parser, updater, cache, deltaProcessor);
	}
}
