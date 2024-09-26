package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.cache.SecondarySizeCache;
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
public class SecondarySizesDeltaUpdaterTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SecondarySizeCache secondarySizeCache;

    @InjectMocks
    private SecondarySizesDeltaUpdater secondarySizesDeltaUpdater;

    @Test
    public void shouldUpdateProductSecondarySizeForAddedSecondarySizeDelta() {
        SizesDelta addedSecondarySizeDelta = new SizesDelta(getDefaultSizes(), emptyMap(), emptyMap());
        secondarySizesDeltaUpdater.updateDelta(addedSecondarySizeDelta);
        verify(secondarySizeCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductSecondarySizes(addedSecondarySizeDelta);
    }

    @Test
    public void shouldUpdateProductSecondarySizeForRemovedSecondarySizeDelta() {
        SizesDelta removedSecondarySizeDelta = new SizesDelta(emptyMap(), getDefaultSizes(), emptyMap());
        secondarySizesDeltaUpdater.updateDelta(removedSecondarySizeDelta);
        verify(secondarySizeCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductSecondarySizes(removedSecondarySizeDelta);
    }

    @Test
    public void shouldUpdateProductSecondarySizeForChangedSecondarySizeDelta() {
        SizesDelta changedSecondarySizeDelta = new SizesDelta(emptyMap(), emptyMap(), getDefaultSizes());
        secondarySizesDeltaUpdater.updateDelta(changedSecondarySizeDelta);
        verify(secondarySizeCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductSecondarySizes(changedSecondarySizeDelta);
    }
}