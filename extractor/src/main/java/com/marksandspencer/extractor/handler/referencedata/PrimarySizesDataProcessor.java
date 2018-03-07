package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.parser.referencedata.PrimarySizesParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PrimarySizesDataProcessor extends AbstractReferenceDataProcessor<List<SizeCategory>> {

	@Autowired
	public PrimarySizesDataProcessor(final PrimarySizesParser parser, final PrimarySizesUpdater updater) {
		super(parser, updater);
	}
}
