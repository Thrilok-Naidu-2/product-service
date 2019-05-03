package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class PrimarySizeParserTest extends AbstractSizeParserTest<PrimarySizeCategory> {

	@Override
	protected ReferenceDataType messageType() {
		return ReferenceDataType.PRIMARY_SIZE;
	}

	@Override
	protected SizeParser<PrimarySizeCategory> parser(final I0022MessageUtils i0022MessageUtils) {
		return new PrimarySizeParser(i0022MessageUtils);
	}

}