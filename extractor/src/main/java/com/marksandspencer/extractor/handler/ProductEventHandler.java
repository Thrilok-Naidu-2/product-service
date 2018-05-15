package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import com.marksandspencer.extractor.domain.event.EventMetaData;
import com.marksandspencer.extractor.domain.event.ProductUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.common.service.EventHubService;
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

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class ProductEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String pathToResource = "/api/products/";

    private static final String pathToProduct = "id/";

    private static final String version = "v1/";

    private static final String EVENT_SCHEMA_VERSION = "1.0";

    private static final List<String> EVENT_CHANGE_ATTRIBUTES = Arrays.asList("STATUS");

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    @Autowired
    private EventHubService eventHubService;

    public void process(final Product product, final Product existingProduct) {
        // TODO - only emit event if the buildupdate event returns something
        /*if (shouldSendStatusChangedEvent(product, existingProduct)) {
            emitUpdateEvent(buildUpdateEvent(product, existingProduct));
        }*/
        Map changedAttributes = getChangedAttributes(product, existingProduct);
        if (!changedAttributes.isEmpty()){
            emitUpdateEvent(buildUpdateEventNew(product, changedAttributes));
        }
    }

    private boolean shouldSendStatusChangedEvent(Product product, Product existingProduct) {
        //TODO - build up a map of any attribute that has changed that should trigger an event
        return existingProduct != null && isSapStatusChanged(product, existingProduct);
    }

    private boolean isSapStatusChanged(Product newProduct, Product existingProduct) {
        // TODO - can we move this logic out to a Rules Engine ?
        return existingProduct.getStatus().equals("04") && newProduct.getStatus().equals("05");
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

    protected ProductUpdateEvent buildUpdateEvent(final Product product , final Product existingProduct) {
        UUID eventId = UUID.randomUUID();

        final ProductUpdateEvent event = new ProductUpdateEvent();

        //TODO - call common utility method to create common event attributes
        event.setEventId(eventId.toString());
        event.setEventTime(generateEventTime());
        event.setEventType(UPDATE_EVENT_TYPE);
        event.setVersion(EVENT_SCHEMA_VERSION);

        //final EventMetaData eventMetaData = new EventMetaData();
        //eventMetaData.setEventMessage(UPDATE_EVENT_MESSAGE);
        //eventMetaData.setProductId(product.getProductId());
        final Map changedAttributes = new HashMap();

        final Diff diff = findDelta(product, existingProduct);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                // TODO - check that the changed property name is one that will trigger an event
                if (EVENT_CHANGE_ATTRIBUTES.contains(valueChange.getPropertyName())) {
                    changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
                }
            }
        }
        return event;
    }

    protected EventMetaData buildUpdateEventNew(Product product, Map changedAttributes) {
        UUID eventId = UUID.randomUUID();


        //TODO - if changed attributes then create the ProductUpdateEvent - which now must become a more generic EventMetaData object from eventhub-framework

        EventMetaData eventMetaData = new EventMetaData();

        EventTrigger eventTrigger = new EventTrigger();


        eventMetaData.setChangedAttributes(changedAttributes);
        eventMetaData.setProductId(product.getProductId());

        return eventMetaData;

    }



    private String generateEventTime() {
        final long timeinMillis = System.currentTimeMillis();
        return Long.toString(timeinMillis);
    }

    private String generateEventHash(final Map changedAttributes) {
        return Integer.toHexString(changedAttributes.hashCode() % Integer.MAX_VALUE);

    }

    protected void emitUpdateEvent(final ProductUpdateEvent event) {

        final ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {


            final ObjectNode objectNode = mapper.createObjectNode();
            objectNode.set("event" , new POJONode(event));

            final String eventString = mapper.writeValueAsString(objectNode);

            eventHubService.sendEvent(eventString);


        } catch (Exception e) {
            logger.error("Error Thrown in Event Hub " + e.getMessage());
        }

    }



    protected void emitUpdateEventNew(final EventMetaData eventMetaData) {

        try {
            eventHubService.sendEventNew(eventMetaData);

        } catch (Exception e) {
            logger.error("Error Thrown in Event Hub " + e.getMessage());
        }

    }

    private Map<String, String> getChangedAttributes(Product product, Product existingProduct) {
        final Map changedAttributes = new HashMap();
        final Diff diff = findDelta(product, existingProduct);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                // TODO - check that the changed property name is one that will trigger an event
                if(EVENT_CHANGE_ATTRIBUTES.contains(valueChange.getPropertyName())) {
                    changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
                }
            }
        }
        return changedAttributes;
    }


    private String generateUri(final Product product) {
        final String apiKey = baseUrl + pathToResource + version + pathToProduct + product.getProductId();
        return apiKey;
    }


    public EventHubService getEventHubService() {
        return eventHubService;
    }

    public void setEventHubService(EventHubService eventHubService) {
        this.eventHubService = eventHubService;
    }



}
