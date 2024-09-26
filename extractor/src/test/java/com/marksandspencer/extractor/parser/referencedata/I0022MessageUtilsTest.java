package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_idoc;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_message;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Most of the logic of I0022MessageUtils is tested indirectly by the parser tests. This test class focuses only on that bits that worth testing and not covered by other unit tests.
 */
@ExtendWith(MockitoExtension.class)
public class I0022MessageUtilsTest {

    private static final String COLOUR_MESSAGE = ReferenceDataType.COLOUR.getcode();

    private static final String PSIZE_MESSAGE = ReferenceDataType.PRIMARY_SIZE.getcode();

    private static final String SSIZE_MESSAGE = ReferenceDataType.SECONDARY_SIZE.getcode();

    private static final String FLEXIBLE_ATTRIBUTES_MESSAGE = ReferenceDataType.FLEXIBLE_ATTRIBUTE.getcode();

    private static final String OTHER_MESSAGE = "-1";

    @Mock
    private CommonUtils commonUtils;

    @Mock
    private M030Service m030Service;

    @InjectMocks
    private I0022MessageUtils i0022MessageUtils;

    @Test
    public void messageHasOneIdocWithValidMessageType() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(COLOUR_MESSAGE)
        );

        String messageTypeCode = i0022MessageUtils.getMessageTypeCode(i0022Message);

        assertEquals(COLOUR_MESSAGE, messageTypeCode);
    }

    @Test
    public void messageCanHaveMoreIdocsWithSameMessageType() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(COLOUR_MESSAGE),
                i0022_idoc(COLOUR_MESSAGE)
        );

        String messageTypeCode = i0022MessageUtils.getMessageTypeCode(i0022Message);

        assertEquals(COLOUR_MESSAGE, messageTypeCode);
    }

    @Test
    public void messageCanNotHaveDifferentMessageTypes() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(COLOUR_MESSAGE),
                i0022_idoc(PSIZE_MESSAGE)
        );

        assertThrows(ReferenceDataProcessingException.class, () -> i0022MessageUtils.getMessageTypeCode(i0022Message));
    }

    @Test
    public void messageShouldHaveAtLeastOneIdocWithMessageType_noIdoc() {

        I0022Message i0022Message = i0022_message();

        assertThrows(ReferenceDataProcessingException.class, () -> i0022MessageUtils.getMessageTypeCode(i0022Message));
    }

    @Test
    public void messageShouldHaveAtLeastOneIdocWithMessageType_typeNull() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(null)
        );

        assertThrows(ReferenceDataProcessingException.class, () -> i0022MessageUtils.getMessageTypeCode(i0022Message));
    }

    @Test
    public void messageShouldHaveAtLeastOneIdocWithMessageType_typeEmpty() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc("")
        );

        assertThrows(ReferenceDataProcessingException.class, () -> i0022MessageUtils.getMessageTypeCode(i0022Message));
    }

    @Test
    public void getReferenceDataType_colour() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(COLOUR_MESSAGE)
        );

        ReferenceDataType referenceDataType = i0022MessageUtils.getReferenceDataType(i0022Message);

        assertEquals(ReferenceDataType.COLOUR, referenceDataType);
    }

    @Test
    public void getReferenceDataType_primarySize() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(PSIZE_MESSAGE)
        );

        ReferenceDataType referenceDataType = i0022MessageUtils.getReferenceDataType(i0022Message);

        assertEquals(ReferenceDataType.PRIMARY_SIZE, referenceDataType);
    }

    @Test
    public void getReferenceDataType_secondarySize() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(SSIZE_MESSAGE)
        );

        ReferenceDataType referenceDataType = i0022MessageUtils.getReferenceDataType(i0022Message);

        assertEquals(ReferenceDataType.SECONDARY_SIZE, referenceDataType);
    }

    @Test
    public void getReferenceDataType_flexibleAttributes() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(FLEXIBLE_ATTRIBUTES_MESSAGE)
        );

        ReferenceDataType referenceDataType = i0022MessageUtils.getReferenceDataType(i0022Message);

        assertEquals(ReferenceDataType.FLEXIBLE_ATTRIBUTE, referenceDataType);
    }

    @Test
    public void getReferenceDataType_other() {

        I0022Message i0022Message = i0022_message(
                i0022_idoc(OTHER_MESSAGE)
        );

        assertThrows(Exception.class, () -> i0022MessageUtils.getReferenceDataType(i0022Message));
    }

}