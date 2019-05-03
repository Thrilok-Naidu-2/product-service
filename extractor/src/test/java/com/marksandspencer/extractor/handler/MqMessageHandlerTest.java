package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import com.marksandspencer.extractor.repository.referencedata.FlexibleAttributeRepository;
import com.marksandspencer.extractor.repository.referencedata.PrimarySizeRepository;
import com.marksandspencer.extractor.repository.referencedata.SecondarySizeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class MqMessageHandlerTest {

    @Mock
    private I0022MessageUtils i0022MessageUtils;

    @Mock
    private ColourRepository colourRepository;

    @Mock
    private PrimarySizeRepository primarySizeRepository;

    @Mock
    private SecondarySizeRepository secondarySizeRepository;

    @Mock
    private FlexibleAttributeRepository flexibleAttributeRepository;

    @Mock
    private I0022Message i0022Message;

    private MqMessageHandler mqMessageHandler;

    private static final Instant TIME_1 = Instant.parse("2018-09-01T10:00:00.00Z");

    private static final Instant TIME_2 = Instant.parse("2018-09-01T09:00:00.00Z");

    @BeforeEach
    public void setup() {
        mqMessageHandler = new MqMessageHandler(i0022MessageUtils, colourRepository, primarySizeRepository, secondarySizeRepository, flexibleAttributeRepository);
    }

    @Test
    public void shouldReturnTrueForLatestMessage() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.COLOUR);
        when(i0022MessageUtils.getMessageTimestamp(i0022Message)).thenReturn(TIME_1);
        final ColourGroup colourGroup = mock(ColourGroup.class);
        when(colourGroup.getLastUpdatedSource()).thenReturn(TIME_2);
        when(colourRepository.findTopByOrderByLastUpdated()).thenReturn(colourGroup);

        assertTrue(mqMessageHandler.shouldProcess(i0022Message));
    }

    @Test
    public void shouldNotReturnTrueForOldMessage() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.COLOUR);
        when(i0022MessageUtils.getMessageTimestamp(i0022Message)).thenReturn(TIME_2);
        final ColourGroup colourGroup = mock(ColourGroup.class);
        when(colourGroup.getLastUpdatedSource()).thenReturn(TIME_1);
        when(colourRepository.findTopByOrderByLastUpdated()).thenReturn(colourGroup);

        assertFalse(mqMessageHandler.shouldProcess(i0022Message));
    }

    @Test
    public void shouldReturnTrueWhenDatabaseRecordIsNull() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.COLOUR);
        when(i0022MessageUtils.getMessageTimestamp(i0022Message)).thenReturn(TIME_1);
        when(colourRepository.findTopByOrderByLastUpdated()).thenReturn(null);

        assertTrue(mqMessageHandler.shouldProcess(i0022Message));
    }

    @Test
    public void shouldChooseColourRepository() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.COLOUR);
        mqMessageHandler.getDatabaseRecord(i0022Message);

        verify(colourRepository, times(1)).findTopByOrderByLastUpdated();
    }

    @Test
    public void shouldChoosePrimarySizeRepository() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.PRIMARY_SIZE);
        mqMessageHandler.getDatabaseRecord(i0022Message);

        verify(primarySizeRepository, times(1)).findTopByOrderByLastUpdated();
    }

    @Test
    public void shouldChooseSecondarySizeRepository() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.SECONDARY_SIZE);
        mqMessageHandler.getDatabaseRecord(i0022Message);

        verify(secondarySizeRepository, times(1)).findTopByOrderByLastUpdated();
    }

    @Test
    public void shouldChooseFlexibleAttributeRepository() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.FLEXIBLE_ATTRIBUTE);
        mqMessageHandler.getDatabaseRecord(i0022Message);
        verify(flexibleAttributeRepository, times(1)).findTopByOrderByLastUpdated();
    }

    @Test
    public void propagatesException() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(null);
        assertThrows(Exception.class, () -> mqMessageHandler.getDatabaseRecord(i0022Message));
    }

}