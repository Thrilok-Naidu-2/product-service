package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.I0016Parser;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.FileUtils;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    private final String productFileName = "sample-product.xml";

    private final String updatedProductFileName = "sample-product-updated.xml";

    private final I0016Message i0016Message = (I0016Message) FileUtils.convertXmlFileToObject(productFileName, I0016Message.class);

    private final String mockedArticleNo = "000000021200085001";

    private final String productMessage = FileUtils.readFile(productFileName);

    private boolean slept = false;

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
        assertThat(findByArticleNo(mockedArticleNo)).isNotNull();
    }

    @Test
    public void updateKafkaMessageSuccess() throws Exception {
        putMessageOnKafka(topic, productMessage );
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);
        final I0016Message i0016Message = (I0016Message) FileUtils.convertXmlFileToObject(updatedProductFileName, I0016Message.class);

        final String messageForProdUpdate = FileUtils.readFile(updatedProductFileName);

        putMessageOnKafka(topic, messageForProdUpdate );
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);
        final Product productFromDb = findByArticleNo(mockedArticleNo);
        assertThat(productFromDb).isNotNull();
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final LocalDate lDate = LocalDate.parse("20100217", format);
        assertThat(productFromDb.getCreatedOn()).isEqualTo(lDate);
    }

    @After
    public void tearDown() {
        listener.resetLatch();
        repository.delete(findByArticleNo(mockedArticleNo));
    }


    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        if (!slept) {
            Thread.sleep(2000);
            slept = true;
        }
        template.send(topic, message);
    }

    private Product findByArticleNo(final String articleNo) {
        return repository.findByArticleNo(articleNo);
    }




}
