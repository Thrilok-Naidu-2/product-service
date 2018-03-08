package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReferenceDataProcessorSelector {

	private final ColoursDataProcessor coloursMessageProcessor;

	private final PrimarySizesDataProcessor primarySizesMessageProcessor;

	private final SecondarySizesDataProcessor secondarySizesMessageProcessor;

	private	final AttributesDataProcessor attributesDataProcessor;

	private final I0022MessageUtils i0022MessageUtils;

	@Autowired
	public ReferenceDataProcessorSelector(
			final ColoursDataProcessor coloursMessageProcessor,
			final PrimarySizesDataProcessor primarySizesMessageProcessor,
			final SecondarySizesDataProcessor secondarySizesMessageProcessor,
			final AttributesDataProcessor attributesDataProcessor,
			final I0022MessageUtils i0022MessageUtils) {
		this.coloursMessageProcessor = coloursMessageProcessor;
		this.primarySizesMessageProcessor = primarySizesMessageProcessor;
		this.secondarySizesMessageProcessor = secondarySizesMessageProcessor;
		this.attributesDataProcessor = attributesDataProcessor;
		this.i0022MessageUtils = i0022MessageUtils;
	}

	public ReferenceDataProcessor selectDataProcessor(I0022Message i0160Message) {
		ReferenceDataType messageType = i0022MessageUtils.getReferenceDataType(i0160Message);

		switch (messageType) {
			case COLOURS: {
				return coloursMessageProcessor;
			}

			case PRIMARY_SIZES: {
				return primarySizesMessageProcessor;
			}

			case SECONDARY_SIZES: {
				return secondarySizesMessageProcessor;
			}

			case ATTRIBUTES: {
				return secondarySizesMessageProcessor;
			}

			default: {
				throw new ReferenceDataProcessingException("Unexpected message type: " + messageType);

			}
		}
	}
}
