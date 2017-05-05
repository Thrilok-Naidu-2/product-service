package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductForm;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;

import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ProductWebControllerTest {

	@Mock
	private ProductService productServiceMock;

	@InjectMocks
	private ProductWebController productWebController;

	private MockMvc mockMvc;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		this.mockMvc = MockMvcBuilders.standaloneSetup(productWebController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).build();
	}

    @Test
    public void shouldGetProductListing() throws Exception {
		final Page<ProductListing> listing = ProductFactory.getProductList();
		PageRequest pageRequest = new PageRequest(0,7);
        given(productServiceMock.getProductsListings(any())).willReturn(ProductFactory.getProductList());
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("productRegistry"))
				.andExpect(model().attribute("listing", is(listing)))
                .andExpect(model().attributeExists("listing"));

    }

    @Test
    public void shouldAddProduct() throws Exception {
		final ProductForm productForm = getProductForm();
		final Product product = ProductFactory.createProduct(productForm);
        given(productServiceMock.addProduct(any())).willReturn(product);
        mockMvc.perform(post("/save/").param("articleNo", productForm.getArticleNo())
                .param("articleType", productForm.getArticleType())
                .param("articleDescription", productForm.getArticleDescription()))
                .andExpect(status().is3xxRedirection());
        verify(productServiceMock, atLeastOnce()).addProduct(any());
    }

	@Test
	public void shouldDeleteProduct() throws Exception {
		mockMvc.perform(post("/delete/{articleNo}", "8A9B001"))
				.andExpect(status().is3xxRedirection());
		verify(productServiceMock, atLeastOnce()).deleteByArticleNo("8A9B001");
	}

	private ProductForm getProductForm() {
		final ProductForm productForm = new ProductForm();
		productForm.setArticleNo("8A9B001");
		productForm.setArticleType("Shoes");
		productForm.setArticleDescription("Sporting shoes");
		return productForm;
	}
}
