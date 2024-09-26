package com.marksandspencer.extractor.handler.referencedata.message;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.handler.MqMessageHandler;
import com.marksandspencer.extractor.handler.referencedata.dataprocessor.ReferenceDataProcessor;
import com.marksandspencer.extractor.handler.referencedata.dataprocessor.ReferenceDataProcessorSelector;
import com.marksandspencer.extractor.marshaller.I0022MessageUnmarshaller;
import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.marksandspencer.extractor.logging.MdcUtils.setMdc;

@Component
public class I0022MessageProcessor {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final I0022MessageUnmarshaller unmarshaller;

    private final ReferenceDataProcessorSelector dataProcessorSelector;

    private final MqMessageHandler mqMessageHandler;


    @Autowired
    public I0022MessageProcessor(final I0022MessageUnmarshaller unmarshaller, final ReferenceDataProcessorSelector dataProcessorSelector, MqMessageHandler mqMessageHandler) {
        this.unmarshaller = unmarshaller;
        this.dataProcessorSelector = dataProcessorSelector;
        this.mqMessageHandler = mqMessageHandler;
    }

    public void processMessage(TextMessage message) throws JMSException {

        I0022Message i0022Message = unmarshaller.unmarshall(message);

        setSapMessageMdc(i0022Message);

        ReferenceDataProcessor dataProcessor = dataProcessorSelector.selectDataProcessor(i0022Message);

        //A simple way to serialize message processing for the same type of messages.
        //The message reception and unmarshalling happen parallel earlier,
        //but parsing and any further processing after this point are serial.
        //NOTE: Do not use intrinsic lock on the same dataProcessor object, anywhere else in the code, to avoid deadlock.
        synchronized (dataProcessor) {
            if (mqMessageHandler.shouldProcess(i0022Message)) {
                dataProcessor.processData(i0022Message);
            } else {
                logger.info("Message not most recent Ignoring");
            }
        }
    }

    private void setSapMessageMdc(I0022Message i0022Message) {
        String messageId = null;

        if (i0022Message != null && i0022Message.getHeader() != null) {
            messageId = i0022Message.getHeader().getMessageId();
        }

        setMdc("sapMessageId", messageId);

        if (messageId == null) {
            logger.info("Could not retrieve MessageID from SAP message.");
        }
    }
}
