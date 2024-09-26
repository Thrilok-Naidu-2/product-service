package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsNode;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsValue;
import com.marksandspencer.extractor.domain.mq.I0022SizeMessageFactory;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_ID_1;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.CATEGORY_ID_2;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.RANGE_NODE_LEVEL;
import static com.marksandspencer.extractor.domain.SizeFactoryConstants.SIZE_CATEGORY_NODE_LEVEL;
import static com.marksandspencer.extractor.domain.mq.I0022SizeMessageFactory.getDefaultI0022SizeMessage;
import static com.marksandspencer.utils.logging.LoggingConstants.INSTANT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public abstract class AbstractSizeParserTest<T extends SizeCategory> {

    private static final int FIRST_IDOC_INDEX = 0;

    private static final int FIRST_CATEGORY_NODE_INDEX = 0;

    private static final int FIRST_RANGE_NODE_INDEX = 1;

    private static final int FIRST_CATEGORY_INDEX = 0;

    private static final int FIRST_RANGE_INDEX = 0;

    private static String NOT_SIZE_MESSAGE = ReferenceDataType.COLOUR.getcode();

    private static String OTHER_NODE_LEVEL = "03";

    private I0022Message message;

    private List<T> result;

    protected abstract ReferenceDataType messageType();

    protected abstract SizeParser<T> parser(I0022MessageUtils i0022MessageUtils);

    @Mock
    protected M030Service m030Service;

    private SizeParser<T> parser;

    @BeforeEach
    public void setUp() {
        parser = parser(new I0022MessageUtils(new CommonUtils(), m030Service));
        setupM030Service();
    }

    private void setupM030Service() {
        lenient().doReturn(SizeFactory.LANG_EN).when(m030Service).getTwoCharLangCodeFromOneCharLangKey(I0022SizeMessageFactory.LANG_EN);
        lenient().doReturn(SizeFactory.LANG_FR).when(m030Service).getTwoCharLangCodeFromOneCharLangKey(I0022SizeMessageFactory.LANG_FR);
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


    @Test
    public void shouldThrowExceptionIfNotSet_categoryId() {
        givenDefaultSizeMessage();

        firstCategoryNode().setNodeId("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_categoryName() {
        givenDefaultSizeMessage();

        firstCategoryNode().setNodeName("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_categoryDescriptionLanguage() {
        givenDefaultSizeMessage();

        firstCategoryNode().getDescriptions().get(0).setLanguage("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_categoryDescriptionText() {
        givenDefaultSizeMessage();

        firstCategoryNode().getDescriptions().get(0).setNodeDesc("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_rangeId() {
        givenDefaultSizeMessage();

        firstRangeNode().setNodeId("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_rangeCode() {
        givenDefaultSizeMessage();

        firstRangeNode().setNodeName("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_sizePosition() {
        givenDefaultSizeMessage();

        firstSize().setField4("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_sizeDescriptionLanguage() {
        givenDefaultSizeMessage();

        firstSize().getDescriptions().get(0).setLanguage("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_sizeDescriptionText() {
        givenDefaultSizeMessage();

        firstSize().getDescriptions().get(0).setObjDesc("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    @Test
    public void shouldThrowExceptionIfNotSet_sizeDescriptionId() {
        givenDefaultSizeMessage();

        firstSize().getDescriptions().get(0).setObjId("");

        assertThrows(Exception.class, () -> whenMessageParsed());
    }

    private void givenDefaultSizeMessage() {

        given(
                getDefaultI0022SizeMessage(messageType().getcode())
        );
    }

    private void expectedDefaultColours() {
        expected(
                getDefaultSizes()
        );
    }

    private List<T> getDefaultSizes() {
        return SizeFactory.getDefaultSizes(messageType());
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