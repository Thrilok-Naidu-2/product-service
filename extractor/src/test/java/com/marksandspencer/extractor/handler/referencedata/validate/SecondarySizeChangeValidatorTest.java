package com.marksandspencer.extractor.handler.referencedata.validate;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.marksandspencer.extractor.domain.referencedata.delta.DeltaWithStats;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.exception.ReferenceDataValidationException;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductBulkUpdateCount;
import com.marksandspencer.extractor.repository.referencedata.bulkupdate.ProductSecondarySizesBulkUpdater;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.data.util.Pair;

import java.util.List;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizeDelta;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SecondarySizeChangeValidatorTest {

    private static final int MAX_CHANGE_PERCENTAGE = 20;

    private static final int PRODUCT_MAX_CHANGE_PERCENTAGE = 5;

    private static final String MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE = "Reference data bulk update of product has exceeded the threshold percentage";

    private static final SizesDelta DEFAULT_SIZES_DELTA = getDefaultSizeDelta();

    @Mock
    private ProductSecondarySizesBulkUpdater productSecondarySizesBulkUpdater;

    @Mock
    private ProductBulkUpdateCount productBulkUpdateCount;

    @Mock
    private List<Pair<Query, UpdateDefinition>> updateQuery;

    private ReferenceDataChangeValidator<SizesDelta> secondarySizeChangeValidator;

    @BeforeEach
    public void setUp() {
        secondarySizeChangeValidator = new SecondarySizesChangeValidator(MAX_CHANGE_PERCENTAGE, PRODUCT_MAX_CHANGE_PERCENTAGE, productSecondarySizesBulkUpdater, productBulkUpdateCount);
    }

    @Test
    public void shouldNotThrowExceptionWhenDeltaWithinMaxChangePercentage() {
        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_SIZES_DELTA);
        secondarySizeChangeValidator.validate(deltaWithStats);
    }

    @Test
    public void shouldNotThrowExceptionWhenNoCurrentRefData() {
        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(0, 10, DEFAULT_SIZES_DELTA);
        secondarySizeChangeValidator.validate(deltaWithStats);
    }

    @Test
    public void shouldThrowExceptionWhenDeltaExceedMaxChangePercentage() {
        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(2, 4, DEFAULT_SIZES_DELTA);
        ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));
        assertEquals("Reference data delta has exceeded the threshold percentage", exception.getMessage());
    }

    @Test
    public void shouldThrowExceptionWhenNoDeltaStats() {
        ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(null));
        assertEquals("No change in reference data to process", exception.getMessage());
    }

    @Test
    public void shouldThrowExceptionWhenNoDelta() {
        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(10, 10, null);
        ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));
        assertEquals("No change in reference data to process", exception.getMessage());
    }

    @Test
    public void shouldThrowExceptionWhenNoNewReferenceData() {
        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(10, 0, null);
        ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));
        assertEquals("No change in reference data to process", exception.getMessage());
    }

    @Test
    public void shouldThrowExceptionWhenProductChangeExceedsMaxProductChange() {
        secondarySizeChangeValidator.setMaxProductChangePercentage(PRODUCT_MAX_CHANGE_PERCENTAGE - 1);
        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_SIZES_DELTA);
        when(productBulkUpdateCount.getTheCountInDB()).thenReturn(100L);
        when(productSecondarySizesBulkUpdater.createUpdateOperations(DEFAULT_SIZES_DELTA)).thenReturn(updateQuery);
        when(productBulkUpdateCount.calculateBulkUpdateCount(updateQuery)).thenReturn(5L);
        ReferenceDataValidationException exception = assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));
        assertEquals(MAX_PRODUCT_THRESHOLD_EXCEED_EXCEPTION_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldNotThrowExceptionWhenProductChangeIsEqualToMaxProductChange() {
        final DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_SIZES_DELTA);
        when(productBulkUpdateCount.getTheCountInDB()).thenReturn(100L);
        when(productSecondarySizesBulkUpdater.createUpdateOperations(DEFAULT_SIZES_DELTA)).thenReturn(updateQuery);
        when(productBulkUpdateCount.calculateBulkUpdateCount(updateQuery)).thenReturn(5L);
        secondarySizeChangeValidator.validate(deltaWithStats);
    }

    @Test
    public void shouldNotThrowExceptionWhenProductChangeIsLessThanMaxProductChange() {
        secondarySizeChangeValidator.setMaxProductChangePercentage(PRODUCT_MAX_CHANGE_PERCENTAGE + 1);
        final DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_SIZES_DELTA);
        when(productBulkUpdateCount.getTheCountInDB()).thenReturn(100L);
        doReturn(updateQuery).when(productSecondarySizesBulkUpdater).createUpdateOperations(DEFAULT_SIZES_DELTA);
        when(productBulkUpdateCount.calculateBulkUpdateCount(updateQuery)).thenReturn(5L);
        secondarySizeChangeValidator.validate(deltaWithStats);
    }

    @Test
    public void shouldNotThrowExceptionWhenProductCollectionIsEmpty() {
        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_SIZES_DELTA);
        when(productBulkUpdateCount.getTheCountInDB()).thenReturn(0L);
        secondarySizeChangeValidator.validate(deltaWithStats);
    }

    @Test
    public void shouldLogWhenDeltaExceedMaxChangePercentage() {
        ListAppender<ILoggingEvent> listAppender = startAppender();

        DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(2, 4, DEFAULT_SIZES_DELTA);
        assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));

        List<ILoggingEvent> logsList = listAppender.list;

        assertTrue(logsList.stream().anyMatch(log ->
                log.getFormattedMessage().equals("Secondary Sizes Reference data delta has exceeded the threshold percentage. Reference data update count: 6") && log.getLevel() == Level.WARN));
    }

    @Test
    public void shouldLogWhenProductChangeExceedsMaxProductChange() {
        final ListAppender<ILoggingEvent> listAppender = startAppender();

        secondarySizeChangeValidator.setMaxProductChangePercentage(PRODUCT_MAX_CHANGE_PERCENTAGE - 1);
        final DeltaWithStats<SizesDelta> deltaWithStats = new DeltaWithStats<>(40, 40, DEFAULT_SIZES_DELTA);
        when(productBulkUpdateCount.getTheCountInDB()).thenReturn(100L);
        when(productSecondarySizesBulkUpdater.createUpdateOperations(DEFAULT_SIZES_DELTA)).thenReturn(updateQuery);
        when(productBulkUpdateCount.calculateBulkUpdateCount(updateQuery)).thenReturn(5L);
        assertThrows(ReferenceDataValidationException.class, () -> secondarySizeChangeValidator.validate(deltaWithStats));

        List<ILoggingEvent> logsList = listAppender.list;

        assertTrue(logsList.stream().anyMatch(log ->
                log.getFormattedMessage().equals("Secondary Sizes Reference data bulk update of product has exceeded the threshold percentage. Product update count: 5") && log.getLevel() == Level.WARN));
    }

    ListAppender<ILoggingEvent> startAppender() {
        Logger logger = (Logger) LoggerFactory.getLogger(SecondarySizesChangeValidator.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);
        return listAppender;
    }

}