package com.marksandspencer.extractor.referencedata.update;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.validate.ColoursChangeValidator;
import com.marksandspencer.extractor.handler.referencedata.validate.PrimarySizesChangeValidator;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static com.marksandspencer.extractor.factory.PrimarySizeReferenceDataEventFactory.getAddedPrimarySizeReferenceDataEvent;
import static com.marksandspencer.extractor.factory.PrimarySizeReferenceDataEventFactory.getChangedPrimarySizeReferenceDataEvent;
import static com.marksandspencer.extractor.factory.PrimarySizeReferenceDataEventFactory.getRemovedPrimarySizeReferenceDataEvent;
import static com.marksandspencer.utils.logging.LoggingConstants.INT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnableAutoConfiguration
public class PrimarySizeUpdateAcceptanceTest extends AbstractReferenceDataUpdateAcceptanceTest<PrimarySizeCategory> {

	private static final String I0022_PRIMARY_SIZE_DEFAULT = "referencedata/update/size/primary/messages/I022-primary-size-default.xml";

	private static final String I0022_PRIMARY_SIZE_CHANGED_SIZES = "referencedata/update/size/primary/messages/I022-primary-size-changed-sizes.xml";

	private static final String I0022_PRIMARY_SIZE_REMOVED_SIZES = "referencedata/update/size/primary/messages/I022-primary-size-removed-sizes.xml";

	private static final String RESULT_PRIMARY_SIZE_DEFAULT = "referencedata/update/size/primary/results/result-primary-size-default.json";

	private static final String RESULT_PRIMARY_SIZE_CHANGED_SIZES = "referencedata/update/size/primary/results/result-primary-size-changed-sizes.json";

	private static final String RESULT_PRIMARY_SIZE_REMOVED_SIZES = "referencedata/update/size/primary/results/result-primary-size-removed-sizes.json";

	private static final String I0016_PRODUCT_1_SIZE_1 = "referencedata/update/size/common/messages/I0016-product-1-size-1.xml";

	private static final String I0016_PRODUCT_2_SIZE_1 = "referencedata/update/size/common/messages/I0016-product-2-size-1.xml";

	private static final String I0016_PRODUCT_3_SIZE_2 = "referencedata/update/size/common/messages/I0016-product-3-size-2.xml";

	private static final String I0016_PRODUCT_4_SIZE_3 = "referencedata/update/size/common/messages/I0016-product-4-size-3.xml";

	private static final String I0016_PRODUCT_5_SIZE_4 = "referencedata/update/size/common/messages/I0016-product-5-size-4.xml";

	private static final String PRIMARY_SIZES_ADDED_DELTA_EVENT = "referencedata/event/primary-sizes-added-delta-event.json";

	private static final String PRIMARY_SIZES_CHANGED_DELTA_EVENT = "referencedata/event/primary-sizes-changed-delta-event.json";

	private static final String PRIMARY_SIZES_REMOVED_DELTA_EVENT = "referencedata/event/primary-sizes-removed-delta-event.json";

	private static final String PRODUCT_1_ID = "000000021200086001";

	private static final String PRODUCT_2_ID = "000000021200086002";

	private static final String PRODUCT_3_ID = "000000021200086003";

	private static final String PRODUCT_4_ID = "000000021200086004";

	private static final String PRODUCT_5_ID = "000000021200086005";

	private static final String DEFAULT_SIZE_1_DESCRIPTION = "5FT";

	private static final String DEFAULT_SIZE_2_DESCRIPTION = "6-12";

	private static final String DEFAULT_SIZE_3_DESCRIPTION = "6FT";

	private static final String DEFAULT_SIZE_4_DESCRIPTION = "1.25";

	private static final String CHANGED_SIZE_1_DESCRIPTION = "5FT2";

	private static final String CHANGED_SIZE_2_DESCRIPTION = "6-12-2";

	private static final String CHANGED_SIZE_4_DESCRIPTION = "1.27";

	private static final int DEFAULT_SIZE_1_POSITION = 103;

	private static final int DEFAULT_SIZE_2_POSITION = 114;

	private static final int DEFAULT_SIZE_3_POSITION = 104;

	private static final int DEFAULT_SIZE_4_POSITION = 102;

	private static final int CHANGED_SIZE_1_POSITION = 1032;

	private static final int CHANGED_SIZE_2_POSITION = 1142;

	private static final int CHANGED_SIZE_4_POSITION = 1022;

	private static final  String PRIMARY_SIZE_REFERENCE_DATA_DELTA_CONSUMER_GROUP = "primary_size_reference_data_delta_consumer_group_";

	private static final int LOW_DELTA_MAX_CHANGE_PERCENTAGE = 20;

	private static final int HIGH_DELTA_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

	private static final int HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE = Integer.MAX_VALUE;

	private static final int LOW_PRODUCT_MAX_CHANGE_PERCENTAGE = 5;

	@Autowired
	private PrimarySizeRepository primarySizeRepository;

	@Autowired
	private PrimarySizeCache primarySizeCache;

	@Override
	protected MongoRepository<PrimarySizeCategory, String> getReferenceDataRepository() {
		return primarySizeRepository;
	}

	@Override
	protected Class<PrimarySizeCategory[]> getReferenceDataArrayClass() {
		return PrimarySizeCategory[].class;
	}

	@Override
	protected ReferenceDataCache getCache() {
		return primarySizeCache;
	}

	@BeforeEach
	@Override
	public void setup() throws NoSuchFieldException {
		super.setup();
		setDeltaMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);
		setProductMaxChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);
	}

	@Test
	public void bulkUpdateShouldNotTakeEffectForFirstReferenceDataMessage() throws Exception {

		//Sending products when there is no reference data in db
		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		//Product primary sizes should be NotDefined for all products
		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);

		//Sending default reference data values as first message
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		//Product primary sizes still should be NotDefined for all products, because bulk update does not take effect if the collection was empty
		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
	}

	@Test
	public void shouldSetUptodatePrimarySizesForProductMessages() throws Exception {

		bulkUpdateShouldNotTakeEffectForFirstReferenceDataMessage();

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);
	}

	@Test
	public void shouldUpdateProductPrimarySizesForAddedReferenceData() throws Exception {

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_REMOVED_SIZES, RESULT_PRIMARY_SIZE_REMOVED_SIZES);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);
	}

	@Test
	public void shouldUpdateProductPrimarySizesForRemovedReferenceData() throws Exception {

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_REMOVED_SIZES, RESULT_PRIMARY_SIZE_REMOVED_SIZES);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
	}

	@Test
	public void shouldUpdateProductPrimarySizesForChangedReferenceData() throws Exception {
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_CHANGED_SIZES, RESULT_PRIMARY_SIZE_CHANGED_SIZES);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, CHANGED_SIZE_2_POSITION, CHANGED_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, CHANGED_SIZE_4_POSITION, CHANGED_SIZE_4_DESCRIPTION);
	}

	@Test
	public void shouldSendProductPrimarySizesDeltaEventsForAddedReferenceData() throws Exception {

		final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
		createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_REMOVED_SIZES, RESULT_PRIMARY_SIZE_REMOVED_SIZES);
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
		assertPrimarySizesReferenceDataDeltaEvent(getAddedPrimarySizeReferenceDataEvent(), referenceDataDeltaEvent);
	}

	@Test
	public void shouldSendProductPrimarySizesDeltaEventsForRemovedReferenceData() throws Exception {

		final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
		createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_REMOVED_SIZES, RESULT_PRIMARY_SIZE_REMOVED_SIZES);

		ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
		assertPrimarySizesReferenceDataDeltaEvent(getRemovedPrimarySizeReferenceDataEvent(), referenceDataDeltaEvent);
	}

	@Test
	public void shouldNotSendProductPrimarySizesDeltaEventsForAddedRefDataDeltaExceedingThreshold() throws Exception {
		setDeltaMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);

		final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
		createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_REMOVED_SIZES, RESULT_PRIMARY_SIZE_REMOVED_SIZES);
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_REMOVED_SIZES);

		pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);

		//Resetting the MaxChangePercentage to larger value so that the other tests are unaffected
		setDeltaMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);
	}

	@Test
	public void shouldNotSendProductPrimarySizesDeltaEventsForRemovedRefDataDeltaExceedingThreshold() throws Exception {
		setDeltaMaxChangePercentage(LOW_DELTA_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);

		final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
		createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_REMOVED_SIZES, RESULT_PRIMARY_SIZE_DEFAULT);

		pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);

		//Resetting the MaxChangePercentage to larger value so that the other tests are unaffected
		setDeltaMaxChangePercentage(HIGH_DELTA_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);
	}

	@Test
	public void shouldSendProductPrimarySizesDeltaEventsForChangedReferenceData() throws Exception {

		final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
		createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_CHANGED_SIZES, RESULT_PRIMARY_SIZE_CHANGED_SIZES);

		ReferenceDataDeltaEvent referenceDataDeltaEvent = pollKafkaTopicAndGetEventData(referenceDataDeltaEventRecords);
		assertPrimarySizesReferenceDataDeltaEvent(getChangedPrimarySizeReferenceDataEvent(), referenceDataDeltaEvent);
	}

	@Test
	public void shouldNotSendProductPrimarySizesDeltaEventForFirstReferenceDataMessage() throws Exception {

		final BlockingQueue<ConsumerRecord<String, String>> referenceDataDeltaEventRecords = new LinkedBlockingQueue<>();
		createKafkaConsumer(getConsumerGroupName(), referenceDataDeltaEventRecords);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		pollKafkaTopicAndAssertNoEventSent(referenceDataDeltaEventRecords);
	}

	@Test
	public void shouldUpdateProductPrimarySizesForAddedReferenceDataFromEvent() throws Exception {

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_REMOVED_SIZES, RESULT_PRIMARY_SIZE_REMOVED_SIZES);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);

		sendRefDataDeltaEventMessage(PRIMARY_SIZES_ADDED_DELTA_EVENT);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);
	}

	@Test
	public void shouldUpdateProductPrimarySizesForRemovedReferenceDataFromEvent() throws Exception {

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

		sendRefDataDeltaEventMessage(PRIMARY_SIZES_REMOVED_DELTA_EVENT);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, INT_NOT_DEFINED, STRING_NOT_DEFINED);
	}

	@Test
	public void shouldUpdateProductPrimarySizesForChangedReferenceDataFromEvent() throws Exception {

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

		sendRefDataDeltaEventMessage(PRIMARY_SIZES_CHANGED_DELTA_EVENT);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, CHANGED_SIZE_2_POSITION, CHANGED_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, CHANGED_SIZE_4_POSITION, CHANGED_SIZE_4_DESCRIPTION);
	}

	@Test
	public void shouldUpdateProductIfProductChangeCountIsLessThanMaxProductChange() throws Exception {

		setProductMaxChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_CHANGED_SIZES, RESULT_PRIMARY_SIZE_CHANGED_SIZES);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, CHANGED_SIZE_1_POSITION, CHANGED_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, CHANGED_SIZE_2_POSITION, CHANGED_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, CHANGED_SIZE_4_POSITION, CHANGED_SIZE_4_DESCRIPTION);

		setProductMaxChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);
	}

	@Test
	public void shouldNotUpdateIfProductChangeCountIsGreaterThanMaxProductChange() throws Exception {
		setProductMaxChangePercentage(LOW_PRODUCT_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_1_SIZE_1);
		sendProductMessage(I0016_PRODUCT_2_SIZE_1);
		sendProductMessage(I0016_PRODUCT_3_SIZE_2);
		sendProductMessage(I0016_PRODUCT_4_SIZE_3);
		sendProductMessage(I0016_PRODUCT_5_SIZE_4);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_CHANGED_SIZES, RESULT_PRIMARY_SIZE_DEFAULT);

		assertPrimarySizeValuesForProduct(PRODUCT_1_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_2_ID, DEFAULT_SIZE_1_POSITION, DEFAULT_SIZE_1_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_3_ID, DEFAULT_SIZE_2_POSITION, DEFAULT_SIZE_2_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_4_ID, DEFAULT_SIZE_3_POSITION, DEFAULT_SIZE_3_DESCRIPTION);
		assertPrimarySizeValuesForProduct(PRODUCT_5_ID, DEFAULT_SIZE_4_POSITION, DEFAULT_SIZE_4_DESCRIPTION);

		setProductMaxChangePercentage(HIGH_PRODUCT_MAX_CHANGE_PERCENTAGE, PrimarySizesChangeValidator.class);

	}

	private void assertPrimarySizeValuesForProduct(String productId, int position, String descriptionText) {
		Product defaultProduct = productRepository.findById(productId).get();

		Product.Size size = defaultProduct.getSize();

		int primarySizePosition = size.getPrimarySizePosition();

		assertEquals(position, primarySizePosition);

		String primarySizeDesc = size.getPrimarySizeDesc();

		assertEquals(descriptionText, primarySizeDesc);
	}

	private void assertPrimarySizesReferenceDataDeltaEvent(ReferenceDataDeltaEvent expectedReferenceDataDeltaEvent, ReferenceDataDeltaEvent referenceDataDeltaEvent) {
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
		return PRIMARY_SIZE_REFERENCE_DATA_DELTA_CONSUMER_GROUP + RandomStringUtils.randomAlphanumeric(2).toLowerCase();
	}
}

