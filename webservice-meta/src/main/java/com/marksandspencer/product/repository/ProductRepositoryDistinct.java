package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.wrappers.response.SourceTransactionIds;

import java.time.LocalDate;
import java.util.List;

public interface ProductRepositoryDistinct {
    List<SourceTransactionIds> findSourceTransactionIdsBetweenDates(LocalDate dateFrom, LocalDate dateTo);
}

