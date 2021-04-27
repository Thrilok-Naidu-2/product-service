package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.enums.ProductEnums;
import com.marksandspencer.extractor.domain.event.ProductEvent;
import com.marksandspencer.extractor.domain.kafka.Description;
import com.marksandspencer.extractor.domain.kafka.Product;
import com.marksandspencer.extractor.domain.kafka.RawProductEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final KafkaMessageSender kafkaMessageSender;

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/products/v1";

    private static final String SUBJECT = "/api/products/v1/id/";


    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.product.all";

    @Autowired
    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final RawProductEvent rawProductEvent) {

        Product product = rawProductEvent.getFullDocument();

        if (product.getAssortmentListType().equals(ProductEnums.AssortmentListType.FOODS)) {

            final ProductEvent productEvent = buildEvent(rawProductEvent);
            try {
                kafkaMessageSender.sendMessage(productEvent);
            } catch (Exception e) {
                logger.error("Error occurred while sending Product Event", productEvent.toString());
            }
        } else {
            logger.info("Not generating event as it is not a foods product");

        }

    }

    public ProductEvent buildEvent(RawProductEvent rawProductEvent) {
        ProductEvent productEvent = new ProductEvent();
        RawProductEvent.DocumentKey documentKey = rawProductEvent.getDocumentKey();

        if (documentKey != null) {
            String articleId = documentKey.getId();
            productEvent.setSubject(SUBJECT + articleId);
        }
        productEvent.setDatacontenttype(CONTENT_TYPE);
        productEvent.setSource(SOURCE);
        productEvent.setSpecversion(SPEC_VERSION);
        RawProductEvent.IdData idData = rawProductEvent.getId();
        String id = idData.getData();
        productEvent.setId(id);
        productEvent.setType(TYPE);
        RawProductEvent.ClusterTime clusterTime = rawProductEvent.getClusterTime();
        Instant time = Instant.ofEpochMilli(clusterTime.getClusterTimeStamp().getT() * 1000);
        productEvent.setTime(time);
        com.marksandspencer.extractor.domain.event.Product fullProduct = mapProduct(rawProductEvent, productEvent);

        productEvent.setData(fullProduct);

        return productEvent;
    }

    private com.marksandspencer.extractor.domain.event.Product mapProduct(final RawProductEvent rawProductEvent, final ProductEvent productEvent) {
        Product product = rawProductEvent.getFullDocument();
        productEvent.setIdoc(product.getSourceTransactionId());
        com.marksandspencer.extractor.domain.event.Product fullProduct = new com.marksandspencer.extractor.domain.event.Product();
        fullProduct.setProductId(product.getId());
        fullProduct.setParentProductId(product.getParentProductId());
        fullProduct.setLegacyProductId(product.getLegacyProductId());
        long lastUpdatedSource = product.getLastUpdatedSource();
        if (lastUpdatedSource != 0L ) {
            Instant lastUpdatedSourceInstant = Instant.ofEpochMilli(product.getLastUpdatedSource());
            fullProduct.setLastUpdatedSource(lastUpdatedSourceInstant);
        }
        fullProduct.setProductCategory(product.getProductCategory());
        fullProduct.setProductType(product.getProductType());
        fullProduct.setMerchandiseCat(product.getMerchandiseCat());
        fullProduct.setBarcodes(product.getBarcodes());
        fullProduct.setStatus(product.getStatus());
        fullProduct.setFreshChilled(product.getFreshChilled());
        fullProduct.setBrandId(product.getBrandId());
        fullProduct.setBrandDesc(product.getBrandDesc());
        fullProduct.setAssortmentListType(product.getAssortmentListType());
        fullProduct.setStrokeNumber(product.getStrokeNumber());
        fullProduct.setHierarchyLevel8(product.getHierarchyLevel8());
        fullProduct.setColourCode(product.getColourCode());
        fullProduct.setBarcodeIndicator(product.isBarcodeIndicator());
        fullProduct.setColourDesc(product.getColourDesc());
        fullProduct.setCustoms(product.getCustoms());
        List<Description> descriptionList = product.getProductDescriptions();
        List<com.marksandspencer.extractor.domain.event.Description> descriptionsTargetList = new ArrayList<>();
        for (Description description : descriptionList) {
            com.marksandspencer.extractor.domain.event.Description descriptionTarget = new com.marksandspencer.extractor.domain.event.Description();
            descriptionTarget.setType(description.getTextDescType());
            descriptionTarget.setLanguage(description.getTextLanguage());
            descriptionTarget.setDescription(description.getTextDesc());
            descriptionsTargetList.add(descriptionTarget);
        }

        fullProduct.setProductDescriptions(descriptionsTargetList);
        fullProduct.setConsumerInformation(product.getConsumerInformation());
        fullProduct.setProductRestrictions(product.getProductRestrictions());
        fullProduct.setSize(product.getSize());
        fullProduct.setLegacySize(product.getLegacySize());
        fullProduct.setColours(product.getColours());
        //TODO
        fullProduct.setSeason(product.getSeason());
        fullProduct.setEcomExclusive(product.isEcomExclusive());
        fullProduct.setProductLife(product.getProductLife());
        fullProduct.setBaseTradeItemFormat(product.getBaseTradeItemFormat());
        fullProduct.setDemandPlanning(product.getDemandPlanning());
        fullProduct.setVersion(product.getVersion());
        fullProduct.setGroups(product.getGroups());
        fullProduct.setTax(product.getTax());
        fullProduct.setStrokeDesc(product.getStrokeDesc());
        fullProduct.setStoreDisplaySales(product.getStoreDisplaySales());
        long suspendedDate  = product.getSuspendedDate();
        if (suspendedDate != 0L ) {
            LocalDate suspendedLocalDate = Instant.ofEpochMilli(product.getSuspendedDate()).atZone(ZoneOffset.UTC).toLocalDate();
            fullProduct.setSuspendedDate(suspendedLocalDate);
        }
        fullProduct.setSuppliers(product.getSuppliers());
        fullProduct.setPack(product.getPack());
        fullProduct.setProperties(product.getProperties());
        fullProduct.setHierarchies(product.getHierarchies());
        fullProduct.setBoms(product.getBoms());
        fullProduct.setProductHierarchies(product.getProductHierarchies());
        return fullProduct;
    }


}
