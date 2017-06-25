package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductForm;
import com.marksandspencer.product.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;


@Controller
public class ProductWebController {

	private final ProductService productService;

	public ProductWebController(final ProductService productService) {
		this.productService = productService;
	}

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public ModelAndView getAllProducts(final ModelAndView mv, final Pageable pageable) {
		mv.addObject("listing", productService.getProductsListings(pageable));
		mv.addObject("product", new ProductForm());
		mv.setViewName("productRegistry");

		return mv;
	}

	/**
	 * We don't want users to save any products to the database but will leave here for local testing purposes.
	 *
	 * @param productForm
	 * 		quick form to add product
	 * @return maps to the web page
	 */
	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String addProduct(@ModelAttribute(value = "product") final ProductForm productForm) {
		// productService.addProduct(ProductFactory.createProduct(productForm));
		return "redirect:/";
	}

	/**
	 * We don't want users to delete any products to the database but will leave here for local testing purposes.
	 *
	 * @param productId
	 * 		product to delete
	 * @return maps to web page
	 */
	@RequestMapping(value = "/delete/{productId}", method = RequestMethod.POST)
	public String deleteProduct(@PathVariable final String productId) {
//		productService.deleteByProductId(productId);
		return "redirect:/";
	}
}
