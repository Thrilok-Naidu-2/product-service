package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
import io.confluent.ksql.api.client.Client;
import org.junit.jupiter.api.extension.ExtendWith;
import io.confluent.ksql.api.client.KsqlObject;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
@EmbeddedKafka(topics = {"${kafka.topic}"}, partitions = 1, brokerProperties = { "listeners=PLAINTEXT://localhost:9092", "port=9092" })
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class DownstreamIntegrationTest {


    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private Listener listener;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    Client client;

    private static KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults;

    private static final String PRODUCT_EVENTS_MANIFEST = "sample-i0882-i16.xml";

    private static final String PRODUCT_EVENTS_MISSING_MANIFEST = "sample-i0882-i16_missing.xml";

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public void setUpData() throws ExecutionException, InterruptedException {

        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put("productId", "000000060539106001").put("id","1"),
                new KsqlObject().put("productId", "000000060539106002").put("id","2"),
                new KsqlObject().put("productId", "000000060539106003").put("id","3"),
                new KsqlObject().put("productId", "000000060539106004").put("id","4"),
                new KsqlObject().put("productId", "000000060539106005").put("id","5"),
                new KsqlObject().put("productId", "000000060539106006").put("id","6"),
                new KsqlObject().put("productId", "000000060539106007").put("id","7"),
                new KsqlObject().put("productId", "000000060539106008").put("id","8"));
        insert(rows).join();
        Thread.sleep(5000);
    }

    @BeforeEach
    public void setUp(){
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
    }


    @Test
    public void shouldTestNoMissingProductEvents() throws Exception {
        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(PRODUCT_EVENTS_MANIFEST);
        dataIntegrityResults=dataIntegrityRepository.findAll();
        assertEquals(0,dataIntegrityResults.get(0).getMissingProductEvents().size());
    }

    @Test
    public void shouldTestMissingProductEvents() throws Exception {
        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(PRODUCT_EVENTS_MISSING_MANIFEST);
        dataIntegrityResults=dataIntegrityRepository.findAll();
        assertEquals(1,dataIntegrityResults.get(0).getMissingProductEvents().size());
        assertEquals("000000060539106008",dataIntegrityResults.get(0).getMissingProductEvents().get(0));
    }

    private void addManifestMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        String fileContents = FileUtils.readFile(fileName);
        Instant currenttime = Instant.now();
        Instant startTime = currenttime.minus(15, ChronoUnit.MINUTES);
        Instant endTime = currenttime.plus(15, ChronoUnit.MINUTES);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.ofOffset("UTC", ZoneOffset.UTC));
        fileContents = fileContents.replaceFirst("<STATIM>05.08.2022 05:00:14</STATIM>", "<STATIM>" + formatter.format(startTime) + "</STATIM>");
        fileContents = fileContents.replaceFirst("<ENDTIM>05.08.2022 07:00:13</ENDTIM>", "<ENDTIM>" + formatter.format(endTime) + "</ENDTIM>");
        Thread.sleep(2000);
        template.send(topic, fileContents);
        listener.getLatch().await(10000, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private CompletableFuture<Void> insert(Collection<KsqlObject> rows) {
        return CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("PRODUCT_EVENTS", row))
                        .toArray(CompletableFuture[]::new)
        );
    }
}