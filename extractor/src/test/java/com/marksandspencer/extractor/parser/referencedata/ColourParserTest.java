package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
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
import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ColourParserTest {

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

		whenMessageParsedSuccessfully();

		expectedDefaultColours();
	}

	@Test
	public void shouldNotParseIfNotColourMessage() {

		givenDefaultColoursMessage();

		message.getPayload().getCharacteristicsStorage().getIdocs().forEach(idoc -> idoc.getCharacteristicsBasicData().setCharType(NOT_COLOUR_MESSAGE));

		whenMessageParsedSuccessfully();

		expectedNoColours();
	}

	@Test
	public void shouldNotParseNodesThatAreNotColourGroups() {

		givenDefaultColoursMessage();

		message.getPayload().getCharacteristicsStorage().getIdocs().get(0).getCharacteristicsBasicData().getNodes().get(0).setNodeLevel(NOT_COLOUR_GROUP_NODE_LEVEL);

		whenMessageParsedSuccessfully();

		List<ColourGroup> expectedColours = getDefaultColours();

		expectedColours.remove(0);

		expected(expectedColours);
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

	private void setupM030Service() {
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(LANG_EN_1)).thenReturn(LANG_EN_2);
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(LANG_FR_1)).thenReturn(LANG_FR_2);
	}

	private void whenMessageParsedSuccessfully() {
		result =  colourParser.parse(message);
	}


	private void given(I0022Message i0022Message) {
		message = i0022Message;
	}

	private void expected(ColourGroup... colourGroups) {
		assertEquals(asList(colourGroups), result);
	}

	private void expected(List<ColourGroup> colourGroups) {
		assertEquals(colourGroups, result);
	}

	private void expectedNoColours() {
		assertTrue(result.isEmpty());
	}

}