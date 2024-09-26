package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsBasicData;
import com.marksandspencer.extractor.domain.persistence.referencedata.Attribute;
import com.marksandspencer.extractor.domain.persistence.referencedata.AttributeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.AttributeValue;
import com.marksandspencer.extractor.domain.persistence.referencedata.AttributeValueDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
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

import static com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType.FLEXIBLE_ATTRIBUTE;
import static com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils.required;
import static java.util.stream.Collectors.toList;

@Component
public class FlexibleAttributeParser implements ReferenceDataParser<FlexibleAttribute> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private static String ATTRIBUTE_NODE_LEVEL = "01";

    private static String ATTRIBUTE_VALUE_NODE_LEVEL = "02";

    private final I0022MessageUtils i0022MessageUtils;

    @Autowired
    public FlexibleAttributeParser(final I0022MessageUtils i0022MessageUtils) {
        this.i0022MessageUtils = i0022MessageUtils;
    }

    @Override
    public List<FlexibleAttribute> parse(final I0022Message i0022Message) {
        String traceMessage = "Parsing I0022 message.";
        try {
            tracer.start(traceMessage);
            List<CharacteristicsBasicData> basicData = i0022MessageUtils.getBasicData(i0022Message);
            List<FlexibleAttribute> flexibleAttributes = basicData.stream().flatMap(this::parseDocument).filter(Objects::nonNull).collect(toList());
            setAuditParameters(flexibleAttributes, i0022Message);
            tracer.end(traceMessage);
            return flexibleAttributes;
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private Stream<FlexibleAttribute> parseDocument(CharacteristicsBasicData basicData) {
        try {
            if (!i0022MessageUtils.isValidDataType(basicData, FLEXIBLE_ATTRIBUTE)) {
                return null;
            }
            String flexAttribute = basicData.getAttributeName();
            List<I0022Message.CharacteristicsNode> nodes = i0022MessageUtils.getNodes(basicData);
            List<I0022Message.CharacteristicsNode> attributeNodes = nodes.stream().filter(this::isAttributeNode).collect(toList());
            List<I0022Message.CharacteristicsNode> attributeValueNodes = nodes.stream().filter(this::isAttributeValueNode).collect(toList());
            return attributeNodes.stream().map(node -> parseFlexibleAttribute(node, attributeValueNodes, flexAttribute));

        } catch (Exception exception) {
            throw new ReferenceDataParseException("Document parsing failed. " + basicData.info(), exception);
        }
    }

    private FlexibleAttribute parseFlexibleAttribute(I0022Message.CharacteristicsNode attributeNode, List<I0022Message.CharacteristicsNode> attributeValueNodes, String flexAttribute) {
        try {
            String id = required(attributeNode.getNodeName(), "attributeId");
            String code = required(attributeNode.getNodeId(), "attributeCode");
            List<I0022Message.CharacteristicsNodeDescription> nodeDescriptions = i0022MessageUtils.getNodeDescriptions(attributeNode);
            List<AttributeDescription> attributeDescriptions = required(nodeDescriptions.stream().map(this::parseAttributeDescription).collect(toList()));

            List<I0022Message.CharacteristicsNode> attributeValuesForAttribute = attributeValueNodes.stream().filter(attributeValueNode -> attributeValueNode.getParentNodeId().equals(code)).collect(toList());
            List<AttributeValue> attributeValues = attributeValuesForAttribute.stream().flatMap(this::parseAttributeValueNode).collect(toList());
            return new FlexibleAttribute(flexAttribute, new Attribute(id, code, attributeDescriptions, attributeValues));

        } catch (Exception exception) {
            throw new ReferenceDataParseException("Attribute Node parsing failed. " + attributeNode.info(), exception);
        }
    }

    private Stream<AttributeValue> parseAttributeValueNode(I0022Message.CharacteristicsNode attributeValueNode) {
        List<I0022Message.CharacteristicsValue> nodeValues = i0022MessageUtils.getNodeValues(attributeValueNode);
        return nodeValues.stream().map(this::parseAttributeValue);
    }

    private AttributeValue parseAttributeValue(I0022Message.CharacteristicsValue attributeValueNodeValue) {
        String attributeValueId = required(attributeValueNodeValue.getObjName(), "attributeValueId");
        List<AttributeValueDescription> attributeValueDescriptions = required(attributeValueNodeValue.getDescriptions().stream().map(this::parseAttributeValueDescription).collect(toList()));
        return new AttributeValue(attributeValueId, attributeValueDescriptions);
    }

    private AttributeDescription parseAttributeDescription(I0022Message.CharacteristicsNodeDescription nodeDescription) {
        String language = required(i0022MessageUtils.getLanguageCode(nodeDescription.getLanguage()), "attributeLanguage");
        String description = required(nodeDescription.getNodeDesc(), "attributeDescription");
        return new AttributeDescription(language, description);
    }

    private AttributeValueDescription parseAttributeValueDescription(I0022Message.CharacteristicsValueDescription nodeValueDescription) {
        String language = required(i0022MessageUtils.getLanguageCode(nodeValueDescription.getLanguage()), "attributeValueLanguage");
        String description = required(nodeValueDescription.getObjDesc(), "attributeValueDescription");
        return new AttributeValueDescription(language, description);
    }

    private void setAuditParameters(List<FlexibleAttribute> flexibleAttributes, I0022Message i0022Message) {
        String messageId = i0022MessageUtils.getMessageId(i0022Message);
        Instant messageTimestamp = i0022MessageUtils.getMessageTimestamp(i0022Message);

        flexibleAttributes.parallelStream().forEach(flexibleAttribute -> {
            flexibleAttribute.setMessageId(messageId);
            flexibleAttribute.setLastUpdatedSource(messageTimestamp);
        });
    }

    private boolean isAttributeNode(final I0022Message.CharacteristicsNode node) {
        return ATTRIBUTE_NODE_LEVEL.equals(node.getNodeLevel());
    }

    private boolean isAttributeValueNode(final I0022Message.CharacteristicsNode node) {
        return ATTRIBUTE_VALUE_NODE_LEVEL.equals(node.getNodeLevel());
    }

}
