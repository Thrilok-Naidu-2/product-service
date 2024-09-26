package com.marksandspencer.extractor.handler.referencedata.event;

import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.referencedata.event.FailedReferenceDataDeltaEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecondarySizeDeltasEventHandler extends AbstractReferenceDataDeltasEventHandler {

    @Autowired
    public SecondarySizeDeltasEventHandler(final KafkaMessageSender kafkaMessageSender, FailedReferenceDataDeltaEventRepository failedReferenceDataDeltaEventRepository) {
        super(ReferenceDataType.SECONDARY_SIZE, kafkaMessageSender, failedReferenceDataDeltaEventRepository);
    }
}
