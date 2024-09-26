package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import com.marksandspencer.dataextract.helper.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class StatusEventExtractQueries implements DataExtractQueries<ProductStatusEvent> {

    private final StatusEventRepository statusEventRepository;

    @Autowired
    public StatusEventExtractQueries(final StatusEventRepository statusEventRepository) {
        this.statusEventRepository = statusEventRepository;
    }

    @Override
    public long count(final String status) {
        return statusEventRepository.countByStatusAndAssortmentListTypeIn(status, Constant.VALID_ASSORTMENTLISTTYPES);
    }

    @Override
    public Page<ProductStatusEvent> findAll(final Pageable pageable, final String status) {
        return statusEventRepository.findByStatusAndAssortmentListTypeIn(status, Constant.VALID_ASSORTMENTLISTTYPES, pageable);
    }

}
