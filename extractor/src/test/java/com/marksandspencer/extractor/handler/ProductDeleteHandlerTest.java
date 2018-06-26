package com.marksandspencer.extractor.handler;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.common.service.EventHubService;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.event.ProductDeleteEventHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductDeleteHandlerTest {

	private static final String BASE_URL = "baseUrl";

	private static final String URL = "product-service.dev.platform.mnscorp.net";

	private static final Product PRODUCT = ProductFactory.getProduct_001();

	private static final Product PRODUCT_UPC_REMOVED = ProductFactory.getProduct_001_UPC_Removed();

	private static final Product PRODUCT_UPC_DELETED = ProductFactory.getProduct_001_Deleted();

	private final ProductRepository productRepository = mock(ProductRepository.class);

	private final EventHubService eventHubService = mock(EventHubService.class);

	private final ProductDeletionHandler productDeletionHandler = new ProductDeletionHandler();

	private final ProductDeleteEventHandler productDeleteEventHandler = new ProductDeleteEventHandler();

	private static final String PRODUCT_UPC_DELETE_EVENT = "ProductUpcDeleted";

	private static final String PRODUCT_DELETE_EVENT = "ProductDeleted";

	private static final String SEND_EVENTS_FLAG = "sendEvents";

	private static final String SEND_DELETE_EVENTS = "sendDeleteEvents";

	@Before
	public void before() {
		productDeletionHandler.setProductRepository(productRepository);
		productDeletionHandler.setProductDeleteEventHandler(productDeleteEventHandler);
		productDeleteEventHandler.setEventHubService(eventHubService);
		setField(productDeletionHandler, SEND_EVENTS_FLAG, true);
		setField(productDeleteEventHandler, SEND_DELETE_EVENTS, true);
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
	}

	@Test
	public void testHandlerIfProductUpcIsRemovedAndEventIsEmitted() throws Exception {
		setField(productDeleteEventHandler, BASE_URL, URL);
		productDeletionHandler.createDeleteEvent(PRODUCT_UPC_REMOVED, PRODUCT_UPC_DELETE_EVENT);

		verify(eventHubService, times(1)).sendEvent(anyObject(), eq(PRODUCT_UPC_DELETE_EVENT), eq(ChangeTypeEnums.DELETE));
	}

	@Test
	public void testHandlerIfProductDeletedAndEventIsEmitted() throws Exception {
		setField(productDeleteEventHandler, BASE_URL, URL);
		productDeletionHandler.createDeleteEvent(PRODUCT_UPC_DELETED, PRODUCT_DELETE_EVENT);

		verify(eventHubService, times(1)).sendEvent(anyObject(), eq(PRODUCT_DELETE_EVENT), eq(ChangeTypeEnums.DELETE));
	}
}
