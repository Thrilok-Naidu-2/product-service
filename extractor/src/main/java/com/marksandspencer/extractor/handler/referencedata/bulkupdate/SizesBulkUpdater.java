package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;

public interface SizesBulkUpdater {

	void update(SizesDelta delta);

}
