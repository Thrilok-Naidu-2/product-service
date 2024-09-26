package com.marksandspencer.eventgenerator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.eventgenerator.domain.event.ProductEvent;
import com.marksandspencer.eventgenerator.kafka.Listener;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest  {

    private static final String SAMPLE_INPUT_EVENT = "raw-event-sample.json";

    private static final String ID = "826012B32B000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303630313934363634303231000004";

    private static final String EXPECTED_PRODUCT_ID = "000000020026058001";

    private static final String EXPECTED_IDOC_NO = "0000001973169098";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "product-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "product-event-invalid-sample.json";


    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Value("${kafka.source-event-topic}")
    private String topic;

    @Value("${kafka.timeout:10000}")
    private int kafkaTimeout;

    @Value("${kafka.dest-event-topic}")
    private String productOutputEventTopic;

    private final Listener productListener;

    MessageProcessingAcceptanceTest(@Autowired Listener productListener) {
        this.productListener = productListener;
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @Test
    public void shouldSendProductEvent() throws InterruptedException, IOException {

        try (Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer()) {
            consumer.subscribe(Collections.singletonList(productOutputEventTopic));
            final String productInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
            putMessageOnKafka(topic, productInputEvent);
            productListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            final int giveUp = 1;
            int noRecordsCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedProductEvent = consumer.poll(Duration.ofMillis(1000));
                if (receivedProductEvent.count() == 0) {
                    noRecordsCount++;
                    if (noRecordsCount > giveUp) {
                        break;
                    }
                } else {
                    assertFalse(receivedProductEvent.isEmpty());
                    pollKafkaTopicAndAssertEventData(receivedProductEvent);
                    consumer.commitAsync();
                }
            }
            Thread.sleep(5000);
        }
    }

    private void putMessageOnKafka(final String topic, final String message) throws InterruptedException {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductEvent) throws IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedProductEvent.records(new TopicPartition(productOutputEventTopic, 0)).get(0), "Product Event not sent");
        assertNotNull(receivedProductEvent.records(new TopicPartition(productOutputEventTopic, 0)).get(0).headers());
        assertEquals(new String(receivedProductEvent.records(new TopicPartition(productOutputEventTopic, 0)).get(0).headers().lastHeader("assortmentListType").value()), "Foods");
        ProductEvent productEvent = new ObjectMapper().readValue(receivedProductEvent.records(new TopicPartition(productOutputEventTopic, 0)).get(0).value(), ProductEvent.class);
        assertEventData(productEvent);

    }


    private void assertEventData(ProductEvent productEvent) {
        testOutputEventSchema(productEvent);
        assertEquals(ID, productEvent.getId());
        assertNotNull(productEvent.getData());
        assertEquals(EXPECTED_PRODUCT_ID, productEvent.getData().getProductId());
        assertEquals(EXPECTED_IDOC_NO, productEvent.getIdoc());
    }



    private void testOutputEventSchema(ProductEvent productEvent) {

        final JsonNode eventOutputJson = getJsonNodeFromObject(productEvent);

        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));

    }

    @Test
    public void testCompareInvalidOutputEventWithValidSchema() {
        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_OUTPUT_EVENT_SAMPLE);  // output event without idoc and ID
        assertThat(invalidEventOutputJson.toString(), not(matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));

    }
}
