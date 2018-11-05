package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import com.marksandspencer.extractor.repository.referencedata.FlexibleAttributeRepository;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class MqMessageHandler {

    private final I0022MessageUtils i0022MessageUtils;

    private final ColourRepository colourRepository;

    private final PrimarySizeRepository primarySizeRepository;

    private final SecondarySizeRepository secondarySizeRepository;

    private final FlexibleAttributeRepository flexibleAttributeRepository;

    @Autowired
    public MqMessageHandler(
            final I0022MessageUtils i0022MessageUtils,
            final ColourRepository colourRepository,
            final PrimarySizeRepository primarySizeRepository,
            final SecondarySizeRepository secondarySizeRepository,
            final FlexibleAttributeRepository flexibleAttributeRepository) {

        this.i0022MessageUtils = i0022MessageUtils;
        this.colourRepository = colourRepository;
        this.primarySizeRepository = primarySizeRepository;
        this.secondarySizeRepository = secondarySizeRepository;
        this.flexibleAttributeRepository = flexibleAttributeRepository;
    }

    public boolean shouldProcess(final I0022Message i0022Message) {

        ProductReferenceData databaseRecord = getDatabaseRecord(i0022Message);

        return databaseRecord == null || xmlMessageIsOlderOrSameAsInDatabase(i0022Message, databaseRecord);
    }

    private boolean xmlMessageIsOlderOrSameAsInDatabase(final I0022Message i0022Message, final ProductReferenceData databaseRecord) {

        // if xmlmessage is later than or equal to databaseRecord in database, result will be greater than 0
        Instant instant = databaseRecord.getLastUpdatedSource();

        return  instant.isBefore(i0022MessageUtils.getMessageTimestamp(i0022Message)) || instant.equals(i0022MessageUtils.getMessageTimestamp(i0022Message));
    }

    public ProductReferenceData getDatabaseRecord(I0022Message i0022Message) {
        ReferenceDataType messageType = i0022MessageUtils.getReferenceDataType(i0022Message);

        switch (messageType) {
            case COLOUR: {
                return colourRepository.findTopByOrderByLastUpdated();
            }

            case PRIMARY_SIZE: {
                return primarySizeRepository.findTopByOrderByLastUpdated();
            }

            case SECONDARY_SIZE: {
                return secondarySizeRepository.findTopByOrderByLastUpdated();
            }

            case FLEXIBLE_ATTRIBUTE: {
                return flexibleAttributeRepository.findTopByOrderByLastUpdated();
            }

            default: {
                throw new ReferenceDataProcessingException("Unexpected message type: " + messageType);

            }
        }
    }
}
