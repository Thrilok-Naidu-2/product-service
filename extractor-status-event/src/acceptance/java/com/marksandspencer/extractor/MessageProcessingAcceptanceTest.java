package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.StatusEventRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_STATUS_EVENT = "sample-status-event.json";

    private static final String FILE_NAME_SECOND_STATUS_EVENT = "sample-status-event-2.json";

    private List<StatusEventEntity> productStatusEventResult =  new ArrayList<>();

    private static KafkaTemplate<String, String> template;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Resource
    private StatusEventRepository statusEventRepository;

    @Autowired
    private Listener statusEventExtractor;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private KafkaTemplate<String, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeEach
    public void setUp() {
        this.template =  buildKafkaTemplate();
        this.template.setDefaultTopic(topic);
    }

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueEventIdsFromMessages();
        for (String id : ids) {
            statusEventRepository.deleteById(id);
        }
    }


    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        statusEventExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        statusEventExtractor.resetLatch();
    }

    @Test
    public void shouldSetAllMandatoryFieldsToEntityFromKafkaMessage() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_SECOND_STATUS_EVENT);

        getStatusEventResultsList();
        assertStatusEventData();

    }

    @Test
    public void shouldSetFirstStatusEntityFromKafkaMessage() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_STATUS_EVENT);
        getStatusEventResultsList();
        assertStatusEventData();

        addMessageFromFile(FILE_NAME_SECOND_STATUS_EVENT);
        getStatusEventResultsList();
        assertFirstStatusEventData();

    }

    private void getStatusEventResultsList() {
        productStatusEventResult = statusEventRepository.findAll();
    }

    private void assertStatusEventData() {
        for (StatusEventEntity productStatusEvent : productStatusEventResult) {
            if (productStatusEvent.getEventId().equals("g23e5c6a-e1ad-599d-9485-671f6bbae99f")) {
                assertEquals("g23e5c6a-e1ad-599d-9485-671f6bbae99f", productStatusEvent.getEventId());
                assertEquals("000000021200085999", productStatusEvent.getProductId());
                assertEquals("05", productStatusEvent.getStatus());
                assertEquals("ClothingAndHome", productStatusEvent.getAssortmentListType());
                assertEquals(Instant.parse("2017-03-13T13:23:03Z"), productStatusEvent.getLastUpdatedSource());
                assertEquals(Integer.valueOf(0), productStatusEvent.getVersion().get(0).getVersion());
                assertEquals("06478636", productStatusEvent.getVersion().get(0).getBarcodes().getUpc().get(0));
            }
        }
    }

    private void assertFirstStatusEventData() {
        for (StatusEventEntity productStatusEvent : productStatusEventResult) {
            if (productStatusEvent.getEventId().equals("f23e5c6a-d1ad-499d-9485-671f6bbae88e")) {
                assertEquals("f23e5c6a-d1ad-499d-9485-671f6bbae88e", productStatusEvent.getEventId());
                assertEquals("000000021200085999", productStatusEvent.getProductId());
                assertEquals("05", productStatusEvent.getStatus());
                assertEquals("ClothingAndHome", productStatusEvent.getAssortmentListType());
                assertEquals(Instant.parse("2017-03-14T13:23:03Z"), productStatusEvent.getLastUpdatedSource()) ;
                assertEquals(Integer.valueOf(0), productStatusEvent.getVersion().get(0).getVersion());
                assertEquals("06478636", productStatusEvent.getVersion().get(0).getBarcodes().getUpc().get(0));
            } else {
                assertEquals("g23e5c6a-e1ad-599d-9485-671f6bbae99f", productStatusEvent.getEventId());
                assertEquals("000000021200085999", productStatusEvent.getProductId());
                assertEquals("05", productStatusEvent.getStatus());
                assertEquals("ClothingAndHome", productStatusEvent.getAssortmentListType());
                assertEquals(Instant.parse("2017-03-13T13:23:03Z"), productStatusEvent.getLastUpdatedSource()) ;
                assertEquals(Integer.valueOf(0), productStatusEvent.getVersion().get(0).getVersion());
                assertEquals("06478636", productStatusEvent.getVersion().get(0).getBarcodes().getUpc().get(0));
            }
        }
    }

    private Set<String> getUniqueEventIdsFromMessages() {
        final List<StatusEventEntity> results = statusEventRepository.findAll();
        return results.stream().map(result -> result.getEventId()).collect(Collectors.toSet());
    }
}
