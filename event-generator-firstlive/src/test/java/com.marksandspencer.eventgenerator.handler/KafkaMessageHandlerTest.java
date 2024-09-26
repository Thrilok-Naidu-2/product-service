package com.marksandspencer.eventgenerator.handler;


import com.marksandspencer.eventgenerator.domain.kafka.RawEvent;
import com.marksandspencer.eventgenerator.parser.KafkaMessageParser;
import factory.ProductFirstliveFactory;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class KafkaMessageHandlerTest {

    private final KafkaMessageParser kafkaMessageParser = mock(KafkaMessageParser.class);

    private static final RawEvent RAW_PRODUCT_FIRSTLIVE_EVENT = ProductFirstliveFactory.buildRawEvent();

    private final EventCreationHandler eventCreationHandler = mock(EventCreationHandler.class);

    private final KafkaMessageHandler kafkaMessageHandler = new KafkaMessageHandler(kafkaMessageParser, eventCreationHandler);


    @Test
    public void testIfEventHandlerIsInvoked() throws Exception {

        when(kafkaMessageParser.unmarshalMessage(any())).thenReturn(RAW_PRODUCT_FIRSTLIVE_EVENT);
        ConsumerRecord<String, String> record = new ConsumerRecord<>("topic", 0, 123L, "key", "value");
        kafkaMessageHandler.process(record);

        verify(eventCreationHandler, times(1)).process(RAW_PRODUCT_FIRSTLIVE_EVENT);
    }
}
