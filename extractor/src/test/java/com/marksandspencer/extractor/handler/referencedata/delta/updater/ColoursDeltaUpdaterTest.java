package com.marksandspencer.extractor.handler.referencedata.delta.updater;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.marksandspencer.extractor.factory.ReferenceDataDeltaFactory.getDefaultColours;
import static java.util.Collections.emptyMap;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ColoursDeltaUpdaterTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ColourCache colourCache;

    @InjectMocks
    private ColoursDeltaUpdater coloursDeltaUpdater;

    @Test
    public void shouldUpdateProductColourForAddedColourDelta() {
        ColoursDelta addedColourDelta = new ColoursDelta(getDefaultColours(), emptyMap(), emptyMap());
        coloursDeltaUpdater.updateDelta(addedColourDelta);
        verify(colourCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductColours(addedColourDelta);
    }

    @Test
    public void shouldUpdateProductColourForRemovedColourDelta() {
        ColoursDelta removedColourDelta = new ColoursDelta(emptyMap(), getDefaultColours(), emptyMap());
        coloursDeltaUpdater.updateDelta(removedColourDelta);
        verify(colourCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductColours(removedColourDelta);
    }

    @Test
    public void shouldUpdateProductColourForChangedColourDelta() {
        ColoursDelta changedColourDelta = new ColoursDelta(emptyMap(), emptyMap(), getDefaultColours());
        coloursDeltaUpdater.updateDelta(changedColourDelta);
        verify(colourCache, times(1)).refresh();
        verify(productRepository, times(1)).updateProductColours(changedColourDelta);
    }
}
