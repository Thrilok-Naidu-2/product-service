package com.marksandspencer.extractor.domain.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Map;

public class SizesDelta implements ReferenceDataDelta {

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

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("sizesAdded", sizesAdded)
				.append("sizesRemoved", sizesRemoved)
				.append("sizesChanged", sizesChanged)
				.toString();
	}
}
