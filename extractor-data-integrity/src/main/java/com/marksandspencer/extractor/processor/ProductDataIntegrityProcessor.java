package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.ArticleFromSap;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.DeletedProduct;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.kafka.ksql.ProductValidEventPullQuery;
import com.marksandspencer.extractor.repository.DeletedProductRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.helper.product.ParserUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Qualifier("ProductDataIntegrityProcessor")
public class ProductDataIntegrityProcessor implements DataIntegrityProcessor {

	@Autowired
	ProductRepository productRepository;

	@Autowired
	DeletedProductRepository deletedProductRepository;

	@Value("${product.dataintegrity.shouldEnableEventStreamRecon:true}")
	public boolean shouldEnableEventStreamRecon;

	@Value("${product.dataintegrity.shouldEnableEventStreamRecon:true}")
	public boolean restrictToFoodsEvents;

	@Autowired
	private ProductValidEventPullQuery productValidEventPullQuery;

	public static String dateFormat = "yyyyMMddHHmmss";

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07"));

	public static final List<String> DELETE_STATUS_CODE = new ArrayList<>(Arrays.asList("08"));

	public ProductDataIntegrityProcessor(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	/**
	 * For Product Interface, Idocs list and Article list has been fetched from Mongo and compared with I0882 data.
	 */
	@Override
	public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

		final List<String> iDocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
		logger.info("Count of IDocs from Sap {}", iDocsListFromSap.size());

		final List<String> singleOrSSarticleListFromSap = retrieveSingleOrSSarticleIdsFromSap(mdInterface);


		final List<String> variantArticleListFromSap = retrieveVariantArticleIdsFromSap(mdInterface);

		List<String> fullArticleList = new ArrayList<>(singleOrSSarticleListFromSap);
		fullArticleList.addAll(variantArticleListFromSap);

		List<Product> productList = productRepository.findProductByLastUpdatedSourceBetweenAndProductIdIn(startTime, endTime, fullArticleList);

		List<String> iDocsListFromMongo = productList.stream().map(product -> product.getSourceTransactionId()).distinct().collect(Collectors.toList());

		final List<String> singleOrSalesSetArticleListFromMongo = retrieveSingleOrSSarticleIdsFromMongo(productList);

		final List<String> varArticleListFromMongo = retrieveVariantArticleIdsFromMongo(productList);

		List<ArticleFromSap> fullArticleListFromSap = mdInterface.getMdInterfaceItems().stream().map(ProductDataIntegrityProcessor::getArticles).collect(Collectors.toList());

		reconcileIDocDetails(mdInterface, iDocsListFromMongo, iDocsListFromSap, fullArticleListFromSap, dataIntegrityResult);
		reconcileSingleOrSalesSetArticles(singleOrSSarticleListFromSap, singleOrSalesSetArticleListFromMongo, dataIntegrityResult, getFullSingleOrSSArticleFromSap(mdInterface));
		reconcileVariantArticles(variantArticleListFromSap, varArticleListFromMongo, dataIntegrityResult, getFullVariantArticleFromSap(mdInterface));
		reconcileStatusOfDeletedArticles(dataIntegrityResult, mdInterface);
		reconcileEventsDetails(mdInterface, startTime, endTime, dataIntegrityResult);
		return dataIntegrityResult;
	}


	private void reconcileSingleOrSalesSetArticles(final List<String> articleListFromSap, final List<String> articleListFromMongo, final DataIntegrityResult dataIntegrityResult, final List<Product> fullSingleOrSSListFromSap) {
		logger.info("Count of variant articles in Mongo {}", articleListFromMongo.size());
		logger.info("count of variant articles in sap {}", articleListFromSap.size());

		List<String> difference = new ArrayList<>(articleListFromSap);
		difference.removeAll(articleListFromMongo);

		List<String> validArticleListFromMongo = articleListFromSap.stream().filter(articleListFromMongo::contains).collect(Collectors.toList());

		if (!difference.isEmpty()) {
			List<Product> updatedProducts = retrieveUpdatedProducts(difference, fullSingleOrSSListFromSap);
			difference.removeAll(updatedProducts.stream().map(product -> product.getProductId()).collect(Collectors.toList()));
			validArticleListFromMongo.addAll(updatedProducts.stream().filter(product -> !validArticleListFromMongo.contains(product.getProductId())).map(product -> product.getProductId()).collect(Collectors.toList()));
		}

		List<DeletedProduct> deletedProductList = deletedProductRepository.findAllByProductIdIn(difference);
		List<String> deletedProductIds = deletedProductList.stream().map(product -> product.getProductId()).distinct().collect(Collectors.toList());
		difference.removeAll(deletedProductIds);

		List<DataIntegrityResult.DeletedProduct> deletedProductLists = new ArrayList<>();
		deletedProductIds.stream().forEach(id -> createDeletedProductList(id, deletedProductLists));


		dataIntegrityResult.setSingleOrSSArticleCountInSap(articleListFromSap.size());
		dataIntegrityResult.setSingleOrSSArticleCountInMongo(validArticleListFromMongo.size());
		dataIntegrityResult.setAdditionalSingleOrSSArticlesInSap(difference);
		dataIntegrityResult.setDeletedSingleOrSSArticles(deletedProductLists);
	}

	private void reconcileVariantArticles(final List<String> articleListFromSap, final List<String> variantArticleListFromMongo, final DataIntegrityResult dataIntegrityResult, final List<Product> fullVariantListFromSap) {

		logger.info("Count of variant articles in Mongo {}", variantArticleListFromMongo.size());
		logger.info("count of variant articles in sap {}", articleListFromSap.size());

		List<String> difference = new ArrayList<>(articleListFromSap);
		difference.removeAll(variantArticleListFromMongo);

		List<String> validArticleListFromMongo = articleListFromSap.stream().filter(variantArticleListFromMongo::contains).collect(Collectors.toList());

		if (!difference.isEmpty()) {
			List<Product> updatedProducts = retrieveUpdatedProducts(difference, fullVariantListFromSap);
			difference.removeAll(updatedProducts.stream().map(product -> product.getProductId()).collect(Collectors.toList()));
			validArticleListFromMongo.addAll(updatedProducts.stream().filter(product -> !validArticleListFromMongo.contains(product.getProductId())).map(product -> product.getProductId()).collect(Collectors.toList()));
		}

		List<DeletedProduct> deletedProductList = deletedProductRepository.findAllByProductIdIn(difference);
		List<String> deletedProductIds = deletedProductList.stream().map(product -> product.getProductId()).distinct().collect(Collectors.toList());
		difference.removeAll(deletedProductIds);

		List<DataIntegrityResult.DeletedProduct> deletedProductLists = new ArrayList<>();
		deletedProductIds.stream().forEach(id -> createDeletedProductList(id, deletedProductLists));

		dataIntegrityResult.setVarArticleCountInSap(articleListFromSap.size());
		dataIntegrityResult.setVarArticleCountInMongo(validArticleListFromMongo.size());

		dataIntegrityResult.setAdditionalVarArticlesInSap(difference);
		dataIntegrityResult.setDeletedVarArticles(deletedProductLists);
	}

	/**
	 * Below method compare Idoc numbers of SAP and DB and store the delta in Reconciliation DB.
	 */
	private void reconcileIDocDetails(final I0882Message.MdInterface mdInterface, List<String> iDocsListFromMongo, List<String> iDocsListFromSap, List<ArticleFromSap> fullArticleListFromSap, final DataIntegrityResult dataIntegrityResult) {

		logger.info("Count of IDocs in Mongo {}", iDocsListFromMongo.size());
		logger.info("count of IDOCs in sap {}", iDocsListFromSap.size());

		List<ArticleFromSap> missingIdocs = new ArrayList<>();
		List<String> articles = new ArrayList<>();

		List<String> difference = new ArrayList<>(iDocsListFromSap);
		difference.removeAll(iDocsListFromMongo);

		int count = iDocsListFromSap.stream().mapToInt(s -> (int) iDocsListFromMongo.stream().filter(s::equals).count()).sum();

		fullArticleListFromSap.stream().filter(articleFromSap -> articleFromSap.getArticles().isEmpty()).map(ArticleFromSap::getIdocNumber).forEach(difference::remove);

		dataIntegrityResult.setiDocCountInMongo(count);
		dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));

		difference.forEach(s -> fullArticleListFromSap.stream().filter(article -> article.getIdocNumber().equals(s))
				.forEach(article -> article.getArticles().stream().filter(s1 -> !articles.contains(s1)).forEach(articles::add)));

		List<Product> productList = productRepository.findAllByProductIdIn(articles);

		difference.forEach(s1 -> fullArticleListFromSap.stream().filter(articleFromSap -> articleFromSap.getIdocNumber().equals(s1)).forEach(missingIdocs::add));

		missingIdocs.forEach(articleFromSap -> articleFromSap.getArticles().forEach(s -> productList.stream()
				.filter(product -> product.getProductId().equals(s) && product.getLastUpdatedSource().compareTo(articleFromSap.getCreatedTimeStamp()) >= 0)
				.map(product -> articleFromSap.getIdocNumber()).forEach(difference::remove)));

		dataIntegrityResult.setAdditionalIDocsInSap(difference);
	}

	private void reconcileEventsDetails(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {
		if (shouldEnableEventStreamRecon) {
			Map<String, String> missingProductEvents = new HashMap<>();
			Map<String, String> missingDeleteEvents = new HashMap<>();

			//	List<String> productsListFromSap = retrieveVariantArticleIdsFromSap(mdInterface);
			Map<String, String> productsListFromSap = retrieveVariantEventIdsFromSap(mdInterface);
			Map<String, String> singleProductsListFromSap = retrieveSingleOrSSEventIdsFromSap(mdInterface);
			productsListFromSap.putAll(singleProductsListFromSap);

			logger.debug("productsListFromSap - should have product id : " + productsListFromSap);
			//checks for articles with valid status
			Map<String, String> deletedArticleListFromSap = new HashMap<>();
			Map<String, String> singleDelProductsListFromSap = new HashMap<>();

			deletedArticleListFromSap = retrieveVariantDelEventIdsFromSap(mdInterface);
			logger.info("deletedArticleListFromSap: " + deletedArticleListFromSap);
			singleDelProductsListFromSap = retrieveSingleDelEventIdsFromSap(mdInterface);
			logger.info("singleDelProductsListFromSap: " + singleDelProductsListFromSap);

			deletedArticleListFromSap.putAll(singleDelProductsListFromSap);

			logger.debug("Delete records from SAP : " + deletedArticleListFromSap);
			long windowStart = startTime.toEpochMilli();
			long windowEnd = endTime.toEpochMilli();
			Map<String, String> streamData = productValidEventPullQuery.getValidProductsEvents(windowStart, windowEnd);
			//missingProductEvents = retrieveMissingProductEventsInEs(productsListFromSap, streamData);
			missingProductEvents = retrieveMissingProductEventsInEs(productsListFromSap, streamData);

			Map<String, String> streamDelData = productValidEventPullQuery.getDeletedProductsEvents(windowStart, windowEnd);
			missingDeleteEvents = retrieveDeletedProductEventsInEs(deletedArticleListFromSap, streamDelData);

			logger.debug("Returned value of missing delete event ids : " + missingDeleteEvents);
			dataIntegrityResult.setMissingProductEvents(missingProductEvents);
			dataIntegrityResult.setMissingProductEventsCount(missingProductEvents.size());
			dataIntegrityResult.setMissingDeleteProductEvents(missingDeleteEvents);
			dataIntegrityResult.setMissingDeleteProductEventsCount(missingDeleteEvents.size());
		}
	}

	private static ArticleFromSap getArticles(I0882Message.MdInterfaceItem mdInterfaceItem) {
		ArticleFromSap article = new ArticleFromSap();
		List<String> articlesList = new ArrayList<>();

		article.setIdocNumber(mdInterfaceItem.getiDocNum());
		article.setCreatedTimeStamp(DataReconciliationHelper.getInstantForDateTime(mdInterfaceItem.getiDocCreationDate() + mdInterfaceItem.getiDocCreationTime(), "yyyyMMddHHmmss"));
		if (STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus()) && ParserUtils.isArticleCategoryValidToProcess(mdInterfaceItem.getArticleCategory())) {
			articlesList.add(mdInterfaceItem.getArticleNumber());
			article.setArticles(articlesList);
		} else if (null != mdInterfaceItem.getMdArtVariants()) {
			article.setIdocNumber(mdInterfaceItem.getiDocNum());
			articlesList = mdInterfaceItem.getMdArtVariants().stream().filter(mdArtVariant -> STATUS_CODES_AVAILABLE.contains(mdArtVariant.getCreationStatus())).map(I0882Message.MdArtVariant::getVariantArticle).collect(Collectors.toList());
			article.setArticles(articlesList);
		} else {
			article.setArticles(Collections.EMPTY_LIST);
		}
		return article;
	}

	private List<String> getVariantArticles(List<I0882Message.MdArtVariant> artVariantList) {
		return artVariantList.stream()
				.filter(mdArtVariant -> STATUS_CODES_AVAILABLE.contains(mdArtVariant.getCreationStatus()))
				.map(mdArtVariant -> mdArtVariant.getVariantArticle()).collect(Collectors.toList());
	}

	private List<String> getVariantDelArticles(List<I0882Message.MdArtVariant> artVariantList) {
		return artVariantList.stream()
				.filter(mdArtVariant -> DELETE_STATUS_CODE.contains(mdArtVariant.getCreationStatus()))
				.map(mdArtVariant -> mdArtVariant.getVariantArticle()).collect(Collectors.toList());
	}

	private List<String> getDelVariantArticles(List<I0882Message.MdArtVariant> artVariantList) {
		return artVariantList.stream().filter(mdArtVariant -> DELETE_STATUS_CODE.contains(mdArtVariant.getCreationStatus())).map(mdArtVariant -> mdArtVariant.getVariantArticle()).collect(Collectors.toList());
	}

	public static boolean isProductCategorySingleOrSalesSetAndValidToProcess(Product product) {
		return ("SingleArticle").equals(product.getProductCategory().toString()) || ("SalesSet").equals(product.getProductCategory().toString()) && STATUS_CODES_AVAILABLE.contains(product.getStatus());
	}

	public static boolean isProductCategoryVariantAndValidToProcess(Product product) {
		return ("VariantArticle").equals(product.getProductCategory().toString()) && STATUS_CODES_AVAILABLE.contains(product.getStatus());
	}

	private List<Product> getFullSingleOrSSArticleFromSap(final I0882Message.MdInterface mdInterface) {
		return mdInterface.getMdInterfaceItems().stream().filter(ParserUtils.isItemGenericArticle().negate())
				.filter(mdInterfaceItem -> STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus()))
				.map(item -> {
					Product product = new Product();
					product.setProductId(item.getArticleNumber());
					product.setLastUpdatedSource(DataReconciliationHelper.getInstantForDateTime(item.getiDocCreationDate() + item.getiDocCreationTime(), "yyyyMMddHHmmss"));
					return product;
				}).collect(Collectors.toList());
	}

	private List<Product> getFullVariantArticleFromSap(final I0882Message.MdInterface mdInterface) {
		final List<Product> variantArticleListFromSap = new ArrayList<>();
		mdInterface.getMdInterfaceItems().stream().filter(mdInterface1 -> null != mdInterface1.getMdArtVariants()).forEach(mdInterface1 -> mdInterface1.getMdArtVariants().forEach(interfaceItem -> {
			Product product = new Product();
			product.setProductId(interfaceItem.getVariantArticle());
			product.setLastUpdatedSource(DataReconciliationHelper.getInstantForDateTime(mdInterface1.getiDocCreationDate() + mdInterface1.getiDocCreationTime(), "yyyyMMddHHmmss"));
			variantArticleListFromSap.add(product);
		}));
		return variantArticleListFromSap;
	}

	private List<String> retrieveSingleOrSSarticleIdsFromSap(final I0882Message.MdInterface mdInterface) {
		return mdInterface.getMdInterfaceItems().stream().filter(ParserUtils.isItemGenericArticle().negate())
				.filter(mdInterfaceItem -> STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus()))
				.map(item -> item.getArticleNumber())
				.distinct()
				.collect(Collectors.toList());
	}

	private Map<String, String> retrieveVariantEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
		String appendval = "000";
		List<String> keys = retrieveVariantArticleIdsFromSap(mdInterface);
		//logger.info("Retrieved SAP variant ids" +keys);
		Map<String, String> variantEventDetails = new HashMap<>();
		Map<String, String> idoclist = getIdocList(mdInterface);
		//logger.info("idoc list of variant articles" +idoclist);
		for (String i : keys) {
			String newkey = i.substring(0, i.length() - 3);
			newkey = appendval + newkey;
			logger.info("Value of newkey is " + newkey);
			variantEventDetails.put(i, idoclist.get(newkey));
		}
		return variantEventDetails;
	}

	private Map<String, String> getIdocList(final I0882Message.MdInterface mdInterface) {
		Map<String, String> idocList = mdInterface.getMdInterfaceItems()
				.stream()
				//	.filter(mdInterfaceItem -> STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus()))
				.distinct()
				.collect(Collectors.toMap(I0882Message.MdInterfaceItem::getArticleNumber, I0882Message.MdInterfaceItem::getiDocNum));
		return idocList;
	}

	private Map<String, String> retrieveSingleOrSSEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
		return mdInterface.getMdInterfaceItems()
				.stream()
				.filter(ParserUtils.isItemGenericArticle().negate())
				.filter(mdInterfaceItem -> STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus()))
				.distinct()
				.collect(Collectors.toMap(I0882Message.MdInterfaceItem::getArticleNumber, I0882Message.MdInterfaceItem::getiDocNum));
	}

	private List<String> retrieveVariantArticleIdsFromSap(final I0882Message.MdInterface mdInterface) {
		return mdInterface.getMdInterfaceItems().stream()
				.map(I0882Message.MdInterfaceItem::getMdArtVariants)
				.filter(Objects::nonNull)
				.map(artVariantList -> getVariantArticles(artVariantList))
				.flatMap(List::stream)
				.distinct()
				.collect(Collectors.toList());
	}

	private List<String> retrieveVarDelArticleIdsFromSap(final I0882Message.MdInterface mdInterface) {
		return mdInterface.getMdInterfaceItems().stream()
				.map(I0882Message.MdInterfaceItem::getMdArtVariants)
				.filter(Objects::nonNull)
				.map(artVariantList -> getVariantDelArticles(artVariantList))
				.flatMap(List::stream)
				.distinct()
				.collect(Collectors.toList());
	}

	private Map<String, String> retrieveVariantDelEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
		String appendval = "000";
		List<String> keys = retrieveVarDelArticleIdsFromSap(mdInterface);
		//logger.info("Retrieved SAP variant ids" +keys);
		Map<String, String> variantEventDetails = new HashMap<>();
		Map<String, String> idoclist = getVariantDelIdocList(mdInterface);
		//logger.info("idoc list of variant articles" +idoclist);
		for (String i : keys) {
			String newkey = i.substring(0, i.length() - 3);
			newkey = appendval + newkey;
			logger.info("Value of newkey is " + newkey);
			variantEventDetails.put(i, idoclist.get(newkey));
		}
		return variantEventDetails;
	}

	private Map<String, String> getVariantDelIdocList(final I0882Message.MdInterface mdInterface) {
		Map<String, String> idocList = mdInterface.getMdInterfaceItems()
				.stream()
				//.filter(mdInterfaceItem -> DELETE_STATUS_CODE.contains(mdInterfaceItem.getCreationStatus()))
				.distinct()
				.collect(Collectors.toMap(I0882Message.MdInterfaceItem::getArticleNumber, I0882Message.MdInterfaceItem::getiDocNum));
		return idocList;
	}


	private Map<String, String> retrieveSingleDelEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
		return mdInterface.getMdInterfaceItems().stream()
				.filter(ParserUtils.isItemGenericArticle().negate())
				.filter(mdInterfaceItem -> DELETE_STATUS_CODE.contains(mdInterfaceItem.getCreationStatus()))
				.distinct()
				.collect(Collectors.toMap(I0882Message.MdInterfaceItem::getArticleNumber, I0882Message.MdInterfaceItem::getiDocNum));
	}

	private List<String> retrieveSingleOrSSarticleIdsFromMongo(List<Product> productList) {
		return productList.stream().filter(product -> isProductCategorySingleOrSalesSetAndValidToProcess(product))
				.map(item -> item.getProductId())
				.distinct()
				.collect(Collectors.toList());
	}

	private List<String> retrieveVariantArticleIdsFromMongo(List<Product> productList) {
		return productList.stream().filter(product -> isProductCategoryVariantAndValidToProcess(product))
				.map(item -> item.getProductId())
				.distinct()
				.collect(Collectors.toList());
	}

	private List<Product> retrieveUpdatedProducts(List<String> difference, List<Product> articleListFromSap) {
		final Collection<Product> distinctProductListFromSap = articleListFromSap.stream().collect(Collectors.toMap(Product::getProductId,
				Function.identity(),
				(first, second) -> first.getLastUpdatedSource().isAfter(second.getLastUpdatedSource()) ? first : second
		)).values();
		List<Product> updatedProducts = new ArrayList<>();
		List<Product> articlesFromMongo = productRepository.findAllByProductIdIn(difference);
		articlesFromMongo.forEach(articleFromMongo -> distinctProductListFromSap.stream().filter(articleFromSap -> articleFromMongo.getProductId().equals(articleFromSap.getProductId()) && articleFromMongo.getLastUpdatedSource().compareTo(articleFromSap.getLastUpdatedSource()) >= 0)
				.map(product1 -> articleFromMongo).forEach(updatedProducts::add));
		return updatedProducts;
	}

	private void createDeletedProductList(String id, List<DataIntegrityResult.DeletedProduct> deletedProductLists) {
		DataIntegrityResult.DeletedProduct deletedProduct = new DataIntegrityResult.DeletedProduct();
		deletedProduct.setProductId(id);
		deletedProductLists.add(deletedProduct);
	}

	private void reconcileStatusOfDeletedArticles(DataIntegrityResult dataIntegrityResult, I0882Message.MdInterface mdInterface) {
		if (dataIntegrityResult.getDeletedSingleOrSSArticles().size() != 0) {
			dataIntegrityResult.getDeletedSingleOrSSArticles().forEach(deletedProduct -> deletedProduct.setStatus(getStatusOfSingleOrSSArticle(deletedProduct.getProductId(), mdInterface)));
		}

		if (dataIntegrityResult.getDeletedVarArticles().size() != 0) {
			dataIntegrityResult.getDeletedVarArticles().forEach(deletedProduct -> deletedProduct.setStatus(getStatusOfVarArticle(deletedProduct.getProductId(), mdInterface)));
		}
	}

	private String getStatusOfSingleOrSSArticle(String productId, I0882Message.MdInterface mdInterface) {
		for (I0882Message.MdInterfaceItem mdInterfaceItem : mdInterface.getMdInterfaceItems()) {
			if (mdInterfaceItem.getArticleNumber().equals(productId) && STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus())) {
				return mdInterfaceItem.getCreationStatus();
			}
		}
		return StringUtils.EMPTY;
	}

	private String getStatusOfVarArticle(String productId, I0882Message.MdInterface mdInterface) {
		for (I0882Message.MdInterfaceItem mdInterfaceItem : mdInterface.getMdInterfaceItems()) {
			if (mdInterfaceItem.getMdArtVariants() != null) {
				for (I0882Message.MdArtVariant mdArtVariant : mdInterfaceItem.getMdArtVariants()) {
					if (mdArtVariant.getVariantArticle().equals(productId) && STATUS_CODES_AVAILABLE.contains(mdArtVariant.getCreationStatus())) {
						return mdArtVariant.getCreationStatus();
					}
				}
			}
		}
		return StringUtils.EMPTY;
	}

	private Map<String, String> retrieveMissingProductEventsInEs(Map<String, String> productsListFromSap, Map<String, String> streamData) {
		Map<String, String> missingProductEventsInEs = new HashMap<>();
		logger.info("Values from Stream:" + String.valueOf(streamData));
		logger.info("Product list from SAP" + productsListFromSap);
		streamData.forEach((k, v) -> productsListFromSap.remove(k, v));
		missingProductEventsInEs = productsListFromSap;
		//finalmissingProductEventsInEs=missingProductEventsInEs;
		logger.info("Missing Product Event Ids : " + missingProductEventsInEs);
		if (restrictToFoodsEvents == true) {
			Iterator<Map.Entry<String, String>> iterator = missingProductEventsInEs.entrySet().iterator();
			while (iterator.hasNext()) {
				Map.Entry<String, String> entry = iterator.next();
//			for (var entry : productsListFromSap.entrySet()) {
				Optional<Product> productInDb = productRepository.findById(entry.getKey());
				if (productInDb.isPresent()) {
					if (productInDb.get().getAssortmentListType().equals("ClothingAndHome")) {
						logger.info("Key to remove is " + entry.getKey());
						iterator.remove();
					}
				}
			}
		}
		logger.info("missingProductEventsInEs : " + missingProductEventsInEs);
		return missingProductEventsInEs;
	}

	private Map<String, String> retrieveDeletedProductEventsInEs(Map<String, String> delProductsListFromSap, Map<String, String> streamDelData) {
		Map<String, String> missingDeleteProdEventsInEs = new HashMap<>();
		logger.info(" Delete records from SAP is " + delProductsListFromSap);
		logger.info("Delete Stream Data : " + streamDelData);
		streamDelData.forEach((k, v) -> delProductsListFromSap.remove(k, v));
		//distinctDelProductListFromSap.removeAll(streamDelData);
		missingDeleteProdEventsInEs = delProductsListFromSap;

		if (!(missingDeleteProdEventsInEs.isEmpty())) {
			Iterator<Map.Entry<String, String>> iterator = missingDeleteProdEventsInEs.entrySet().iterator();
			while (iterator.hasNext()) {
				Map.Entry<String, String> entry = iterator.next();
				Optional<DeletedProduct> productInDeleteDb = deletedProductRepository.findById(entry.getKey());
				if (productInDeleteDb.isPresent()) {
					{
						logger.info("Article is in deleted collection" + entry.getKey());
						iterator.remove();
					}
				}
			}
		}
		return missingDeleteProdEventsInEs;
	}
}
