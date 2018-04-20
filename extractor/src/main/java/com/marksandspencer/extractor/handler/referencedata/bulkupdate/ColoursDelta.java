package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;

import java.util.Map;

public class ColoursDelta {

	private final Map<String, Colour> coloursAdded;

	private final Map<String, Colour> coloursRemoved;

	private final Map<String, Colour> coloursChanged;

	public ColoursDelta(final Map<String, Colour> coloursAdded, final Map<String, Colour> coloursRemoved, final Map<String, Colour> coloursChanged) {
		this.coloursAdded = coloursAdded;
		this.coloursRemoved = coloursRemoved;
		this.coloursChanged = coloursChanged;
	}

	public Map<String, Colour> getColoursAdded() {
		return coloursAdded;
	}

	public Map<String, Colour> getColoursRemoved() {
		return coloursRemoved;
	}

	public Map<String, Colour> getColoursChanged() {
		return coloursChanged;
	}
}
