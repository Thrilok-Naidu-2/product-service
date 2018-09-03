package com.marksandspencer.dataextract.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DataExtractQueries<T> {

	long count(String status);

	Page<T> findAllByMatchSortGroup(Pageable pageable, String status);
}
