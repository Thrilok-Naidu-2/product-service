package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;

public interface ProductReferenceDataBulkUpdate {

	void bulkUpdateColours(ColoursDelta delta);

	void bulkUpdatePrimarySizes(SizesDelta delta);

	void bulkUpdateSecondarySizes(SizesDelta delta);

}
