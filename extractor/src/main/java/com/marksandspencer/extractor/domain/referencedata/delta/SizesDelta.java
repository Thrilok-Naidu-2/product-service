package com.marksandspencer.extractor.domain.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Map;

public class SizesDelta implements ReferenceDataDelta {

	private final Map<SizeLookupKey, Size> sizesAdded;

	private final Map<SizeLookupKey, Size> sizesRemoved;

	private final Map<SizeLookupKey, Size> sizesChanged;

	public SizesDelta(final Map<SizeLookupKey, Size> sizesAdded, final Map<SizeLookupKey, Size> sizesRemoved, final Map<SizeLookupKey, Size> sizesChanged) {
		this.sizesAdded = sizesAdded;
		this.sizesRemoved = sizesRemoved;
		this.sizesChanged = sizesChanged;
	}

	public Map<SizeLookupKey, Size> getSizesAdded() {
		return sizesAdded;
	}

	public Map<SizeLookupKey, Size> getSizesRemoved() {
		return sizesRemoved;
	}

	public Map<SizeLookupKey, Size> getSizesChanged() {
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
