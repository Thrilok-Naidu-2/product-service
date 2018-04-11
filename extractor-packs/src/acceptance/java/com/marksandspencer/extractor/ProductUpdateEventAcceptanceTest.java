package com.marksandspencer.extractor;

import com.marksandspencer.common.service.EventHubService;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.factory.ProductPackFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.netflix.hystrix.Hystrix;
import org.junit.AfterClass;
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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
public class ProductUpdateEventAcceptanceTest {

    @Autowired
    private Listener listener;

    @MockBean(name = "eventHubService")
    EventHubService eventHubService;

    @MockBean(name = "productPackRepository")
    ProductPackRepository productPackRepository;

    private static KafkaTemplate<ProductPack, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final ProductPack productPack = ProductPackFactory.getDefaultProductPack();

    private final String mockedProductPackId = productPack.getPackID();

    private final String productMessage = ProductPackFactory.getI0016Message_SingleArticle_001();


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<ProductPack, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    @Test
    @Ignore //TODO: This test is brittle, with eventual failures. Needs to be fixed/refactored
    public void processKafkaMessageForExistingProductShouldEmitEvents() throws Exception {
        final String messageForProdUpdate = ProductPackFactory.getI0016Message_SingleArticle_001_Changed();
        when(productPackRepository.findByPackID(mockedProductPackId)).thenReturn(productPack);

        putMessageOnKafka(topic, messageForProdUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(eventHubService).sendEvent(anyString());
    }

    @Test
    @Ignore //TODO: This test is brittle, with eventual failures. Needs to be fixed/refactored
    public void processKafkaMessageForNewProductShouldNotEmitEvents() throws Exception {
        when(productPackRepository.findByPackID(productPack.getPackID())).thenReturn(null);
        putMessageOnKafka(topic, productMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
        verify(eventHubService, never()).sendEvent(anyString());
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        template.send(topic, message);
    }

}

