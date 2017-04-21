package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductForm;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.format.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
		list_one.setArticleNo("1234");
		list_one.setArticleDescription("Lovely black dress");
		list_one.setArticleType("Dress");

		final ProductListing list_two = new ProductListing();
		list_two.setArticleNo("78945");
		list_two.setArticleDescription("Suave blue trousers");
		list_two.setArticleType("Trousers");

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
		product.setArticleNo("1234");
		product.setArticleDescription("Trousers");
		product.setArticleCategory("Casual Wear");
		product.setWeight("2 kg");
		product.setParentArticleNo("1-2-1");
		product.setMerchandiseCat("Womenswear");
		product.setUoM("1234");
		product.setCreationStatus("Active");
		product.setArticleType("General");
		return product;
	}

	public static Product createProduct(final ProductForm productForm) {

		final Product product = new Product();

		if (StringUtils.isNotEmpty(productForm.getArticleNo())) {
			product.setArticleNo(productForm.getArticleNo());
		} else {
			product.setArticleNo("ID : " + UUID.randomUUID());
		}
		//ArticleDescription articleDescription = new ArticleDescription();
		//articleDescription.setArticleDesc("Trousers");
		product.setArticleDescription(productForm.getArticleDescription());
		product.setArticleCategory("Casual Wear");
		product.setWeight("2 kg");
		product.setParentArticleNo("1-2-1");
		product.setMerchandiseCat("Womenswear");
		product.setUoM("1234");
		product.setCreationStatus("Active");
		product.setArticleType(productForm.getArticleType());
		product.setCreatedOn(LocalDate.now());
		product.setLastChange(LocalDate.now());
		product.setCreatedTimestamp(LocalDateTime.now());

		return product;
	}
}
