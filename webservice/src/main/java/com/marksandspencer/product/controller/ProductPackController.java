package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.domain.wrappers.response.ProductPackList;
import com.marksandspencer.product.domain.wrappers.response.ProductPacksList;
import com.marksandspencer.product.service.ProductPackService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/products/v1/packs", produces = {"application/json"})
public class ProductPackController {

    private final ProductPackService productPackService;

    public ProductPackController(ProductPackService productPackService) {
        this.productPackService = productPackService;
    }

    /**
     * Get Product Listing.
     * @return {@link ProductPackList}
     */
    @RequestMapping(value = "/listing/id/{productId}", method = RequestMethod.GET, produces = "application/json")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")
            })
    public ResponseEntity<ProductPackList> getProductPacksByProductId(final Pageable pageable, @PathVariable final String productId) {

        return new ResponseEntity(new ProductPackList((PageImpl<ProductPackListing>) productPackService.getProductPackByProductId(pageable, productId)), HttpStatus.OK);
    }

    /**
     * Get ProductPacks List.
     * @return {@link ProductPacksList}
     */

    @RequestMapping(value = "/details/productId/{productId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductPacksList> getProductPackByProductId(final Pageable pageable, @PathVariable final String productId) {

        return new ResponseEntity(new ProductPacksList(productPackService.getProductPacksByProductId(productId)), HttpStatus.OK);
    }
}
