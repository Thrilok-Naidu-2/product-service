package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsBasicData;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNodeDescription;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValueDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

public abstract class SizeParser<T extends SizeCategory> implements ReferenceDataParser<T> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private static String SIZE_CATEGORY_NODE_LEVEL = "01";

	private static String SIZE_RANGE_NODE_LEVEL = "02";

	private final I0022MessageUtils i0022MessageUtils;

	protected abstract ReferenceDataType getDataType();

	protected abstract T createSizeCategory(String categoryId, String categoryName, List<SizeCategoryDescription> categoryDescriptions, List<SizeRange> ranges);

	public SizeParser(final I0022MessageUtils i0022MessageUtils) {
		this.i0022MessageUtils = i0022MessageUtils;
	}

	@Override
	public List<T> parse(final I0022Message i0022Message) {
		String traceMessage = "Parsing I0022 message.";

		try {
			tracer.start(traceMessage);

			List<CharacteristicsBasicData> basicData = i0022MessageUtils.getBasicData(i0022Message);

			List<T> sizeCategories = basicData.stream().flatMap(this::parseDocument).filter(Objects::nonNull).collect(toList());

			setAuditParameters(sizeCategories, i0022Message);

			tracer.end(traceMessage);
			return sizeCategories;
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	private Stream<T> parseDocument(CharacteristicsBasicData basicData) {
		try {
			if (!i0022MessageUtils.isValidDataType(basicData, getDataType())) {
				return null;
			}

			List<CharacteristicsNode> nodes = i0022MessageUtils.getNodes(basicData);

			List<CharacteristicsNode> sizeCategoryNodes = nodes.stream().filter(this::isSizeCategoryNode).collect(toList());

			List<CharacteristicsNode> sizeRangeNodes = nodes.stream().filter(this::isSizeRangeNode).collect(toList());

			return sizeCategoryNodes.stream().map(node -> parseSizeCategory(node, sizeRangeNodes)).filter(Objects::nonNull);

		} catch (Exception exception) {
			logger.error("Document parsing failed. Skipping: " + basicData.info(), exception);
			return null;
		}
	}

	private T parseSizeCategory(CharacteristicsNode categoryNode, List<CharacteristicsNode> rangeNodes) {
		try {
			String categoryId = categoryNode.getNodeId().trim();

			String categoryName = categoryNode.getNodeName().trim();

			List<CharacteristicsNodeDescription> nodeDescriptions = i0022MessageUtils.getNodeDescriptions(categoryNode);

			List<SizeCategoryDescription> categoryDescriptions = nodeDescriptions.stream().map(this::parseCategoryDescription).collect(toList());

			List<CharacteristicsNode> rangeNodesForCategory = rangeNodes.stream().filter(rangeNode -> rangeNode.getParentNodeId().equals(categoryId)).collect(toList());

			List<SizeRange> ranges = rangeNodesForCategory.stream().map(this::parseSizeRange).collect(toList());

			return createSizeCategory(categoryId, categoryName, categoryDescriptions, ranges);

		} catch (Exception exception) {
			logger.error("Size category parsing failed. Skipping: " + categoryNode.info(), exception);
			return null;
		}
	}

	private SizeCategoryDescription parseCategoryDescription(CharacteristicsNodeDescription nodeDescription) {

		String languageCode = i0022MessageUtils.getLanguageCode(nodeDescription.getLanguage());

		String description = nodeDescription.getNodeDesc().trim();

		return new SizeCategoryDescription(languageCode, description);
	}

	private SizeRange parseSizeRange(CharacteristicsNode rangeNode) {
		String rangeId = rangeNode.getNodeId().trim();

		String rangeCode = rangeNode.getNodeName().trim();

		List<CharacteristicsValue> nodeValues = i0022MessageUtils.getNodeValues(rangeNode);

		List<Size> sizes = nodeValues.stream().map(this::parseSize).collect(toList());

		return new SizeRange(rangeId, rangeCode, sizes);
	}

	private Size parseSize(CharacteristicsValue nodeValue) {

		String index = nodeValue.getField3().trim();

		String position = nodeValue.getField4().trim();

		List<CharacteristicsValueDescription> valueDescriptions = i0022MessageUtils.getValueDescriptions(nodeValue);

		List<SizeDescription> sizeDescriptions = valueDescriptions.stream().map(this::parseSizeDescription).collect(toList());

		return new Size(index, position, sizeDescriptions);
	}

	private SizeDescription parseSizeDescription(CharacteristicsValueDescription valueDescription) {

		String languageCode = i0022MessageUtils.getLanguageCode(valueDescription.getLanguage());

		String description = valueDescription.getObjDesc().trim();

		String id = valueDescription.getObjId().trim();

		return new SizeDescription(languageCode, description, id);
	}

	private void setAuditParameters(List<T> sizeCategories, I0022Message i0022Message) {
		String messageId = i0022MessageUtils.getMessageId(i0022Message);
		Instant messageTimestamp = i0022MessageUtils.getMessageTimestamp(i0022Message);

		sizeCategories.parallelStream().forEach(cg -> {
			cg.setMessageId(messageId);
			cg.setLastUpdatedSource(messageTimestamp);
		});
	}

	private boolean isSizeCategoryNode(final CharacteristicsNode node) {
		return SIZE_CATEGORY_NODE_LEVEL.equals(node.getNodeLevel().trim());
	}

	private boolean isSizeRangeNode(final CharacteristicsNode node) {
		return SIZE_RANGE_NODE_LEVEL.equals(node.getNodeLevel().trim());
	}

}
