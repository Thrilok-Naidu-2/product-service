package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;

import java.util.List;

public interface ReferenceDataParser<T> {

    List<T> parse(I0022Message i0022Message);
}
