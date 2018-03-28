package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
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
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colourDescription;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colourGroup;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.groupDescription;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ColourParserTest {

	private static final int FIRST_IDOC_INDEX = 0;

	private static final int FIRST_GROUP_NODE_INDEX = 0;

	private static final int FIRST_GROUP_INDEX = 0;

	private static final String COLOUR_MESSAGE = ReferenceDataType.COLOUR.getcode();

	private static String NOT_COLOUR_MESSAGE = ReferenceDataType.PRIMARY_SIZE.getcode();

	private static final String LANG_EN_1 = "E";

	private static final String LANG_EN_2 = "EN";

	private static final String LANG_FR_1 = "F";

	private static final String LANG_FR_2 = "FR";

	private static final String MESSAGE_CREATED_AT = "2017-09-18T15:00:41";

	private static final String MESSAGE_CREATED_AT_PARSED = "2017-09-18T15:00:41Z";

	private static final Instant LAST_UPDATED_SOURCE = Instant.parse(MESSAGE_CREATED_AT_PARSED);

	private static final String MESSAGE_ID = "58A21E99F2840C30E10080000A9020E8";

	private static String COLOUR_GROUP_NODE_LEVEL = "02";

	private static String NOT_COLOUR_GROUP_NODE_LEVEL = "01";

	private static final String COLOUR_GROUP_ID_1 = "groupId_1";

	private static final String COLOUR_GROUP_ID_2 = "groupId_2";

	private static final String COLOUR_GROUP_CODE_1 = "groupCode_1";

	private static final String COLOUR_GROUP_CODE_2 = "groupCode_2";

	private static final String COLOUR_GROUP_DESCRIPTION_1_1 = "colourGroupDescription_1_1";

	private static final String COLOUR_GROUP_DESCRIPTION_1_2 = "colourGroupDescription_1_2";

	private static final String COLOUR_GROUP_DESCRIPTION_2_1 = "colourGroupDescription_2_1";

	private static final String COLOUR_CODE_1_1 = "colourCode_1_1";

	private static final String COLOUR_CODE_1_2 = "colourCode_1_2";

	private static final String COLOUR_CODE_2_1 = "colourCode_2_1";

	private static final String COLOUR_DESCRIPTION_1_1_1 = "colourDescription_1_1_1";

	private static final String COLOUR_DESCRIPTION_1_1_2 = "colourDescription_1_1_2";

	private static final String COLOUR_DESCRIPTION_1_2_1 = "colourDescription_1_2_1";

	private static final String COLOUR_DESCRIPTION_1_2_2 = "colourDescription_1_2_2";

	private static final String COLOUR_DESCRIPTION_2_1_1 = "colourDescription_2_1_1";

	private static final String COLOUR_ID_1_1_1 = "colourId_1_1_1";

	private static final String COLOUR_ID_1_1_2 = "colourId_1_1_2";

	private static final String COLOUR_ID_1_2_1 = "colourId_1_2_1";

	private static final String COLOUR_ID_1_2_2 = "colourId_1_2_2";

	private static final String COLOUR_ID_2_1_1 = "colourId_2_1_1";

	private I0022Message message;

	private List<ColourGroup> result;

	@Mock
	private M030Service m030Service;

	private ColourParser colourParser;

	@Before
	public void setUp() {
		colourParser = new ColourParser(new I0022MessageUtils(new CommonUtils(), m030Service));
		setupM030Service();
	}

	@Test
	public void shouldParseStructureWithMultipleColourGroupsAndColoursAndDescriptions() {

		givenDefaultColoursMessage();

		whenMessageParsed();

		expectedDefaultColours();
	}

	@Test
	public void shouldNotParseIfNotColourMessage() {

		givenDefaultColoursMessage();

		message.getPayload().getCharacteristicsStorage().getIdocs().forEach(idoc -> idoc.getCharacteristicsBasicData().setCharType(NOT_COLOUR_MESSAGE));

		whenMessageParsed();

		expectedNoColours();
	}

	@Test
	public void shouldNotParseNodesThatAreNotColourGroups() {

		givenDefaultColoursMessage();

		firstGroupNode().setNodeLevel(NOT_COLOUR_GROUP_NODE_LEVEL);

		whenMessageParsed();

		List<ColourGroup> expectedColours = getDefaultColours();

		expectedColours.remove(FIRST_GROUP_INDEX);

		expected(expectedColours);
	}

	@Test
	public void shouldHandleNotDefinedValuesForMessageId() {

		givenDefaultColoursMessage();

		message.getHeader().setMessageId("");

		whenMessageParsed();

		List<ColourGroup> expectedColours = getDefaultColours();

		expectedColours.forEach(group -> group.setMessageId(STRING_NOT_DEFINED));

		expected(expectedColours);
	}

	@Test
	public void shouldHandleNotDefinedValuesForMessageTimeStamp() {

		givenDefaultColoursMessage();

		message.getHeader().setCreatedAt("");

		whenMessageParsed();

		List<ColourGroup> expectedColours = getDefaultColours();

		expectedColours.forEach(group -> group.setLastUpdatedSource(INSTANT_NOT_DEFINED));

		expected(expectedColours);
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_groupId() {
		givenDefaultColoursMessage();

		firstGroupNode().setNodeId("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_groupCode() {
		givenDefaultColoursMessage();

		firstGroupNode().setNodeName("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_groupDescriptionLanguage() {
		givenDefaultColoursMessage();

		firstGroupNode().getDescriptions().get(0).setLanguage("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_groupDescriptionText() {
		givenDefaultColoursMessage();

		firstGroupNode().getDescriptions().get(0).setNodeDesc("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_colourCode() {
		givenDefaultColoursMessage();

		firstColour().setObjName("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_colourDescriptionLanguage() {
		givenDefaultColoursMessage();

		firstColour().getDescriptions().get(0).setLanguage("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_colourDescriptionText() {
		givenDefaultColoursMessage();

		firstColour().getDescriptions().get(0).setObjDesc("");

		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_colourDescriptionId() {
		givenDefaultColoursMessage();

		firstColour().getDescriptions().get(0).setObjId("");

		whenMessageParsed();
	}

	private void givenDefaultColoursMessage() {

		given(
				i0022_message(
						i0022_createdAt(MESSAGE_CREATED_AT),
						i0022_messageId(MESSAGE_ID),
						i0022_idoc(
								COLOUR_MESSAGE,
								i0022_node(
										COLOUR_GROUP_ID_1,
										COLOUR_GROUP_CODE_1,
										COLOUR_GROUP_NODE_LEVEL,
										newArrayList(
												i0022_nodeDescription(
														LANG_EN_1,
														COLOUR_GROUP_DESCRIPTION_1_1
												),
												i0022_nodeDescription(
														LANG_FR_1,
														COLOUR_GROUP_DESCRIPTION_1_2
												)
										),
										newArrayList(
												i0022_nodeValue(
														COLOUR_CODE_1_1,
														i0022_nodeValueDescription(
																LANG_EN_1,
																COLOUR_DESCRIPTION_1_1_1,
																COLOUR_ID_1_1_1
														),
														i0022_nodeValueDescription(
																LANG_EN_1,
																COLOUR_DESCRIPTION_1_1_2,
																COLOUR_ID_1_1_2
														)
												),
												i0022_nodeValue(
														COLOUR_CODE_1_2,
														i0022_nodeValueDescription(
																LANG_EN_1,
																COLOUR_DESCRIPTION_1_2_1,
																COLOUR_ID_1_2_1
														),
														i0022_nodeValueDescription(
																LANG_EN_1,
																COLOUR_DESCRIPTION_1_2_2,
																COLOUR_ID_1_2_2
														)
												)
										)
								)
						),
						i0022_idoc(
								COLOUR_MESSAGE,
								i0022_node(
										COLOUR_GROUP_ID_2,
										COLOUR_GROUP_CODE_2,
										COLOUR_GROUP_NODE_LEVEL,
										newArrayList(
												i0022_nodeDescription(
														LANG_EN_1,
														COLOUR_GROUP_DESCRIPTION_2_1
												)
										),
										newArrayList(
												i0022_nodeValue(
														COLOUR_CODE_2_1,
														i0022_nodeValueDescription(
																LANG_EN_1,
																COLOUR_DESCRIPTION_2_1_1,
																COLOUR_ID_2_1_1
														)
												)
										)
								)
						)
				)
		);
	}

	private void expectedDefaultColours() {
		expected(
				getDefaultColours()
		);
	}

	private List<ColourGroup> getDefaultColours() {
		return newArrayList(
				colourGroup(
						LAST_UPDATED_SOURCE,
						MESSAGE_ID,
						COLOUR_GROUP_ID_1,
						COLOUR_GROUP_CODE_1,
						newArrayList(
								groupDescription(
										LANG_EN_2,
										COLOUR_GROUP_DESCRIPTION_1_1
								),
								groupDescription(
										LANG_FR_2,
										COLOUR_GROUP_DESCRIPTION_1_2
								)
						),
						newArrayList(
								colour(
										COLOUR_CODE_1_1,
										colourDescription(
												LANG_EN_2,
												COLOUR_DESCRIPTION_1_1_1,
												COLOUR_ID_1_1_1
										),
										colourDescription(
												LANG_EN_2,
												COLOUR_DESCRIPTION_1_1_2,
												COLOUR_ID_1_1_2
										)
								),
								colour(
										COLOUR_CODE_1_2,
										colourDescription(
												LANG_EN_2,
												COLOUR_DESCRIPTION_1_2_1,
												COLOUR_ID_1_2_1
										),
										colourDescription(
												LANG_EN_2,
												COLOUR_DESCRIPTION_1_2_2,
												COLOUR_ID_1_2_2
										)
								)
						)
				),
				colourGroup(
						LAST_UPDATED_SOURCE,
						MESSAGE_ID,
						COLOUR_GROUP_ID_2,
						COLOUR_GROUP_CODE_2,
						newArrayList(
								groupDescription(
										LANG_EN_2,
										COLOUR_GROUP_DESCRIPTION_2_1
								)
						),
						newArrayList(
								colour(
										COLOUR_CODE_2_1,
										colourDescription(
												LANG_EN_2,
												COLOUR_DESCRIPTION_2_1_1,
												COLOUR_ID_2_1_1
										)
								)
						)
				)
		);
	}

	private CharacteristicsNode firstGroupNode() {
		CharacteristicsNode groupNode = getNode(FIRST_IDOC_INDEX, FIRST_GROUP_NODE_INDEX);
		assertEquals(COLOUR_GROUP_NODE_LEVEL, groupNode.getNodeLevel());
		return groupNode;
	}

	private CharacteristicsValue firstColour() {
		return firstGroupNode().getValues().get(0);
	}

	private CharacteristicsNode getNode(int idocIndex, int nodeIndex) {
		return message.getPayload().getCharacteristicsStorage().getIdocs().get(idocIndex).getCharacteristicsBasicData().getNodes().get(nodeIndex);
	}

	private void setupM030Service() {
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(LANG_EN_1)).thenReturn(LANG_EN_2);
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(LANG_FR_1)).thenReturn(LANG_FR_2);
	}

	private void whenMessageParsed() {
		result =  colourParser.parse(message);
	}

	private void given(I0022Message i0022Message) {
		message = i0022Message;
	}

	private void expected(List<ColourGroup> colourGroups) {
		assertEquals(colourGroups, result);
	}

	private void expectedNoColours() {
		assertTrue(result.isEmpty());
	}

}