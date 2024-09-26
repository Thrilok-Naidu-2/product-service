package com.marksandspencer.extractor.referencedata.update;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.validate.SecondarySizesChangeValidator;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static com.marksandspencer.extractor.factory.SecondarySizeReferenceDataEventFactory.getAddedSecondarySizeReferenceDataEvent;
import static com.marksandspencer.extractor.factory.SecondarySizeReferenceDataEventFactory.getChangedSecondarySizeReferenceDataEvent;
import static com.marksandspencer.extractor.factory.SecondarySizeReferenceDataEventFactory.getRemovedSecondarySizeReferenceDataEvent;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SecondarySizeUpdateAcceptanceTest extends AbstractReferenceDataUpdateAcceptanceTest<SecondarySizeCategory> {

    private static final String I0022_SECONDARY_SIZE_DEFAULT = "referencedata/update/size/secondary/messages/I022-secondary-size-default.xml";

    private static final String I0022_SECONDARY_SIZE_CHANGED_SIZES = "referencedata/update/size/secondary/messages/I022-secondary-size-changed-sizes.xml";

    private static final String I0022_SECONDARY_SIZE_REMOVED_SIZES = "referencedata/update/size/secondary/messages/I022-secondary-size-removed-sizes.xml";

    private static final String RESULT_SECONDARY_SIZE_DEFAULT = "referencedata/update/size/secondary/results/result-secondary-size-default.json";

    private static final String RESULT_SECONDARY_SIZE_CHANGED_SIZES = "referencedata/update/size/secondary/results/result-secondary-size-changed-sizes.json";

    private static final String RESULT_SECONDARY_SIZE_REMOVED_SIZES = "referencedata/update/size/secondary/results/result-secondary-size-removed-sizes.json";

    private static final String I0016_PRODUCT_1_SIZE_1 = "referencedata/update/size/common/messages/I0016-product-1-size-1.xml";

    private static final String I0016_PRODUCT_2_SIZE_1 = "referencedata/update/size/common/messages/I0016-product-2-size-1.xml";

    private static final String I0016_PRODUCT_3_SIZE_2 = "referencedata/update/size/common/messages/I0016-product-3-size-2.xml";

    private static final String I0016_PRODUCT_4_SIZE_3 = "referencedata/update/size/common/messages/I0016-product-4-size-3.xml";

    private static final String I0016_PRODUCT_5_SIZE_4 = "referencedata/update/size/common/messages/I0016-product-5-size-4.xml";

    private static final String SECONDARY_SIZES_ADDED_DELTA_EVENT = "referencedata/event/secondary-sizes-added-delta-event.json";

    private static final String SECONDARY_SIZES_CHANGED_DELTA_EVENT = "referencedata/event/secondary-sizes-changed-delta-event.json";

    private static final String SECONDARY_SIZES_REMOVED_DELTA_EVENT = "referencedata/event/secondary-sizes-removed-delta-event.json";

    private static final String PRODUCT_1_ID = "000000021200086001";

    private static final String PRODUCT_2_ID = "000000021200086002";

    private static final String PRODUCT_3_ID = "000000021200086003";

    private static final String PRODUCT_4_ID = "000000021200086004";

    private static final String PRODUCT_5_ID = "000000021200086005";

    private static final String DEFAULT_SIZE_1_DESCRIPTION = "1.25";

    private static final String DEFAULT_SIZE_2_DESCRIPTION = "1";

    private static final String DEFAULT_SIZE_3_DESCRIPTION = "1.5";

    private static final String DEFAULT_SIZE_4_DESCRIPTION = "5FT";

    private static final String CHANGED_SIZE_1_DESCRIPTION = "1.27";

    private static final String CHANGED_SIZE_2_DESCRIPTION = "11";

    private static final String CHANGED_SIZE_4_DESCRIPTION = "5FT2";

    private static final int DEFAULT_SIZE_1_POSITION = 102;

    private static final int DEFAULT_SIZE_2_POSITION = 101;

    private static final int DEFAULT_SIZE_3_POSITION = 103;

    private static final int DEFAULT_SIZE_4_POSITION = 103;

    private static final int CHANGED_SIZE_1_POSITION = 1022;

    private static final int CHANGED_SIZE_2_POSITION = 1011;

    private static final int CHANGED_SIZE_4_POSITION = 1032;

    private static final  String SECONDARY_SIZE_REFERENCE_DATA_DELTA_CONSUMER_GROUP = "secondary_size_reference_data_delta_consumer_group_";

    private static final int LOW_DELTA_MAX_CHANGE_PERCENTAGE = 15;

    private static final int HIGH_DELTA_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

    private static final int HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

    private static final int LOW_PRODUCT_MAX_CHANGE_PERCENTAGE = 5;

    @Autowired
    private SecondarySizeRepository secondarySizeRepository;

    @Autowired
    private SecondarySizesChangeValidator secondarySizesChangeValidator;

    @Autowired
    private SecondarySizeCache secondarySizeCache;

    @Override
    protected MongoRepository<SecondarySizeCategory, String> getReferenceDataRepository() {
        return secondarySizeRepository;
    }

    @Override
    protected Class<SecondarySizeCategory[]> getReferenceDataArrayClass() {
        return SecondarySizeCategory[].class;
    }

    @Override
    protected ReferenceDataCache getCache() {
        return secondarySizeCache;
    }

    @Test
    public void bulkUpdateShouldNotTakeEffectForFirstReferenceDataMessage() throws Exception {

        //Sending products when there is no reference data in db
        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        //Product secondary sizes should be null for all products
        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, null, null);

        //Sending default reference data values as first message
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        //Product escondary sizes still should be null for all products, because bulk update does not take effect if the collection was empty
        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, null, null);
    }

    @Test
    public void shouldSetUptodateSecondarySizesForProductMessages() throws Exception {

        bulkUpdateShouldNotTakeEffectForFirstReferenceDataMessage();

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductSecondarySizesForAddedReferenceData() throws Exception {

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_REMOVED_SIZES);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, null, null);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductSecondarySizesForRemovedReferenceData() throws Exception {

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_REMOVED_SIZES);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, null, null);
    }

    @Test
    public void shouldUpdateProductSecondarySizesForChangedReferenceData() throws Exception {
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_CHANGED_SIZES, RESULT_SECONDARY_SIZE_CHANGED_SIZES);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, CHANGED_SIZE_2_POSITION, CHANGED_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, CHANGED_SIZE_4_POSITION, CHANGED_SIZE_4_DESCRIPTION);
    }

    @Test
    public void shouldSendProductSecondarySizesDeltaEventsForAddedReferenceData() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_REMOVED_SIZES);
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
        assertSecondarySizesReferenceDataDeltaEvent(getAddedSecondarySizeReferenceDataEvent(), referenceDataDeltaEvent);
    }

    @Test
    public void shouldSendProductSecondarySizesDeltaEventsForRemovedReferenceData() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_REMOVED_SIZES);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
        assertSecondarySizesReferenceDataDeltaEvent(getRemovedSecondarySizeReferenceDataEvent(), referenceDataDeltaEvent);
    }

    @Test
    public void shouldNotSendProductSecondarySizesDeltaEventsForAddedRefDataDeltaExceedingThreshold() throws Exception {
        secondarySizesChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_REMOVED_SIZES);
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_REMOVED_SIZES);

        pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);

        secondarySizesChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    @Test
    public void shouldNotSendProductSecondarySizesDeltaEventsForRemovedRefDataDeltaExceedingThreshold() throws Exception {
        secondarySizesChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_DEFAULT);

        pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);

        secondarySizesChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    @Test
    public void shouldSendProductSecondarySizesDeltaEventsForChangedReferenceData() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_CHANGED_SIZES, RESULT_SECONDARY_SIZE_CHANGED_SIZES);

        ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
        assertSecondarySizesReferenceDataDeltaEvent(getChangedSecondarySizeReferenceDataEvent(), referenceDataDeltaEvent);
    }

    @Test
    public void shouldNotSendProductSecondarySizesDeltaEventForFirstReferenceDataMessage() throws Exception {

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);
    }

    @Test
    public void shouldUpdateProductSecondarySizesForAddedReferenceDataFromEvent() throws Exception {

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_REMOVED_SIZES);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, null, null);

        sendRefDataDeltaEventMessage(SECONDARY_SIZES_ADDED_DELTA_EVENT);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);
    }

    @Test
    public void shouldUpdateProductSecondarySizesForRemovedReferenceDataFromEvent() throws Exception {

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

        sendRefDataDeltaEventMessage(SECONDARY_SIZES_REMOVED_DELTA_EVENT);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, null, null);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, null, null);
    }

    @Test
    public void shouldUpdateProductSecondarySizesForChangedReferenceDataFromEvent() throws Exception {
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

        sendRefDataDeltaEventMessage(SECONDARY_SIZES_CHANGED_DELTA_EVENT);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, CHANGED_SIZE_2_POSITION, CHANGED_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, CHANGED_SIZE_4_POSITION, CHANGED_SIZE_4_DESCRIPTION);
    }

    @Test
    public void shouldNotUpdateIfProductChangeCountIsGreaterThanMaxProductChange() throws Exception {
        secondarySizesChangeValidator.setMaxProductChangePercentage(LOW_PRODUCT_MAX_CHANGE_PERCENTAGE);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_CHANGED_SIZES, RESULT_SECONDARY_SIZE_DEFAULT);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

        secondarySizesChangeValidator.setMaxProductChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE);
    }

    @Test
    public void shouldUpdateProductsIfProductChangeIsLessThanMaxProductChange() throws Exception {

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_CHANGED_SIZES, RESULT_SECONDARY_SIZE_CHANGED_SIZES);

        assertSecondarySizeValuesForProduct(PRODUCT_1_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_2_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_3_ID, CHANGED_SIZE_2_POSITION, CHANGED_SIZE_2_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
        assertSecondarySizeValuesForProduct(PRODUCT_5_ID, CHANGED_SIZE_4_POSITION, CHANGED_SIZE_4_DESCRIPTION);

    }

    /**
     * Test to make sure WARN level log is there when secondary Sizes Reference data delta exceeded the
     * threshold percentage. Using this log, we are alerting SAP and POS team
     */
    @Test
    public void shouldLogForAddedRefDataDeltaExceedingThreshold() throws Exception {
        final ListAppender<ILoggingEvent> listAppender = startAppender();

        secondarySizesChangeValidator.setMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE);

        final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
        createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_REMOVED_SIZES, RESULT_SECONDARY_SIZE_REMOVED_SIZES);
        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_REMOVED_SIZES);

        List<ILoggingEvent> logsList = listAppender.list;

        assertTrue(logsList.stream().anyMatch(log ->
                log.getFormattedMessage().equals("Secondary Sizes Reference data delta has exceeded the threshold percentage. Reference data update count: 3") && log.getLevel() == Level.WARN));

        //Resetting the MaxChangePercentage to larger value so that the other tests are unaffected
        secondarySizesChangeValidator.setMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE);
    }

    /**
     * Test to make sure WARN level log is there when secondary Sizes Reference data delta exceeded the
     * Product Change threshold percentage. Using this log, we are alerting SAP and POS team
     */
    @Test
    public void shouldLogIfProductChangeCountIsGreaterThanMaxProductChange() throws Exception {
        final ListAppender<ILoggingEvent> listAppender = startAppender();

        secondarySizesChangeValidator.setMaxProductChangePercentage(LOW_PRODUCT_MAX_CHANGE_PERCENTAGE);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

        sendProductMessage(I0016_PRODUCT_1_SIZE_1);
        sendProductMessage(I0016_PRODUCT_2_SIZE_1);
        sendProductMessage(I0016_PRODUCT_3_SIZE_2);
        sendProductMessage(I0016_PRODUCT_4_SIZE_3);
        sendProductMessage(I0016_PRODUCT_5_SIZE_4);

        sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_CHANGED_SIZES, RESULT_SECONDARY_SIZE_DEFAULT);

        List<ILoggingEvent> logsList = listAppender.list;

        assertTrue(logsList.stream().anyMatch(log ->
                log.getFormattedMessage().equals("Secondary Sizes Reference data bulk update of product has exceeded the threshold percentage. Product update count: 4") && log.getLevel() == Level.WARN));

        //Resetting the MaxChangePercentage to larger value so that the other tests are unaffected
        secondarySizesChangeValidator.setMaxProductChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE);
    }

    private void assertSecondarySizeValuesForProduct(String productId, Integer position, String descriptionText) {
        Product defaultProduct = productRepository.findByProductId(productId);

        Product.Size size = defaultProduct.getSize();

        Integer secondarySizePosition = size.getSecondarySizePosition();

        assertEquals(position, secondarySizePosition);

        String secondarySizeDesc = size.getSecondarySizeDesc();

        assertEquals(descriptionText, secondarySizeDesc);
    }

    private void assertSecondarySizesReferenceDataDeltaEvent(ReferenceDataDeltaEvent expectedReferenceDataDeltaEvent, ReferenceDataDeltaEvent referenceDataDeltaEvent) {
        assertNotNull(referenceDataDeltaEvent.getEventId());
        assertEquals(expectedReferenceDataDeltaEvent.getEventName(), referenceDataDeltaEvent.getEventName());
        assertEquals(expectedReferenceDataDeltaEvent.getEventType(), referenceDataDeltaEvent.getEventType());
        assertNotNull(referenceDataDeltaEvent.getEventTime());
        assertReferenceDataDeltaValues((SizesDelta) expectedReferenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta(), (SizesDelta) referenceDataDeltaEvent.getEventMessages().get(0).getReferenceDataDelta());
    }

    private void assertReferenceDataDeltaValues(SizesDelta expectedSizesDelta, SizesDelta actualSizesDelta) {
        assertEquals(expectedSizesDelta.getSizesAdded(), actualSizesDelta.getSizesAdded());
        assertEquals(expectedSizesDelta.getSizesRemoved(), actualSizesDelta.getSizesRemoved());
        assertEquals(expectedSizesDelta.getSizesChanged(), actualSizesDelta.getSizesChanged());
    }

    private String getConsumerGroupName() {
        return SECONDARY_SIZE_REFERENCE_DATA_DELTA_CONSUMER_GROUP + RandomStringUtils.randomAlphanumeric(2).toLowerCase();
    }

    ListAppender<ILoggingEvent> startAppender() {
        Logger logger = (Logger) LoggerFactory.getLogger(SecondarySizesChangeValidator.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);
        return listAppender;
    }
}

