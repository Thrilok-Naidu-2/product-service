package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;

public interface ProductColoursUpdater {

    void updateProductColours(ColoursDelta delta);
}
