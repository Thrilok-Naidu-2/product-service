package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.factory.events.EventHistoryFactory;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.kafkaeventhub.domain.enums.ChangeTypeEnums;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.domain.event.EventMetaData;
import com.marksandspencer.kafkaeventhub.domain.eventintegrity.EventHistory;
import com.marksandspencer.kafkaeventhub.handler.KafkaEventHubService;
import com.marksandspencer.kafkaeventhub.kafka.KafkaCloudEventSender;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import com.marksandspencer.kafkaeventhub.service.KafkaEventIntegrityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductUpdateHandlerTest {

	private static final String EVENT_TRIGGER_ATTRIBUTES = "eventTriggerAttributes";

	private static final List<String> EVENT_TRIGGER_VALUES;

	private static final String URL = "product-service.dev.platform.mnscorp.net";

	private static final Product PRODUCT = ProductFactory.getProduct_001();

	private static final ProductDeleted EXISTING_DELETED_PRODUCT = ProductFactory.getDefaultProductDeleted();

	private static final Product PRODUCT_OUTDATED = ProductFactory.getDefaultProductOutDated();

	private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

	private static final Product PRODUCT_TO_DELETE = ProductFactory.getProductToDelete();

	private final ProductRepository productRepository = mock(ProductRepository.class);

	private final ProductDeletedRepository productDeletedRepository = mock(ProductDeletedRepository.class);

	private final KafkaEventHubService kafkaEventHubService = mock(KafkaEventHubService.class);

	private final KafkaEventIntegrityService eventIntegrityService = mock(KafkaEventIntegrityService.class);

	private final KafkaCloudEventService kafkaCloudEventService = mock(KafkaCloudEventService.class);

	private final KafkaCloudEventSender kafkaCloudEventSender = mock(KafkaCloudEventSender.class);

	private final ProductUpdateEventHandler productUpdateEventHandler = new ProductUpdateEventHandler(URL, eventIntegrityService, kafkaEventHubService, kafkaCloudEventService, kafkaCloudEventSender);


	private final I0016UpdateParser i0016UpdateParser = mock(I0016UpdateParser.class);

	private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

	private static final String PRODUCT_CLOTHING_AND_HOME = "ProductClothingAndHome";

	private static final String SEND_EVENTS_FLAG = "sendEvents";

	private static final String SEND_KAFKA_EVENTS_FLAG = "sendKafkaEvents";

	private static final String SEND_STATUS_CHANGE_EVENTS_FLAG = "sendStatusChangeEvents";

	private static final String SEND_ATTRIBUTE_CHANGE_EVENTS = "sendAttributeChangeEvents";

	private static final EventHistory EVENT_HISTORY = EventHistoryFactory.buildEventHistory();

	static {
		EVENT_TRIGGER_VALUES = new ArrayList<String>(1);
		EVENT_TRIGGER_VALUES.add("status");
	}

	@BeforeEach
	public void before() {
		productUpdateHandler.setProductRepository(productRepository);
		productUpdateHandler.setProductDeletedRepository(productDeletedRepository);
		productUpdateHandler.setProductUpdateEventHandler(productUpdateEventHandler);
		productUpdateHandler.setI0016UpdateParser(i0016UpdateParser);
		setField(productUpdateHandler, SEND_EVENTS_FLAG, true);
		setField(productUpdateEventHandler, SEND_STATUS_CHANGE_EVENTS_FLAG, true);
		setField(productUpdateEventHandler, SEND_ATTRIBUTE_CHANGE_EVENTS, true);
	}

	@Test
	public void testHandlerIfProductIsUpdatedInDbAndEventIsEmitted() throws Exception {
		setField(productUpdateEventHandler, EVENT_TRIGGER_ATTRIBUTES, EVENT_TRIGGER_VALUES);
		eventsAreValid(true);
		productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

		verify(kafkaEventHubService, times(1)).sendEvent(any(EventMetaData.class), eq(PRODUCT_CLOTHING_AND_HOME), eq(ChangeTypeEnums.UPDATE));
		verify(kafkaCloudEventService, times(1)).emitCloudEvent(any(CloudEvent.class), anyBoolean());
		verify(productRepository, times(1)).save(PRODUCT_UPDATED);
	}

	@Test
	public void testHandlerIfEventIsInvalid() throws Exception {
		setField(productUpdateEventHandler, EVENT_TRIGGER_ATTRIBUTES, EVENT_TRIGGER_VALUES);
		eventsAreValid(false);
		productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

		verify(kafkaEventHubService, never()).sendEvent(any(EventMetaData.class), anyString(), any());
	}

	@Test
	public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
		eventsAreValid(true);
		productUpdateHandler.saveProduct(PRODUCT, PRODUCT);

		verify(kafkaEventHubService, never()).sendEvent(any(EventMetaData.class), anyString(), any());
		verify(productRepository, never()).save(PRODUCT_UPDATED);
	}

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreInsertedInitially() throws Exception {
        eventsAreValid(true);
        productUpdateHandler.saveProduct(PRODUCT, null);

        verify(kafkaEventHubService, never()).sendEvent(any(EventMetaData.class), anyString(), any());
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
	public void testHandlerIfProductIsUpdatedBeforeDelete() throws Exception {
		when(productDeletedRepository.findByProductId(PRODUCT_TO_DELETE.getProductId())).thenReturn(null);
		when(productRepository.findByProductId(PRODUCT_TO_DELETE.getProductId())).thenReturn(PRODUCT);
		eventsAreValid(true);
		setField(productUpdateEventHandler, EVENT_TRIGGER_ATTRIBUTES, EVENT_TRIGGER_VALUES);

		productUpdateHandler.processProduct(PRODUCT_TO_DELETE);

		verify(productDeletedRepository , times(1)).findByProductId(PRODUCT_TO_DELETE.getProductId());
		verify(productRepository , times(1)).findByProductId(PRODUCT_TO_DELETE.getProductId());
		verify(productRepository , times(1)).save(PRODUCT_TO_DELETE);
		verify(kafkaEventHubService, times(1)).sendEvent(any(EventMetaData.class), eq(PRODUCT_CLOTHING_AND_HOME), eq(ChangeTypeEnums.UPDATE));
	}

	private void eventsAreValid(final boolean areEventsValid) {
		when(eventIntegrityService.getEventHistory(any())).thenReturn(EVENT_HISTORY);
		when(eventIntegrityService.isEventToSend(any(), any(), any())).thenReturn(areEventsValid);
	}

}