package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.exception.ReferenceDataParseException;
import com.marksandspencer.extractor.handler.referencedata.message.I0022MessageProcessor;
import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MqListenerTest {

    private static final String JMS_MESSAGE_ID = "JMSMessageID";

    private static final String JMS_CORRELATION_ID = "JMSCorrelationID";

    @Mock
    private TextMessage message;

    @Mock
    private I0022MessageProcessor messageProcessor;

    @InjectMocks
    private MqListener mqListener;

    private String receivedMessageId;

    @BeforeEach
    public void setup() throws JMSException {
        when(message.getJMSMessageID()).thenReturn(JMS_MESSAGE_ID);
        when(message.getJMSCorrelationID()).thenReturn(JMS_CORRELATION_ID);
    }

    @Test
    public void shouldProcessMessageWithoutCallback() throws Exception {

        mqListener.messageProcessing(message, "shouldProcessMessageWithoutCallback");

        verify(messageProcessor).processMessage(message);
    }

    @Test
    public void shouldProcessMessageWithCallback() throws Exception {

        assertNull(receivedMessageId);

        mqListener.addFinishedCallback(this::mqMessageReceived);

        mqListener.messageProcessing(message, "shouldProcessMessageWithCallback");

        verify(messageProcessor).processMessage(message);

        assertEquals(JMS_MESSAGE_ID, receivedMessageId);
    }

    @Test
    public void shouldPropagateMessageProcessingException() throws Exception {
        doThrow(new ReferenceDataParseException("Test exception")).when(messageProcessor).processMessage(message);
        assertThrows(ReferenceDataParseException.class, () ->  mqListener.messageProcessing(message, "shouldPropagateMessageProcessingException"));
    }

    @Test
    public void shouldSendFinishedNotificationEvenInCaseOfError() throws Exception {

        assertNull(receivedMessageId);

        doThrow(new ReferenceDataParseException("Test exception")).when(messageProcessor).processMessage(message);

        mqListener.addFinishedCallback(this::mqMessageReceived);

        try {
            mqListener.messageProcessing(message, "testing");
            fail("Exception expected");
        } catch (Exception e) {
            //NOP
        }

        assertEquals(JMS_MESSAGE_ID, receivedMessageId);
    }

    private void mqMessageReceived(String messageId) {
        receivedMessageId = messageId;
    }


}