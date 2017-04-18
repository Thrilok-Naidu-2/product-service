package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductForm;
import org.apache.commons.lang3.StringUtils;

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
		list_one.setName("Black Dress");
		list_one.setDescription("Lovely black dress");

		final ProductListing list_two = new ProductListing();
		list_two.setProductId("78945");
		list_two.setName("Blue Trousers");
		list_two.setDescription("Suave blue trousers");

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
		product.setName("Black Dress");
		product.setDescription("Lovely black dress");
		product.setDepartment("Womenswear");
		product.setBarcode("1234");
		product.setDimensions("XXL");
		product.setMerchandisingHierarchy("High End");
		product.setOtherProducts("ladies Boots");
		product.setProductHierarchy("High End");
		product.setProductType("General");
		product.setStatus("Active");

		return product;
	}

	public static Product createProduct(final ProductForm productForm) {

		final Product product = new Product();

		if (StringUtils.isNotEmpty(productForm.getProductId())) {
			product.setProductId(productForm.getProductId());
		} else {
			product.setName(("ID : " + UUID.randomUUID()));
		}
		product.setName(productForm.getName());
		product.setDescription(productForm.getDescription());
		product.setDepartment("Womenswear");
		product.setBarcode("1234");
		product.setDimensions("XXL");
		product.setMerchandisingHierarchy("High End");
		product.setOtherProducts("ladies Boots");
		product.setProductHierarchy("In pants section");
		product.setProductType("General");
		product.setStatus("Active");

		return product;
	}
}
