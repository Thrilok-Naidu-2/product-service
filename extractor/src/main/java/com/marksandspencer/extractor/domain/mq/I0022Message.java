package com.marksandspencer.extractor.domain.mq;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

/**
 * There are 4 different I0022 messages coming through the same interface. A common message class is suitable for the current requirements, but if it will not be the case
 * in the future, this class should be refactored to either be a common base class for all different cases as sub classes, or if that is not reasonable, create specific classes for all cases
 * instead of this common class.
 */
@XStreamAlias("MnSDocument")
public class I0022Message {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    public I0022Message() {
    }

    public I0022Message(final Header header, final Payload payload) {
        this.header = header;
        this.payload = payload;
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("header", header)
                .append("payload", payload)
                .toString();
    }

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        public Header() {
        }

        public Header(final String createdAt, final String messageId) {
            this.createdAt = createdAt;
            this.messageId = messageId;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("createdAt", createdAt)
                    .append("messageId", messageId)
                    .toString();
        }
    }

    public static class Payload {

        @XStreamAlias("ZMDB_NCHRMAS01")
        private CharacteristicsStorage characteristicsStorage;

        public Payload() {
        }

        public Payload(final CharacteristicsStorage characteristicsStorage) {
            this.characteristicsStorage = characteristicsStorage;
        }

        public CharacteristicsStorage getCharacteristicsStorage() {
            return characteristicsStorage;
        }

        public void setCharacteristicsStorage(final CharacteristicsStorage characteristicsStorage) {
            this.characteristicsStorage = characteristicsStorage;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("characteristicsStorage", characteristicsStorage)
                    .toString();
        }
    }

    public static class CharacteristicsStorage {

        @XStreamImplicit(itemFieldName = "IDOC")
        private List<IDoc> idocs;

        public CharacteristicsStorage() {
        }

        public CharacteristicsStorage(final List<IDoc> idocs) {
            this.idocs = idocs;
        }

        public List<IDoc> getIdocs() {
            return idocs;
        }

        public void setIdocs(final List<IDoc> idocs) {
            this.idocs = idocs;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("idocs", idocs)
                    .toString();
        }
    }

    public static class IDoc {

        @XStreamAlias("Z1MD_CABNM")
        private CharacteristicsBasicData characteristicsBasicData;

        public IDoc() {
        }

        public IDoc(final CharacteristicsBasicData characteristicsBasicData) {
            this.characteristicsBasicData = characteristicsBasicData;
        }

        public CharacteristicsBasicData getCharacteristicsBasicData() {
            return characteristicsBasicData;
        }

        public void setCharacteristicsBasicData(final CharacteristicsBasicData characteristicsBasicData) {
            this.characteristicsBasicData = characteristicsBasicData;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("characteristicsBasicData", characteristicsBasicData)
                    .toString();
        }
    }

    public static class CharacteristicsBasicData {

        @XStreamAlias("CHARTYP")
        private String charType;

        @XStreamAlias("ATNAM")
        private String attributeName;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFNOD")
        private List<CharacteristicsNode> nodes;

        public CharacteristicsBasicData() {
        }

        public CharacteristicsBasicData(final String charType, final String attributeName, final List<CharacteristicsNode> nodes) {
            this.charType = charType;
            this.attributeName = attributeName;
            this.nodes = nodes;
        }

        public String getCharType() {
            return charType;
        }

        public void setCharType(final String charType) {
            this.charType = charType;
        }

        public String getAttributeName() {
            return attributeName;
        }

        public void setAttributeName(String attributeName) {
            this.attributeName = attributeName;
        }

        public List<CharacteristicsNode> getNodes() {
            return nodes;
        }

        public void setNodes(final List<CharacteristicsNode> nodes) {
            this.nodes = nodes;
        }

        public String info() {
            return new ToStringBuilder(this)
                    .append("charType", charType)
                    .append("attributeName", attributeName)
                    .toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("charType", charType)
                    .append("attributeName", attributeName)
                    .append("nodes", nodes)
                    .toString();
        }
    }

    public static class CharacteristicsNode {

        @XStreamAlias("NODE_ID")
        private String nodeId;

        @XStreamAlias("NODE_NAME")
        private String nodeName;

        @XStreamAlias("NODE_LEVEL")
        private String nodeLevel;

        @XStreamAlias("PARENT_NODE_ID")
        private String parentNodeId;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFNODT")
        private List<CharacteristicsNodeDescription> descriptions;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFOBJ")
        private List<CharacteristicsValue> values;

        public CharacteristicsNode() {
        }

        public CharacteristicsNode(final String nodeId, final String nodeName, final String nodeLevel, final String parentNodeId, final List<CharacteristicsNodeDescription> descriptions, final List<CharacteristicsValue> values) {
            this.nodeId = nodeId;
            this.nodeName = nodeName;
            this.nodeLevel = nodeLevel;
            this.parentNodeId = parentNodeId;
            this.descriptions = descriptions;
            this.values = values;
        }

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(final String nodeId) {
            this.nodeId = nodeId;
        }

        public String getNodeName() {
            return nodeName;
        }

        public void setNodeName(final String nodeName) {
            this.nodeName = nodeName;
        }

        public String getNodeLevel() {
            return nodeLevel;
        }

        public void setNodeLevel(final String nodeLevel) {
            this.nodeLevel = nodeLevel;
        }

        public String getParentNodeId() {
            return parentNodeId;
        }

        public void setParentNodeId(final String parentNodeId) {
            this.parentNodeId = parentNodeId;
        }

        public List<CharacteristicsNodeDescription> getDescriptions() {
            return descriptions;
        }

        public void setDescriptions(final List<CharacteristicsNodeDescription> descriptions) {
            this.descriptions = descriptions;
        }

        public List<CharacteristicsValue> getValues() {
            return values;
        }

        public void setValues(final List<CharacteristicsValue> values) {
            this.values = values;
        }

        public String info() {
            return new ToStringBuilder(this)
                    .append("nodeId", nodeId)
                    .append("nodeName", nodeName)
                    .append("nodeLevel", nodeLevel)
                    .append("parentNodeId", parentNodeId)
                    .toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("nodeId", nodeId)
                    .append("nodeName", nodeName)
                    .append("nodeLevel", nodeLevel)
                    .append("parentNodeId", parentNodeId)
                    .append("descriptions", descriptions)
                    .append("values", values)
                    .toString();
        }
    }

    public static class CharacteristicsNodeDescription {

        @XStreamAlias("SPRAS")
        private String language;

        @XStreamAlias("NODE_DESC")
        private String nodeDesc;

        public CharacteristicsNodeDescription() {
        }

        public CharacteristicsNodeDescription(final String language, final String nodeDesc) {
            this.language = language;
            this.nodeDesc = nodeDesc;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(final String language) {
            this.language = language;
        }

        public String getNodeDesc() {
            return nodeDesc;
        }

        public void setNodeDesc(final String nodeDesc) {
            this.nodeDesc = nodeDesc;
        }

        public String info() {
            return toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("language", language)
                    .append("nodeDesc", nodeDesc)
                    .toString();
        }
    }

    public static class CharacteristicsValue {

        @XStreamAlias("OBJ_NAME")
        private String objName;

        @XStreamAlias("CSTFLD03")
        private String field3;

        @XStreamAlias("CSTFLD04")
        private String field4;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFOBJT")
        private List<CharacteristicsValueDescription> descriptions;

        public CharacteristicsValue() {
        }

        public CharacteristicsValue(final String objName, final String field3, final String field4, final List<CharacteristicsValueDescription> descriptions) {
            this.objName = objName;
            this.field3 = field3;
            this.field4 = field4;
            this.descriptions = descriptions;
        }

        public String getObjName() {
            return objName;
        }

        public void setObjName(final String objName) {
            this.objName = objName;
        }

        public String getField3() {
            return field3;
        }

        public void setField3(final String field3) {
            this.field3 = field3;
        }

        public String getField4() {
            return field4;
        }

        public void setField4(final String field4) {
            this.field4 = field4;
        }

        public List<CharacteristicsValueDescription> getDescriptions() {
            return descriptions;
        }

        public void setDescriptions(final List<CharacteristicsValueDescription> descriptions) {
            this.descriptions = descriptions;
        }

        public String info() {
            return new ToStringBuilder(this)
                    .append("objName", objName)
                    .append("field3", field3)
                    .append("field4", field4)
                    .toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("objName", objName)
                    .append("field3", field3)
                    .append("field4", field4)
                    .append("descriptions", descriptions)
                    .toString();
        }
    }

    public static class CharacteristicsValueDescription {

        @XStreamAlias("SPRAS")
        private String language;

        @XStreamAlias("OBJ_DESC")
        private String objDesc;

        @XStreamAlias("OBJ_ID")
        private String objId;

        public CharacteristicsValueDescription() {
        }

        public CharacteristicsValueDescription(final String language, final String objDesc, final String objId) {
            this.language = language;
            this.objDesc = objDesc;
            this.objId = objId;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(final String language) {
            this.language = language;
        }

        public String getObjDesc() {
            return objDesc;
        }

        public void setObjDesc(final String objDesc) {
            this.objDesc = objDesc;
        }

        public String getObjId() {
            return objId;
        }

        public void setObjId(final String objId) {
            this.objId = objId;
        }

        public String info() {
            return toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("language", language)
                    .append("objDesc", objDesc)
                    .append("objId", objId)
                    .toString();
        }
    }
}
