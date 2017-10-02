package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductCustomTax;
import com.marksandspencer.extractor.domain.persistence.ProductRestrictions;


import com.marksandspencer.extractor.domain.persistence.ProductSeason;
import com.marksandspencer.helper.product.ParserUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.common.CommonUtils.notEmptyCollection;
import static com.marksandspencer.helper.common.CommonUtils.trimField;
import static com.marksandspencer.helper.product.DateParserUtils.formatDateTime;

@Component
public class I0016UpdateParser {
	private static final String LOGGING_FIELD_PRODUCTID = "productId";

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public List<Product> parseMessage(final I0016Message i0016Message) {
		try {
			final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(i0016Message);
			final List<Product> products = articles.stream().filter(this::isArticleToUpdate).map(article -> parseArticle(i0016Message, article)).collect(Collectors.toList());
			return products;
		} catch (Exception e) {
			logger.error("Articles could not be parsed", e);
			throw e;
		}
	}

	private Product parseArticle(final I0016Message message, final I0016Message.Article article) {
		MDC.put(LOGGING_FIELD_PRODUCTID, article.getArticleNo());
		try {
			final Product product = createProduct(message, article);
			final ProductCustomTax productCustomTax = createProductCustomTax(article);
			final ProductRestrictions productRestrictions = createProductRestrictions(article);
			final List<ProductSeason> productSeasons = createSeasons(article);

			product.setProductCustomTax(productCustomTax);
			product.setProductRestrictions(productRestrictions);
			product.setSeasons(productSeasons);
			return product;
		} catch (Exception e) {
			logger.error("Article could not be parsed", e);
			throw e;
		} finally {
			MDC.remove(LOGGING_FIELD_PRODUCTID);
		}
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

	/*private List<I0016Message.Season> createSeasons(final I0016Message.Article article) {
		// first remove any seasona that have null values
		List<I0016Message.Season> newSeasonList = article.getSeasonList().stream().filter(s -> s.getSeason() != null).collect(Collectors.toList());
		//return article.getSeasonList().stream()
		return newSeasonList.stream()
				.map(articleSeason -> (new I0016Message.Season(getSeasonFromEnum(articleSeason), articleSeason.getSeasonYear())))
				.collect(Collectors.toList());
	}*/

	private List<ProductSeason> createSeasons(final I0016Message.Article article) {
		// first remove any seasons that have null values
		List<I0016Message.Season> newSeasonList = article.getSeasonList().stream().filter(s -> s.getSeason() != null).collect(Collectors.toList());
		// now convert to a list of Product.Season
		List<ProductSeason> productSeasonList = newSeasonList
												.stream()
												.map(i0016Season -> new ProductSeason(getSeasonCodeFromEnum(i0016Season), i0016Season.getSeasonYear()))
												.collect(Collectors.toList());

		// next select the latest season -- implement
		//TODO - implement comparable on the Product.Season domain object

		//return article.getSeasonList().stream()
		/*return newSeasonList.stream()
				.map(articleSeason -> (new I0016Message.Season(getSeasonFromEnum(articleSeason), articleSeason.getSeasonYear())))
				.collect(Collectors.toList());*/
		return productSeasonList;
	}

	/*private I0016Message.Season createSeason(final I0016Message.Article article) {
		List<I0016Message.Season> seasons = article.getSeasonList().stream()
				.map(articleSeason -> (new I0016Message.Season(getSeasonFromEnum(articleSeason), articleSeason.getSeasonYear())))
				.collect(Collectors.toList());
		I0016Message.Season seaon = seasons.stream()
		// TODO add logic to now filter based on the latest season date
		return seasons.get(0);
	}*/

	private String getSeasonFromEnum(I0016Message.Season articleSeason) {
		//get first 2 characters of season
		String seasonCode =  articleSeason.getSeason().substring(0, 2);

		return Product.SeasonCode.valueOf(articleSeason.getSeason().substring(0, 2)).toString();
	}

	private String getSeasonCodeFromEnum(I0016Message.Season articleSeason) {
		//get first 2 characters of season

		return Product.SeasonCode.valueOf(articleSeason.getSeason().substring(0, 2)).toString();
	}

	private Product createProduct(final I0016Message i0016Message, final I0016Message.Article article) {
		final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
		final Product product = new Product();
		final Instant createdTime = (i0016Message.getHeader() != null && i0016Message.getHeader().getCreatedAt() != null)
				? formatDateTime(i0016Message.getHeader().getCreatedAt()) : null;
		product.setCreatedTimestamp(createdTime);
		product.setProductId(article.getArticleNo());
		product.setProductCategory(ProductConstants.productCategoryMap.get(article.getArticleCategory()));
		product.setAssortmentListType(ProductConstants.assortmentListTypeMap.get(article.getAssortmentListType()));
		product.setProductDescriptions(createProductDescriptions(article));
		//product.setSeasons(createSeasons(article));
		product.setParentProductId(articleHeader.getParentArticleNo());
		product.setMerchandiseCat(articleHeader.getMerchandiseCat());
		product.setProductType((ProductConstants.productTypeMap.get(articleHeader.getArticleType()) == null ? Product.ProductType.OTHER : ProductConstants.productTypeMap.get(articleHeader.getArticleType())));
		product.setStatus(article.getCreationStatus());
		product.setStrokeNumber(trimField(article.getStrokeNumber()));
		product.setColourDesc(trimField(article.getColourDesc()));
		product.setColourCode(trimField(article.getColourCode()));
		// If the article AnR field contains 1,2 or 3 then set outlets to Y, otherwise it will be N
		product.setOutletProduct(findIfOutlet(article.getaRMethodOutlets()));
		logger.info("Converting AlcoholPercentage to double");
		product.setAlcoholPercentage(convertToDouble(trimField(article.getAlcoholPercentage())));
		product.setBarcodes(findBarcodes(article));
		product.setSize(findSize(article));
		product.setEcomExclusive(findIfEcomExclusive(article.getEcomExclusiveIndicator()));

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

	private String findIfOutlet(final String aRMethodOutlets) {
		return aRMethodOutlets != null && trimField(aRMethodOutlets).matches("0*[123]0*") ? "Y" : "N";
	}

	private boolean findIfEcomExclusive(final String ecomExclusiveIndicator) {
		return ecomExclusiveIndicator != null && ecomExclusiveIndicator.equalsIgnoreCase("YES");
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
							//Barcode info found in ProductConstants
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

	private Product.Size findSize(final I0016Message.Article article) {
		Product.Size size = new Product.Size();
		size.setPrimarySizeDesc(trimField(article.getPrimarySizeDesc()));
		logger.info("Converting PrimarySizePosition to int");
		size.setPrimarySizePosition(convertToInteger(trimField(article.getPrimarySizeIndex())));
		size.setSecondarySizeDesc(trimField(article.getSecondarySizeDesc()));
		logger.info("Converting SecondarySizePosition to int");
		size.setSecondarySizePosition(convertToInteger(trimField(article.getSecondarySizeIndex())));
		return size;
	}

	private boolean isArticleToUpdate(final I0016Message.Article article) {
		if (ParserUtils.articleShouldBeSaved(article) && ParserUtils.isArticleCategoryToProcess(article.getArticleCategory())) {
			return true;
		} else {
			logger.info("Product should not be saved due to filters.");
			return false;
		}
	}

	public double convertToDouble(String number) {
		if (number != null) {
			try {
				return Double.parseDouble(number);
			} catch (NumberFormatException e) {
				logger.error("Error whilst converting to double", e);
				return 0.0;
			}
		}
		return 0.0;
	}

	public int convertToInteger(String number) {
		if (number != null) {
			try {
				return Integer.parseInt(number);
			} catch (NumberFormatException e) {
				logger.error("Error whilst converting to int", e);
				return 0;
			}
		}
		return 0;
	}

}