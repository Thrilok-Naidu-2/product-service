package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import com.marksandspencer.extractor.domain.event.EventMetaData;
import com.marksandspencer.extractor.domain.event.ProductUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.location.service.EventHubService;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ProductEventHandler {
    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String pathToResource = "/api/products/";

    private static final String pathToProduct = "id/";

    private static final String version = "v1/";

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    @Autowired
    private EventHubService eventHubService;

    public void process(final Product product, final Product existingProduct) {
        if (shouldSendStatusChangedEvent(product, existingProduct)) {
            sendEvent(product, existingProduct);
        }
    }

    public void sendEvent(final Product product, final Product existingProduct) {
        final ProductUpdateEvent event = buildUpdateEvent(product, existingProduct);
        emitUpdateEvent(event);
    }

    private boolean shouldSendStatusChangedEvent(Product product, Product existingProduct) {
        return existingProduct != null; //&& isSapStatusChanged(product, existingProduct);
        // TODO - some logic here for the events that should be saved
        //TODO - check if status has changed from 04 to 05 and if it has send event to event hub

    }

    private boolean isSapStatusChanged(Product newProduct, Product existingProduct) {
        return existingProduct.getStatus().equals("04") && newProduct.getStatus().equals("05");
    }

    private void sendSapStatusChangeEvent() {
        System.out.println("************** sending a change Sap Status code Event to the event hub **************");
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

    private void emitUpdateEvent(final ProductUpdateEvent event) {

        final ObjectMapper mapper = new ObjectMapper();
        try {

            final ObjectNode objectNode = mapper.createObjectNode();
            objectNode.set("event" , new POJONode(event));

            final String eventString = mapper.writeValueAsString(objectNode);
            eventHubService.sendEvent(eventString);


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private String generateUri(final Product product) {
        final String apiKey = baseUrl + pathToResource + version + pathToProduct + product.getProductId();
        return apiKey;
    }


    public EventHubService getEventHubService() {
        return eventHubService;
    }

    //TODO - do injection throiugh constructor
    public void setEventHubService(final EventHubService eventHubService) {
        this.eventHubService = eventHubService;
    }


}
