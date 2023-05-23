package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.I0016MessageHandler;
import com.marksandspencer.extractor.handler.ReferenceDataDeltaEventMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;

@Component
public class Listener {

    @Autowired
    private I0016MessageHandler i0016MessageHandler;

    @Autowired
    private ReferenceDataDeltaEventMessageHandler referenceDataDeltaEventMessageHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private CountDownLatch i0016Latch = new CountDownLatch(1);

    public CountDownLatch getI0016Latch() {
        return i0016Latch;
    }

    public void resetI0016Latch() {
        i0016Latch = new CountDownLatch(1);
    }

    private CountDownLatch refDataLatch = new CountDownLatch(1);

    public CountDownLatch getRefDataLatch() {
        return refDataLatch;
    }

    public void resetRefDataLatch() {
        refDataLatch = new CountDownLatch(1);
    }

    @KafkaListener(topics = "${kafka.i0016.topic}", groupId = "${kafka.i0016.group}", properties = "${kafka.i0016.listener-properties}")
    public void consumeI0016Message(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(record.offset()));
            MDC.put("partition", String.valueOf(record.partition()));
            i0016MessageHandler.process(record);
            i0016Latch.countDown();
        } catch (Exception e) {
            logger.info("Listener could not process i0016 message.");
        } finally {
            logger.info("MDC is {}", MDC.getCopyOfContextMap());
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }

    @KafkaListener(topics = "${kafka.referenceDataDeltaEvent.topic}", groupId = "${kafka.referenceDataDeltaEvent.group}", properties = "${kafka.referenceDataDeltaEvent.listener-properties}")
    public void consumeReferenceDataDeltasEventMessage(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(record.offset()));
            MDC.put("partition", String.valueOf(record.partition()));
            referenceDataDeltaEventMessageHandler.process(record);
            refDataLatch.countDown();
        } catch (Exception e) {
            logger.info("Listener could not process reference data delta event message.", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }
}
