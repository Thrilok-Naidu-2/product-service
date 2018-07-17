package com.marksandspencer.extractor.handler;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.common.service.EventHubService;
import com.marksandspencer.extractor.cache.ProductDeletedCache;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.event.ProductDeleteEventHandler;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;

import static org.codehaus.groovy.runtime.InvokerHelper.asList;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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

	private final ProductDeletedRepository productDeletedRepository = mock(ProductDeletedRepository.class);

	private final ProductDeletedCache productDeletedCache = mock(ProductDeletedCache.class);

	private final I0016DeletionParser i0016DeletionParser = mock(I0016DeletionParser.class);

	private final EventHubService eventHubService = mock(EventHubService.class);

	private final ProductDeletionHandler productDeletionHandler = new ProductDeletionHandler();

	private final ProductDeleteEventHandler productDeleteEventHandler = new ProductDeleteEventHandler();

	private static final String SEND_EVENTS_FLAG = "sendEvents";

	private static final String SEND_DELETE_EVENTS = "sendDeleteEvents";

	@Before
	public void before() {
		productDeletionHandler.setProductRepository(productRepository);
		productDeletionHandler.setProductDeletedRepository(productDeletedRepository);
		productDeletionHandler.setProductDeleteEventHandler(productDeleteEventHandler);
		productDeletionHandler.setI0016DeletionParser(i0016DeletionParser);
		productDeletionHandler.setProductDeletedCache(productDeletedCache);
		productDeleteEventHandler.setEventHubService(eventHubService);
		setField(productDeletionHandler, SEND_EVENTS_FLAG, true);
		setField(productDeleteEventHandler, SEND_DELETE_EVENTS, true);
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
	}

	@Test
	public void testHandlerIfProductUpcIsRemovedAndEventIsEmitted() throws Exception {
		setField(productDeleteEventHandler, BASE_URL, URL);
		when(productRepository.findByProductId(PRODUCT_UPC_REMOVED.getProductId())).thenReturn(PRODUCT);
		productDeletionHandler.sendDeleteEventForUPRemoved(PRODUCT_UPC_REMOVED, EventEnums.PRODUCT_UPC_DELETE_EVENT);

		verify(eventHubService, times(1)).sendEvent(anyObject(), eq(EventEnums.PRODUCT_UPC_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
	}

	@Test
	public void testHandlerIfProductUpcIsRemovedAndShouldNotEmitEvent() throws Exception {
		setField(productDeleteEventHandler, BASE_URL, URL);
		when(productRepository.findByProductId(PRODUCT_UPC_REMOVED.getProductId())).thenReturn(PRODUCT_UPC_REMOVED);
		productDeletionHandler.sendDeleteEventForUPRemoved(PRODUCT_UPC_REMOVED, EventEnums.PRODUCT_UPC_DELETE_EVENT);

		verify(eventHubService, never()).sendEvent(anyObject(), eq(EventEnums.PRODUCT_UPC_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
	}

	@Test
	public void testHandlerIfProductDeletedAndEventIsEmitted() throws Exception {
		setField(productDeleteEventHandler, BASE_URL, URL);
		productDeletionHandler.sendDeleteEvent(PRODUCT_UPC_DELETED, EventEnums.PRODUCT_DELETE_EVENT);

		verify(eventHubService, times(1)).sendEvent(anyObject(), eq(EventEnums.PRODUCT_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
	}

	@Test
	public void testHandlerIfProductWithDeletedStatusIsProcessed() throws Exception {

		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(PRODUCT_UPC_DELETED));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(new ArrayList<>()));

		productDeletionHandler.processMessage(new I0016Message());
		verify(productRepository, times(2)).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, times(1)).save(any(ProductDeleted.class));
		verify(productDeletedCache, times(1)).refresh();
		verify(productRepository, times(1)).delete(PRODUCT.getProductId());
	}

	@Test
	public void testHandlerIfProductWithUpcRemovedIsProcessed() throws Exception {

		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(new ArrayList<>()));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(PRODUCT_UPC_REMOVED));

		productDeletionHandler.processMessage(new I0016Message());
		verify(productRepository, times(2)).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, times(1)).save(any(ProductDeleted.class));
		verify(productDeletedCache, times(1)).refresh();
		verify(productRepository, times(1)).delete(PRODUCT.getProductId());
	}

	@Test
	public void testHandlerIfProductWithUpcShouldNotBeProcessed() throws Exception {

		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT_UPC_REMOVED);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(new ArrayList<>()));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(PRODUCT_UPC_REMOVED));

		productDeletionHandler.processMessage(new I0016Message());
		verify(productRepository, times(2)).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, never()).save(any(ProductDeleted.class));
		verify(productRepository, never()).delete(PRODUCT.getProductId());
	}

	@Test
	public void testHandlerIfProductWithUpcRemovedShouldNotBeProcessedWithNoExistingArticle() throws Exception {

		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(null);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(new ArrayList<>()));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(PRODUCT_UPC_REMOVED));

		productDeletionHandler.processMessage(new I0016Message());
		verify(productRepository, times(2)).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, never()).save(any(ProductDeleted.class));
		verify(productRepository, never()).delete(PRODUCT.getProductId());
	}
}
