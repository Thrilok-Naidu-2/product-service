package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.jms.JMSException;
import javax.jms.TextMessage;
import java.util.UUID;
import java.util.function.Consumer;

@Component
public class MqListener {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final Consumer<String> messageConsumer;

	@Autowired
	public MqListener(final Consumer<String> messageConsumer) {
		this.messageConsumer = messageConsumer;
	}

	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory")
	public void receiveMessage(TextMessage message) throws JMSException {
		String traceMessage = "Processing MQ message.";

		try {
			initMdc(message);
			tracer.start(traceMessage);

			messageConsumer.accept(message.getText()); //TODO: this is really used only for tests. Would be good to refactor not mixing with production code (if possible)



			tracer.end(traceMessage);
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		} finally {
			clearMdc();
		}

	}

	private void initMdc(TextMessage message) throws JMSException {
		setTransactionMdc();
		setMqMessageMdc(message);
	}

	private void setTransactionMdc() throws JMSException {
		setMdc("transactionId", UUID.randomUUID().toString());
	}

	private void setMqMessageMdc(TextMessage message) throws JMSException {
		setMdc("JMSMessageID", message.getJMSMessageID());
		setMdc("JMSCorrelationID", message.getJMSCorrelationID());
	}

	/**
	 * When null value is put in MDC it does not appear in the log by default.
	 * This method ensures that it appears with empty value to express the intent that we wanted to add the value but could not retrieve it.
	 */
	private void setMdc(String key, String value) {
		MDC.put(key, value != null ? value : "");
	}

	private void clearMdc() {
		MDC.clear();
	}

}
