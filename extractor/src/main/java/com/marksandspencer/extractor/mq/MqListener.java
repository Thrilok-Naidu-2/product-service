package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.handler.referencedata.message.I0022MessageProcessor;
import com.marksandspencer.extractor.logging.Tracer;
import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static com.marksandspencer.extractor.logging.MdcUtils.clearMdc;
import static com.marksandspencer.extractor.logging.MdcUtils.setMdc;

@Component
public class MqListener {

    private static final String TRANSACTION_ID = "TransactionID";

    private static final String JMS_MESSAGE_ID = "JMSMessageID";

    private static final String JMS_CORRELATION_ID = "JMSCorrelationID";

    private static final String MESSAGE_TYPE = "MessageType";

    private static final String I0022_REF_DATA = "I0022RefData";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final I0022MessageProcessor messageProcessor;

    private volatile Set<Consumer<String>> finishedCallbacks;

    @Autowired
    public MqListener(final I0022MessageProcessor messageProcessor) {
        this.messageProcessor = messageProcessor;
    }

    public void messageProcessing(TextMessage message, String traceMessage) throws JMSException {
        try {
            setTransactionMdc();
            setMqMessageMdc(message);
            setMessageTypeMdc();

            tracer.start(traceMessage);

            messageProcessor.processMessage(message);

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        } finally {
            clearMdc();
            sendFinishedNotification(message.getJMSMessageID());
        }
    }

    private void setTransactionMdc() throws JMSException {
        setMdc(TRANSACTION_ID, UUID.randomUUID().toString());
    }

    private void setMqMessageMdc(TextMessage message) throws JMSException {
        setMdc(JMS_MESSAGE_ID, message.getJMSMessageID());
        setMdc(JMS_CORRELATION_ID, message.getJMSCorrelationID());
    }

    private void setMessageTypeMdc() {
        setMdc(MESSAGE_TYPE, I0022_REF_DATA);
    }

    public synchronized void addFinishedCallback(Consumer<String> finishedCallback) {
        if (finishedCallbacks == null) {
            finishedCallbacks = new HashSet<>();
        }

        finishedCallbacks.add(finishedCallback);
    }

    public synchronized void removeFinishedCallback(Consumer<String> finishedCallback) {
        if (finishedCallbacks == null) {
            return;
        }

        finishedCallbacks.remove(finishedCallback);
    }

    private synchronized void sendFinishedNotification(String messageId) {
        if (finishedCallbacks != null) {
            finishedCallbacks.forEach(c -> c.accept(messageId));
        }
    }

}
