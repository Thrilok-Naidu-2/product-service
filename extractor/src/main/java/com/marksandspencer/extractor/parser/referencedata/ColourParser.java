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
import com.marksandspencer.extractor.exception.ReferenceDataParseException;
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
import static com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils.required;
import static java.util.stream.Collectors.toList;

@Component
public class ColourParser implements ReferenceDataParser<ColourGroup> {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private static String COLOUR_GROUP_NODE_LEVEL = "02";

    private final I0022MessageUtils i0022MessageUtils;

    @Autowired
    public ColourParser(final I0022MessageUtils i0022MessageUtils) {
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
            throw new ReferenceDataParseException("Document parsing failed. " + basicData.info(), exception);
        }
    }

    private ColourGroup parseColourGroup(CharacteristicsNode node) {
        try {
            if (!isColourGroupNode(node)) {
                return null;
            }

            String groupId = required(node.getNodeId(), "groupId");

            String groupCode = required(node.getNodeName(), "groupCode");

            List<CharacteristicsNodeDescription> nodeDescriptions = i0022MessageUtils.getNodeDescriptions(node);

            List<ColourGroupDescription> groupDescriptions = required(nodeDescriptions.stream().map(this::parseGroupDescription).collect(toList()));

            List<CharacteristicsValue> nodeValues = i0022MessageUtils.getNodeValues(node);

            List<Colour> colours = nodeValues.stream().map(this::parseColour).collect(toList());

            return new ColourGroup(groupId, groupCode, groupDescriptions, colours);

        } catch (Exception exception) {
            throw new ReferenceDataParseException("Colour group parsing failed. " + node.info(), exception);
        }
    }

    private ColourGroupDescription parseGroupDescription(CharacteristicsNodeDescription nodeDescription) {

        String language = required(i0022MessageUtils.getLanguageCode(nodeDescription.getLanguage()), "language");

        String description = required(nodeDescription.getNodeDesc(), "description");

        return new ColourGroupDescription(language, description);
    }

    private Colour parseColour(CharacteristicsValue nodeValue) {

        String code = required(nodeValue.getObjName(), "code");

        List<CharacteristicsValueDescription> valueDescriptions = i0022MessageUtils.getValueDescriptions(nodeValue);

        List<ColourDescription> descriptions = required(valueDescriptions.stream().map(this::parseColourDescription).collect(toList()));

        return new Colour(code, descriptions);
    }

    private ColourDescription parseColourDescription(CharacteristicsValueDescription valueDescription) {

        String language = required(i0022MessageUtils.getLanguageCode(valueDescription.getLanguage()), "language");

        String description = required(valueDescription.getObjDesc(), "description");

        String id = required(valueDescription.getObjId(), "id");

        return new ColourDescription(language, description, id);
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
        boolean isColourGroupNode = COLOUR_GROUP_NODE_LEVEL.equals(node.getNodeLevel());

        if (!isColourGroupNode) {
            logger.debug("Not colour group node. Skipping: " + node.info());
        }

        return isColourGroupNode;
    }

}
