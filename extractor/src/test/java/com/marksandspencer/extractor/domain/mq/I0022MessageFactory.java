package com.marksandspencer.extractor.domain.mq;

import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsBasicData;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNodeDescription;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsStorage;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValueDescription;
import com.marksandspencer.extractor.domain.mq.I0022Message.Header;
import com.marksandspencer.extractor.domain.mq.I0022Message.IDoc;
import com.marksandspencer.extractor.domain.mq.I0022Message.Payload;

import java.util.List;

import static com.google.common.collect.Lists.newArrayList;

public class I0022MessageFactory {

    public static I0022Message i0022_message(Header header, Payload payload) {
        return new I0022Message(header, payload);
    }

    public static I0022Message i0022_message(IDoc... idocs) {
        return i0022_message(i0022_header(null, null), i0022_payload(idocs));
    }

    public static I0022Message i0022_message(String createdAt, String messageId, IDoc... idocs) {
        return i0022_message(i0022_header(createdAt, messageId), i0022_payload(idocs));
    }

    public static Header i0022_header(String createdAt, String messageId) {
        return new Header(createdAt, messageId);
    }

    public static Payload i0022_payload(IDoc... idocs) {
        return new Payload(new CharacteristicsStorage(newArrayList(idocs)));
    }

    public static String i0022_createdAt(String createdAt) {
        return createdAt;
    }

    public static String i0022_messageId(String messageId) {
        return messageId;
    }

    public static IDoc i0022_idoc(String messageType, CharacteristicsNode... nodes) {
        return i0022_idoc(messageType, null, nodes);
    }

    public static IDoc i0022_idoc(String messageType, String attributeName, CharacteristicsNode... nodes) {
        return new IDoc(new CharacteristicsBasicData(messageType, attributeName, newArrayList(nodes)));
    }

    public static CharacteristicsNode i0022_node(String nodeId, String nodeName, String nodeLevel, String parentNodeId, CharacteristicsValue... values) {
        return i0022_node(nodeId, nodeName, nodeLevel, parentNodeId, null, newArrayList(values));
    }

    public static CharacteristicsNode i0022_node(String nodeId, String nodeName, String nodeLevel, CharacteristicsNodeDescription... descriptions) {
        return i0022_node(nodeId, nodeName, nodeLevel, null, newArrayList(descriptions), null);
    }

    public static CharacteristicsNode i0022_node(String nodeId, String nodeName, String nodeLevel, List<CharacteristicsNodeDescription> descriptions, List<CharacteristicsValue> values) {
        return i0022_node(nodeId, nodeName, nodeLevel, null, descriptions, values);
    }

    public static CharacteristicsNode i0022_node(String nodeId, String nodeName, String nodeLevel, String parentNodeId, List<CharacteristicsNodeDescription> descriptions, List<CharacteristicsValue> values) {
        return new CharacteristicsNode(nodeId, nodeName, nodeLevel, parentNodeId, descriptions, values);
    }

    public static CharacteristicsNodeDescription i0022_nodeDescription(String language, String nodeDesc) {
        return new CharacteristicsNodeDescription(language, nodeDesc);
    }

    public static CharacteristicsValue i0022_nodeValue(String objName, CharacteristicsValueDescription... descriptions) {
        return new CharacteristicsValue(objName, null, null, newArrayList(descriptions));
    }

    public static CharacteristicsValue i0022_nodeValue(String field3, String field4, CharacteristicsValueDescription... descriptions) {
        return new CharacteristicsValue(null, field3, field4, newArrayList(descriptions));
    }
    
    public static CharacteristicsValueDescription i0022_nodeValueDescription(String language, String objDesc, String objId) {
        return new CharacteristicsValueDescription(language, objDesc, objId);
    }

    public static CharacteristicsValueDescription i0022_nodeValueDescription(String language, String objDesc) {
        return i0022_nodeValueDescription(language, objDesc, null);
    }

}