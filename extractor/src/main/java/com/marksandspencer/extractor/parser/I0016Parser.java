package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductCustomTax;
import com.marksandspencer.extractor.domain.persistence.ProductRestrictions;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
	private final Logger logger = LoggerFactory.getLogger(this.getClass());


	public List<Product> parse(final I0016Message i0016Message) {
		final List<Product> productList = new ArrayList<>();
		if (i0016Message.getPayload() != null
				&& i0016Message.getPayload().getArticleHeader() != null
				&& i0016Message.getPayload().getArticleHeader().getArticle() != null
				&& i0016Message.getPayload().getArticleHeader().getArticle().size() > 0) {

			final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
			if (notEmptyCollection(articleHeader.getArticle())) {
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
		product.setProductDescriptions(createProductDescriptions(article));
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
		product.setSize(findSize(article));

		if (notEmptyCollection(article.getHierarchyLevel())) {
			for (I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
				String hierarchyLevel8 = "08";
				if (hierarchyLevel.getHierarchyLevel().equals(hierarchyLevel8)) {
					product.setHierarchyLevel8(hierarchyLevel.getHierarchyNode());
				}
			}
		}
		return product;
	}

	private List<Product.Description> createProductDescriptions(final I0016Message.Article article) {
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
		final Map<Product.BarcodeType, String> barcodes = new HashMap<>();
		if (notEmptyCollection(article.getUomList())) {
			for (I0016Message.Uom uom : article.getUomList()) {
				if (notEmptyCollection(uom.getEan())) {
					for (I0016Message.Ean ean : uom.getEan()) {
						if (ean.getIntlArticleNo() != null && ean.getIntlArticleNoCat() != null) {
							switch (ean.getIntlArticleNoCat().toUpperCase()) {
								case "Z1":
								case "Z2":
								case "Z9":
								case "ZA":
									barcodes.put(Product.BarcodeType.UPC, ean.getIntlArticleNo());
									break;
								case "Z3":
									barcodes.put(Product.BarcodeType.SHORTCODE, ean.getIntlArticleNo());
									break;
								case "Z4":
								case "Z5":
								case "Z6":
								case "Z7":
								case "Z8":
								case "ZE":
									barcodes.put(Product.BarcodeType.EAN13, ean.getIntlArticleNo());
									break;
								case "ZB":
								case "ZC":
									barcodes.put(Product.BarcodeType.EAN8, ean.getIntlArticleNo());
									break;
								default:
									logger.info("Unrecognised BarcodeType Ignoring: TypeCode:" + ean.getIntlArticleNoCat() + "product: " + article.getArticleNo());
							}
						} else {
							logger.error("EAN Object missing parameters  CAT:" + ean.getIntlArticleNoCat() + "  NO: " + ean.getIntlArticleNo() + " product: " + article.getArticleNo());
						}
					}
				}
			}
		}
		return barcodes;
	}
	/* For INFO Barcode Cats
	Z1         GM UPCs

	Z2         Food UPC

	Z3         Food Short Code

	Z4         M&S EAN 13

	Z5         M&S EAN 13

	Z6         Manufacturer EAN 13

	Z7         Manufacturer EAN 13

	Z8         Manufacturer EAN 13

	Z9         Department UPCs

	ZA        GM Additional UPCs

	ZB         Manufacturer EAN 8

	ZC        Manufacturer EAN 8

	ZD        Manufacturer UPC- A

	ZE         Manufacturer EAN 13
	 */


	private Map<Product.SizeType, String> findSize(final I0016Message.Article article) {
		final Map<Product.SizeType, String> sizes = new HashMap<>();
		I0016Message.Size size = article.getSize();
		if (size != null) {
			if (size.getprimarySizeDesc() != null && size.getprimarySizeIndex() != null) {
				sizes.put(Product.SizeType.primarySizeDesc, size.getprimarySizeDesc());
				sizes.put(Product.SizeType.primarySizeIndex, size.getprimarySizeIndex());
			} else {
				logger.info("Missing Primary Size primarySizeDesc: " + size.getprimarySizeDesc() + " primarySizeIndex: " + size.getprimarySizeIndex() + "product: " + article.getArticleNo());
			}
			if (size.getsecondarySizeDesc() != null && size.getsecondarySizeIndex() != null) {
				sizes.put(Product.SizeType.secondarySizeDesc, size.getsecondarySizeDesc());
				sizes.put(Product.SizeType.secondarySizeIndex, size.getsecondarySizeIndex());
			} else {
				logger.info("Missing Secondary Size secondarySizeDesc: " + size.getsecondarySizeDesc() + " secondarySizeIndex: " + size.getsecondarySizeIndex() + "product: " + article.getArticleNo());
			}
		} else {
			logger.info("Size Object is null product: " + article.getArticleNo());
		}
		return sizes;
	}
}



