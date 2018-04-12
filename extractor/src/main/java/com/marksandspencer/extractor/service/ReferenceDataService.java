package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;

public interface ReferenceDataService {

    Colour getColour(final String colourCode);

    Size getPrimarySize(final String rangeCode, final String sizeDescriptionId);

    Size getSecondarySize(final String rangeCode, final String sizeDescriptionId);
}
