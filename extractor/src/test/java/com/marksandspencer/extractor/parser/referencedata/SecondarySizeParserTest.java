package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class SecondarySizeParserTest extends AbstractSizeParserTest<SecondarySizeCategory> {

	@Override
	protected ReferenceDataType messageType() {
		return ReferenceDataType.SECONDARY_SIZE;
	}

	@Override
	protected SizeParser<SecondarySizeCategory> parser(final I0022MessageUtils i0022MessageUtils) {
		return new SecondarySizeParser(i0022MessageUtils);
	}

}