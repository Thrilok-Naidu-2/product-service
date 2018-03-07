package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.parser.referencedata.SecondarySizesParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SecondarySizesDataProcessor extends AbstractReferenceDataProcessor<List<SizeCategory>> {

	@Autowired
	public SecondarySizesDataProcessor(final SecondarySizesParser parser, final SecondarySizesUpdater updater) {
		super(parser, updater);
	}
}
