package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.StatusEventRequest;

import java.util.concurrent.Future;

public interface AsyncExtractor {

    Future<String> startDataExtractAsync(final StatusEventRequest statusEventRequest);
}
