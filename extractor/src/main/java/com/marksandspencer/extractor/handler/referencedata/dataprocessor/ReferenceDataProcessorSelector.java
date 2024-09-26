package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReferenceDataProcessorSelector {

    private final ColoursDataProcessor coloursDataProcessor;

    private final PrimarySizesDataProcessor primarySizesDataProcessor;

    private final SecondarySizesDataProcessor secondarySizesDataProcessor;

    private    final FlexibleAttributesDataProcessor flexibleAttributesDataProcessor;

    private final I0022MessageUtils i0022MessageUtils;

    @Autowired
    public ReferenceDataProcessorSelector(
            final ColoursDataProcessor coloursDataProcessor,
            final PrimarySizesDataProcessor primarySizesDataProcessor,
            final SecondarySizesDataProcessor secondarySizesDataProcessor,
            final FlexibleAttributesDataProcessor flexibleAttributesDataProcessor,
            final I0022MessageUtils i0022MessageUtils) {
        this.coloursDataProcessor = coloursDataProcessor;
        this.primarySizesDataProcessor = primarySizesDataProcessor;
        this.secondarySizesDataProcessor = secondarySizesDataProcessor;
        this.flexibleAttributesDataProcessor = flexibleAttributesDataProcessor;
        this.i0022MessageUtils = i0022MessageUtils;
    }

    public ReferenceDataProcessor selectDataProcessor(I0022Message i0160Message) {
        ReferenceDataType messageType = i0022MessageUtils.getReferenceDataType(i0160Message);

        switch (messageType) {
            case COLOUR: {
                return coloursDataProcessor;
            }

            case PRIMARY_SIZE: {
                return primarySizesDataProcessor;
            }

            case SECONDARY_SIZE: {
                return secondarySizesDataProcessor;
            }

            case FLEXIBLE_ATTRIBUTE: {
                return flexibleAttributesDataProcessor;
            }

            default: {
                throw new ReferenceDataProcessingException("Unexpected message type: " + messageType);

            }
        }
    }
}
