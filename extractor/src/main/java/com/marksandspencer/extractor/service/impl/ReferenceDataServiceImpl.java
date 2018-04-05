package com.marksandspencer.extractor.service.impl;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.cache.PrimarySizeCache;
import com.marksandspencer.extractor.cache.SecondarySizeCache;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.service.ReferenceDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReferenceDataServiceImpl implements ReferenceDataService {

    private ColourCache colourCache;

    private PrimarySizeCache primarySizeCache;

    private SecondarySizeCache secondarySizeCache;

    public ReferenceDataServiceImpl() {}

    @Autowired
    public ReferenceDataServiceImpl(final ColourCache colourCache, final PrimarySizeCache primarySizeCache, final SecondarySizeCache secondarySizeCache) {
        this.colourCache = colourCache;
        this.primarySizeCache = primarySizeCache;
        this.secondarySizeCache = secondarySizeCache;
    }

    @Override
    public Colour getColour(final String colourCode) {

        return colourCache.getColour(colourCode);
    }

    @Override
    public Size getPrimarySize(final String rangeCode, final String sizeDescriptionId) {

        return primarySizeCache.getSize(new SizeCacheKey(rangeCode, sizeDescriptionId));
    }

    @Override
    public Size getSecondarySize(final String rangeCode, final String sizeDescriptionId) {

        return secondarySizeCache.getSize(new SizeCacheKey(rangeCode, sizeDescriptionId));
    }
}
