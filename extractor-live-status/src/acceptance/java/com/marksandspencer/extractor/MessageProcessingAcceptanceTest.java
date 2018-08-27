package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.persistence.LiveProduct;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.ProductLiveEventRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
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

    private static final String FILE_NAME_LIVE_PRODUCT_EVENT = "sample-live-product-event.json";

    private List<LiveProduct> productLiveResults = new ArrayList<>();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Resource
    private ProductLiveEventRepository productLiveRepository;

    @Autowired
    private Listener productLiveExtractor;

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
            productLiveRepository.delete(id);
        }
    }


    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        JSONParser jsonParser = new JSONParser();
        JSONObject productLiveEvent = (JSONObject) jsonParser.parse(fileContents);
        putMessageOnKafka(productLiveEvent.toJSONString());
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        productLiveExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        productLiveExtractor.resetLatch();
    }

    @Test
    public void shouldAddOneProductLiveEventFromKafkaMessage() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_LIVE_PRODUCT_EVENT);

        getproductLiveResultsList();

        assertNumberOfRepositoryEntries(1);

    }

    @Test
    public void shouldAddProductLiveEventFromKafkaMessage() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_LIVE_PRODUCT_EVENT);

        getproductLiveResultsList();

        assertLiveProductData();

    }

    private void getproductLiveResultsList() {
        productLiveResults = productLiveRepository.findAll();
    }

    private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(productLiveResults.size()).isEqualTo(expectedEntries);
    }

    private void assertLiveProductData() {
        assertEquals("000000021200085999", productLiveResults.get(0).getProductId());
        assertEquals("05", productLiveResults.get(0).getStatus());
        assertEquals("000000021200085999", productLiveResults.get(0).getProductId());
        assertEquals(Integer.valueOf(0), productLiveResults.get(0).getVersion().get(0).getVersion());
        assertEquals("06478636", productLiveResults.get(0).getVersion().get(0).getBarcodes().getUpc().get(0));
    }

    private Set<String> getUniqueProductIdsFromMessages() {
        final List<LiveProduct> results = productLiveRepository.findAll();
        return results.stream().map(result -> result.getProductId()).collect(Collectors.toSet());
    }


}
