package com.marksandspencer.extractor.handler.referencedata;

import java.util.List;

public interface ReferenceDataUpdater<T> {

	void update(List<T> referenceData);
}
