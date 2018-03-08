package com.marksandspencer.extractor.handler.referencedata;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public abstract class AbstractReferenceDataUpdater<T> implements ReferenceDataUpdater<T> {

	protected final MongoRepository<T, String> repository;

	public AbstractReferenceDataUpdater(final MongoRepository<T, String> repository) {
		this.repository = repository;
	}

	@Override
	public void update(final List<T> referenceData) {

		//TODO this is simplified implementation for the first iteration. Removes all documents and adds the new ones.
		//TODO Could be improved later to remove only the not needed ones, to allow data availability at any point of time.
		//TODO If the Product update will be from cache, that delete improvement is not that high priority/necessary, however could be still a more resilient solution.

		repository.deleteAll();

		repository.save(referenceData);

	}
}
