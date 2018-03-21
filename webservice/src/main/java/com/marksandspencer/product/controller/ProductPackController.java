package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.domain.wrappers.response.ProductPackList;
import com.marksandspencer.product.service.ProductPackService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json"})
public class ProductPackController {

    private final ProductPackService productPackService;

    public ProductPackController(ProductPackService productPackService) {
        this.productPackService = productPackService;
    }

    /**
     * Get Product Listing.
     * @return {@link ProductPackList}
     */
    @RequestMapping(value = "/v1/listing/packs/id/{productId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductPackList> getProductPacksByProductId(final Pageable pageable, @PathVariable final String productId) {
        return new ResponseEntity(new ProductPackList((PageImpl<ProductPackListing>) productPackService.getProductPackByProductId(pageable, productId)), HttpStatus.OK);
    }
}
