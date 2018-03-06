package com.marksandspencer.extractor.domain.mq;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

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

        @XStreamAlias("ZMDE_NCHRMAS01")
        private ZmdeNchrmas zmdeNchrmas01;

        public ZmdeNchrmas getZmdeNchrmas01() {
            return zmdeNchrmas01;
        }

        public void setZmdeNchrmas01(final ZmdeNchrmas zmdeNchrmas01) {
            this.zmdeNchrmas01 = zmdeNchrmas01;
        }
    }

    public static class ZmdeNchrmas {

        @XStreamImplicit(itemFieldName = "IDOC")
        private List<IDoc> idoc;

        public List<IDoc> getIdoc() {
            return idoc;
        }

        public void setIdoc(final List<IDoc> idoc) {
            this.idoc = idoc;
        }
    }

    public static class IDoc {

        @XStreamAlias("Z1MD_CABNM")
        private Z1mdCabnm z1mdCabnm;

        public Z1mdCabnm getZ1mdCabnm() {
            return z1mdCabnm;
        }

        public void setZ1mdCabnm(final Z1mdCabnm z1mdCabnm) {
            this.z1mdCabnm = z1mdCabnm;
        }
    }

    public static class Z1mdCabnm {

        @XStreamAlias("CHARTYP")
        private String charType;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFNOD")
        private List<Z1mdW1RfNode> z1mdW1RfNode;

        public String getCharType() {
            return charType;
        }

        public void setCharType(final String charType) {
            this.charType = charType;
        }

        public List<Z1mdW1RfNode> getZ1mdW1RfNode() {
            return z1mdW1RfNode;
        }

        public void setZ1mdW1RfNode(final List<Z1mdW1RfNode> z1mdW1RfNode) {
            this.z1mdW1RfNode = z1mdW1RfNode;
        }
    }

    public static class Z1mdW1RfNode {

        @XStreamAlias("NODE_ID")
        private String nodeId;

        @XStreamAlias("NODE_NAME")
        private String nodeName;

        @XStreamAlias("NODE_LEVEL")
        private String nodeLevel;

        @XStreamAlias("PARENT_NODE_ID")
        private String parentNodeId;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFNODT")
        private List<Z1mdW1RfNodeT> z1mdW1RfNodeTs;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFOBJ")
        private List<Z1mdW1RfObject> z1mdW1RfObjects;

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

        public List<Z1mdW1RfNodeT> getZ1mdW1RfNodeTs() {
            return z1mdW1RfNodeTs;
        }

        public void setZ1mdW1RfNodeTs(final List<Z1mdW1RfNodeT> z1mdW1RfNodeTs) {
            this.z1mdW1RfNodeTs = z1mdW1RfNodeTs;
        }

        public List<Z1mdW1RfObject> getZ1mdW1RfObjects() {
            return z1mdW1RfObjects;
        }

        public void setZ1mdW1RfObjects(final List<Z1mdW1RfObject> z1mdW1RfObjects) {
            this.z1mdW1RfObjects = z1mdW1RfObjects;
        }
    }

    public static class Z1mdW1RfNodeT {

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
    }

    public static class Z1mdW1RfObject {

        @XStreamAlias("OBJ_NAME")
        private String objName;

        @XStreamAlias("CSTFLD03")
        private String cstfld03;

        @XStreamAlias("CSTFLD04")
        private String cstfld04;

        @XStreamImplicit(itemFieldName = "Z1MD_W1RFOBJT")
        private List<Z1mdW1RfObjectT> z1mdW1RfObjTs;

        public String getObjName() {
            return objName;
        }

        public void setObjName(final String objName) {
            this.objName = objName;
        }

        public String getCstfld03() {
            return cstfld03;
        }

        public void setCstfld03(final String cstfld03) {
            this.cstfld03 = cstfld03;
        }

        public String getCstfld04() {
            return cstfld04;
        }

        public void setCstfld04(final String cstfld04) {
            this.cstfld04 = cstfld04;
        }

        public List<Z1mdW1RfObjectT> getZ1mdW1RfObjTs() {
            return z1mdW1RfObjTs;
        }

        public void setZ1mdW1RfObjTs(final List<Z1mdW1RfObjectT> z1mdW1RfObjTs) {
            this.z1mdW1RfObjTs = z1mdW1RfObjTs;
        }
    }

    public static class Z1mdW1RfObjectT {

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
    }
}
