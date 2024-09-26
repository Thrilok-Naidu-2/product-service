package com.marksandspencer.extractor.marshaller;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.logging.Tracer;
import com.thoughtworks.xstream.XStream;
import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;



@Component
public class I0022MessageUnmarshaller {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final XStream xStream;

    @Autowired
    public I0022MessageUnmarshaller(@Qualifier("i0022XStream") final XStream xStream) {
        this.xStream = xStream;
    }

    public I0022Message unmarshall(TextMessage message) throws JMSException {
        String traceMessage = "Unmarshalling I0022 message.";

        try {
            tracer.start(traceMessage);

            I0022Message i0022Message = (I0022Message) xStream.fromXML(message.getText());

            tracer.end(traceMessage);
            return i0022Message;
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

}
