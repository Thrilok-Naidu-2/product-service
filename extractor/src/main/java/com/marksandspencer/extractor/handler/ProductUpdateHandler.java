package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import com.marksandspencer.extractor.domain.event.EventMetaData;
import com.marksandspencer.extractor.domain.event.ProductUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.location.service.EventHubService;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ProductUpdateHandler {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private EventHubService eventHubService;


    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    public static final String pathToResource = "/api/products/";

    public static final String pathToProduct = "id/";

    public static final String version = "v1/";

    public void deleteProductsWithIds(final List<String> ids) {
        ids.stream().forEach(id -> productRepository.delete(id));
    }

    public void processMessageIfMoreRecentThanExisting(final Product product) {
        final Product existingProduct = productRepository.findByProductId(product.getProductId());
        if (productIsMoreRecentThanProduct(product, existingProduct)) {
            processMessage(product, existingProduct);
            logger.info("Product saved successfully");
        } else {
            logger.info("Product not most recent Ignoring");
        }
    }

    private boolean productIsMoreRecentThanProduct(final Product product, final Product comparisonProduct) {
        if (comparisonProduct == null) {
            return true;
        }
        final LocalDateTime productCreationTimestamp = product.getCreatedTimestamp();
        final LocalDateTime comparisonProductCreationTimestamp = comparisonProduct.getCreatedTimestamp();
        return comparisonProductCreationTimestamp == null || (productCreationTimestamp != null && productCreationTimestamp.isAfter(comparisonProductCreationTimestamp));
    }

    public void processMessage(final Product product, final Product existingProduct) {
        processProduct(product);
        processEvent(product, existingProduct);
    }

    private void processProduct(final Product product) {
        productRepository.save(product);
    }

    private void processEvent(final Product product, final Product existingProduct) {
        if (shouldSendEventForProduct(existingProduct)) {
            sendEvent(product, existingProduct);
        }
    }

    private void sendEvent(final Product product, final Product existingProduct) {
        final ProductUpdateEvent event = buildUpdateEvent(product, existingProduct);
        if (shouldSendEvent(event)) {
            emitUpdateEvent(event);
        }
    }

    private boolean shouldSendEventForProduct(final Product existingProduct) {
        return existingProduct != null;
    }

    private boolean shouldSendEvent(final ProductUpdateEvent event) {
        return event.getEventMetaData() != null
                && event.getEventMetaData().getChangedAttributes() != null
                && event.getEventMetaData().getChangedAttributes().size() > 0;
    }

    private Diff findDelta(final Product product, final Product existingProduct) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(existingProduct, product);
        return diff;
    }

    public ProductUpdateEvent buildUpdateEvent(final Product product , final Product existingProduct) {
        final ProductUpdateEvent event = new ProductUpdateEvent();
        event.setEventTime(generateEventTime());
        event.setEventType(UPDATE_EVENT_TYPE);

        final EventMetaData eventMetaData = new EventMetaData();
        eventMetaData.setEventMessage(UPDATE_EVENT_MESSAGE);
        eventMetaData.setProductId(product.getProductId());
        final Map changedAttributes = new HashMap();

        final Diff diff = findDelta(product, existingProduct);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
            }
        }

        eventMetaData.setChangedAttributes(changedAttributes);
        event.setUrl(generateUri(product));
        event.setEventHash(generateEventHash(changedAttributes));
        event.setEventMetaData(eventMetaData);
        return event;

    }

    private String generateEventTime() {
        final long timeinMillis = System.currentTimeMillis();
        return Long.toString(timeinMillis);
    }

    private String generateEventHash(final Map changedAttributes) {
        return Integer.toHexString(changedAttributes.hashCode() % Integer.MAX_VALUE);

    }

    public void emitUpdateEvent(final ProductUpdateEvent event) {

        final ObjectMapper mapper = new ObjectMapper();
        try {

            final ObjectNode objectNode = mapper.createObjectNode();
            objectNode.set("event" , new POJONode(event));

            final String eventString = mapper.writeValueAsString(objectNode);
//            eventHubService.sendEvent(eventString);


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private String generateUri(final Product product) {
        final String apiKey = baseUrl + pathToResource + version + pathToProduct + product.getProductId();
        return apiKey;
    }


    public ProductRepository getProductRepository() {
        return productRepository;
    }

    //TODO - do injection throiugh constructor
    public void setProductRepository(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public EventHubService getEventHubService() {
        return eventHubService;
    }

    //TODO - do injection throiugh constructor
    public void setEventHubService(final EventHubService eventHubService) {
        this.eventHubService = eventHubService;
    }



}

