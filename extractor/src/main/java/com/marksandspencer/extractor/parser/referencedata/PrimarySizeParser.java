package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.PrimarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType.PRIMARY_SIZE;

@Component
public class PrimarySizeParser extends SizeParser<PrimarySizeCategory> {

    @Autowired
    public PrimarySizeParser(final I0022MessageUtils i0022MessageUtils) {
        super(i0022MessageUtils);
    }

    @Override
    protected ReferenceDataType getDataType() {
        return PRIMARY_SIZE;
    }

    @Override
    protected PrimarySizeCategory createSizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges) {
        return new PrimarySizeCategory(categoryId, categoryName, categoryDescriptions, ranges);
    }

}
