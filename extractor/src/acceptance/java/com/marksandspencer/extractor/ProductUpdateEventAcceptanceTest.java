package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.location.service.EventHubService;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Created by c2072347 on 20/04/2017.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ProductUpdateEventAcceptanceTest {

    @Autowired
    private Listener listener;


    @MockBean(name = "eventHubService")
    EventHubService eventHubService;

    @MockBean(name = "productRepository")
    ProductRepository productRepository;

    private static KafkaTemplate<Product, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final String productFileName = "sample-product.xml";

    private final String updatedProductFileName = "sample-product-updated.xml";

    private final Product product = (Product) FileUtils.convertXmlFileToObject(productFileName, Product.class);

    private final String mockedProductId = product.getArticleNo();

    private final String productMessage = FileUtils.readFile(productFileName);

    private boolean slept = false;

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Product, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    //TODO - To be fixed soon
    @Ignore
    @Test
    public void processKafkaMessageForExistingProductShouldEmitEvents() throws Exception {
        final String messageForProdUpdate = FileUtils.readFile(updatedProductFileName);
        when(productRepository.findByArticleNo(mockedProductId)).thenReturn(product);

        putMessageOnKafka(topic, messageForProdUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(300);
        verify(eventHubService).sendEvent(anyString());
    }

    //TODO - TO be fixed soon
    @Ignore
    @Test
    public void processKafkaMessageForNewProductShouldNotEmitEvents() throws Exception {

        when(productRepository.findByArticleNo(product.getArticleNo())).thenReturn(product);
        putMessageOnKafka(topic, productMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(200);
        verify(eventHubService, never()).sendEvent(anyString());
    }




    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        if (!slept) {
            Thread.sleep(2000);
            slept = true;
        }
        template.send(topic, message);
    }


}

