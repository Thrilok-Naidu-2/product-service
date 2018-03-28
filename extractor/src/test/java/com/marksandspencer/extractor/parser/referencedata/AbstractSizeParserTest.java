package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategoryDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.util.List;

import static com.google.common.collect.Lists.newArrayList;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_createdAt;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_idoc;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_message;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_messageId;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_node;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeDescription;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValue;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_nodeValueDescription;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.categoryDescription;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.range;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size;
import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.sizeDescription;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public abstract class AbstractSizeParserTest<T extends SizeCategory> {

	private static final int FIRST_IDOC_INDEX = 0;

	private static final int FIRST_CATEGORY_NODE_INDEX = 0;

	private static final int FIRST_RANGE_NODE_INDEX = 1;

	private static final int FIRST_CATEGORY_INDEX = 0;

	private static final int FIRST_RANGE_INDEX = 0;

	private static String NOT_SIZE_MESSAGE = ReferenceDataType.COLOUR.getcode();

	private static final String LANG_EN_1 = "E";

	private static final String LANG_EN_2 = "EN";

	private static final String LANG_FR_1 = "F";

	private static final String LANG_FR_2 = "FR";

	private static final String MESSAGE_CREATED_AT = "2017-09-18T15:00:41";

	private static final String MESSAGE_CREATED_AT_PARSED = "2017-09-18T15:00:41Z";

	private static final Instant LAST_UPDATED_SOURCE = Instant.parse(MESSAGE_CREATED_AT_PARSED);

	private static final String MESSAGE_ID = "58A21E99F2840C30E10080000A9020E8";

	private static String SIZE_CATEGORY_NODE_LEVEL = "01";

	private static String RANGE_NODE_LEVEL = "02";

	private static String OTHER_NODE_LEVEL = "03";

	private static final String CATEGORY_ID_1 = "categoryId_1";

	private static final String CATEGORY_ID_2 = "categoryId_2";

	private static final String CATEGORY_NAME_1 = "categoryName_1";

	private static final String CATEGORY_NAME_2 = "categoryName_2";

	private static final String CATEGORY_DESCRIPTION_1_1 = "sizeCategoryDescription_1_1";

	private static final String CATEGORY_DESCRIPTION_1_2 = "sizeCategoryDescription_1_2";

	private static final String CATEGORY_DESCRIPTION_2_1 = "sizeCategoryDescription_2_1";

	private static final String RANGE_ID_1_1 = "rangeId_1_1";

	private static final String RANGE_ID_1_2 = "rangeId_1_2";

	private static final String RANGE_ID_2_1 = "rangeId_2_1";

	private static final String RANGE_CODE_1_1 = "rangeCode_1_1";

	private static final String RANGE_CODE_1_2 = "rangeCode_1_2";

	private static final String RANGE_CODE_2_1 = "rangeCode_2_1";

	private static final String SIZE_INDEX_1_1_1 = "sizeIndex_1_1_1";

	private static final String SIZE_INDEX_1_1_2 = "sizeIndex_1_1_2";

	private static final String SIZE_INDEX_1_2_1 = "sizeIndex_1_2_1";

	private static final String SIZE_INDEX_2_1_1 = "sizeIndex_2_1_1";

	private static final String SIZE_POSITION_1_1_1 = "sizePosition_1_1_1";

	private static final String SIZE_POSITION_1_1_2 = "sizePosition_1_1_2";

	private static final String SIZE_POSITION_1_2_1 = "sizePosition_1_2_1";

	private static final String SIZE_POSITION_2_1_1 = "sizePosition_2_1_1";

	private static final String SIZE_DESCRIPTION_1_1_1_1 = "sizeDescription_1_1_1_1";

	private static final String SIZE_DESCRIPTION_1_1_1_2 = "sizeDescription_1_1_1_2";

	private static final String SIZE_DESCRIPTION_1_1_2_1 = "sizeDescription_1_1_2_1";

	private static final String SIZE_DESCRIPTION_1_2_1_1 = "sizeDescription_1_2_1_1";

	private static final String SIZE_DESCRIPTION_2_1_1_1 = "sizeDescription_2_1_1_1";

	private static final String SIZE_ID_1_1_1_1 = "sizeId_1_1_1_1";

	private static final String SIZE_ID_1_1_1_2 = "sizeId_1_1_1_2";

	private static final String SIZE_ID_1_1_2_1 = "sizeId_1_1_2_1";

	private static final String SIZE_ID_1_2_1_1 = "sizeId_1_2_1_1";

	private static final String SIZE_ID_2_1_1_1 = "sizeId_2_1_1_1";

	private I0022Message message;

	private List<T> result;

	protected abstract String messageTypeCode();

	protected abstract SizeParser<T> parser(I0022MessageUtils i0022MessageUtils);

	protected abstract T category(Instant lastUpdatedSource, String messageId, String categoryId, String categoryName, List<SizeCategoryDescription> categoryDescriptions, List<SizeRange> ranges);

	@Mock
	protected M030Service m030Service;

	private SizeParser<T> parser;

	@Before
	public void setUp() {
		parser = parser(new I0022MessageUtils(new CommonUtils(), m030Service));
		setupM030Service();
	}

	private void setupM030Service() {
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(LANG_EN_1)).thenReturn(LANG_EN_2);
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(LANG_FR_1)).thenReturn(LANG_FR_2);
	}

	@Test
	public void shouldParseStructureWithMultipleSizeCategoriesAndRangesAndSizesAndDescriptions() {

		givenDefaultSizeMessage();

		whenMessageParsed();

		expectedDefaultColours();
	}

	@Test
	public void shouldNotParseIfNotColourMessage() {

		givenDefaultSizeMessage();

		message.getPayload().getCharacteristicsStorage().getIdocs().forEach(idoc -> idoc.getCharacteristicsBasicData().setCharType(NOT_SIZE_MESSAGE));

		whenMessageParsed();

		expectedNoSizeCategories();
	}

	@Test
	public void shouldNotParseRangeIfThereIsNoRelatedCategory() {

		givenDefaultSizeMessage();

		firstCategoryNode().setNodeLevel(OTHER_NODE_LEVEL);

		whenMessageParsed();

		List<T> defaultSizes = getDefaultSizes();

		defaultSizes.remove(FIRST_CATEGORY_INDEX);

		expected(defaultSizes);
	}

	@Test
	public void shouldNotParseNodesThatAreNotCategoryOrRangeNodes() {

		givenDefaultSizeMessage();

		firstRangeNode().setNodeLevel(OTHER_NODE_LEVEL);

		whenMessageParsed();

		List<T> defaultSizes = getDefaultSizes();

		defaultSizes.get(FIRST_CATEGORY_INDEX).getRanges().remove(FIRST_RANGE_INDEX);

		expected(defaultSizes);
	}

	@Test
	public void shouldNotParseRangeNodesWithParentOtherThanTheCategory() {

		givenDefaultSizeMessage();

		CharacteristicsNode rangeNode = firstRangeNode();
		assertEquals(CATEGORY_ID_1, rangeNode.getParentNodeId());

		rangeNode.setParentNodeId(CATEGORY_ID_2);

		whenMessageParsed();

		List<T> defaultSizes = getDefaultSizes();

		defaultSizes.get(FIRST_CATEGORY_INDEX).getRanges().remove(FIRST_RANGE_INDEX);

		expected(defaultSizes);
	}

	@Test
	public void shouldHandleNotDefinedValuesForMessageId() {

		givenDefaultSizeMessage();

		message.getHeader().setMessageId("");

		whenMessageParsed();

		List<T> expectedColours = getDefaultSizes();

		expectedColours.forEach(group -> group.setMessageId(STRING_NOT_DEFINED));

		expected(expectedColours);
	}

	@Test
	public void shouldHandleNotDefinedValuesForMessageTimeStamp() {

		givenDefaultSizeMessage();

		message.getHeader().setCreatedAt("");

		whenMessageParsed();

		List<T> expectedColours = getDefaultSizes();

		expectedColours.forEach(group -> group.setLastUpdatedSource(INSTANT_NOT_DEFINED));

		expected(expectedColours);
	}


	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_categoryId() {
		givenDefaultSizeMessage();

		firstCategoryNode().setNodeId("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_categoryName() {
		givenDefaultSizeMessage();

		firstCategoryNode().setNodeName("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_categoryDescriptionLanguage() {
		givenDefaultSizeMessage();

		firstCategoryNode().getDescriptions().get(0).setLanguage("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_categoryDescriptionText() {
		givenDefaultSizeMessage();

		firstCategoryNode().getDescriptions().get(0).setNodeDesc("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_rangeId() {
		givenDefaultSizeMessage();

		firstRangeNode().setNodeId("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_rangeCode() {
		givenDefaultSizeMessage();

		firstRangeNode().setNodeName("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_sizePosition() {
		givenDefaultSizeMessage();

		firstSize().setField4("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_sizeDescriptionLanguage() {
		givenDefaultSizeMessage();

		firstSize().getDescriptions().get(0).setLanguage("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_sizeDescriptionText() {
		givenDefaultSizeMessage();

		firstSize().getDescriptions().get(0).setObjDesc("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_sizeDescriptionId() {
		givenDefaultSizeMessage();

		firstSize().getDescriptions().get(0).setObjId("");

		whenMessageParsed();
	}

	private void givenDefaultSizeMessage() {

		given(
				i0022_message(
						i0022_createdAt(MESSAGE_CREATED_AT),
						i0022_messageId(MESSAGE_ID),
						i0022_idoc(
								messageTypeCode(),
								i0022_node(
										CATEGORY_ID_1,
										CATEGORY_NAME_1,
										SIZE_CATEGORY_NODE_LEVEL,
										i0022_nodeDescription(
												LANG_EN_1,
												CATEGORY_DESCRIPTION_1_1
										),
										i0022_nodeDescription(
												LANG_FR_1,
												CATEGORY_DESCRIPTION_1_2
										)
								),
								i0022_node(
										RANGE_ID_1_1,
										RANGE_CODE_1_1,
										RANGE_NODE_LEVEL,
										CATEGORY_ID_1,
										i0022_nodeValue(
												SIZE_INDEX_1_1_1,
												SIZE_POSITION_1_1_1,
												i0022_nodeValueDescription(
														LANG_EN_1,
														SIZE_DESCRIPTION_1_1_1_1,
														SIZE_ID_1_1_1_1
												),
												i0022_nodeValueDescription(
														LANG_FR_1,
														SIZE_DESCRIPTION_1_1_1_2,
														SIZE_ID_1_1_1_2
												)
										),
										i0022_nodeValue(
												SIZE_INDEX_1_1_2,
												SIZE_POSITION_1_1_2,
												i0022_nodeValueDescription(
														LANG_EN_1,
														SIZE_DESCRIPTION_1_1_2_1,
														SIZE_ID_1_1_2_1
												)
										)
								),
								i0022_node(
										RANGE_ID_1_2,
										RANGE_CODE_1_2,
										RANGE_NODE_LEVEL,
										CATEGORY_ID_1,
										i0022_nodeValue(
												SIZE_INDEX_1_2_1,
												SIZE_POSITION_1_2_1,
												i0022_nodeValueDescription(
														LANG_EN_1,
														SIZE_DESCRIPTION_1_2_1_1,
														SIZE_ID_1_2_1_1
												)
										)
								)
						),
						i0022_idoc(
								messageTypeCode(),
								i0022_node(
										CATEGORY_ID_2,
										CATEGORY_NAME_2,
										SIZE_CATEGORY_NODE_LEVEL,
										i0022_nodeDescription(
												LANG_EN_1,
												CATEGORY_DESCRIPTION_2_1
										)
								),
								i0022_node(
										RANGE_ID_2_1,
										RANGE_CODE_2_1,
										RANGE_NODE_LEVEL,
										CATEGORY_ID_2,
										i0022_nodeValue(
												SIZE_INDEX_2_1_1,
												SIZE_POSITION_2_1_1,
												i0022_nodeValueDescription(
														LANG_EN_1,
														SIZE_DESCRIPTION_2_1_1_1,
														SIZE_ID_2_1_1_1
												)
										)
								)
						)
				)
		);
	}

	private void expectedDefaultColours() {
		expected(
				getDefaultSizes()
		);
	}

	private List<T> getDefaultSizes() {

		return newArrayList(
				category(
						LAST_UPDATED_SOURCE,
						MESSAGE_ID,
						CATEGORY_ID_1,
						CATEGORY_NAME_1,
						newArrayList(
								categoryDescription(
										LANG_EN_2,
										CATEGORY_DESCRIPTION_1_1
								),
								categoryDescription(
										LANG_FR_2,
										CATEGORY_DESCRIPTION_1_2
								)
						),
						newArrayList(
								range(
										RANGE_ID_1_1,
										RANGE_CODE_1_1,
										size(
												SIZE_INDEX_1_1_1,
												SIZE_POSITION_1_1_1,
												sizeDescription(
														LANG_EN_2,
														SIZE_DESCRIPTION_1_1_1_1,
														SIZE_ID_1_1_1_1
												),
												sizeDescription(
														LANG_FR_2,
														SIZE_DESCRIPTION_1_1_1_2,
														SIZE_ID_1_1_1_2
												)
										),
										size(
												SIZE_INDEX_1_1_2,
												SIZE_POSITION_1_1_2,
												sizeDescription(
														LANG_EN_2,
														SIZE_DESCRIPTION_1_1_2_1,
														SIZE_ID_1_1_2_1
												)
										)
								),
								range(
										RANGE_ID_1_2,
										RANGE_CODE_1_2,
										size(
												SIZE_INDEX_1_2_1,
												SIZE_POSITION_1_2_1,
												sizeDescription(
														LANG_EN_2,
														SIZE_DESCRIPTION_1_2_1_1,
														SIZE_ID_1_2_1_1
												)
										)
								)
						)
				),
				category(
						LAST_UPDATED_SOURCE,
						MESSAGE_ID,
						CATEGORY_ID_2,
						CATEGORY_NAME_2,
						newArrayList(
								categoryDescription(
										LANG_EN_2,
										CATEGORY_DESCRIPTION_2_1
								)
						),
						newArrayList(
								range(
										RANGE_ID_2_1,
										RANGE_CODE_2_1,
										size(
												SIZE_INDEX_2_1_1,
												SIZE_POSITION_2_1_1,
												sizeDescription(
														LANG_EN_2,
														SIZE_DESCRIPTION_2_1_1_1,
														SIZE_ID_2_1_1_1
												)
										)
								)
						)
				)
		);
	}

	private CharacteristicsNode getNode(int idocIndex, int nodeIndex) {
		return message.getPayload().getCharacteristicsStorage().getIdocs().get(idocIndex).getCharacteristicsBasicData().getNodes().get(nodeIndex);
	}

	private CharacteristicsNode firstCategoryNode() {
		CharacteristicsNode categoryNode = getNode(FIRST_IDOC_INDEX, FIRST_CATEGORY_NODE_INDEX);
		assertEquals(SIZE_CATEGORY_NODE_LEVEL, categoryNode.getNodeLevel());
		return categoryNode;
	}

	private CharacteristicsNode firstRangeNode() {
		CharacteristicsNode rangeNode = getNode(FIRST_IDOC_INDEX, FIRST_RANGE_NODE_INDEX);
		assertEquals(RANGE_NODE_LEVEL, rangeNode.getNodeLevel());
		return rangeNode;
	}

	private CharacteristicsValue firstSize() {
		return firstRangeNode().getValues().get(0);
	}

	private void given(I0022Message i0022Message) {
		message = i0022Message;
	}

	private void whenMessageParsed() {
		result =  parser.parse(message);
	}

	private void expected(List<T> sizeCategories) {
		assertEquals(sizeCategories, result);
	}

	private void expectedNoSizeCategories() {
		assertTrue(result.isEmpty());
	}

}