package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductForm;
import com.marksandspencer.product.factory.ProductFactory;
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

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String addProduct(@ModelAttribute(value = "product") final ProductForm productForm) {
		productService.addProduct(ProductFactory.createProduct(productForm));
		return "redirect:/";
	}

	@RequestMapping(value = "/delete/{articleNo}", method = RequestMethod.POST)
	public String deleteProduct(@PathVariable final String articleNo) {
		productService.deleteByArticleNo(articleNo);
		return "redirect:/";
	}
}
