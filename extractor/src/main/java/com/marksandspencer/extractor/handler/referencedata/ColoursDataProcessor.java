package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.parser.referencedata.ColoursParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ColoursDataProcessor extends AbstractReferenceDataProcessor<List<ColourGroup>> {

	@Autowired
	public ColoursDataProcessor(final ColoursParser parser, final ColoursUpdater updater) {
		super(parser, updater);
	}
}
