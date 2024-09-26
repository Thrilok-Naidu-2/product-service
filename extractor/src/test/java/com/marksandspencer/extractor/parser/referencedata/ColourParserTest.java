package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022ColourMessageFactory;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;

import static com.marksandspencer.extractor.domain.mq.I0022ColourMessageFactory.getDefaultI0022ColourMessage;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.getDefaultColourGroups;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ColourParserTest {

    private static final int FIRST_IDOC_INDEX = 0;

    private static final int FIRST_GROUP_NODE_INDEX = 0;

    private static final int FIRST_GROUP_INDEX = 0;

    private static String NOT_COLOUR_MESSAGE = ReferenceDataType.PRIMARY_SIZE.getcode();

    private static String NOT_COLOUR_GROUP_NODE_LEVEL = "01";

    private I0022Message message;

    private List<ColourGroup> result;

    @Mock
    private M030Service m030Service;

    private ColourParser colourParser;

    @BeforeEach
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

        List<ColourGroup> expectedColours = getDefaultColourGroups();

        expectedColours.remove(FIRST_GROUP_INDEX);

        expected(expectedColours);
    }

    @Test
    public void shouldHandleNotDefinedValuesForMessageId() {

        givenDefaultColoursMessage();

        message.getHeader().setMessageId("");

        whenMessageParsed();

        List<ColourGroup> expectedColours = getDefaultColourGroups();

        expectedColours.forEach(group -> group.setMessageId(STRING_NOT_DEFINED));

        expected(expectedColours);
    }

    @Test
    public void shouldHandleNotDefinedValuesForMessageTimeStamp() {

        givenDefaultColoursMessage();

        message.getHeader().setCreatedAt("");

        whenMessageParsed();

        List<ColourGroup> expectedColours = getDefaultColourGroups();

        expectedColours.forEach(group -> group.setLastUpdatedSource(INSTANT_NOT_DEFINED));

        expected(expectedColours);
    }

    @Test
    public void shouldThrowExceptionIfNotSet_groupId() {
        givenDefaultColoursMessage();

        firstGroupNode().setNodeId("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_groupCode() {
        givenDefaultColoursMessage();

        firstGroupNode().setNodeName("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_groupDescriptionLanguage() {
        givenDefaultColoursMessage();

        firstGroupNode().getDescriptions().get(0).setLanguage("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_groupDescriptionText() {
        givenDefaultColoursMessage();

        firstGroupNode().getDescriptions().get(0).setNodeDesc("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_colourCode() {
        givenDefaultColoursMessage();

        firstColour().setObjName("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_colourDescriptionLanguage() {
        givenDefaultColoursMessage();

        firstColour().getDescriptions().get(0).setLanguage("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_colourDescriptionText() {
        givenDefaultColoursMessage();

        firstColour().getDescriptions().get(0).setObjDesc("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_colourDescriptionId() {
        givenDefaultColoursMessage();

        firstColour().getDescriptions().get(0).setObjId("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    private void givenDefaultColoursMessage() {
        given(
                getDefaultI0022ColourMessage()
        );
    }

    private void expectedDefaultColours() {
        expected(
                getDefaultColourGroups()
        );
    }

    private CharacteristicsNode firstGroupNode() {
        CharacteristicsNode groupNode = getNode(FIRST_IDOC_INDEX, FIRST_GROUP_NODE_INDEX);
        assertEquals(I0022ColourMessageFactory.COLOUR_GROUP_NODE_LEVEL, groupNode.getNodeLevel());
        return groupNode;
    }

    private CharacteristicsValue firstColour() {
        return firstGroupNode().getValues().get(0);
    }

    private CharacteristicsNode getNode(int idocIndex, int nodeIndex) {
        return message.getPayload().getCharacteristicsStorage().getIdocs().get(idocIndex).getCharacteristicsBasicData().getNodes().get(nodeIndex);
    }

    private void setupM030Service() {
        when(m030Service.getTwoCharLangCodeFromOneCharLangKey(I0022ColourMessageFactory.LANG_EN)).thenReturn(ColourFactory.LANG_EN);
        when(m030Service.getTwoCharLangCodeFromOneCharLangKey(I0022ColourMessageFactory.LANG_FR)).thenReturn(ColourFactory.LANG_FR);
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