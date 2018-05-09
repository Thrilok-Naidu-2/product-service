package com.marksandspencer.extractor.referencedata.update;


import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import static org.junit.Assert.assertEquals;

@EnableAutoConfiguration
public class PrimarySizeUpdateAcceptanceTest extends AbstractReferenceDataUpdateAcceptanceTest<PrimarySizeCategory> {

	private static final String I0022_PRIMARY_SIZE_DEFAULT = "referencedata/update/size/primary/messages/I022-primary-size-default.xml";

	private static final String I0022_PRIMARY_SIZE_CHANGED_DESCRIPTION = "referencedata/update/size/primary/messages/I022-primary-size-changed-description.xml";

	private static final String RESULT_PRIMARY_SIZE_DEFAULT = "referencedata/update/size/primary/results/result-primary-size-default.json";

	private static final String RESULT_PRIMARY_SIZE_CHANGED_DESCRIPTION = "referencedata/update/size/primary/results/result-primary-size-changed-description.json";

	private static final String I0016_PRODUCT_DEFAULT = "referencedata/update/size/primary/messages/I0016-product-default.xml";

	private static final String DEFAULT_PRODUCT_ID = "000000021200085999";

	private static final String DEFAULT_SIZE_DESCRIPTION = "5FT";

	private static final String CHANGED_SIZE_DESCRIPTION = "5FT2";

	private static final int DEFAULT_SIZE_POSITION = 3;

	private static final int CHANGED_SIZE_POSITION = 32;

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

	@Test
	public void shouldUpdateProductPrimarySizesForChangedReferenceData() throws Exception {
		//Setting the scene with default values
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_DEFAULT, RESULT_PRIMARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_DEFAULT);

		assertPrimarySizeDescriptionForDefaultProduct(DEFAULT_SIZE_POSITION, DEFAULT_SIZE_DESCRIPTION);

		//Sending the new values in new reference data message
		sendAndAssertReferenceDataMessage(I0022_PRIMARY_SIZE_CHANGED_DESCRIPTION, RESULT_PRIMARY_SIZE_CHANGED_DESCRIPTION);

		//Updated by bulk update
		assertPrimarySizeDescriptionForDefaultProduct(CHANGED_SIZE_POSITION, CHANGED_SIZE_DESCRIPTION);
	}

	private void assertPrimarySizeDescriptionForDefaultProduct(int position, String descriptionText) {
		Product defaultProduct = productRepository.findOne(DEFAULT_PRODUCT_ID);

		Product.Size size = defaultProduct.getSize();

		int primarySizePosition = size.getPrimarySizePosition();

		assertEquals(position, primarySizePosition);

		String primarySizeDesc = size.getPrimarySizeDesc();

		assertEquals(descriptionText, primarySizeDesc);

	}

}

