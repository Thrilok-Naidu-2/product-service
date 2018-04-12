package com.marksandspencer.pack.controller;



import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.wrappers.response.ProductPacksList;
import com.marksandspencer.pack.service.ProductPackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/packs/", produces = {"application/json"})
public class ProductPackController {

    private final ProductPackService productPackService;

    public ProductPackController(ProductPackService productPackService) {
        this.productPackService = productPackService;
    }


    /**
     * Get Product packs based on productId.
     * @param productId is a pack identifier.
     * @return {@link List <ProductPack>}
     */

    @RequestMapping(value = "/v1/details", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductPack> getPacksByProductId (@RequestParam(value = "productId") final String productId) {

        return new ResponseEntity(new ProductPacksList (productPackService.getProductPacksByProductId(productId)), HttpStatus.OK);
    }
}
