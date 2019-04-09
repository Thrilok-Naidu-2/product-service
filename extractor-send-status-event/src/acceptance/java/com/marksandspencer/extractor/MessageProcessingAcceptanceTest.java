package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.domain.enums.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.I0016Parser;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;

import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;



import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.product.ParserUtils.isArticleCategoryToProcess;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@SpringBootTest
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@ExtendWith(SpringExtension.class)
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}", "appender=logstashConsoleAppender", "elasticSearchUrl="})
public class MessageProcessingAcceptanceTest  {

    private static final String FILE_NAME_STATUS_04 = "sample-product-status-04.xml";

    private static final String FILE_NAME_STATUS_05 = "sample-product-status-05.xml";

    private static KafkaMessageListenerContainer<String, String> productStatusEventListenerContainer;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.statusEvent.topic}")
    private String productStatusEventTopic;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productExtractor;

    @Autowired
    private I0016Parser i0016Parser;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private static KafkaTemplate<Product, String> template;

    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<Product> products = new ArrayList<>();

    private String pathToProduct = "product-service-local.dev.platform.mnscorp.net/api/products/v1/details/id/";

    private KafkaTemplate<Product, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
    }

    @BeforeEach
    public void setUp() {
        this.template = buildKafkaTemplate();
        this.template.setDefaultTopic(topic);
    }

    @Test
    public void shouldSendProductStatusEvent() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords = new LinkedBlockingQueue<>();

        createKafkaConsumer("product_status_consumer_group", productStatusEventRecords);

        addMessageFromFile(FILE_NAME_STATUS_04);
        addMessageFromFile(FILE_NAME_STATUS_05);

        processMessagesIntoProducts();

        pollKafkaTopicAndAssertEventData(productStatusEventRecords);
    }

    private void addMessageFromFile(final String fileName) {
        final ProductMessage message = buildProductMessageFromFile(fileName);
        messages.add(message);
    }

    private ProductMessage buildProductMessageFromFile(final String fileName) {
        final String fileContents = FileUtils.readFile(fileName);
        final I0016Message i0016Message = getI0016FromMessage(fileContents);
        products.addAll(getProductFromMessage(i0016Message));
        final List<String> productIds = getProductIdsFromArticles(i0016Message.getPayload().getArticleHeader().getArticles());
        return new ProductMessage(productIds, fileContents);
    }

    private I0016Message getI0016FromMessage(final String message) {
        return (I0016Message) kafkaMessageParser.unmarshal(message);
    }

    private List<String> getProductIdsFromArticles(final List<I0016Message.Article> articles) {
        return articles.stream()
                .filter(article -> isArticleCategoryToProcess(article.getArticleCategory()))
                .map(article -> article.getArticleNo())
                .collect(Collectors.toList());
    }

    private void processMessagesIntoProducts() throws InterruptedException {
        for (final ProductMessage message : messages) {
            putMessageOnKafka(message.getMessage());
        }
    }

    private List<Product> getProductFromMessage(final I0016Message message) {
        return i0016Parser.parseMessage(message);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productExtractor.resetLatch();
    }

    private class ProductMessage {

        private final List<String> productIds;

        private final String message;

        public ProductMessage(final List<String> productIds, final String message) {
            this.productIds = productIds;
            this.message = message;
        }

        public List<String> getProductIds() {
            return productIds;
        }

        public String getMessage() {
            return message;
        }

    }

    private void createKafkaConsumer(final String consumerGroup, final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords) throws Exception {
        final Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(consumerGroup, "false", embeddedKafka);
        final DefaultKafkaConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProps);
        ContainerProperties containerProperties = new ContainerProperties(productStatusEventTopic);
        productStatusEventListenerContainer = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        productStatusEventListenerContainer.setupMessageListener((MessageListener<String, String>) record -> productStatusEventRecords.add(record));
        productStatusEventListenerContainer.start();
        ContainerTestUtils.waitForAssignment(productStatusEventListenerContainer, 1);
    }

    private void pollKafkaTopicAndAssertEventData(final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords) throws InterruptedException, IOException {

        //Assert event is sent when the new message is received
        ConsumerRecord<String, String> receivedProductStatusEvent1 = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
        assertNotNull(receivedProductStatusEvent1, "Product Status Event not sent");
        ProductStatusEvent productStatusEvent1 = new ObjectMapper().readValue(receivedProductStatusEvent1.value(), ProductStatusEvent.class);
        assertStatusEventData(products.get(0), productStatusEvent1);

        ConsumerRecord<String, String> receivedProductStatusEvent2 = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
        assertNotNull(receivedProductStatusEvent2, "Product Status Event not sent");
        ProductStatusEvent productStatusEvent2 = new ObjectMapper().readValue(receivedProductStatusEvent2.value(), ProductStatusEvent.class);
        assertStatusEventData(products.get(1), productStatusEvent2);
    }

    private void assertStatusEventData(Product product, ProductStatusEvent productStatusEvent) {
        assertEquals(EventEnums.PRODUCT_STATUS_EVENT.value(), productStatusEvent.getEventName());
        assertEquals(ChangeTypeEnums.UPDATE.value(), productStatusEvent.getEventType());
        assertNotNull(productStatusEvent.getEventId());
        assertNotNull(productStatusEvent.getEventTime());
        assertEquals(pathToProduct + product.getProductId(), productStatusEvent.getEventUrl());

        assertEquals(product.getProductId(), productStatusEvent.getEventMessages().get(0).getProductId());
        assertEquals(product.getAssortmentListType().value(), productStatusEvent.getEventMessages().get(0).getAssortmentListType());
        assertEquals(product.getStatus(), productStatusEvent.getEventMessages().get(0).getStatus());
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc(), productStatusEvent.getEventMessages().get(0).getVersion().get(0).getBarcodes().getUpc());
        assertEquals(product.getLastUpdatedSource(), productStatusEvent.getEventMessages().get(0).getLastUpdatedSource());
    }
}