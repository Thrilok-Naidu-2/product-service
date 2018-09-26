package com.marksandspencer.extractor.handler;

import com.marksandspencer.events.integrity.domain.EventHistory;
import com.marksandspencer.events.integrity.service.EventIntegrityService;
import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.factory.events.EventHistoryFactory;
import com.marksandspencer.extractor.handler.event.ProductStatusEventHandler;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductHandlerTest {

	private static final Product PRODUCT = ProductFactory.getProduct_001();

	private final ProductStatusEventHandler productStatusEventHandler = mock(ProductStatusEventHandler.class);

	private final EventIntegrityService eventIntegrityService = mock(EventIntegrityService.class);

	private final ProductHandler productUpdateHandler = new ProductHandler();

	private static final String SEND_KAFKA_EVENTS_FLAG = "sendKafkaEvents";

	private static final EventHistory EVENT_HISTORY = EventHistoryFactory.buildEventHistory();

	@Before
	public void before() {
		productUpdateHandler.setProductStatusEventHandler(productStatusEventHandler);
	}

	@Test
	public void testHandlerIfSendEventsFlagIsTrueAndProductStatusEventHandlerIsInvoked() throws Exception {
		setField(productUpdateHandler, SEND_KAFKA_EVENTS_FLAG, true);

		productUpdateHandler.processProduct(PRODUCT);

		verify(productStatusEventHandler, times(1)).process(anyObject());
	}

	private void eventsAreValid(final boolean areEventsValid) {
		when(eventIntegrityService.getEventHistory(any())).thenReturn(EVENT_HISTORY);
		when(eventIntegrityService.isEventToSend(any(), any(), any())).thenReturn(areEventsValid);
	}

}
