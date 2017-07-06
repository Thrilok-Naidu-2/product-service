package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductCustomTax;
import com.marksandspencer.extractor.domain.persistence.ProductRestrictions;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.marksandspencer.helper.common.CommonUtils.notEmptyCollection;
import static com.marksandspencer.helper.common.CommonUtils.trimField;
import static com.marksandspencer.helper.product.DateParserUtils.formatDate;
import static com.marksandspencer.helper.product.DateParserUtils.formatDateTime;
import static com.marksandspencer.helper.product.ProductUtils.isArticleCategoryToProcess;

@Component
public class I0016Parser {
	private String hierarchyLevel8 = "08";

	@Autowired
	private ProductRepository repository;

	public List<String> getProductIdsToDeleteFromI0016Message(final I0016Message i0016Message) {
		final List<String> deletionIdsList = new ArrayList<>();
		if (i0016MessageNotEmpty(i0016Message)) {
			final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
			if (notEmptyCollection(articleHeader.getArticle())) {
				for (I0016Message.Article article : articleHeader.getArticle()) {
					if (isArticleToDelete(article)) {
						deletionIdsList.add(article.getArticleNo());
					}
				}
			}
		}
		return deletionIdsList;
	}

	public List<Product> parse(final I0016Message i0016Message) {
		final List<Product> productList = new ArrayList<>();
		if (i0016MessageNotEmpty(i0016Message)) {

			final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
			if (notEmptyCollection(articleHeader.getArticle())) {
				for (I0016Message.Article article : articleHeader.getArticle()) {
					if (isArticleToUpdate(article)) {
						final Product product = createProduct(i0016Message, articleHeader, article);
						final ProductCustomTax productCustomTax = createProductCustomTax(article);
						final ProductRestrictions productRestrictions = createProductRestrictions(article);

						product.setProductCustomTax(productCustomTax);
						product.setProductRestrictions(productRestrictions);
						productList.add(product);
					}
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
		final LocalDateTime createdTime = (i0016Message.getHeader() != null && i0016Message.getHeader().getCreatedAt() != null)
                ? formatDateTime(i0016Message.getHeader().getCreatedAt()) : null;
		product.setCreatedTimestamp(createdTime);
		product.setProductId(article.getArticleNo());
		product.setProductCategory(ProductConstants.productCategoryMap.get(article.getArticleCategory()));
		product.setProductDescriptions(createProductDescriptions(i0016Message, article));
		product.setParentProductId(articleHeader.getParentArticleNo());
		product.setMerchandiseCat(articleHeader.getMerchandiseCat());
		product.setProductType(ProductConstants.productTypeMap.get(articleHeader.getArticleType()));
		product.setCreatedOn(article.getCreatedOn() != null ? formatDate(article.getCreatedOn()) : null);
		product.setLastChange(article.getLastChange() != null ? formatDate(article.getLastChange()) : null);
		product.setStatus(ProductConstants.statusCodeMap.get(article.getCreationStatus()));
		product.setStrokeNumber(trimField(article.getStrokeNumber()));
		product.setColourCode(trimField(article.getColourCode()));
		// If the article AnR field contains any value then set outlets to Y, otherwise it will be N
		product.setOutletProduct(article.getaRMethodOutlets() != null && !article.getaRMethodOutlets().isEmpty() ? "Y" : "N");
		product.setAlcoholPercentage(article.getAlcoholPercentage());
		product.setBarcodes(findBarcodes(article));

		if (notEmptyCollection(article.getHierarchyLevel())) {
			for (I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
				if (hierarchyLevel.getHierarchyLevel().equals(hierarchyLevel8)) {
					product.setHierarchyLevel8(hierarchyLevel.getHierarchyNode());
				}
			}
		}
		return product;
	}

	private List<Product.Description> createProductDescriptions(final I0016Message i0016Message, final I0016Message.Article article) {
		final List<Product.Description> productDescriptions = new ArrayList<>();
		// This is the article description aka the 'long' description
		if (article.getArticleDescription() != null && article.getArticleDescription().getArticleDesc() != null) {
			final Product.Description description = new Product.Description();
			description.setTextDescType(Product.TextDescType.LONG);
			description.setTextDesc(article.getArticleDescription().getArticleDesc());
			productDescriptions.add(description);
		}
		// check if there is a base UoM
		// if so then will match it. if not then skip
		if (StringUtils.isNotBlank(article.getBaseUoM())) {
			if (notEmptyCollection(article.getUomList())) {
				for (I0016Message.Uom uom : article.getUomList()) {
					if (StringUtils.equals(article.getBaseUoM(), uom.getUomName())
							&& uom.getUoMArtText() != null
							&& uom.getUoMArtText().getUoMArticleDesc() != null) {
						final Product.Description description = new Product.Description();
						description.setTextDesc(uom.getUoMArtText().getUoMArticleDesc());
						description.setTextDescType(Product.TextDescType.TILL);
						productDescriptions.add(description);
					}
				}
			}
		}
		return productDescriptions;
	}

	private Map<Product.BarcodeType, String> findBarcodes(final I0016Message.Article article) {
		final Map<Product.BarcodeType, String> barcodes = new HashMap<Product.BarcodeType, String>();
		if (notEmptyCollection(article.getUomList())) {
			for (I0016Message.Uom uom : article.getUomList()) {
				if (notEmptyCollection(uom.getEan())) {
					for (I0016Message.Ean ean : uom.getEan()) {
						if (ean.getIntlArticleNo() != null) {
							if (ean.getIntlArticleNo().length() == 8) {
								barcodes.put(Product.BarcodeType.UPC, ean.getIntlArticleNo());
							} else if (ean.getIntlArticleNo().length() == 13) {
								barcodes.put(Product.BarcodeType.EAN13, ean.getIntlArticleNo());
							} else {
								// TODO: raise error here
							}
						}
					}
				}
			}
		}
		return barcodes;
	}

	private boolean isArticleToUpdate(final I0016Message.Article article) {
		return articleShouldBeSaved(article) && isArticleCategoryToProcess(article.getArticleCategory());
	}

	private boolean isArticleToDelete(final I0016Message.Article article) {
		final Product existingProduct = repository.findByProductId(article.getArticleNo());
		return !articleShouldBeSaved(article) && existingProduct != null;
	}

	private boolean articleShouldBeSaved(final I0016Message.Article article) {
		return articleShouldBeSavedByCreationStatus(article) && articleShouldBeSavedByInternationalArticleNumber(article);
	}

	private boolean articleShouldBeSavedByCreationStatus(final I0016Message.Article article) {
		return ProductConstants.STATUS_CODES_AVAILABLE.contains(article.getCreationStatus());
	}

	private boolean articleShouldBeSavedByInternationalArticleNumber(final I0016Message.Article article) {
		final List<I0016Message.Uom> uomList = article.getUomList();
		return uomList == null ? false : uomList.stream().anyMatch(uom -> uomShouldBeSavedByInternationalArticleNumber(uom));
	}

	private boolean uomShouldBeSavedByInternationalArticleNumber(final I0016Message.Uom uom) {
		final List<I0016Message.Ean> eanList = uom.getEan();
		return eanList == null ? false : eanList.stream().anyMatch(ean -> ean.getIntlArticleNo() != null);
	}

	private boolean i0016MessageNotEmpty(final I0016Message message) {
		return message.getPayload() != null
				&& message.getPayload().getArticleHeader() != null
				&& message.getPayload().getArticleHeader().getArticle() != null
				&& message.getPayload().getArticleHeader().getArticle().size() > 0;
	}

}


