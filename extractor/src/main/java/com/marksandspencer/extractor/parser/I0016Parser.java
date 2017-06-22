package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductCustomTax;
import com.marksandspencer.extractor.domain.persistence.ProductRestrictions;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class I0016Parser {
	private String hierarchyLevel8 = "08";


	public List<Product> parse(final I0016Message i0016Message) {
		final List<Product> productList = new ArrayList<>();
		if (i0016Message.getPayload() != null
				&& i0016Message.getPayload().getArticleHeader() != null
				&& i0016Message.getPayload().getArticleHeader().getArticle() != null
				&& i0016Message.getPayload().getArticleHeader().getArticle().size() > 0) {

			final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
			for (I0016Message.Article article : articleHeader.getArticle()) {
				if (isArticleCategoryToProcess(article.getArticleCategory())) {

					final Product product = createProduct(i0016Message, articleHeader, article);
					final ProductCustomTax productCustomTax = createProductCustomTax(article);
					final ProductRestrictions productRestrictions = createProductRestrictions(article);

					product.setProductCustomTax(productCustomTax);
					product.setProductRestrictions(productRestrictions);
					productList.add(product);
				}
			}
		}
		return productList;
	}

	/**
	 * Create a ProductCustomTax object from the article attributes.
	 *
	 * @param article
	 * 		the product to get the attributes from
	 * @return a populated CustomTax object
	 */
	private ProductCustomTax createProductCustomTax(final I0016Message.Article article) {
		final ProductCustomTax productCustomTax = new ProductCustomTax();
		productCustomTax.setCommodityCode(article.getCommodityCode());

		return productCustomTax;
	}

	private ProductRestrictions createProductRestrictions(final I0016Message.Article article) {
		final ProductRestrictions productRestrictions = new ProductRestrictions();

		productRestrictions.setAlcoholIndicator(article.containsAlcohol());
		return productRestrictions;
	}

	private Product createProduct(final I0016Message i0016Message, final I0016Message.ArticleHeader articleHeader, final I0016Message.Article article) {
		final Product product = new Product();
		product.setProductType(articleHeader.getArticleType());
		product.setProductId(article.getArticleNo());
		product.setProductCategory(ProductConstants.productCategoryMap.get(article.getArticleCategory()));
		product.setProductDescriptions(createProductDescriptions(i0016Message, article));
		product.setWeight(article.getNetWeight());
		product.setParentProductId(articleHeader.getParentArticleNo());
		product.setMerchandiseCat(articleHeader.getMerchandiseCat());
		product.setProductType(ProductConstants.productTypeMap.get(articleHeader.getArticleType()));
		product.setCreatedTimestamp(i0016Message.getHeader() != null ? i0016Message.getHeader().getCreatedAt() : null);
		product.setCreatedOn(article.getCreatedOn());
		product.setLastChange(article.getLastChange());
		product.setStatus(ProductConstants.statusCodeMap.get(article.getCreationStatus()));
		product.setStrokeNumber(trimField(article.getStrokeNumber()));
		product.setColourCode(trimField(article.getColourCode()));
		// If the article AnR field contains any value then set outlets to Y, otherwise it will be N
		product.setOutletProduct(article.getaRMethodOutlets() != null && !article.getaRMethodOutlets().isEmpty() ? "Y" : "N");
		product.setAlcoholPercentage(article.getAlcoholPercentage());
		product.setBarcodes(findBarcodes(article));

		for (I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
			if (hierarchyLevel.getHierarchyLevel().equals(hierarchyLevel8)) {
				product.setHierarchyLevel8(hierarchyLevel.getHierarchyNode());
			}
		}
		return product;
	}

	private List<Product.Description> createProductDescriptions(final I0016Message i0016Message, final I0016Message.Article article) {
		final List<Product.Description> productDescriptions = new ArrayList<>();
		// This is the article description aka the 'long' description
		Product.Description description = new Product.Description();
		description.setTextDescType(Product.TextDescType.LONG);
		description.setTextDesc(article.getArticleDescription() != null ? article.getArticleDescription().getArticleDesc() : null);
		productDescriptions.add(description);
		// check if there is a base UoM
		// if so then will match it. if not then skip
		if (article.getBaseUoM() != null && !article.getBaseUoM().isEmpty()) {
			for (I0016Message.Uom uom : article.getUomList()) {
				if (article.getBaseUoM().equals(uom.getUomName())) {
					description = new Product.Description();
					description.setTextDesc(uom.getUoMArtText().getUoMArticleDesc());
					description.setTextDescType(Product.TextDescType.TILL);
					productDescriptions.add(description);
				}
			}
		}
		return productDescriptions;
	}

	private List<String> findBarcodes(final I0016Message.Article article) {
		final List<String> barcodes = new ArrayList<>();
		for (I0016Message.Uom uom : article.getUomList()) {
			if (uom.getEan() != null) {
				for (I0016Message.Ean ean : uom.getEan()) {
					barcodes.add(ean.getIntlArticleNo());
				}
			}
		}
		return barcodes;
	}

	/**
	 * We want to only process certain category types. This has been defined by use cases.
	 *
	 * @param articleCategory
	 * 		the category Id from the product.
	 * @return true if the article should be processed
	 */
	public static boolean isArticleCategoryToProcess(final String articleCategory) {
		return articleCategory.equals("00") || articleCategory.equals("02") || articleCategory.equals("10");
	}

	private String trimField(final String field) {
		return (field == null || field.isEmpty()) ? field : field.trim();
	}

}
