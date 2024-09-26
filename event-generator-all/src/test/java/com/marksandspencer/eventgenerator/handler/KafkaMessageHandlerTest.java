package com.marksandspencer.eventgenerator.handler;


import com.marksandspencer.eventgenerator.domain.kafka.RawProductEvent;
import com.marksandspencer.eventgenerator.parser.KafkaMessageParser;
import factory.ProductFactory;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class KafkaMessageHandlerTest {

    private final KafkaMessageParser kafkaMessageParser = mock(KafkaMessageParser.class);

    private static final RawProductEvent RAW_PRODUCT_EVENT = ProductFactory.buildRawProductEvent();

    private final EventCreationHandler eventCreationHandler = Mockito.mock(EventCreationHandler.class);

    private final KafkaMessageHandler kafkaMessageHandler = new KafkaMessageHandler(kafkaMessageParser, eventCreationHandler);


    @Test
    void testIfEventHandlerIsInvoked() throws Exception {

        when(kafkaMessageParser.unmarshalProductMessage(any())).thenReturn(RAW_PRODUCT_EVENT);
        ConsumerRecord<String, String> consumerRecord = new ConsumerRecord<>("topic", 0, 123L, "key", "value");
        kafkaMessageHandler.process(consumerRecord);

        verify(eventCreationHandler, times(1)).process(RAW_PRODUCT_EVENT);
    }
}
