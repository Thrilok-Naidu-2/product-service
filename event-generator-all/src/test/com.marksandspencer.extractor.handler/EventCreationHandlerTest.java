package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductEvent;
import com.marksandspencer.extractor.domain.kafka.RawProductEvent;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.Silent.class)
public class EventCreationHandlerTest {

    private static final RawProductEvent RAW_PRODUCT_EVENT = ProductFactory.buildRawProductEvent();

    private static final ProductEvent PRODUCT_EVENT = ProductFactory.buildProductEvent();


    @InjectMocks
    private EventCreationHandler eventCreationHandler;

    @Mock
    private KafkaMessageSender kafkaMessageSender;

    @Test
    public void testIfProductEventIsBuiltFromRawEvent() throws Exception {
        eventCreationHandler.process(RAW_PRODUCT_EVENT);


        verify(kafkaMessageSender, times(1)).sendMessage(PRODUCT_EVENT);
    }

    @Autowired
    public EventCreationHandlerTest(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }


}
