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

import java.util.Optional;
import java.util.OptionalInt;

@Controller
public class ProductWebController {

	private final ProductService productService;

	private static final int INITIAL_PAGE = 0;
	private static final int INITIAL_PAGE_SIZE = 5;
	private static final int[] PAGE_SIZES = { 5, 10, 20 };

	public ProductWebController(final ProductService productService) {
		this.productService = productService;
	}

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public ModelAndView getAllProducts(final ModelAndView mv, final Pageable pageable) {
		// Evaluate page size. If requested parameter is null, return initial
		// page size





		int pageSize = pageable.getPageSize();
		if (pageSize == 0) {
			pageSize = INITIAL_PAGE_SIZE;
		}
		int pageNumber = pageable.getPageNumber();
		if (pageNumber == 0){
			pageNumber = INITIAL_PAGE;
		}




		mv.addObject("listing", productService.getProductsListings(pageable));
		mv.addObject("product", new ProductForm());
		mv.setViewName("productRegistry");
		mv.addObject("selectedPageSize", pageSize);
		mv.addObject("pageSizes", PAGE_SIZES);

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
