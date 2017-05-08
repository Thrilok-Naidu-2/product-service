package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductForm;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class ProductFactory {

	/**
	 * Create a mock list of products.
	 *
	 * @return list of mocked products
	 */
	public static ArrayList<ProductListing> getProductList() {

		final ArrayList<ProductListing> productList = new ArrayList<ProductListing>();

		final ProductListing list_one = new ProductListing();
		list_one.setProductId("1234");
		list_one.setProductDescription("Lovely black dress");
		list_one.setProductType("Dress");

		final ProductListing list_two = new ProductListing();
		list_two.setProductId("78945");
		list_two.setProductDescription("Suave blue trousers");
		list_two.setProductType("Trousers");

		productList.add(list_one);
		productList.add(list_two);

		return productList;
	}


	/**
	 * The fields of Product with mock data added in.
	 *
	 * @return mocked product object
	 */

	public static Product getProduct() {
		final Product product = new Product();
		product.setProductId("1234");
		product.setProductDescription("Trousers");
		product.setProductCategory("Casual Wear");
		product.setWeight("2 kg");
		product.setParentProductId("1-2-1");
		product.setMerchandiseCat("Womenswear");
		product.setBarcode("1234");
		product.setStatus("Active");
		product.setProductType("General");
		product.setCreatedOn(LocalDate.now());
		product.setLastChange(LocalDate.now());
		product.setCreatedTimestamp(LocalDateTime.now());
		return product;
	}

	public static Product createProduct(final ProductForm productForm) {

		final Product product = new Product();

		if (StringUtils.isNotEmpty(productForm.getProductId())) {
			product.setProductId(productForm.getProductId());
		} else {
			product.setProductId("ID : " + UUID.randomUUID());
		}
		//ProductDescription productDescription = new ProductDescription();
		//productDescription.setProductDesc("Trousers");
		product.setProductDescription(productForm.getProductDescription());
		product.setProductCategory("Casual Wear");
		product.setWeight("2 kg");
		product.setParentProductId("1-2-1");
		product.setMerchandiseCat("Womenswear");
		product.setBarcode("1234");
		product.setStatus("Active");
		product.setProductType(productForm.getProductType());
		product.setCreatedOn(LocalDate.now());
		product.setLastChange(LocalDate.now());
		product.setCreatedTimestamp(LocalDateTime.now());

		return product;
	}
}
