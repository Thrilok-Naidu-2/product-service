package com.marksandspencer.extractor.marshaller;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.utils.files.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.jms.JMSException;
import javax.jms.TextMessage;

@Component
public class I0022MessageUnmarshaller {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	public I0022Message unmarshall(TextMessage message) throws JMSException {
		String traceMessage = "Unmarshalling I0022 message.";

		try {
			tracer.start(traceMessage);

			I0022Message i0160Message = (I0022Message) FileUtils.unmarshal(message.getText(), I0022Message.class, false, null);

			tracer.end(traceMessage);
			return i0160Message;
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

}
