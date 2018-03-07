package com.marksandspencer.extractor.handler.referencedata;

import com.marksandspencer.extractor.domain.persistence.referencedata.ProductReferenceData;
import com.marksandspencer.extractor.repository.ReferenceDataRepository;

import java.util.List;

public abstract class AbstractReferenceDataUpdater<T> implements ReferenceDataUpdater<T> {

	protected final ReferenceDataRepository repository;

	protected abstract void updatePart(ProductReferenceData referenceData, T referenceDataPart);

	public AbstractReferenceDataUpdater(final ReferenceDataRepository repository) {
		this.repository = repository;
	}

	//TODO this will be changed to have separate collections for different types
	@Override
	public void update(final T referenceDataPart) {

		ProductReferenceData referenceData = getReferenceData();

		incrementId(referenceData);

		updatePart(referenceData, referenceDataPart);

		save(referenceData);
	}

	private ProductReferenceData getReferenceData() {
		List<ProductReferenceData> retrievedReferenceData = repository.findAll();

		return retrievedReferenceData.isEmpty() ? new ProductReferenceData() : retrievedReferenceData.get(0);
	}

	private void incrementId(ProductReferenceData referenceData) {
		referenceData.setId(referenceData.getId() + 1);
	}

	private void save(final ProductReferenceData referenceData) {
		repository.save(referenceData);
	}

}
