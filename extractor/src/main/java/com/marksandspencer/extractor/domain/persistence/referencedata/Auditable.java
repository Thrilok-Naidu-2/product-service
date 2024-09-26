package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;

public interface Auditable {

    Instant getLastUpdated();

    Instant getLastUpdatedSource();

    String getMessageId();
}
