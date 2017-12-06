package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.ProductEnums;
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

import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
		final PageRequest pageRequest = new PageRequest(0, 7);
        given(productServiceMock.getProductsListings(any())).willReturn(listing);
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("productRegistry"))
				.andExpect(model().attribute("listing", is(listing)))
                .andExpect(model().attributeExists("listing"));

    }


	private ProductForm getProductForm() {
		final ProductForm productForm = new ProductForm();
		productForm.setProductId("8A9B001");
		productForm.setProductType(ProductEnums.ProductType.FASHION);
		productForm.setProductDescription("Sporting shoes");
		return productForm;
	}
}
