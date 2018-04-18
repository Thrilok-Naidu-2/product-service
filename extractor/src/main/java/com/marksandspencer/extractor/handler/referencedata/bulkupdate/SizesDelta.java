package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;

import java.util.Map;

public class SizesDelta {

	private final Map<SizeCacheKey, Size> sizesAdded;

	private final Map<SizeCacheKey, Size> sizesRemoved;

	private final Map<SizeCacheKey, Size> sizesChanged;

	public SizesDelta(final Map<SizeCacheKey, Size> sizesAdded, final Map<SizeCacheKey, Size> sizesRemoved, final Map<SizeCacheKey, Size> sizesChanged) {
		this.sizesAdded = sizesAdded;
		this.sizesRemoved = sizesRemoved;
		this.sizesChanged = sizesChanged;
	}

	public Map<SizeCacheKey, Size> getSizesAdded() {
		return sizesAdded;
	}

	public Map<SizeCacheKey, Size> getSizesRemoved() {
		return sizesRemoved;
	}

	public Map<SizeCacheKey, Size> getSizesChanged() {
		return sizesChanged;
	}
}
