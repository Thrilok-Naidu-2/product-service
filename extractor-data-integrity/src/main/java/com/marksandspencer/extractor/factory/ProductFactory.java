package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.enums.ProductCategory;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.projection.ProductIdWithCategory;
import org.springframework.data.projection.ProjectionFactory;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;

import java.util.ArrayList;
import java.util.List;


public class ProductFactory {

	static ProjectionFactory factory = new SpelAwareProxyProjectionFactory();

	public static List<Product> getSingleArticleProductList() {

		List<Product> products = new ArrayList<>();
		Product product = new Product();
		product.setProductId("000000021200085699");
		product.setProductCategory(ProductCategory.SINGLE_ART);
		products.add(product);

		product = new Product();
		product.setProductId("000000021200085799");
		product.setProductCategory(ProductCategory.SINGLE_ART);
		products.add(product);

		product = new Product();
		product.setProductId("000000000020085678");
		product.setProductCategory(ProductCategory.SINGLE_ART);
		products.add(product);
		return products;

	}

	public static List<Product> getSalesSetArticleProductList() {

		List<Product> products = new ArrayList<>();

		Product product = new Product();
		product.setProductId("000000000060029668");
		product.setProductCategory(ProductCategory.SALES_SET);
		products.add(product);

		return products;

	}

	public static List<Product> getVariantProductList() {

		List<Product> products = new ArrayList<>();
		Product product = new Product();
		product.setProductId("000000021200085699");
		product.setProductCategory(ProductCategory.VARIANT_ART);
		products.add(product);

		product = new Product();
		product.setProductId("000000021200085799");
		product.setProductCategory(ProductCategory.VARIANT_ART);
		products.add(product);

		product = new Product();
		product.setProductId("000000021200085899");
		product.setProductCategory(ProductCategory.VARIANT_ART);
		products.add(product);

		product = new Product();
		product.setProductId("000000020041885001");
		product.setProductCategory(ProductCategory.VARIANT_ART);
		products.add(product);
		return products;

	}

	public static List<ProductIdWithCategory> getProductIdWithCategoryList() {

		List<ProductIdWithCategory> productIdWithCategories = new ArrayList<>();
		ProductIdWithCategory productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000021200085699");
		productIdWithCategory.setProductCategory(ProductCategory.VARIANT_ART);
		productIdWithCategories.add(productIdWithCategory);

		productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000021200085799");
		productIdWithCategory.setProductCategory(ProductCategory.VARIANT_ART);
		productIdWithCategories.add(productIdWithCategory);

		productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000021200085899");
		productIdWithCategory.setProductCategory(ProductCategory.VARIANT_ART);
		productIdWithCategories.add(productIdWithCategory);

		productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000020041885001");
		productIdWithCategory.setProductCategory(ProductCategory.VARIANT_ART);
		productIdWithCategories.add(productIdWithCategory);

		productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000021200085699");
		productIdWithCategory.setProductCategory(ProductCategory.SINGLE_ART);
		productIdWithCategories.add(productIdWithCategory);

		productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000021200085799");
		productIdWithCategory.setProductCategory(ProductCategory.SINGLE_ART);
		productIdWithCategories.add(productIdWithCategory);

		productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000000020085678");
		productIdWithCategory.setProductCategory(ProductCategory.SINGLE_ART);
		productIdWithCategories.add(productIdWithCategory);

		productIdWithCategory = factory.createProjection(ProductIdWithCategory.class);
		productIdWithCategory.setProductId("000000000060029668");
		productIdWithCategory.setProductCategory(ProductCategory.SALES_SET);
		productIdWithCategories.add(productIdWithCategory);

		return productIdWithCategories;

	}

}
