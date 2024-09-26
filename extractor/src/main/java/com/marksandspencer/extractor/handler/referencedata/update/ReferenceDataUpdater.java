package com.marksandspencer.extractor.handler.referencedata.update;

import java.util.List;

public interface ReferenceDataUpdater<T> {

    void update(List<T> referenceData);
}
