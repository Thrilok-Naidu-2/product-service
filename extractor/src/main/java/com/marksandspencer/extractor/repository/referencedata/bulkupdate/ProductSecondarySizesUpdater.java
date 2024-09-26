package com.marksandspencer.extractor.repository.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;

public interface ProductSecondarySizesUpdater {

    void updateProductSecondarySizes(SizesDelta delta);
}
