package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsBasicData;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNodeDescription;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValueDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroupDescription;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType.COLOUR;
import static java.util.stream.Collectors.toList;

@Component
public class ColoursParser implements ReferenceDataParser<ColourGroup> {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private static String COLOUR_GROUP_NODE_LEVEL = "02";

	private final I0022MessageUtils i0022MessageUtils;

	@Autowired
	public ColoursParser(final I0022MessageUtils i0022MessageUtils) {
		this.i0022MessageUtils = i0022MessageUtils;
	}

	@Override
	public List<ColourGroup> parse(final I0022Message i0022Message) {
		String traceMessage = "Parsing I0022 message.";

		try {
			tracer.start(traceMessage);

			List<CharacteristicsBasicData> basicData = i0022MessageUtils.getBasicData(i0022Message);

			List<ColourGroup> colourGroups = basicData.stream().flatMap(this::parseDocument).filter(Objects::nonNull).collect(toList());

			setAuditParameters(colourGroups, i0022Message);

			tracer.end(traceMessage);
			return colourGroups;
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	private Stream<ColourGroup> parseDocument(CharacteristicsBasicData basicData) {
		try {
			if (!i0022MessageUtils.isValidDataType(basicData, COLOUR)) {
				return null;
			}

			List<CharacteristicsNode> nodes = i0022MessageUtils.getNodes(basicData);

			return nodes.stream().map(this::parseColourGroup).filter(Objects::nonNull);

		} catch (Exception exception) {
			logger.error("Document parsing failed. Skipping: " + basicData.info(), exception);
			return null;
		}
	}

	private ColourGroup parseColourGroup(CharacteristicsNode node) {
		try {
			if (!isColourGroupNode(node)) {
				return null;
			}

			String groupId = node.getNodeId().trim();

			String groupCode = node.getNodeName().trim();

			List<CharacteristicsNodeDescription> nodeDescriptions = i0022MessageUtils.getNodeDescriptions(node);

			List<ColourGroupDescription> groupDescriptions = nodeDescriptions.stream().map(this::parseGroupDescription).collect(toList());

			List<CharacteristicsValue> nodeValues = i0022MessageUtils.getNodeValues(node);

			List<Colour> colours = nodeValues.stream().map(this::parseColour).collect(toList());

			return new ColourGroup(groupId, groupCode, groupDescriptions, colours);

		} catch (Exception exception) {
			logger.error("Colour group parsing failed. Skipping: " + node.info(), exception);
			return null;
		}
	}

	private ColourGroupDescription parseGroupDescription(CharacteristicsNodeDescription nodeDescription) {

		String languageCode = i0022MessageUtils.getLanguageCode(nodeDescription.getLanguage());

		String description = nodeDescription.getNodeDesc().trim();

		return new ColourGroupDescription(languageCode, description);
	}

	private Colour parseColour(CharacteristicsValue nodeValue) {

		String colourCode = nodeValue.getObjName().trim();

		List<CharacteristicsValueDescription> valueDescriptions = i0022MessageUtils.getValueDescriptions(nodeValue);

		List<ColourDescription> colourDescriptions = valueDescriptions.stream().map(this::parseColourDescription).collect(toList());

		return new Colour(colourCode, colourDescriptions);
	}

	private ColourDescription parseColourDescription(CharacteristicsValueDescription valueDescription) {

		String languageCode = i0022MessageUtils.getLanguageCode(valueDescription.getLanguage());

		String description = valueDescription.getObjDesc().trim();

		String id = valueDescription.getObjId().trim();

		return new ColourDescription(languageCode, description, id);
	}

	private void setAuditParameters(List<ColourGroup> colourGroups, I0022Message i0022Message) {
		String messageId = i0022MessageUtils.getMessageId(i0022Message);
		Instant messageTimestamp = i0022MessageUtils.getMessageTimestamp(i0022Message);

		colourGroups.parallelStream().forEach(cg -> {
			cg.setMessageId(messageId);
			cg.setLastUpdatedSource(messageTimestamp);
		});
	}

	private boolean isColourGroupNode(final CharacteristicsNode node) {
		boolean isColourGroupNode = COLOUR_GROUP_NODE_LEVEL.equals(node.getNodeLevel().trim());

		if (!isColourGroupNode) {
			logger.debug("Not colour group node. Skipping: " + node.info());
		}

		return isColourGroupNode;
	}

}
