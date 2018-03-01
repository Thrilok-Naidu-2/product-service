package com.marksandspencer.extractor.domain.mq;

import com.thoughtworks.xstream.annotations.XStreamAlias;

/**
 * There are 4 different I0022 messages coming through the same interface. A common message class is suitable for the current requirements, but if it will not be the case
 * in the future, this class should be refactored to either be a common base class for all different cases as sub classes, or if that is not reasonable, create specific classes for all cases
 * instead of this common class. (Avoid mixing fields in the same class if those are only used in specific cases.)
 */
@XStreamAlias("MnSDocument")
public class I0022Message {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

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

    }
}
