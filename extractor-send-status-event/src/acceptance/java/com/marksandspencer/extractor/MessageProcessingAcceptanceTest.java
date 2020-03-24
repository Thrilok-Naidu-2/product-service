package com.marksandspencer.extractor;

import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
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
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;



import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "appender=logstashConsoleAppender", "elasticSearchUrl="})
public class MessageProcessingAcceptanceTest  {

    private static final String FILE_NAME_STATUS_04 = "sample-product-status-04.xml";

    private static final String FILE_NAME_STATUS_05 = "sample-product-status-05.xml";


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

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();


    private final List<ProductMessage> messages = new ArrayList<>();

    private final List<Product> products = new ArrayList<>();

    private String pathToProduct = "product-service-local.dev.platform.mnscorp.net/api/products/v1/details/id/";

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @Test
    public void shouldSendProductStatusEvent() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> productStatusEventRecords = new LinkedBlockingQueue<>();
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(productStatusEventTopic));

        addMessageFromFile(FILE_NAME_STATUS_04);
        addMessageFromFile(FILE_NAME_STATUS_05);

        processMessagesIntoProducts();

        final int giveUp = 1;
        int noRecordsCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedProductStatusEvent = consumer.poll(Duration.ofMillis(1000));

            if (receivedProductStatusEvent.count() == 0) {
                noRecordsCount++;
                if (noRecordsCount > giveUp) {
                    break;
                } else {
                    continue;
                }
            }

            assertEquals(receivedProductStatusEvent.isEmpty() , false);
            pollKafkaTopicAndAssertEventData(receivedProductStatusEvent);

            consumer.commitAsync();

        }

        consumer.close();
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
            KAFKA_CONTAINER_EXTENSION.runProducer(topic, message.getMessage());
            productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            productExtractor.resetLatch();
        }
    }

    private List<Product> getProductFromMessage(final I0016Message message) {
        return i0016Parser.parseMessage(message);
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


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductStatusEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received

        //ConsumerRecord<String, String> receivedProductStatusEvent1 = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
        assertNotNull(receivedProductStatusEvent.records(new TopicPartition(productStatusEventTopic, 0)).get(0), "Product Status Event not sent");
        ProductStatusEvent productStatusEvent1 = new ObjectMapper().readValue(receivedProductStatusEvent.records(new TopicPartition(productStatusEventTopic, 0)).get(0).value(), ProductStatusEvent.class);
        assertStatusEventData(products.get(0), productStatusEvent1);

       /*  //ConsumerRecord<String, String> receivedProductStatusEvent2 = productStatusEventRecords.poll(1, TimeUnit.SECONDS);
        assertNotNull(receivedProductStatusEvent.records(new TopicPartition(productStatusEventTopic, 0)).get(1), "Product Status Event not sent");
        ProductStatusEvent productStatusEvent2 = new ObjectMapper().readValue(receivedProductStatusEvent.records(new TopicPartition(productStatusEventTopic, 0)).get(1).value(), ProductStatusEvent.class);
        assertStatusEventData(products.get(1), productStatusEvent2);  */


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