package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.utils.files.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

	@Value("${java.io.tmpdir}")
	private String tmpDir;

	@Autowired
	public MqListener(final Consumer<String> messageConsumer) {
		this.messageConsumer = messageConsumer;
	}

	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory")
	public void receiveMessage(TextMessage message) throws Exception {
		String traceMessage = "Processing MQ message.";

		try {
			initMdc(message);
			tracer.start(traceMessage);

			I0022Message i0022Message = unmarshall(message);

			messageConsumer.accept(message.getJMSMessageID()); //TODO: this is really used only for tests. Would be good to refactor not mixing with production code (if possible)

			tracer.end(traceMessage);
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		} finally {
			clearMdc();
		}

	}

	private I0022Message unmarshall(TextMessage message) throws JMSException {
		String traceMessage = "Unmarshalling MQ message.";

		try {
			tracer.start(traceMessage);

			I0022Message i0160Message = (I0022Message) FileUtils.unmarshal(message.getText(), I0022Message.class, false, null);

			setSapMessageMdc(i0160Message);

			tracer.end(traceMessage);
			return i0160Message;
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	private void setSapMessageMdc(I0022Message i0022Message) {
		String messageId = null;
		if (i0022Message != null && i0022Message.getHeader() != null) {
			messageId = i0022Message.getHeader().getMessageId();
		}

		setMdc("MessageID", messageId);

		if (messageId == null) {
			logger.warn("Could not retrieve MessageID from SAP message.");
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
