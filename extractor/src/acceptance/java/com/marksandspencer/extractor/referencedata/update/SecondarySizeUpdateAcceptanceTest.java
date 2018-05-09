package com.marksandspencer.extractor.referencedata.update;


import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

import static org.junit.Assert.assertEquals;

@EnableAutoConfiguration
public class SecondarySizeUpdateAcceptanceTest extends AbstractReferenceDataUpdateAcceptanceTest<SecondarySizeCategory> {

	private static final String I0022_SECONDARY_SIZE_DEFAULT = "referencedata/update/size/secondary/messages/I022-secondary-size-default.xml";

	private static final String I0022_SECONDARY_SIZE_CHANGED_DESCRIPTION = "referencedata/update/size/secondary/messages/I022-secondary-size-changed-description.xml";

	private static final String RESULT_SECONDARY_SIZE_DEFAULT = "referencedata/update/size/secondary/results/result-secondary-size-default.json";

	private static final String RESULT_SECONDARY_SIZE_CHANGED_DESCRIPTION = "referencedata/update/size/secondary/results/result-secondary-size-changed-description.json";

	private static final String I0016_PRODUCT_DEFAULT = "referencedata/update/size/secondary/messages/I0016-product-default.xml";

	private static final String DEFAULT_PRODUCT_ID = "000000021200085999";

	private static final String DEFAULT_SIZE_DESCRIPTION = "1.25";

	private static final String CHANGED_SIZE_DESCRIPTION = "1.27";

	private static final int DEFAULT_SIZE_POSITION = 2;

	private static final int CHANGED_SIZE_POSITION = 22;

	@Autowired
	private SecondarySizeRepository secondarySizeRepository;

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
	public void shouldUpdateProductSecondarySizesForChangedReferenceData() throws Exception {
		//Setting the scene with default values
		sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_DEFAULT, RESULT_SECONDARY_SIZE_DEFAULT);

		sendProductMessage(I0016_PRODUCT_DEFAULT);

		assertSecondarySizeDescriptionForDefaultProduct(DEFAULT_SIZE_POSITION, DEFAULT_SIZE_DESCRIPTION);

		//Sending the new values in new reference data message
		sendAndAssertReferenceDataMessage(I0022_SECONDARY_SIZE_CHANGED_DESCRIPTION, RESULT_SECONDARY_SIZE_CHANGED_DESCRIPTION);

		//Updated by bulk update
		assertSecondarySizeDescriptionForDefaultProduct(CHANGED_SIZE_POSITION, CHANGED_SIZE_DESCRIPTION);
	}

	private void assertSecondarySizeDescriptionForDefaultProduct(int position, String descriptionText) {
		Product defaultProduct = productRepository.findOne(DEFAULT_PRODUCT_ID);

		Product.Size size = defaultProduct.getSize();

		int secondarySizePosition = size.getSecondarySizePosition();

		assertEquals(position, secondarySizePosition);

		String secondarySizeDesc = size.getSecondarySizeDesc();

		assertEquals(descriptionText, secondarySizeDesc);
	}

}

