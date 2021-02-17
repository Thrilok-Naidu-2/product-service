package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.factory.events.EventHistoryFactory;
import com.marksandspencer.extractor.handler.event.ProductDeleteEventHandler;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.EventHistory;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.service.KafkaEventIntegrityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.codehaus.groovy.runtime.InvokerHelper.asList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

	private final I0016DeletionParser i0016DeletionParser = mock(I0016DeletionParser.class);

	private final KafkaEventHubService kafkaEventHubService = mock(KafkaEventHubService.class);

	private final KafkaEventIntegrityService eventIntegrityService = mock(KafkaEventIntegrityService.class);

	private final ProductDeletionHandler productDeletionHandler = new ProductDeletionHandler();

	private final ProductDeleteEventHandler productDeleteEventHandler = new ProductDeleteEventHandler();

	private static final String SEND_EVENTS_FLAG = "sendEvents";

	private static final String SEND_DELETE_EVENTS = "sendDeleteEvents";

	private static final EventHistory EVENT_HISTORY = EventHistoryFactory.buildEventHistory();

	List<Product> existingProducts = new ArrayList<>();

	@BeforeEach
	public void before() {
		productDeletionHandler.setProductRepository(productRepository);
		productDeletionHandler.setProductDeletedRepository(productDeletedRepository);
		productDeletionHandler.setProductDeleteEventHandler(productDeleteEventHandler);
		productDeletionHandler.setI0016DeletionParser(i0016DeletionParser);
		productDeleteEventHandler.setKafkaEventHubService(kafkaEventHubService);
		productDeleteEventHandler.setEventIntegrityService(eventIntegrityService);
		setField(productDeletionHandler, SEND_EVENTS_FLAG, true);
		setField(productDeleteEventHandler, SEND_DELETE_EVENTS, true);
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
	}

	@Test
	public void testHandlerIfProductWithDeletedStatusIsProcessed() throws Exception {
		setBaseUrl();
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(PRODUCT_UPC_DELETED));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(new ArrayList<>()));
		eventsAreValid(true);

		existingProducts.add(PRODUCT);

		productDeletionHandler.processMessage(new I0016Message(), existingProducts);

		verify(kafkaEventHubService, times(1)).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
		verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, times(1)).save(any(ProductDeleted.class));
		verify(productRepository, times(1)).deleteById(PRODUCT.getProductId());
	}

	@Test
	public void testHandlerIfEventIsInvalid() throws Exception {
		setBaseUrl();
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(PRODUCT_UPC_DELETED));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(new ArrayList<>()));
		eventsAreValid(false);

		existingProducts.add(PRODUCT);

		productDeletionHandler.processMessage(new I0016Message(), existingProducts);

		verify(kafkaEventHubService, never()).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
	}

	@Test
	public void testHandlerIfProductWithDeletedStatusIsProcessedWithoutExistingProduct() throws Exception {
		setBaseUrl();
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(null);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(PRODUCT_UPC_DELETED));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(new ArrayList<>()));
		eventsAreValid(true);

		productDeletionHandler.processMessage(new I0016Message(), existingProducts);

		verify(kafkaEventHubService, times(1)).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
		verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, times(1)).save(any(ProductDeleted.class));
		verify(productRepository, times(1)).deleteById(PRODUCT.getProductId());
	}

	@Test
	public void testHandlerIfProductWithUpcRemovedIsProcessed() throws Exception {
		setBaseUrl();
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(new ArrayList<>()));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(PRODUCT_UPC_REMOVED));
		eventsAreValid(true);

		existingProducts.add(PRODUCT);

		productDeletionHandler.processMessage(new I0016Message(), existingProducts);
		verify(kafkaEventHubService, times(1)).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_UPC_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
		verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, never()).save(any(ProductDeleted.class));
		verify(productRepository, never()).deleteById(PRODUCT.getProductId());
	}

	@Test
	public void testHandlerIfProductWithoutUpcShouldBeProcessed() throws Exception {
		setBaseUrl();
		when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT_UPC_REMOVED);
		when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(asList(new ArrayList<>()));
		when(i0016DeletionParser.parseMessageForUpcRemovedProducts(any())).thenReturn(asList(PRODUCT_UPC_REMOVED));
		eventsAreValid(true);

		existingProducts.add(PRODUCT_UPC_REMOVED);

		productDeletionHandler.processMessage(new I0016Message(), existingProducts);
		verify(kafkaEventHubService, never()).sendEvent(any(EventMetaData.class), eq(EventEnums.PRODUCT_UPC_DELETE_EVENT.value()), eq(ChangeTypeEnums.DELETE));
		verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
		verify(productDeletedRepository, never()).save(any(ProductDeleted.class));
		verify(productRepository, never()).deleteById(PRODUCT.getProductId());
	}

	private void setBaseUrl() throws Exception {
		setField(productDeleteEventHandler, BASE_URL, URL);
	}

	private void eventsAreValid(final boolean areEventsValid) {
		when(eventIntegrityService.getEventHistory(any())).thenReturn(EVENT_HISTORY);
		when(eventIntegrityService.isEventToSend(any(), any(), any())).thenReturn(areEventsValid);
	}
}
