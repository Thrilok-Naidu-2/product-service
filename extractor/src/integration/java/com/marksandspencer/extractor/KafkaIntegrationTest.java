package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.I0016Parser;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.After;
import org.junit.AfterClass;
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
import org.springframework.test.context.junit4.SpringRunner;
import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Tests for the Kafka -> MongoDB connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class KafkaIntegrationTest {
    @Resource
    private ProductRepository repository;

    @Autowired
    private Listener listener;

    @Autowired
    private ProductUpdateHandler productUpdateHandler;

    @Autowired
    I0016Parser i0016Parser;


    private static KafkaTemplate<Product, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final String mockedProductId = ProductFactory.getProduct_001().getProductId();

    private final String productMessage = ProductFactory.getI0016Message_SingleArticle_001();


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @AfterClass
    public static void tearDownAfterClass() throws Exception {
        Thread.sleep(10000);
    }

    @Test
    public void addKafkaMessageSuccess() throws Exception {
        putMessageOnKafka(topic, productMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);
        assertThat(findByProductId(mockedProductId)).isNotNull();
    }

    @Test
    public void updateKafkaMessageSuccess() throws Exception {
        putMessageOnKafka(topic, productMessage );
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);

        putMessageOnKafka(topic, ProductFactory.getI0016Message_SingleArticle_001_Changed() );
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);
        final Product product001Changed = ProductFactory.getProduct_001_Changed();
        final Product productFromDb = findByProductId(product001Changed.getProductId());
        assertThat(productFromDb).isNotNull();
        assertThat(productFromDb.getCreatedOn()).isEqualTo(product001Changed.getCreatedOn());
    }

    @After
    public void tearDown() {
        listener.resetLatch();
        repository.delete(findByProductId(mockedProductId));
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        template.send(topic, message);

    }

    private Product findByProductId(final String productId) {
        return repository.findByProductId(productId);
    }

}
