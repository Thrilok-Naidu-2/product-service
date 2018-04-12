package com.marksandspencer.pack.service;



import com.marksandspencer.pack.domain.ProductPack;

import java.util.List;

public interface ProductPackService {

    List<ProductPack> getProductPacksByProductId(final String productId);
}
