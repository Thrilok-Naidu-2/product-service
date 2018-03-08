package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsBasicData;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.utils.middleware.service.M030Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Component
public class ColoursParser implements ReferenceDataParser<ColourGroup> {

	private final M030Service m030Service;

	private final I0022MessageUtils i0022MessageUtils;

	@Autowired
	public ColoursParser(final M030Service m030Service, final I0022MessageUtils i0022MessageUtils) {
		this.m030Service = m030Service;
		this.i0022MessageUtils = i0022MessageUtils;
	}

	@Override
	public List<ColourGroup> parse(final I0022Message i0022Message) {

		List<CharacteristicsBasicData> basicData = i0022MessageUtils.getBasicData(i0022Message);

		//TODO check if it works as expected
		return basicData.stream().flatMap(this::parseColourGroups).collect(toList());
	}

	private Stream<ColourGroup> parseColourGroups(CharacteristicsBasicData basicData) {

		return basicData.getNodes().stream().map(this::parseColourGroup);
	}

	private ColourGroup parseColourGroup(CharacteristicsNode node) {
		return new ColourGroup();
	}

}
