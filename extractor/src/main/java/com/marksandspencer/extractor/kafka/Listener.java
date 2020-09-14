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

import java.util.UUID;
import java.util.concurrent.CountDownLatch;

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

    @KafkaListener(containerFactory = "i0016KafkaListenerContainerFactory", topics = "${kafka.i0016.topic}")
    public void consumeI0016Message(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(record.offset()));
            MDC.put("partition", String.valueOf(record.partition()));
            i0016MessageHandler.process(record);
            i0016Latch.countDown();
        } catch (Exception e) {
            logger.error("Listener could not process i0016 message.", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }

    @KafkaListener(containerFactory = "referenceDataDeltaEventKafkaListenerContainerFactory", topics = "${kafka.referenceDataDeltaEvent.topic}")
    public void consumeReferenceDataDeltasEventMessage(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(record.offset()));
            MDC.put("partition", String.valueOf(record.partition()));
            referenceDataDeltaEventMessageHandler.process(record);
            refDataLatch.countDown();
        } catch (Exception e) {
            logger.error("Listener could not process reference data delta event message.", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }
}
