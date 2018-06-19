package com.marksandspencer.extractor.handler;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.event.ProductUpcDeleteEventHandler;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.common.service.EventHubService;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductUpdateHandlerTest {

	private static final String BASE_URL = "baseUrl";

	private static final String URL = "product-service.dev.platform.mnscorp.net";

	private static final Product PRODUCT = ProductFactory.getProduct_001();

	private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

	private static final Product PRODUCT_UPC_REMOVED = ProductFactory.getProduct_001_UPC_Removed();

	private final ProductRepository productRepository = mock(ProductRepository.class);

	private final ProductUpdateEventHandler productUpdateEventHandler = new ProductUpdateEventHandler();

	private final EventHubService eventHubService = mock(EventHubService.class);

	private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

	private final ProductUpcDeleteEventHandler productUpcDeleteEventHandler = new ProductUpcDeleteEventHandler();

	private static final String PRODUCT_CLOTHING_AND_HOME = "ProductClothingAndHome";

	private static final String PRODUCT_UPC_DELETE_EVENT = "ProductUpcDeleted";

	private static final String SEND_EVENTS_FLAG = "sendEvents";

	private static final String SEND_STATUS_CHANGE_EVENTS_FLAG = "sendStatusChangeEvents";

	private static final String SEND_ATTRIBUTE_CHANGE_EVENTS = "sendAttributeChangeEvents";

	private static final String SEND_DELETE_EVENTS = "sendDeleteEvents";

	@Before
	public void before() {
		productUpdateHandler.setProductRepository(productRepository);
		productUpdateEventHandler.setEventHubService(eventHubService);
		productUpdateHandler.setProductUpdateEventHandler(productUpdateEventHandler);
		productUpcDeleteEventHandler.setEventHubService(eventHubService);
		productUpdateHandler.setProductUpcDeleteEventHandler(productUpcDeleteEventHandler);
		setField(productUpdateHandler, SEND_EVENTS_FLAG, true);
		setField(productUpdateEventHandler, SEND_STATUS_CHANGE_EVENTS_FLAG, true);
		setField(productUpdateEventHandler, SEND_ATTRIBUTE_CHANGE_EVENTS, true);
		setField(productUpcDeleteEventHandler, SEND_DELETE_EVENTS, true);
	}

	@Test
	public void testHandlerIfProductIsUpdatedInDbAndEventIsEmitted() throws Exception {
		setField(productUpdateEventHandler, BASE_URL, URL);
		productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

		verify(eventHubService, times(2)).sendEvent(anyObject(), eq(PRODUCT_CLOTHING_AND_HOME), eq(ChangeTypeEnums.UPDATE));
		verify(productRepository, times(1)).save(PRODUCT_UPDATED);
	}

	@Test
	public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
		setField(productUpdateEventHandler, BASE_URL, URL);
		productUpdateHandler.saveProduct(PRODUCT, PRODUCT);

		verify(eventHubService, never()).sendEvent(anyObject(), anyString(), anyObject());
		verify(productRepository, never()).save(PRODUCT_UPDATED);
	}

	@Test
	public void testHandlerIfProductUpcIsRemovedAndEventIsEmitted() throws Exception {
		setField(productUpcDeleteEventHandler, BASE_URL, URL);
		productUpdateHandler.saveProduct(PRODUCT_UPC_REMOVED, PRODUCT_UPDATED);

		verify(eventHubService, times(1)).sendEvent(anyObject(), eq(PRODUCT_UPC_DELETE_EVENT), eq(ChangeTypeEnums.UPDATE));
		verify(productRepository, times(1)).save(PRODUCT_UPC_REMOVED);
	}

}
