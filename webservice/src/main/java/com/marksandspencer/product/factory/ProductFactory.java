package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductForm;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductFactory {

	static final String DEFAULT_ARTICLE_NUMBER = "1234";

	/**
	 * Create a mock list of products.
	 *
	 * @return list of mocked products
	 */
	public static PageImpl<ProductListing> getProductList() {
		//TODO - return a pageable object

		/*final ArrayList<ProductListing> productList = new ArrayList<ProductListing>();

		final ProductListing list_one = new ProductListing();
		list_one.setArticleNo(DEFAULT_ARTICLE_NUMBER);
		list_one.setArticleDescription("Lovely black dress");
		list_one.setArticleType("Dress");

		final ProductListing list_two = new ProductListing();
		list_two.setArticleNo("78945");
		list_two.setArticleDescription("Suave blue trousers");
		list_two.setArticleType("Trousers");

		productList.add(list_one);
		productList.add(list_two);

		return productList;*/



		final List<ProductListing> productListings  = new ArrayList<ProductListing>();

		final ProductListing list_one = new ProductListing();
		list_one.setArticleNo("1234");
		list_one.setArticleDescription("Lovely black dress");
		list_one.setArticleType("Dress");

		final ProductListing list_two = new ProductListing();
		list_two.setArticleNo("78945");
		list_two.setArticleDescription("Suave blue trousers");
		list_two.setArticleType("Trousers");

		productListings.add(list_one);
		productListings.add(list_two);

		final PageImpl<ProductListing> pageProductListings;
		pageProductListings = new PageImpl<ProductListing>(productListings);

		return pageProductListings;
	}

	public static List<Product> getProductsList() {
		final List list = new ArrayList();
		list.add(ProductFactory.getProduct(DEFAULT_ARTICLE_NUMBER));
		list.add(ProductFactory.getProduct("5678"));
		return list;
	}

	/**
	 * Default Product.
	 *
	 * @return default mock product object
	 */
	public static Product getProduct() {
		return ProductFactory.getProduct(DEFAULT_ARTICLE_NUMBER);
	}

	/**
	 * The fields of Product with mock data added in.
	 *
	 * @return mocked product object
	 */

	public static Product getProduct(final String articleNo) {
		final Product product = new Product();
		product.setArticleNo(articleNo);
		product.setArticleDescription("Trousers");
		product.setArticleCategory("Casual Wear");
		product.setWeight("2 kg");
		product.setParentArticleNo("1-2-1");
		product.setMerchandiseCat("Womenswear");
		product.setBarcode("1234");
		product.setStatus("Active");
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
		product.setBarcode("1234");
		product.setStatus("Active");
		product.setArticleType(productForm.getArticleType());
		product.setCreatedOn(LocalDate.now());
		product.setLastChange(LocalDate.now());
		product.setCreatedTimestamp(LocalDateTime.now());

		return product;
	}
}
