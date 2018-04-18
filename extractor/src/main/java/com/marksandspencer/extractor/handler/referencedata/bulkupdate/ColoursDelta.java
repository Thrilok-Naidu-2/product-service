package com.marksandspencer.extractor.handler.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;

import java.util.Collection;

public class ColoursDelta {

	private final Collection<Colour> coloursAdded;

	private final Collection<Colour> coloursRemoved;

	private final Collection<Colour> coloursChanged;

	public ColoursDelta(final Collection<Colour> coloursAdded, final Collection<Colour> coloursRemoved, final Collection<Colour> coloursChanged) {
		this.coloursAdded = coloursAdded;
		this.coloursRemoved = coloursRemoved;
		this.coloursChanged = coloursChanged;
	}

	public Collection<Colour> getColoursAdded() {
		return coloursAdded;
	}

	public Collection<Colour> getColoursRemoved() {
		return coloursRemoved;
	}

	public Collection<Colour> getColoursChanged() {
		return coloursChanged;
	}
}
