package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.handler.referencedata.I0022MessageProcessor;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.jms.JMSException;
import javax.jms.TextMessage;
import java.util.UUID;
import java.util.function.Consumer;

import static com.marksandspencer.extractor.logging.MdcUtils.clearMdc;
import static com.marksandspencer.extractor.logging.MdcUtils.setMdc;

@Component
public class MqListener {

	private static final String TRANSACTION_ID = "TransactionID";

	private static final String JMS_MESSAGE_ID = "JMSMessageID";

	private static final String JMS_CORRELATION_ID = "JMSCorrelationID";

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final I0022MessageProcessor messageProcessor;

	private final Consumer<String> messageConsumer;

	@Autowired
	public MqListener(final I0022MessageProcessor messageProcessor, final Consumer<String> messageConsumer) {
		this.messageProcessor = messageProcessor;
		this.messageConsumer = messageConsumer;
	}

	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory")
	public void receiveMessage(TextMessage message) throws Exception {
		String traceMessage = "Processing MQ message.";

		try {
			setTransactionMdc();
			setMqMessageMdc(message);

			tracer.start(traceMessage);

			//TODO: this is really used only for tests. Would be good to refactor not mixing with production code (if possible)
			messageConsumer.accept(message.getJMSMessageID());

			messageProcessor.processMessage(message);

			tracer.end(traceMessage);
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		} finally {
			clearMdc();
		}
	}

	private void setTransactionMdc() throws JMSException {
		setMdc(TRANSACTION_ID, UUID.randomUUID().toString());
	}

	private void setMqMessageMdc(TextMessage message) throws JMSException {
		setMdc(JMS_MESSAGE_ID, message.getJMSMessageID());
		setMdc(JMS_CORRELATION_ID, message.getJMSCorrelationID());
	}

}
