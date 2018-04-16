package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.exception.ReferenceDataParseException;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public abstract class AbstractReferenceDataProcessorTest<T> {

	@Mock
	private I0022Message i0022Message;

	@Mock
	private List<T> referenceData;

	protected abstract ReferenceDataParser<T> parser();

	protected abstract ReferenceDataUpdater<T> updater();

	protected abstract ReferenceDataCache cache();

	protected abstract ReferenceDataProcessor processor();

	@Test
	public void shouldProcessInRightOrder() {

		when(parser().parse(i0022Message)).thenReturn(referenceData);

		processor().processData(i0022Message);

		InOrder inOrder = inOrder(updater(), cache());

		inOrder.verify(updater()).update(referenceData);

		inOrder.verify(cache()).refresh();
	}

	@Test
	public void shouldNotCallUpdateIfParseFailed() {
		try {
			when(parser().parse(i0022Message)).thenThrow(new ReferenceDataParseException("Test"));

			processor().processData(i0022Message);

			fail();
		} catch (Exception exception) {
			verify(updater(), never()).update(referenceData);
			verify(cache(), never()).refresh();
		}
	}

	@Test
	public void shouldNotCallCallRefreshIfUpdateFailed() {
		try {
			when(parser().parse(i0022Message)).thenReturn(referenceData);

			doThrow(new ReferenceDataProcessingException("Test")).when(updater()).update(referenceData);

			processor().processData(i0022Message);

			fail();
		} catch (Exception exception) {
			verify(updater(), times(1)).update(referenceData);
			verify(cache(), never()).refresh();
		}
	}

}