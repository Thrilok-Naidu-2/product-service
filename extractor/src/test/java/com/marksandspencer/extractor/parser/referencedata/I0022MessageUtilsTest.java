package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_idoc;
import static com.marksandspencer.extractor.domain.mq.I0022MessageFactory.i0022_message;
import static org.junit.Assert.assertEquals;

/**
 * Most of the logic of I0022MessageUtils is tested indirectly by the parser tests. This test class focuses only on that bits that worth testing and not covered by other unit tests.
 */
@RunWith(MockitoJUnitRunner.class)
public class I0022MessageUtilsTest {

	private static final String COLOUR_MESSAGE = ReferenceDataType.COLOUR.getcode();

	private static final String PSIZE_MESSAGE = ReferenceDataType.PRIMARY_SIZE.getcode();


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

	@Test(expected = ReferenceDataProcessingException.class)
	public void messageCanNotHaveDifferentMessageTypes() {

		I0022Message i0022Message = i0022_message(
				i0022_idoc(COLOUR_MESSAGE),
				i0022_idoc(PSIZE_MESSAGE)
		);

		i0022MessageUtils.getMessageTypeCode(i0022Message);
	}

	@Test(expected = ReferenceDataProcessingException.class)
	public void messageShouldHaveAtLeastOneIdocWithMessageType_noIdoc() {

		I0022Message i0022Message = i0022_message();

		i0022MessageUtils.getMessageTypeCode(i0022Message);
	}

	@Test(expected = ReferenceDataProcessingException.class)
	public void messageShouldHaveAtLeastOneIdocWithMessageType_typeNull() {

		I0022Message i0022Message = i0022_message(
				i0022_idoc(null)
		);

		i0022MessageUtils.getMessageTypeCode(i0022Message);
	}

	@Test(expected = ReferenceDataProcessingException.class)
	public void messageShouldHaveAtLeastOneIdocWithMessageType_typeEmpty() {

		I0022Message i0022Message = i0022_message(
				i0022_idoc("")
		);

		i0022MessageUtils.getMessageTypeCode(i0022Message);
	}

}