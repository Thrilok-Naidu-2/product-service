package com.marksandspencer.dataextract.service;


import org.junit.runner.RunWith;

import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class FailSafeDataExtractStatusHelperTest {

/*
	@Mock
	private DataExtractStatusHelper statusHelper;

	@Mock
	private FailSafeProcessor failSafeProcessor;

	@InjectMocks
	private FailSafeDataExtractStatusHelper failSafeDataExtractStatusHelper;

	private ExtractStatus status = ExtractStatus.STARTED;

	@Test
	public void setExtractionStatusIgnoreError() {

		when(statusHelper.setExtractionStatus(status)).thenThrow(new IllegalArgumentException("Test"));

		failSafeDataExtractStatusHelper.setExtractionStatusIgnoreError(status);

		//Verify that the the exception is not propagated so the test does not fail withe exception
	}

	@Test
	public void setExtractStatusRetryIfFails() {

		failSafeDataExtractStatusHelper.setExtractStatusRetryIfFails(status);

		ArgumentCaptor<FailSafeTask> argumentCaptor = ArgumentCaptor.forClass(FailSafeTask.class);
		verify(failSafeProcessor).execTaskRetryIfFails(argumentCaptor.capture());
		FailSafeTask failSafeTask = argumentCaptor.getValue();

		failSafeTask.execute();
		verify(statusHelper).setExtractionStatus(status);

		String warnMessage = failSafeTask.getWarnMessage();
		assertTrue(isNotBlank(warnMessage));

		String errMessage = failSafeTask.getErrMessage();
		assertTrue(isNotBlank(errMessage));
	}

*/



}