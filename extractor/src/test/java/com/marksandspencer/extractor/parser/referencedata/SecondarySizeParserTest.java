package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;

import java.time.Instant;
import java.util.List;

import static com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeFactory.secondarySizeCategory;

public class SecondarySizeParserTest extends AbstractSizeParserTest<SecondarySizeCategory> {

	private static final String MESSAGE_TYPE_CODE = ReferenceDataType.SECONDARY_SIZE.getcode();

	@Override
	protected String messageTypeCode() {
		return MESSAGE_TYPE_CODE;
	}

	@Override
	protected SizeParser<SecondarySizeCategory> parser(final I0022MessageUtils i0022MessageUtils) {
		return new SecondarySizeParser(i0022MessageUtils);
	}

	@Override
	protected SecondarySizeCategory category(final Instant lastUpdatedSource, final String messageId, final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges) {
		return secondarySizeCategory(lastUpdatedSource, messageId, categoryId, categoryName, categoryDescriptions, ranges);
	}
}