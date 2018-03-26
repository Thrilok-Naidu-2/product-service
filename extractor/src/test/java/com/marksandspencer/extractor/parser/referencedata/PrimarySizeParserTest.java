package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;

import java.time.Instant;
import java.util.List;

import static com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeFactory.primarySizeCategory;

public class PrimarySizeParserTest extends AbstractSizeParserTest<PrimarySizeCategory> {

	private static final String MESSAGE_TYPE_CODE = ReferenceDataType.PRIMARY_SIZE.getcode();

	@Override
	protected String messageTypeCode() {
		return MESSAGE_TYPE_CODE;
	}

	@Override
	protected SizeParser<PrimarySizeCategory> parser(final I0022MessageUtils i0022MessageUtils) {
		return new PrimarySizeParser(i0022MessageUtils);
	}

	@Override
	protected PrimarySizeCategory category(final Instant lastUpdatedSource, final String messageId, final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges) {
		return primarySizeCategory(lastUpdatedSource, messageId, categoryId, categoryName, categoryDescriptions, ranges);
	}
}