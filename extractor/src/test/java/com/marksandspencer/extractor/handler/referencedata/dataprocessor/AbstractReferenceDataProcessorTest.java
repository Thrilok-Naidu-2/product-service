package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.cache.ReferenceDataCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.ReferenceDataDelta;
import com.marksandspencer.extractor.exception.ReferenceDataParseException;
import com.marksandspencer.extractor.exception.ReferenceDataProcessingException;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ReferenceDataDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.ReferenceDataUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.ReferenceDataChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.ReferenceDataParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public abstract class AbstractReferenceDataProcessorTest<R extends ReferenceDataDelta, T extends ProductReferenceData> {

    @Mock
    private I0022Message i0022Message;

    @Mock
    private List<T> currentReferenceData;

    @Mock
    private List<T> newReferenceData;

    private DeltaWithStats<R> deltaWithStats;

    protected abstract MongoRepository<T, String> repository();

    protected abstract ReferenceDataParser<T> parser();

    protected abstract ReferenceDataUpdater<T> updater();

    protected abstract ReferenceDataCache cache();

    protected abstract ReferenceDataProcessor processor();

    protected abstract ReferenceDataDeltaProcessor<R> deltaProcessor();

    protected abstract DeltaExtractor<R, T> deltaExtractor();

    protected abstract ReferenceDataChangeValidator<R> changeValidator();

    protected abstract R getDelta();

    @BeforeEach
    public void setup() {
        deltaWithStats = new DeltaWithStats<>(1, 1, getDelta());
    }

    @Test
    public void shouldProcessInRightOrder() {

        when(repository().findAll()).thenReturn(currentReferenceData);
        when(parser().parse(i0022Message)).thenReturn(newReferenceData);
        when(deltaExtractor().getDeltaWithStats(currentReferenceData, newReferenceData)).thenReturn(deltaWithStats);

        processor().processData(i0022Message);

        InOrder inOrder = inOrder(repository(), parser(), deltaExtractor(), changeValidator(), updater(), cache(), deltaProcessor());

        inOrder.verify(repository()).findAll();
        inOrder.verify(parser()).parse(i0022Message);
        inOrder.verify(deltaExtractor()).getDeltaWithStats(currentReferenceData, newReferenceData);
        inOrder.verify(changeValidator()).validate(deltaWithStats);
        inOrder.verify(updater()).update(newReferenceData);
        inOrder.verify(cache()).refresh();
        inOrder.verify(deltaProcessor()).processDelta(getDelta());
    }

    @Test
    public void shouldStopProcessingIfParseFailed() {
        try {
            when(repository().findAll()).thenReturn(currentReferenceData);

            when(parser().parse(i0022Message)).thenThrow(new ReferenceDataParseException("Test"));

            processor().processData(i0022Message);

            fail();
        } catch (Exception exception) {
            verify(repository(), times(1)).findAll();
            verify(parser(), times(1)).parse(i0022Message);
            verify(deltaExtractor(), never()).getDeltaWithStats(any(), any());
            verify(changeValidator(), never()).validate(any());
            verify(updater(), never()).update(any());
            verify(cache(), never()).refresh();
            verify(deltaProcessor(), never()).processDelta(any());
        }
    }

    @Test
    public void shouldStopProcessingIfDeltaExtractFailed() {
        try {
            when(repository().findAll()).thenReturn(currentReferenceData);
            when(parser().parse(i0022Message)).thenReturn(newReferenceData);

            doThrow(new ReferenceDataProcessingException("Test")).when(deltaExtractor()).getDeltaWithStats(currentReferenceData, newReferenceData);

            processor().processData(i0022Message);

            fail();
        } catch (Exception exception) {
            verify(repository(), times(1)).findAll();
            verify(parser(), times(1)).parse(i0022Message);
            verify(deltaExtractor(), times(1)).getDeltaWithStats(currentReferenceData, newReferenceData);
            verify(changeValidator(), never()).validate(any());
            verify(updater(), never()).update(any());
            verify(cache(), never()).refresh();
            verify(deltaProcessor(), never()).processDelta(any());
        }
    }

    @Test
    public void shouldStopProcessingIfChangeVerificationFailed() {
        when(repository().findAll()).thenReturn(currentReferenceData);
        when(parser().parse(i0022Message)).thenReturn(newReferenceData);
        when(deltaExtractor().getDeltaWithStats(currentReferenceData, newReferenceData)).thenReturn(deltaWithStats);

        doThrow(new ReferenceDataValidationException("Test")).when(changeValidator()).validate(deltaWithStats);

        processor().processData(i0022Message);

        verify(repository(), times(1)).findAll();
        verify(parser(), times(1)).parse(i0022Message);
        verify(deltaExtractor(), times(1)).getDeltaWithStats(currentReferenceData, newReferenceData);
        verify(changeValidator(), times(1)).validate(deltaWithStats);
        verify(updater(), never()).update(any());
        verify(cache(), never()).refresh();
        verify(deltaProcessor(), never()).processDelta(any());
    }

    @Test
    public void shouldStopProcessingForUnexpectedExceptionDuringChangeVerification() {
        try {
            when(repository().findAll()).thenReturn(currentReferenceData);
            when(parser().parse(i0022Message)).thenReturn(newReferenceData);
            when(deltaExtractor().getDeltaWithStats(currentReferenceData, newReferenceData)).thenReturn(deltaWithStats);

            doThrow(new NullPointerException("Unexpected test exception")).when(changeValidator()).validate(deltaWithStats);

            processor().processData(i0022Message);

            fail();
        } catch (Exception exception) {
            verify(repository(), times(1)).findAll();
            verify(parser(), times(1)).parse(i0022Message);
            verify(deltaExtractor(), times(1)).getDeltaWithStats(currentReferenceData, newReferenceData);
            verify(changeValidator(), times(1)).validate(deltaWithStats);
            verify(updater(), never()).update(any());
            verify(cache(), never()).refresh();
            verify(deltaProcessor(), never()).processDelta(any());
        }
    }


    @Test
    public void shouldStopProcessingIfUpdateFailed() {
        try {
            when(repository().findAll()).thenReturn(currentReferenceData);
            when(parser().parse(i0022Message)).thenReturn(newReferenceData);
            when(deltaExtractor().getDeltaWithStats(currentReferenceData, newReferenceData)).thenReturn(deltaWithStats);

            doThrow(new ReferenceDataProcessingException("Test")).when(updater()).update(newReferenceData);

            processor().processData(i0022Message);

            fail();
        } catch (Exception exception) {
            verify(repository(), times(1)).findAll();
            verify(parser(), times(1)).parse(i0022Message);
            verify(deltaExtractor(), times(1)).getDeltaWithStats(currentReferenceData, newReferenceData);
            verify(changeValidator(), times(1)).validate(deltaWithStats);
            verify(updater(), times(1)).update(newReferenceData);
            verify(cache(), never()).refresh();
            verify(deltaProcessor(), never()).processDelta(any());
        }
    }

    @Test
    public void shouldNotUpdateDeltaIfHasNoCurrentReferenceData() {

        deltaWithStats = new DeltaWithStats<>(0, 1, getDelta());

        shouldNotUpdateDelta();
    }

    private void shouldNotUpdateDelta() {

        when(repository().findAll()).thenReturn(currentReferenceData);
        when(parser().parse(i0022Message)).thenReturn(newReferenceData);
        when(deltaExtractor().getDeltaWithStats(currentReferenceData, newReferenceData)).thenReturn(deltaWithStats);

        processor().processData(i0022Message);

        InOrder inOrder = inOrder(repository(), parser(), deltaExtractor(), changeValidator(), updater(), cache());

        inOrder.verify(repository()).findAll();
        inOrder.verify(parser()).parse(i0022Message);
        inOrder.verify(deltaExtractor()).getDeltaWithStats(currentReferenceData, newReferenceData);
        inOrder.verify(changeValidator()).validate(deltaWithStats);
        inOrder.verify(updater()).update(newReferenceData);
        inOrder.verify(cache()).refresh();

        verify(deltaProcessor(), never()).processDelta(any());
    }

}