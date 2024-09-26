package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType.SECONDARY_SIZE;

@Component
public class SecondarySizeParser extends SizeParser<SecondarySizeCategory> {

    @Autowired
    public SecondarySizeParser(final I0022MessageUtils i0022MessageUtils) {
        super(i0022MessageUtils);
    }

    @Override
    protected ReferenceDataType getDataType() {
        return SECONDARY_SIZE;
    }

    @Override
    protected SecondarySizeCategory createSizeCategory(final String categoryId, final String categoryName, final List<SizeCategoryDescription> categoryDescriptions, final List<SizeRange> ranges) {
        return new SecondarySizeCategory(categoryId, categoryName, categoryDescriptions, ranges);
    }

}
