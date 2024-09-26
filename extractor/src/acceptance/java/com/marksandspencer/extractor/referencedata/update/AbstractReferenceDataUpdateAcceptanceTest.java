package com.marksandspencer.extractor.referencedata.update;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.referencedata.AbstractReferenceDataAcceptanceTest;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.TestPropertySource;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@TestPropertySource(properties = {"kafka.referenceDataDeltaEvent.enabled=true", "kafkaeventhub.sendEvents=false"})
public abstract class AbstractReferenceDataUpdateAcceptanceTest<T extends ProductReferenceData> extends AbstractReferenceDataAcceptanceTest<T> {

    @Value("${kafka.i0016.topic}")
    protected String i0016Topic;

    @Value("${kafka.timeout:600000}")
    protected int kafkaTimeout;

    @Value("${kafka.referenceDataDeltaEvent.topic}")
    protected String referenceDataDeltaEventTopic;

    private KafkaTemplate<Product, String> i0016KafkaTemplate;

    private KafkaTemplate<ReferenceDataDeltaEvent, String> refDataDeltaEventKafkaTemplate;

    @Autowired
    protected Listener kafkaListner;

    @RegisterExtension
    private static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @Autowired
    protected ProductRepository productRepository;

    protected ReferenceDataCache cache;

    protected abstract ReferenceDataCache getCache();

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    public void setupkafka() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        i0016KafkaTemplate = new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(senderProps));
        refDataDeltaEventKafkaTemplate = new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(senderProps));
    }

    @BeforeEach
    @Override
    public void setup() {
        super.setup();
        cache = getCache();
        setupkafka();
    }

    public void tearDownKafka() {
        System.setProperty("kafka.referenceDataDeltaEvent.enabled", "false");
    }

    @AfterEach
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
        productRepository.deleteAll();
        cache.clear();
        tearDownKafka();
    }

    protected void sendProductMessage(String fileName) throws Exception {
        final String fileContents = FileUtils.readFile(fileName);
        putProductMessageOnKafka(fileContents);
    }

    protected void putProductMessageOnKafka(final String message) throws InterruptedException {
        i0016KafkaTemplate.send(i0016Topic, message);
        i0016KafkaTemplate.flush();
        kafkaListner.getI0016Latch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        kafkaListner.resetI0016Latch();
    }

    protected void sendRefDataDeltaEventMessage(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnRefDataDeltaEventKafkaTopic(fileContents);
    }

    private void putMessageOnRefDataDeltaEventKafkaTopic(final String message) throws InterruptedException {
        refDataDeltaEventKafkaTemplate.send(referenceDataDeltaEventTopic, message);
        refDataDeltaEventKafkaTemplate.flush();
        kafkaListner.getRefDataLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        kafkaListner.resetRefDataLatch();
        Thread.sleep(500);
    }

    protected void sendAndAssertReferenceDataMessage(String refDataMessageFile, String expectedRefDataFile) throws Exception {
        sendAndProcessMqMessage(refDataMessageFile);
        Thread.sleep(500);
        assertReferenceDataIsAs(expectedRefDataFile);
    }

    protected void createKafkaConsumer(final String consumerGroup, final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
        final Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(consumerGroup, "false", embeddedKafka);
        final DefaultKafkaConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProps);
        ContainerProperties containerProperties = new ContainerProperties(referenceDataDeltaEventTopic);
        KafkaMessageListenerContainer<String, String> referenceDataDeltaEventListenerContainer = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        referenceDataDeltaEventListenerContainer.setupMessageListener((MessageListener<String, String>) record -> referenceDataDeltaEventRecords.add(record));
        referenceDataDeltaEventListenerContainer.start();
        ContainerTestUtils.waitForAssignment(referenceDataDeltaEventListenerContainer, embeddedKafka.getPartitionsPerTopic());
    }

    protected ReferenceDataDeltaEvent pollKafkaTopicAndGetEventData(BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
        ConsumerRecord<String, String> receivedReferenceDataDeltaEvent = getKafkaMessage(referenceDataDeltaEventRecords);
        assertNotNull(receivedReferenceDataDeltaEvent, "Reference Data Delta Event not sent");
        return new ObjectMapper().readValue(receivedReferenceDataDeltaEvent.value(), ReferenceDataDeltaEvent.class);
    }

    protected void pollKafkaTopicAndAssertNoEventSent(BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
        ConsumerRecord<String, String> receivedReferenceDataDeltaEvent = getKafkaMessage(referenceDataDeltaEventRecords);
        assertNull(receivedReferenceDataDeltaEvent, "Reference Data Delta Event should not be sent");
    }

    private ConsumerRecord<String, String> getKafkaMessage(BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords) throws Exception {
        return referenceDataDeltaEventRecords.poll(1, TimeUnit.SECONDS);
    }
}