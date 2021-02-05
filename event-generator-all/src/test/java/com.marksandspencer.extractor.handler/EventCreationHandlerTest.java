package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductEvent;
import com.marksandspencer.extractor.domain.kafka.RawProductEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import factory.ProductFactory;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class EventCreationHandlerTest {

    private static final RawProductEvent RAW_PRODUCT_EVENT = ProductFactory.buildRawProductEvent();

    private static final ProductEvent PRODUCT_EVENT = ProductFactory.buildProductEvent();


    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);


    private final EventCreationHandler eventCreationHandler = new EventCreationHandler(kafkaMessageSender);

    @Test
    public void testIfProductEventIsBuiltFromRawEvent() throws Exception {
        eventCreationHandler.process(RAW_PRODUCT_EVENT);


        verify(kafkaMessageSender, times(1)).sendMessage(PRODUCT_EVENT);
    }

   


}
