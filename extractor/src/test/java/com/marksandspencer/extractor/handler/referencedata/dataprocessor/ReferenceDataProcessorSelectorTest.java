package com.marksandspencer.extractor.handler.referencedata.dataprocessor;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import com.marksandspencer.extractor.parser.referencedata.I0022MessageUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReferenceDataProcessorSelectorTest {

    @Mock
    private ColoursDataProcessor coloursDataProcessor;

    @Mock
    private PrimarySizesDataProcessor primarySizesDataProcessor;

    @Mock
    private SecondarySizesDataProcessor secondarySizesDataProcessor;

    @Mock
    private FlexibleAttributesDataProcessor flexibleAttributesDataProcessor;

    @Mock
    private I0022MessageUtils i0022MessageUtils;

    @InjectMocks
    private ReferenceDataProcessorSelector referenceDataProcessorSelector;

    @Mock
    private I0022Message i0022Message;

    @Test
    public void selectColourProcessor() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.COLOUR);

        ReferenceDataProcessor referenceDataProcessor = referenceDataProcessorSelector.selectDataProcessor(i0022Message);

        assertSame(coloursDataProcessor, referenceDataProcessor);
    }

    @Test
    public void selectPrimarySizeProcessor() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.PRIMARY_SIZE);

        ReferenceDataProcessor referenceDataProcessor = referenceDataProcessorSelector.selectDataProcessor(i0022Message);

        assertSame(primarySizesDataProcessor, referenceDataProcessor);
    }

    @Test
    public void selectSecondarySizeProcessor() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.SECONDARY_SIZE);

        ReferenceDataProcessor referenceDataProcessor = referenceDataProcessorSelector.selectDataProcessor(i0022Message);

        assertSame(secondarySizesDataProcessor, referenceDataProcessor);
    }

    @Test
    public void selectFlexibleAttributeProcessor() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(ReferenceDataType.FLEXIBLE_ATTRIBUTE);

        ReferenceDataProcessor referenceDataProcessor = referenceDataProcessorSelector.selectDataProcessor(i0022Message);

        assertSame(flexibleAttributesDataProcessor, referenceDataProcessor);
    }

    @Test
    public void propagatesException() {
        when(i0022MessageUtils.getReferenceDataType(i0022Message)).thenReturn(null);
        assertThrows(Exception.class, () -> referenceDataProcessorSelector.selectDataProcessor(i0022Message));
    }

}