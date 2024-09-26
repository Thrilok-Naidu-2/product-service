package com.marksandspencer.extractor.referencedata.update;


import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.validate.ColoursChangeValidator;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static com.marksandspencer.extractor.factory.ColourReferenceDataEventFactory.getAddedColourReferenceDataEvent;
import static com.marksandspencer.extractor.factory.ColourReferenceDataEventFactory.getChangedColourReferenceDataEvent;
import static com.marksandspencer.extractor.factory.ColourReferenceDataEventFactory.getRemovedColourReferenceDataEvent;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ColoursUpdateAcceptanceTest extends AbstractReferenceDataUpdateAcceptanceTest<ColourGroup> {

    private static final String I0022_COLOUR_DEFAULT = "referencedata/update/colour/messages/I0022-colour-default.xml";

    private static final String I0022_COLOUR_CHANGED_DESCRIPTION = "referencedata/update/colour/messages/I0022-colour-changed-description.xml";

    private static final String I0022_COLOUR_REMOVED_COLOURS = "referencedata/update/colour/messages/I0022-colour-removed-colours.xml";

    private static final String RESULT_COLOUR_DEFAULT = "referencedata/update/colour/results/result-colour-default.json";

    private static final String RESULT_COLOUR_CHANGED_DESCRIPTION = "referencedata/update/colour/results/result-colour-changed-description.json";

    private static final String RESULT_COLOUR_REMOVED_COLOURS = "referencedata/update/colour/results/result-colour-removed-colours.json";

    private static final String I0016_PRODUCT_1_COLOUR_1 = "referencedata/update/colour/messages/I0016-product-1-colour-1.xml";

    private static final String I0016_PRODUCT_2_COLOUR_1 = "referencedata/update/colour/messages/I0016-product-2-colour-1.xml";

    private static final String I0016_PRODUCT_3_COLOUR_2 = "referencedata/update/colour/messages/I0016-product-3-colour-2.xml";

    private static final String I0016_PRODUCT_4_COLOUR_3 = "referencedata/update/colour/messages/I0016-product-4-colour-3.xml";

    private static final String COLOURS_ADDED_DELTA_EVENT = "referencedata/event/colours-added-delta-event.json";

    private static final String COLOURS_CHANGED_DELTA_EVENT = "referencedata/event/colours-changed-delta-event.json";

    private static final String COLOURS_REMOVED_DELTA_EVENT = "referencedata/event/colours-removed-delta-event.json";

    private static final String PRODUCT_1_ID = "000000021200086001";

    private static final String PRODUCT_2_ID = "000000021200086002";

    private static final String PRODUCT_3_ID = "000000021200086003";

    private static final String PRODUCT_4_ID = "000000021200086004";

    private static final String COLOUR_1_CODE = "G3";

    private static final String COLOUR_2_CODE = "JG";

    private static final String COLOUR_3_CODE = "UP";

    private static final String DEFAULT_COLOUR_1_DESCRIPTION = "DARK LILAC";

    private static final String DEFAULT_COLOUR_2_DESCRIPTION = "DARK AQUA";

    private static final String DEFAULT_COLOUR_3_DESCRIPTION = "DARK KINGFISHER";

    private static final String CHANGED_COLOUR_1_DESCRIPTION = "DARK LILAC 2";

    private static final String CHANGED_COLOUR_2_DESCRIPTION = "DARK AQUA 2";

    private static final String COLOUR_REFERENCE_DATA_DELTA_CONSUMER_GROUP = "colour_reference_data_delta_consumer_group_";

    private static final int LOW_DELTA_MAX_CHANGE_PERCENTAGE = 15;

    private static final int HIGH_DELTA_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

    private static final int HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

    private static final int LOW_PRODUCT_MAX_CHANGE_PERCENTAGE = 20;

    @Autowired
    private ColourRepository colourRepository;

    @Autowired
    private ColoursChangeValidator coloursChangeValidator;

    @Autowired
    private ColourCache colourCache;

    @Override
    protected MongoRepository<ColourGroup, String> getReferenceDataRepository() {
        return colourRepository;
    }

    @Override
    protected Class<ColourGroup[]> getReferenceDataArrayClass() {
        return ColourGroup[].class;
    }

    @Override
    protected ReferenceDataCache getCache() {
        return colourCache;
    }

    @Test
    public void bulkUpdateShouldNotTakeEffectForFirstReferenceDataMessage() throws Exception {

        //Sending products when there is no reference data in db
        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        //Product colours should be NotDefined for all products
        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, STRING_NOT_DEFINED);

        //Sending default reference data values as first message
        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        //Product colours still should be NotDefined for all products, because bulk update does not take effect if the collection was empty
        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, STRING_NOT_DEFINED);
    }

    @Test
    public void shouldSetUptodateColoursForProductMessages() throws Exception {

        bulkUpdateShouldNotTakeEffectForFirstReferenceDataMessage();

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductColoursForAddedReferenceData() throws Exception {

        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_REMOVED_COLOURS);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductColoursForRemovedReferenceData() throws Exception {

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_REMOVED_COLOURS);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductColoursForChangedReferenceData() throws Exception {

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendAndAssertColourMessage(I0022_COLOUR_CHANGED_DESCRIPTION, RESULT_COLOUR_CHANGED_DESCRIPTION);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, CHANGED_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, CHANGED_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, CHANGED_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);
    }

    @Test
    public void shouldSendColoursDeltaEventForAddedReferenceData() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_REMOVED_COLOURS);
        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
        assertColoursReferenceDataDeltaEvent(getAddedColourReferenceDataEvent(), referenceDataDeltaEvent);
    }

    @Test
    public void shouldSendColoursDeltaEventForRemovedReferenceData() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);
        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_REMOVED_COLOURS);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
        assertColoursReferenceDataDeltaEvent(getRemovedColourReferenceDataEvent(), referenceDataDeltaEvent);
    }

    @Test
    public void shouldNotSendColoursDeltaEventForAddedRefDataDeltaExceedingThreshold() throws Exception {
        coloursChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_REMOVED_COLOURS);
        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_REMOVED_COLOURS);

        pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);

        coloursChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    @Test
    public void shouldNotSendColoursDeltaEventForRemovedRefDataDeltaExceedingThreshold() throws Exception {
        coloursChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);
        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_DEFAULT);

        pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);

        coloursChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    @Test
    public void shouldNotUpdateProductsIfProductChangeIsGreaterThanMaxProductChange() throws Exception {
        coloursChangeValidator.setMaxProductChangePercentage(LOW_PRODUCT_MAX_CHANGE_PERCENTAGE);

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendAndAssertColourMessage(I0022_COLOUR_CHANGED_DESCRIPTION, RESULT_COLOUR_DEFAULT);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        coloursChangeValidator.setMaxProductChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE);

    }

    @Test
    public void shouldUpdateProductsIfProductChangeIsLessThanMaxProductChange() throws Exception {

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendAndAssertColourMessage(I0022_COLOUR_CHANGED_DESCRIPTION, RESULT_COLOUR_CHANGED_DESCRIPTION);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, CHANGED_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, CHANGED_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, CHANGED_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

    }

    @Test
    public void shouldSendColoursDeltaEventForChangedReferenceData()throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);
        sendAndAssertColourMessage(I0022_COLOUR_CHANGED_DESCRIPTION, RESULT_COLOUR_CHANGED_DESCRIPTION);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
        assertColoursReferenceDataDeltaEvent(getChangedColourReferenceDataEvent(), referenceDataDeltaEvent);
    }

    @Test
    public void shouldNotSendColoursDeltaEventForFirstReferenceDataMessage() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);
    }

    @Test
    public void shouldUpdateProductColoursForAddedColourReferenceDataDeltaFromEvent() throws Exception {

        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_REMOVED_COLOURS);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendRefDataDeltaEventMessage(COLOURS_ADDED_DELTA_EVENT);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductColoursForChangedColourReferenceDataDeltaFromEvent() throws Exception {

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendRefDataDeltaEventMessage(COLOURS_CHANGED_DELTA_EVENT);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, CHANGED_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, CHANGED_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, CHANGED_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductColoursForRemovedColourReferenceDataDeltaFromEvent() throws Exception {

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, DEFAULT_COLOUR_1_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, DEFAULT_COLOUR_2_DESCRIPTION);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);

        sendRefDataDeltaEventMessage(COLOURS_REMOVED_DELTA_EVENT);

        assertColourDescriptionForProduct(PRODUCT_1_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_2_ID, COLOUR_1_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_3_ID, COLOUR_2_CODE, STRING_NOT_DEFINED);
        assertColourDescriptionForProduct(PRODUCT_4_ID, COLOUR_3_CODE, DEFAULT_COLOUR_3_DESCRIPTION);
    }

    /**
     * Test to make sure WARN level log is there when Colours Reference data delta exceeded the threshold percentage.
     * Using this log, we are alerting SAP and POS team
     */
    @Test
    public void shouldLogColoursDeltaEventForAddedRefDataDeltaExceedingThreshold() throws Exception {
        final ListAppender<ILoggingEvent> listAppender = startAppender();

        coloursChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertColourMessage(I0022_COLOUR_REMOVED_COLOURS, RESULT_COLOUR_REMOVED_COLOURS);
        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_REMOVED_COLOURS);

        List<ILoggingEvent> logsList = listAppender.list;

        assertTrue(logsList.stream().anyMatch(log ->
                log.getFormattedMessage().equals("Colour Reference data delta has exceeded the threshold percentage. Reference data update count: 2") && log.getLevel() == Level.WARN));

        //Resetting the MaxChangePercentage to larger value so that the other tests are unaffected
        coloursChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    /**
     * Test to make sure WARN level log is there when Colours Reference data delta exceeded
     *  the Product Change threshold percentage. Using this log, we are alerting SAP and POS team
     */
    @Test
    public void shouldLogIfProductChangeIsGreaterThanMaxProductChange() throws Exception {
        final ListAppender<ILoggingEvent> listAppender = startAppender();

        coloursChangeValidator.setMaxProductChangePercentage(LOW_PRODUCT_MAX_CHANGE_PERCENTAGE);

        sendAndAssertColourMessage(I0022_COLOUR_DEFAULT, RESULT_COLOUR_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_2_COLOUR_1);
        sendProductMessage(I0016_PRODUCT_3_COLOUR_2);
        sendProductMessage(I0016_PRODUCT_4_COLOUR_3);

        sendAndAssertColourMessage(I0022_COLOUR_CHANGED_DESCRIPTION, RESULT_COLOUR_DEFAULT);

        List<ILoggingEvent> logsList = listAppender.list;

        assertTrue(logsList.stream().anyMatch(log ->
                log.getFormattedMessage().equals("Colour Reference data bulk update of product has exceeded the threshold percentage. Product update count: 3") && log.getLevel() == Level.WARN));

        //Resetting the MaxChangePercentage to larger value so that the other tests are unaffected
        coloursChangeValidator.setMaxProductChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE);
    }

    private void assertColourDescriptionForProduct(String productId, String colourCode, String descriptionText) {
        Product defaultProduct = productRepository.findByProductId(productId);

        List<Colour> colours = defaultProduct.getColours();
        assertEquals(1, colours.size());

        Colour colour = colours.get(0);

        String code = colour.getCode();
        assertEquals(colourCode, code);

        ProductEnums.ColourChart chart = colour.getChart();
        assertEquals(ProductEnums.ColourChart.MANDS, chart);

        List<ColourDescription> descriptions = colour.getDescriptions();
        assertEquals(1, descriptions.size());

        ColourDescription colourDescription = descriptions.get(0);
        String colourDescriptionText = colourDescription.getDescription();
        assertEquals(descriptionText, colourDescriptionText);
    }

    private void sendAndAssertColourMessage(String colourMessageFile, String expectedColoursFile) throws Exception {
        sendAndAssertReferenceDataMessage(colourMessageFile, expectedColoursFile);
    }

    private void assertColoursReferenceDataDeltaEvent(ReferenceDataDeltaEvent expectedReferenceDataDeltaEvent, ReferenceDataDeltaEvent referenceDataDeltaEvent) {
        assertNotNull(referenceDataDeltaEvent.getEventId());
        assertEquals(expectedReferenceDataDeltaEvent.getEventName(), referenceDataDeltaEvent.getEventName());
        assertEquals(expectedReferenceDataDeltaEvent.getEventType(), referenceDataDeltaEvent.getEventType());
        assertNotNull(referenceDataDeltaEvent.getEventTime());
        assertReferenceDataDeltaValues((ColoursDelta) expectedReferenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta(), (ColoursDelta) referenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta());
    }

    private void assertReferenceDataDeltaValues(ColoursDelta expectedColoursDelta, ColoursDelta actualColoursDelta) {
        assertEquals(expectedColoursDelta.getColoursAdded(), actualColoursDelta.getColoursAdded());
        assertEquals(expectedColoursDelta.getColoursRemoved(), actualColoursDelta.getColoursRemoved());
        assertEquals(expectedColoursDelta.getColoursChanged(), actualColoursDelta.getColoursChanged());
    }

    private String getConsumerGroupName() {
        return COLOUR_REFERENCE_DATA_DELTA_CONSUMER_GROUP + RandomStringUtils.randomAlphanumeric(2).toLowerCase();
    }

    ListAppender<ILoggingEvent> startAppender() {
        Logger logger = (Logger) LoggerFactory.getLogger(ColoursChangeValidator.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);
        return listAppender;
    }
}

