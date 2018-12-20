package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;

import java.time.Instant;
import java.util.List;

public interface ProductRepositoryDistinct {
	List<SourceTransactionIdCount> findSourceTransactionIdsBetweenDates(Instant dateFrom, Instant dateTo, List<String> iDocsListFromSap);

}

