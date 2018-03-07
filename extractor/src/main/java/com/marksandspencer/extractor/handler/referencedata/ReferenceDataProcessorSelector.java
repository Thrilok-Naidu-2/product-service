package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.ReferenceDataMessageType;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReferenceDataProcessorSelector {

	private final ColoursDataProcessor coloursMessageProcessor;

	private final PrimarySizesDataProcessor primarySizesMessageProcessor;

	private final SecondarySizesDataProcessor secondarySizesMessageProcessor;

	private final I0022MessageUtils i0022MessageUtils;

	@Autowired
	public ReferenceDataProcessorSelector(final ColoursDataProcessor coloursMessageProcessor, final PrimarySizesDataProcessor primarySizesMessageProcessor, final SecondarySizesDataProcessor secondarySizesMessageProcessor, final I0022MessageUtils i0022MessageUtils) {
		this.coloursMessageProcessor = coloursMessageProcessor;
		this.primarySizesMessageProcessor = primarySizesMessageProcessor;
		this.secondarySizesMessageProcessor = secondarySizesMessageProcessor;
		this.i0022MessageUtils = i0022MessageUtils;
	}

	public ReferenceDataProcessor selectDataProcessor(I0022Message i0160Message) {
		ReferenceDataMessageType messageType = retrieveMessageType(i0160Message);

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

			default: {
				throw new ReferenceDataProcessingException("Unexpected message type: " + messageType);

			}
		}
	}

	private ReferenceDataMessageType retrieveMessageType(I0022Message i0160Message) {
		try {
			//It is assumed that all message has at least 1 idocs and all idocs has the same <charType> that speified the message type (for the whole message)
			String charType = i0022MessageUtils.getMessageTypeCode(i0160Message);

			ReferenceDataMessageType messageType = ReferenceDataMessageType.fromCode(charType.trim());

			return messageType;

		} catch (Exception exception) {
			throw new ReferenceDataProcessingException("Could not retrieve message type from the input message.", exception);
		}
	}
}
