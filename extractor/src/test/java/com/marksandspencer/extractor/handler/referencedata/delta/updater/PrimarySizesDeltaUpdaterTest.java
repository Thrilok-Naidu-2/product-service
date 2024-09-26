package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultSizes;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PrimarySizesDeltaUpdaterTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PrimarySizeCache primarySizeCache;

    @InjectMocks
    private PrimarySizesDeltaUpdater primarySizesDeltaUpdater;

    @Test
    public void shouldUpdateProductPrimarySizeForAddedPrimarySizeDelta() {
        SizesDelta addedPrimarySizeDelta = new SizesDelta(getDefaultSizes(), emptyMap(), emptyMap());
        primarySizesDeltaUpdater.updateDelta(addedPrimarySizeDelta);
        verify(primarySizeCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductPrimarySizes(addedPrimarySizeDelta);
    }

    @Test
    public void shouldUpdateProductPrimarySizeForRemovedPrimarySizeDelta() {
        SizesDelta removedPrimarySizeDelta = new SizesDelta(emptyMap(), getDefaultSizes(), emptyMap());
        primarySizesDeltaUpdater.updateDelta(removedPrimarySizeDelta);
        verify(primarySizeCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductPrimarySizes(removedPrimarySizeDelta);
    }

    @Test
    public void shouldUpdateProductPrimarySizeForChangedPrimarySizeDelta() {
        SizesDelta changedPrimarySizeDelta = new SizesDelta(emptyMap(), emptyMap(), getDefaultSizes());
        primarySizesDeltaUpdater.updateDelta(changedPrimarySizeDelta);
        verify(primarySizeCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductPrimarySizes(changedPrimarySizeDelta);
    }
}