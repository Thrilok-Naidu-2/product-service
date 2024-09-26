package com.marksandspencer.eventgenerator.handler;


import com.marksandspencer.eventgenerator.domain.event.FirstliveEvent;
import com.marksandspencer.eventgenerator.domain.kafka.RawEvent;
import com.marksandspencer.eventgenerator.kafka.KafkaMessageSender;
import factory.ProductFirstliveFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


public class EventCreationHandlerTest {

    private static final RawEvent RAW_PRODUCT_FIRSTLIVE_EVENT = ProductFirstliveFactory.buildRawEvent();

    private static final FirstliveEvent PRODUCT_FIRSTLIVE_EVENT = ProductFirstliveFactory.buildEvent();

    private static final String DEFAULT_ID = "b935e146-8739-43bc-9ae4-eccb74ff1edc";

    private static final String DEFAULT_PRODUCT_ID = "111111111100011124";

    private static final String ID = "8263C0DFEA000000012B022C0100296E5A10047AF84B82B15940858F8B4759CF2BF192463C5F6964003C62393335653134362D383733392D343362632D396165342D656363623734666631656463000004";

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);


    private final EventCreationHandler eventCreationHandler = new EventCreationHandler(kafkaMessageSender);

    @Test
    public void testIfProductFirstliveEventIsBuiltFromRawEvent() throws Exception {
        eventCreationHandler.process(RAW_PRODUCT_FIRSTLIVE_EVENT);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testIfEventAttributesAreValid() throws Exception {

        final FirstliveEvent firstliveEvent = eventCreationHandler.buildEvent(RAW_PRODUCT_FIRSTLIVE_EVENT);
        assertEquals(ID, firstliveEvent.getId());
        assertNotNull(firstliveEvent.getData());
        assertEquals(DEFAULT_PRODUCT_ID, firstliveEvent.getData().getProductId());
    }



}
