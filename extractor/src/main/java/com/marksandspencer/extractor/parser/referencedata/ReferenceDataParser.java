package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;

public interface ReferenceDataParser<T> {

	T parse(I0022Message i0022Message);
}
