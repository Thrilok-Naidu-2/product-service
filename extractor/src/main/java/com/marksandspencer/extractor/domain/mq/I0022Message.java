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

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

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
    }

    public static class Payload {

        //TODO should be either this or the other
        @XStreamAlias("ZMDE_NCHRMAS01")
        private CharacteristicsStorage characteristicsStorage;

        //TODO should be either this or the other
        @XStreamAlias("ZMDB_NCHRMAS01")
        private CharacteristicsStorage characteristicsStorageB;

        //TODO temporary solution to handle both ZMDB_NCHRMAS01 and ZMDE_NCHRMAS01 since the example I0022 messages come with both value. Need to figure out (under discussion) what will be the final value and remove the duplicate logic.
        public CharacteristicsStorage getCharacteristicsStorage() {
            return characteristicsStorage != null ? characteristicsStorage : characteristicsStorageB;
        }

        public void setCharacteristicsStorage(final CharacteristicsStorage characteristicsStorage) {
            this.characteristicsStorage = characteristicsStorage;
        }

        public void setCharacteristicsStorageB(final CharacteristicsStorage characteristicsStorageB) {
            this.characteristicsStorageB = characteristicsStorageB;
        }
    }

    public static class CharacteristicsStorage {

        @XStreamImplicit(itemFieldName = "IDOC")
        private List<IDoc> idocs;

        public List<IDoc> getIdocs() {
            return idocs;
        }

        public void setIdocs(final List<IDoc> idocs) {
            this.idocs = idocs;
        }
    }

    public static class IDoc {

        @XStreamAlias("Z1MD_CABNM")
        private CharacteristicsBasicData characteristicsBasicData;

        public CharacteristicsBasicData getCharacteristicsBasicData() {
            return characteristicsBasicData;
        }

        public void setCharacteristicsBasicData(final CharacteristicsBasicData characteristicsBasicData) {
            this.characteristicsBasicData = characteristicsBasicData;
        }
    }

    public static class CharacteristicsBasicData {

        @XStreamAlias("CHARTYP")
        private String charType;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFNOD")
        private List<CharacteristicsNode> nodes;

        public String getCharType() {
            return charType;
        }

        public void setCharType(final String charType) {
            this.charType = charType;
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
                    .toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("charType", charType)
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

        @XStreamAlias("NODE_ID")
        private String nodeId;

        @XStreamAlias("NODE_DESC")
        private String nodeDesc;

        @XStreamAlias("SPRAS")
        private String language;

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(final String nodeId) {
            this.nodeId = nodeId;
        }

        public String getNodeDesc() {
            return nodeDesc;
        }

        public void setNodeDesc(final String nodeDesc) {
            this.nodeDesc = nodeDesc;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(final String language) {
            this.language = language;
        }

        public String info() {
            return toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("nodeId", nodeId)
                    .append("nodeDesc", nodeDesc)
                    .append("language", language)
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

        @XStreamAlias("OBJ_ID")
        private String objId;

        @XStreamAlias("OBJ_DESC")
        private String objDesc;

        @XStreamAlias("SPRAS")
        private String language;

        @XStreamAlias("NODE_ID")
        private String nodeId;

        public String getObjId() {
            return objId;
        }

        public void setObjId(final String objId) {
            this.objId = objId;
        }

        public String getObjDesc() {
            return objDesc;
        }

        public void setObjDesc(final String objDesc) {
            this.objDesc = objDesc;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(final String language) {
            this.language = language;
        }

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(final String nodeId) {
            this.nodeId = nodeId;
        }

        public String info() {
            return toString();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("objId", objId)
                    .append("objDesc", objDesc)
                    .append("language", language)
                    .append("nodeId", nodeId)
                    .toString();
        }
    }
}
