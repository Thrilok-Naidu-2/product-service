package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsBasicData;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNodeDescription;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValueDescription;
import com.marksandspencer.extractor.domain.mq.I0022Message.IDoc;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;

@Component
public class I0022MessageUtils {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final CommonUtils commonUtils;

	private final M030Service m030Service;

	@Autowired
	public I0022MessageUtils(final CommonUtils commonUtils, final M030Service m030Service) {
		this.commonUtils = commonUtils;
		this.m030Service = m030Service;
	}

	/**
	 * For this method, It is assumed that all messages have at least 1 idocs and all idocs has the same charType that specified the message type (for the whole message).
	 * Use this method with special care.
	 */
	public String getMessageTypeCode(I0022Message i0022Message) {
		return i0022Message.getPayload().getCharacteristicsStorage().getIdocs().get(0).getCharacteristicsBasicData().getCharType();
	}

	public ReferenceDataType getReferenceDataType(I0022Message i0022Message) {
		String charType = getMessageTypeCode(i0022Message);
		return getReferenceDataType(charType);
	}

	public ReferenceDataType getReferenceDataType(CharacteristicsBasicData basicData) {
		String charType = basicData.getCharType();
		return getReferenceDataType(charType);
	}

	private ReferenceDataType getReferenceDataType(String charType) {
		return ReferenceDataType.fromCode(charType);
	}

	public String getMessageId(I0022Message i0022Message) {
		I0022Message.Header header = i0022Message.getHeader();
		String messageId =  header != null ? header.getMessageId() : null;

		return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
	}

	public Instant getMessageTimestamp(I0022Message i005Message) {
		I0022Message.Header header = i005Message.getHeader();
		String createdAt = header != null ? header.getCreatedAt() : null;

		return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedTimestamp", Instant.class);
	}

	public boolean isValidDataType(CharacteristicsBasicData basicData, ReferenceDataType expectedDataType) {

		ReferenceDataType referenceDataType = getReferenceDataType(basicData);

		boolean isValid = expectedDataType == referenceDataType;

		if (!isValid) {
			logger.warn("Unexpected data type in document. [Expected: " + expectedDataType + ", Was: " + referenceDataType + "]");
		}

		return isValid;
	}

	public List<CharacteristicsBasicData> getBasicData(I0022Message i0160Message) {
		//It is OK to propagate any potential exception because it is a fatal error if we cannot get the basic data.
		List<CharacteristicsBasicData> basicData = i0160Message.getPayload().getCharacteristicsStorage().getIdocs().stream().map(IDoc::getCharacteristicsBasicData).filter(Objects::nonNull).collect(toList());

		if (basicData.isEmpty()) {
			logger.warn("No document was found.");
		}

		return basicData;
	}

	public List<CharacteristicsNode> getNodes(final CharacteristicsBasicData basicData) {

		List<CharacteristicsNode> nodes = basicData.getNodes();

		if (nodes == null) {
			nodes = emptyList();
		}

		if (nodes.isEmpty()) {
			logger.warn("No node was found for document: " + basicData.info());
		}

		return nodes;
	}

	public List<CharacteristicsNodeDescription> getNodeDescriptions(final CharacteristicsNode node) {

		List<CharacteristicsNodeDescription> descriptions = node.getDescriptions();

		if (descriptions == null) {
			descriptions = emptyList();
		}

		if (descriptions.isEmpty()) {
			logger.warn("No description was found for node: " + node.info());
		}

		return descriptions;
	}

	public List<CharacteristicsValue> getNodeValues(final CharacteristicsNode node) {

		List<CharacteristicsValue> values = node.getValues();

		if (values == null) {
			values = emptyList();
		}

		if (values.isEmpty()) {
			logger.warn("No node value was found for node: " + node.info());
		}

		return values;
	}

	public String getLanguageCode(String messageLanguageCode) {
		return m030Service.getTwoCharLangCodeFromOneCharLangKey(messageLanguageCode);
	}

	public List<CharacteristicsValueDescription> getValueDescriptions(final CharacteristicsValue nodeValue) {

		List<CharacteristicsValueDescription> descriptions = nodeValue.getDescriptions();

		if (descriptions == null) {
			descriptions = emptyList();
		}

		if (descriptions.isEmpty()) {
			logger.warn("No description was found for value: " + nodeValue.info());
		}

		return descriptions;
	}

	public static String required(String value, String attributeName) {
		if (StringUtils.isBlank(value)) {
			throw new ReferenceDataProcessingException("Required field was blank: " + attributeName);
		}

		return value;
	}

	public static <T> List<T> required(List<T> list) {
		return list != null ? list : emptyList();
	}

}
