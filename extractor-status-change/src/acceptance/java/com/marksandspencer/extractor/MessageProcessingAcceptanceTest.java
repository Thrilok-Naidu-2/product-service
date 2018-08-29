package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.persistence.StatusChangeEntity;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.StatusChangeRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.json.simple.parser.ParseException;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_STATUS_CHANGE_EVENT = "sample-status-change-event.json";

    private List<StatusChangeEntity> productStatusChangeResult =  new ArrayList<>();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Resource
    private StatusChangeRepository statusChangeRepository;

    @Autowired
    private Listener statusChangeExtractor;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<String, String> template;


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @After
    public void tearDown() {
        final Set<String> ids = getUniqueProductIdsFromMessages();

        for (String id : ids) {
            statusChangeRepository.delete(id);
        }
    }


    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        statusChangeExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        statusChangeExtractor.resetLatch();
    }

    @Test
    public void shouldAddOneStatusChangeEntityFromKafkaMessage() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_STATUS_CHANGE_EVENT);

        getStatusChangeResultsList();

        assertNumberOfRepositoryEntries(1);

    }

    @Test
    public void shouldSetAllMandatoryFieldsToEntityFromKafkaMessage() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_STATUS_CHANGE_EVENT);

        getStatusChangeResultsList();

        assertStatusChangeData();

    }

    private void getStatusChangeResultsList() {
        productStatusChangeResult = statusChangeRepository.findAll();
    }

    private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(productStatusChangeResult.size()).isEqualTo(expectedEntries);
    }

    private void assertStatusChangeData() {
        assertEquals("f23e5c6a-d1ad-499d-9485-671f6bbae88d", productStatusChangeResult.get(0).getEventId());
        assertEquals("000000021200085999", productStatusChangeResult.get(0).getProductId());
        assertEquals("05", productStatusChangeResult.get(0).getStatus());
        assertEquals("ClothingAndHome", productStatusChangeResult.get(0).getAssortmentListType());
        assertEquals(Instant.parse("2017-03-14T13:23:03Z"), productStatusChangeResult.get(0).getLastUpdatedSource()) ;
        assertEquals(Integer.valueOf(0), productStatusChangeResult.get(0).getVersion().get(0).getVersion());
        assertEquals("06478636", productStatusChangeResult.get(0).getVersion().get(0).getBarcodes().getUpc().get(0));
    }

    private Set<String> getUniqueProductIdsFromMessages() {
        final List<StatusChangeEntity> results = statusChangeRepository.findAll();
        return results.stream().map(result -> result.getProductId()).collect(Collectors.toSet());
    }
}
