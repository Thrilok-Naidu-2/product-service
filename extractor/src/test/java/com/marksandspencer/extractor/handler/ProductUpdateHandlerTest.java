package com.marksandspencer.extractor.handler;

import com.marksandspencer.domain.ChangeTypeEnums;
import com.marksandspencer.domain.EventMetaData;
import com.marksandspencer.eventhub.service.EventHubService;
import com.marksandspencer.events.integrity.domain.EventHistory;
import com.marksandspencer.events.integrity.service.EventIntegrityService;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.factory.events.EventHistoryFactory;
import com.marksandspencer.extractor.handler.event.ProductStatusEventHandler;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;


public class ProductUpdateHandlerTest {

	private static final String BASE_URL = "baseUrl";

	private static final String URL = "product-service.dev.platform.mnscorp.net";

	private static final Product PRODUCT = ProductFactory.getProduct_001();

	private static final ProductDeleted EXISTING_DELETED_PRODUCT = ProductFactory.getDefaultProductDeleted();

	private static final Product PRODUCT_OUTDATED = ProductFactory.getDefaultProductOutDated();

	private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

	private final ProductRepository productRepository = mock(ProductRepository.class);

	private final ProductDeletedRepository productDeletedRepository = mock(ProductDeletedRepository.class);

	private final ProductUpdateEventHandler productUpdateEventHandler = new ProductUpdateEventHandler();

	private final ProductStatusEventHandler productStatusEventHandler = mock(ProductStatusEventHandler.class);

	private final EventHubService eventHubService = mock(EventHubService.class);

	private final EventIntegrityService eventIntegrityService = mock(EventIntegrityService.class);

	private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

	private static final String PRODUCT_CLOTHING_AND_HOME = "ProductClothingAndHome";

	private static final String SEND_EVENTS_FLAG = "sendEvents";

	private static final String SEND_KAFKA_EVENTS_FLAG = "sendKafkaEvents";

	private static final String SEND_STATUS_CHANGE_EVENTS_FLAG = "sendStatusChangeEvents";

	private static final String SEND_ATTRIBUTE_CHANGE_EVENTS = "sendAttributeChangeEvents";

	private static final EventHistory EVENT_HISTORY = EventHistoryFactory.buildEventHistory();


	@Before
	public void before() {
		productUpdateHandler.setProductRepository(productRepository);
		productUpdateHandler.setProductDeletedRepository(productDeletedRepository);
		productUpdateEventHandler.setEventHubService(eventHubService);
		productUpdateEventHandler.setEventIntegrityService(eventIntegrityService);
		productUpdateHandler.setProductUpdateEventHandler(productUpdateEventHandler);
		productUpdateHandler.setProductStatusEventHandler(productStatusEventHandler);
		setField(productUpdateHandler, SEND_EVENTS_FLAG, true);
		setField(productUpdateEventHandler, SEND_STATUS_CHANGE_EVENTS_FLAG, true);
		setField(productUpdateEventHandler, SEND_ATTRIBUTE_CHANGE_EVENTS, true);
	}

	@Test
	public void testHandlerIfProductIsUpdatedInDbAndEventIsEmitted() throws Exception {
		setField(productUpdateEventHandler, BASE_URL, URL);
		eventsAreValid(true);
		productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

		verify(eventHubService, times(2)).sendEvent(any(EventMetaData.class), eq(PRODUCT_CLOTHING_AND_HOME), eq(ChangeTypeEnums.UPDATE));
		verify(productRepository, times(1)).save(PRODUCT_UPDATED);
	}

	@Test
	public void testHandlerIfEventIsInvalid() throws Exception {
		setField(productUpdateEventHandler, BASE_URL, URL);
		eventsAreValid(false);
		productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

		verify(eventHubService, never()).sendEvent(any(EventMetaData.class), anyString(), anyObject());
	}

	@Test
	public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
		setField(productUpdateEventHandler, BASE_URL, URL);
		eventsAreValid(true);
		productUpdateHandler.saveProduct(PRODUCT, PRODUCT);

		verify(eventHubService, never()).sendEvent(any(EventMetaData.class), anyString(), anyObject());
		verify(productRepository, never()).save(PRODUCT_UPDATED);
	}

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreInsertedInitially() throws Exception {
        setField(productUpdateEventHandler, BASE_URL, URL);
        eventsAreValid(true);
        productUpdateHandler.saveProduct(PRODUCT, null);

        verify(eventHubService , never()).sendEvent(any(EventMetaData.class), anyString(), anyObject());
        verify(productRepository , times(1)).save(PRODUCT);
    }

	@Test
	public void testHandlerIfDeletedProductIsAvailable() throws Exception {
		when(productDeletedRepository.findByProductId(PRODUCT.getProductId())).thenReturn(EXISTING_DELETED_PRODUCT);
		productUpdateHandler.processProduct(PRODUCT);

		verify(productRepository , never()).save(PRODUCT);
	}

	@Test
	public void testHandlerIfDeletedProductIsNotAvailable() throws Exception {
		when(productDeletedRepository.findByProductId(PRODUCT.getProductId())).thenReturn(null);
		productUpdateHandler.processProduct(PRODUCT);

		verify(productRepository , times(1)).save(PRODUCT);
	}

	@Test
	public void testHandlerIfProductIsOutDatedAndDeletedProductIsNotAvailable() throws Exception {
		when(productDeletedRepository.findByProductId(PRODUCT.getProductId())).thenReturn(null);
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);

		productUpdateHandler.processProduct(PRODUCT_OUTDATED);

		verify(productRepository , never()).save(PRODUCT);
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
