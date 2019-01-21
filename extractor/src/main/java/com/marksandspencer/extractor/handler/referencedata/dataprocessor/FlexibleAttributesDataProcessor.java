package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.FlexibleAttributeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.FlexibleAttributesDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.FlexibleAttributesUpdater;
import com.marksandspencer.extractor.parser.referencedata.FlexibleAttributeParser;
import com.marksandspencer.extractor.repository.referencedata.FlexibleAttributeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FlexibleAttributesDataProcessor extends AbstractReferenceDataProcessor<FlexibleAttribute> {

	@Autowired
	public FlexibleAttributesDataProcessor(final FlexibleAttributeRepository repository, final FlexibleAttributeParser parser, final FlexibleAttributesUpdater updater, final FlexibleAttributeCache cache, final FlexibleAttributesDeltaProcessor deltaProcessor) {
		super(repository, parser, updater, cache, deltaProcessor);
	}
}
