package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.domain.mq.I0022Message;

public interface ReferenceDataProcessor {

    void processData(I0022Message i0022Message);
}
