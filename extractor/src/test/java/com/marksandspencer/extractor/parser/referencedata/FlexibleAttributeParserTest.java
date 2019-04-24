package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022FlexibleAttributeMessageFactory;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttribute;
import com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttributeFactory;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static com.marksandspencer.extractor.domain.persistence.referencedata.FlexibleAttributeFactory.getDefaultFlexibleAttributes;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FlexibleAttributeParserTest {

	private static final int FIRST_IDOC_INDEX = 0;

	private static final int FIRST_FLEXIBLE_ATTRIBUTE_NODE_INDEX = 0;

	private static String NOT_FLEXIBLE_ATTRIBUTE_MESSAGE = ReferenceDataType.PRIMARY_SIZE.getcode();

	private I0022Message message;

	private List<FlexibleAttribute> result;

	@Mock
	private M030Service m030Service;

	private FlexibleAttributeParser flexibleAttributeParser;

	@Before
	public void setUp() {
		flexibleAttributeParser = new FlexibleAttributeParser(new I0022MessageUtils(new CommonUtils(), m030Service));
		setupM030Service();
	}

	@Test
	public void shouldParseStructureWithMultipleFlexibleAttributesAndAttributesAndAttributeValues() {
		givenDefaultFlexibleAttributesMessage();
		whenMessageParsed();
		expectedDefaultFlexibleAttributes();
	}

	@Test
	public void shouldNotParseIfNotFlexibleAttributeMessage() {
		givenDefaultFlexibleAttributesMessage();
		message.getPayload().getCharacteristicsStorage().getIdocs().forEach(idoc -> idoc.getCharacteristicsBasicData().setCharType(NOT_FLEXIBLE_ATTRIBUTE_MESSAGE));
		whenMessageParsed();
		expectedNoFlexibleAttributes();
	}

	@Test
	public void shouldHandleNotDefinedValuesForMessageId() {
		givenDefaultFlexibleAttributesMessage();
		message.getHeader().setMessageId("");
		whenMessageParsed();
		List<FlexibleAttribute> expectedFlexibleAttributes = getDefaultFlexibleAttributes();
		expectedFlexibleAttributes.forEach(group -> group.setMessageId(STRING_NOT_DEFINED));
		expected(expectedFlexibleAttributes);
	}

	@Test
	public void shouldHandleNotDefinedValuesForMessageTimeStamp() {
		givenDefaultFlexibleAttributesMessage();
		message.getHeader().setCreatedAt("");
		whenMessageParsed();
		List<FlexibleAttribute> expectedFlexibleAttributes = getDefaultFlexibleAttributes();
		expectedFlexibleAttributes.forEach(group -> group.setLastUpdatedSource(INSTANT_NOT_DEFINED));
		expected(expectedFlexibleAttributes);
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_Code() {
		givenDefaultFlexibleAttributesMessage();
		firstFlexibleAttributeNode().setNodeId("");
		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_Id() {
		givenDefaultFlexibleAttributesMessage();
		firstFlexibleAttributeNode().setNodeName("");
		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_groupDescriptionLanguage() {
		givenDefaultFlexibleAttributesMessage();
		firstFlexibleAttributeNode().getDescriptions().get(0).setLanguage("");
		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_groupDescriptionText() {
		givenDefaultFlexibleAttributesMessage();
		firstFlexibleAttributeNode().getDescriptions().get(0).setNodeDesc("");
		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_attributeId() {
		givenDefaultFlexibleAttributesMessage();
		firstAttributeNode().setObjName("");
		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_attributeDescriptionLanguage() {
		givenDefaultFlexibleAttributesMessage();
		firstAttributeNode().getDescriptions().get(0).setLanguage("");
		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_attributeDescriptionText() {
		givenDefaultFlexibleAttributesMessage();
		firstAttributeNode().getDescriptions().get(0).setObjDesc("");
		whenMessageParsed();
	}

	@Test(expected = Exception.class)
	public void shouldThrowExceptionIfNotSet_attributeDescriptionId() {
		givenDefaultFlexibleAttributesMessage();
		firstAttributeNode().getDescriptions().get(0).setObjId("");
		whenMessageParsed();
	}

	private void givenDefaultFlexibleAttributesMessage() {
		given(
				I0022FlexibleAttributeMessageFactory.getDefaultI0022FlexibleAttributeMessage()
		);
	}

	private void expectedDefaultFlexibleAttributes() {
		expected(
				getDefaultFlexibleAttributes()
		);
	}

	private CharacteristicsNode firstFlexibleAttributeNode() {
		CharacteristicsNode flexibleAttributeNode = getNode(FIRST_IDOC_INDEX, FIRST_FLEXIBLE_ATTRIBUTE_NODE_INDEX);
		assertEquals(I0022FlexibleAttributeMessageFactory.ATTRIBUTE_NODE_LEVEL, flexibleAttributeNode.getNodeLevel());
		return flexibleAttributeNode;
	}

	private CharacteristicsValue firstAttributeNode() {
		return firstFlexibleAttributeNode().getValues().get(0);
	}

	private boolean isAttributeNode(final I0022Message.CharacteristicsNode node) {
		return I0022FlexibleAttributeMessageFactory.ATTRIBUTE_NODE_LEVEL.equals(node.getNodeLevel());
	}

	private boolean isAttributeValueNode(final I0022Message.CharacteristicsNode node) {
		return I0022FlexibleAttributeMessageFactory.ATTRIBUTE_VALUE_NODE_LEVEL.equals(node.getNodeLevel());
	}

	private CharacteristicsNode getNode(int idocIndex, int nodeIndex) {
		return message.getPayload().getCharacteristicsStorage().getIdocs().get(idocIndex).getCharacteristicsBasicData().getNodes().get(nodeIndex);
	}

	private void setupM030Service() {
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(I0022FlexibleAttributeMessageFactory.LANG_EN)).thenReturn(FlexibleAttributeFactory.LANG_EN);
		when(m030Service.getTwoCharLangCodeFromOneCharLangKey(I0022FlexibleAttributeMessageFactory.LANG_FR)).thenReturn(FlexibleAttributeFactory.LANG_FR);
	}

	private void whenMessageParsed() {
		result =  flexibleAttributeParser.parse(message);
	}

	private void given(I0022Message i0022Message) {
		message = i0022Message;
	}

	private void expected(List<FlexibleAttribute> flexibleAttributess) {
		assertEquals(flexibleAttributess, result);
	}

	private void expectedNoFlexibleAttributes() {
		assertTrue(result.isEmpty());
	}

}