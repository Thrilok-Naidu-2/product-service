package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.ArticleFromSap;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.DeletedFirstliveProduct;
import com.marksandspencer.extractor.domain.persistence.DeletedProduct;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductFirstlive;
import com.marksandspencer.extractor.kafka.ksql.ProductFirstliveValidEventKSqlRepository;
import com.marksandspencer.extractor.kafka.ksql.ProductValidEventPullQuery;
import com.marksandspencer.extractor.repository.DeletedProductFirstliveRepository;
import com.marksandspencer.extractor.repository.DeletedProductRepository;
import com.marksandspencer.extractor.repository.ProductFirstliveRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Collections.emptyList;

@Component
@Qualifier("ProductDataIntegrityProcessor")
public class ProductDataIntegrityProcessor implements DataIntegrityProcessor {

    @Autowired
    ProductRepository productRepository;

    @Autowired
    DeletedProductRepository deletedProductRepository;

    @Autowired
    ProductFirstliveRepository productFirstliveRepository;

    @Autowired
    DeletedProductFirstliveRepository deletedProductFirstliveRepository;

    @Value("${product.dataintegrity.shouldEnableEventStreamRecon:true}")
    public boolean shouldEnableEventStreamRecon;

    @Value("${product.dataintegrity.shouldEnableFirstliveEventStreamRecon:true}")
    public boolean shouldEnableFirstliveEventStreamRecon;

    @Value("${product.dataintegrity.shouldEnableEventStreamRecon:true}")
    public boolean restrictToFoodsEvents;

    @Autowired
    private ProductValidEventPullQuery productValidEventPullQuery;

    @Autowired
    private ProductFirstliveValidEventKSqlRepository productFirstliveValidEventKSqlRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07"));

    public static final List<String> DELETE_STATUS_CODE = new ArrayList<>(Collections.singletonList("08"));

    public ProductDataIntegrityProcessor(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * For Product Interface, Idocs list and Article list has been fetched from Mongo and compared with I0882 data.
     */
    @Override
    public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

        final List<String> iDocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(I0882Message.MdInterfaceItem::getiDocNum).distinct().collect(Collectors.toList());
        logger.info("Count of IDocs from Sap {}", iDocsListFromSap.size());

        final List<String> singleOrSSarticleListFromSap = retrieveSingleOrSSarticleIdsFromSap(mdInterface);

        final List<String> variantArticleListFromSap = retrieveVariantArticleIdsFromSap(mdInterface);

        List<String> fullArticleList = new ArrayList<>(singleOrSSarticleListFromSap);
        fullArticleList.addAll(variantArticleListFromSap);

        List<Product> productList = productRepository.findProductByLastUpdatedSourceBetweenAndProductIdIn(startTime, endTime, fullArticleList);

        List<String> iDocsListFromMongo = productList.stream().map(Product::getSourceTransactionId).distinct().collect(Collectors.toList());

        final List<String> singleOrSalesSetArticleListFromMongo = retrieveSingleOrSSarticleIdsFromMongo(productList);

        final List<String> varArticleListFromMongo = retrieveVariantArticleIdsFromMongo(productList);

        List<ArticleFromSap> fullArticleListFromSap = mdInterface.getMdInterfaceItems().stream().map(ProductDataIntegrityProcessor::getArticles).collect(Collectors.toList());

        reconcileIDocDetails(mdInterface, iDocsListFromMongo, iDocsListFromSap, fullArticleListFromSap, dataIntegrityResult);
        reconcileSingleOrSalesSetArticles(singleOrSSarticleListFromSap, singleOrSalesSetArticleListFromMongo, dataIntegrityResult, getFullSingleOrSSArticleFromSap(mdInterface));
        reconcileVariantArticles(variantArticleListFromSap, varArticleListFromMongo, dataIntegrityResult, getFullVariantArticleFromSap(mdInterface));
        reconcileStatusOfDeletedArticles(dataIntegrityResult, mdInterface);
        if (shouldEnableEventStreamRecon) {
            reconcileEventsDetails(mdInterface, startTime, endTime, dataIntegrityResult);
        }
        if (shouldEnableFirstliveEventStreamRecon) {
            reconcileFirstliveEventsDetails(startTime, endTime, dataIntegrityResult);
        }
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
            difference.removeAll(updatedProducts.stream().map(Product::getProductId).collect(Collectors.toList()));
            validArticleListFromMongo.addAll(updatedProducts.stream().map(Product::getProductId).filter(productId -> !validArticleListFromMongo.contains(productId)).collect(Collectors.toList()));
        }

        List<DeletedProduct> deletedProductList = deletedProductRepository.findAllByProductIdIn(difference);
        List<String> deletedProductIds = deletedProductList.stream().map(DeletedProduct::getProductId).distinct().collect(Collectors.toList());
        difference.removeAll(deletedProductIds);

        List<DataIntegrityResult.DeletedProduct> deletedProductLists = new ArrayList<>();
        deletedProductIds.forEach(id -> createDeletedProductList(id, deletedProductLists));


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
            difference.removeAll(updatedProducts.stream().map(Product::getProductId).collect(Collectors.toList()));
            validArticleListFromMongo.addAll(updatedProducts.stream().map(Product::getProductId).filter(productId -> !validArticleListFromMongo.contains(productId)).collect(Collectors.toList()));
        }

        List<DeletedProduct> deletedProductList = deletedProductRepository.findAllByProductIdIn(difference);
        List<String> deletedProductIds = deletedProductList.stream().map(DeletedProduct::getProductId).distinct().collect(Collectors.toList());
        difference.removeAll(deletedProductIds);

        List<DataIntegrityResult.DeletedProduct> deletedProductLists = new ArrayList<>();
        deletedProductIds.forEach(id -> createDeletedProductList(id, deletedProductLists));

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

        final List<ArticleFromSap> missingIdocs = new ArrayList<>();
        final List<String> articles = new ArrayList<>();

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

        missingIdocs.forEach(missingIdoc -> missingIdoc.getArticles().forEach(missingIdocProduct -> productList.stream()
                .filter(product -> product.getProductId().equals(missingIdocProduct) && product.getLastUpdatedSource().compareTo(missingIdoc.getCreatedTimeStamp()) >= 0)
                .map(product -> missingIdoc.getIdocNumber()).forEach(difference::remove)));

        dataIntegrityResult.setAdditionalIDocsInSap(difference);
    }

    private void reconcileEventsDetails(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        Map<String, List<String>> validvariantListFromSAP = retrieveAllVarEventIdsFromSap(mdInterface);
        Map<String, List<String>> singleProductsListFromSap = retrieveSingleOrSSEventIdsFromSap(mdInterface);
        validvariantListFromSAP.putAll(singleProductsListFromSap);

        Map<String, List<String>> deletedArticleListFromSap = retrieveVariantDelEventIdsFromSap(mdInterface);
        Map<String, List<String>> singleDelProductsListFromSap = retrieveSingleDelEventIdsFromSap(mdInterface);

        deletedArticleListFromSap.putAll(singleDelProductsListFromSap);

        long windowStart = startTime.toEpochMilli();
        long windowEnd = endTime.toEpochMilli();
        Map<String, List<String>> streamData = productValidEventPullQuery.getValidProductsEvents(windowStart, windowEnd);
        Map<String, List<String>> missingProductEvents = retrieveMissingProductEventsInEs(validvariantListFromSAP, streamData);

        Map<String, List<String>> streamDelData = productValidEventPullQuery.getDeletedProductsEvents(windowStart, windowEnd);
        List<String> missingDeleteEvents = retrieveDeletedProductEventsInEs(deletedArticleListFromSap, streamDelData, windowStart, windowEnd);

        dataIntegrityResult.setMissingProductEvents(missingProductEvents);
        dataIntegrityResult.setMissingProductEventsCount(missingProductEvents.size());
        dataIntegrityResult.setMissingDeleteProductEvents(missingDeleteEvents);
        dataIntegrityResult.setMissingDeleteProductEventsCount(missingDeleteEvents.size());
    }

    private void reconcileFirstliveEventsDetails(final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {
        dataIntegrityResult.setMissingFirstliveEvents(reconForFirstliveActiveProducts(startTime, endTime));
        dataIntegrityResult.setMissingDeleteFirstliveEvents(reconForFirstliveDeletedProducts(startTime, endTime));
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
            article.setArticles(emptyList());
        }
        return article;
    }

    private List<String> getVariantArticles(List<I0882Message.MdArtVariant> artVariantList) {
        return artVariantList.stream()
                .filter(mdArtVariant -> STATUS_CODES_AVAILABLE.contains(mdArtVariant.getCreationStatus()))
                .map(I0882Message.MdArtVariant::getVariantArticle).collect(Collectors.toList());
    }

    public boolean isProductCategorySingleOrSalesSetAndValidToProcess(Product product) {
        return ("SingleArticle").equals(product.getProductCategory().toString()) || ("SalesSet").equals(product.getProductCategory().toString()) && STATUS_CODES_AVAILABLE.contains(product.getStatus());
    }

    public boolean isProductCategoryVariantAndValidToProcess(Product product) {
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
                .map(I0882Message.MdInterfaceItem::getArticleNumber)
                .distinct()
                .collect(Collectors.toList());
    }

    private Map<String, List<String>> retrieveAllVarEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
        Map<String, List<I0882Message.MdArtVariant>> varMapObject = mdInterface.getMdInterfaceItems()
                .stream()
                .filter(ParserUtils.isItemGenericArticle())
                .filter(p -> p.getMdArtVariants() != null)
                .distinct()
                .collect(Collectors.toMap(I0882Message.MdInterfaceItem::getiDocNum,
                        I0882Message.MdInterfaceItem::getMdArtVariants));
        Map<String, List<String>> variantMap = new HashMap<>();
        for (String keys : varMapObject.keySet()) {
            List<String> varIdList = new ArrayList<>();
            for (I0882Message.MdArtVariant val : varMapObject.get(keys)) {
                if (STATUS_CODES_AVAILABLE.contains(val.getCreationStatus())) {
                    varIdList.add(val.getVariantArticle());
                }
                variantMap.put(keys, varIdList);
            }
        }

        return variantMap;
    }

    private Map<String, List<String>> retrieveSingleOrSSEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
        return mdInterface.getMdInterfaceItems()
                .stream()
                .filter(ParserUtils.isItemGenericArticle().negate())
                .filter(p -> p.getArticleNumber() != null)
                .filter(mdInterfaceItem -> STATUS_CODES_AVAILABLE.contains(mdInterfaceItem.getCreationStatus()))
                .distinct()
                .collect(Collectors.groupingBy(I0882Message.MdInterfaceItem::getiDocNum,
                        Collectors.mapping(I0882Message.MdInterfaceItem::getArticleNumber, Collectors.toList())));
    }

    private List<String> retrieveVariantArticleIdsFromSap(final I0882Message.MdInterface mdInterface) {
        return mdInterface.getMdInterfaceItems().stream()
                .map(I0882Message.MdInterfaceItem::getMdArtVariants)
                .filter(Objects::nonNull)
                .map(this::getVariantArticles)
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toList());
    }

    private Map<String, List<String>> retrieveVariantDelEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
        Map<String, List<I0882Message.MdArtVariant>> varMapObject = mdInterface.getMdInterfaceItems()
                .stream()
                .filter(p -> p.getMdArtVariants() != null)
                .distinct()
                .collect(Collectors.toMap(I0882Message.MdInterfaceItem::getiDocNum,
                        I0882Message.MdInterfaceItem::getMdArtVariants));
        Map<String, List<String>> variantDeleteMap = new HashMap<>();
        if (!(varMapObject.isEmpty())) {
            for (String keys : varMapObject.keySet()) {
                List<String> varIdList = new ArrayList<>();
                for (I0882Message.MdArtVariant val : varMapObject.get(keys)) {
                    if (DELETE_STATUS_CODE.contains(val.getCreationStatus())) {
                        varIdList.add(val.getVariantArticle());
                    }
                    variantDeleteMap.put(keys, varIdList);
                }
            }
        }
        return variantDeleteMap;
    }

    private Map<String, List<String>> retrieveSingleDelEventIdsFromSap(final I0882Message.MdInterface mdInterface) {
        return mdInterface.getMdInterfaceItems().stream()
                .filter(ParserUtils.isItemGenericArticle().negate())
                .filter(p -> p.getArticleNumber() != null)
                .filter(mdInterfaceItem -> DELETE_STATUS_CODE.contains(mdInterfaceItem.getCreationStatus()))
                .distinct()
                .collect(Collectors.groupingBy(I0882Message.MdInterfaceItem::getiDocNum,
                        Collectors.mapping(I0882Message.MdInterfaceItem::getArticleNumber, Collectors.toList())));
    }

    private List<String> retrieveSingleOrSSarticleIdsFromMongo(List<Product> productList) {
        return productList.stream().filter(this::isProductCategorySingleOrSalesSetAndValidToProcess)
                .map(Product::getProductId)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<String> retrieveVariantArticleIdsFromMongo(List<Product> productList) {
        return productList.stream().filter(this::isProductCategoryVariantAndValidToProcess)
                .map(Product::getProductId)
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
        if (!dataIntegrityResult.getDeletedSingleOrSSArticles().isEmpty()) {
            dataIntegrityResult.getDeletedSingleOrSSArticles().forEach(deletedProduct -> deletedProduct.setStatus(getStatusOfSingleOrSSArticle(deletedProduct.getProductId(), mdInterface)));
        }

        if (!dataIntegrityResult.getDeletedVarArticles().isEmpty()) {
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

    private Map<String, List<String>> retrieveMissingProductEventsInEs(Map<String, List<String>> productsListFromSap, Map<String, List<String>> streamData) {
        Map<String, List<String>> missingProductEventsInEs = new HashMap<>();
        List<String> streamnsapIdocs = new ArrayList<>();
        Set<String> idocFromSapSet = productsListFromSap.keySet();
        List<String> idocFromSap = new ArrayList<>(idocFromSapSet);
        for (String idocKey : idocFromSap) {
            List<String> valueList = productsListFromSap.get(idocKey);
            for (String streamIdoc : streamData.keySet()) {
                if (idocKey.equals(streamIdoc)) {
                    List<String> streamValue = streamData.get(streamIdoc);
                    valueList.removeAll(streamValue);
                    if (!valueList.isEmpty()) {
                        missingProductEventsInEs.put(idocKey, valueList);
                    }
                    streamnsapIdocs.add(idocKey);
                }
            }
        }
        idocFromSap.removeAll(streamnsapIdocs);
        for (String idocKey : idocFromSap) {
            List<String> valueList = productsListFromSap.get(idocKey);
            missingProductEventsInEs.put(idocKey, valueList);
        }
        return missingProductEventsInEs;
    }

    private List<String> retrieveDeletedProductEventsInEs(Map<String, List<String>> delProductsListFromSap, Map<String, List<String>> streamDelData, long startTime, long endTime) {
        List<String> validMissingDelEventIdsinES = new ArrayList<>();
        List<String> streamnsapIdocs = new ArrayList<>();
        Set<String> idocFromSapSet = delProductsListFromSap.keySet();
        List<String> idocFromSap = new ArrayList<>(idocFromSapSet);
        for (String idocKey : delProductsListFromSap.keySet()) {
            logger.info("delete status idocs : {}", idocKey);
            List<String> valueList = delProductsListFromSap.get(idocKey);
            for (String streamIdoc : streamDelData.keySet()) {
                if (streamIdoc.equals(idocKey)) {
                    List<String> streamValue = streamDelData.get(streamIdoc);
                    valueList.removeAll(streamValue);
                    if (!valueList.isEmpty()) {
                        try {
                            Instant startTimeIns = Instant.ofEpochMilli(startTime);
                            Instant endTimeIns = Instant.ofEpochMilli(endTime);
                            List<DeletedProduct> validMongoDeleteProductList = deletedProductRepository.findProductByLastUpdatedSourceBetweenAndProductIdIn(startTimeIns, endTimeIns, valueList);
                            validMongoDeleteProductList.forEach(a -> validMissingDelEventIdsinES.add(a.getProductId()));
                        } catch (Exception e) {
                            logger.info("Exception in accessing deleted products ", e);
                        }
                    }
                    streamnsapIdocs.add(idocKey);
                }
            }
        }
        idocFromSap.removeAll(streamnsapIdocs);
        for (String idocKey : idocFromSap) {
            List<String> valueList = delProductsListFromSap.get(idocKey);
            validMissingDelEventIdsinES.addAll(valueList);
        }
        return validMissingDelEventIdsinES;
    }

    private List<String> reconForFirstliveActiveProducts(final Instant startTime, final Instant endTime) {
        List<String> productFirstliveEventQueryResultActiveProducts = productFirstliveValidEventKSqlRepository.getFirstliveFullDocEventsActiveProducts(startTime.toEpochMilli(), endTime.toEpochMilli());
        List<ProductFirstlive> productFirstliveActiveProductsFromMongo =  productFirstliveRepository.findByStatusAndLastUpdatedSourceBetween("05", startTime, endTime);
        List<String> listOfProductFirstliveActiveProductsFromMongo = productFirstliveActiveProductsFromMongo.stream().map(ProductFirstlive::getProductId).distinct().collect(Collectors.toList());
        listOfProductFirstliveActiveProductsFromMongo.removeAll(productFirstliveEventQueryResultActiveProducts);
        if (!listOfProductFirstliveActiveProductsFromMongo.isEmpty()) {
            logger.info("Missing Active products in firstlive events: {}", listOfProductFirstliveActiveProductsFromMongo);
        }
        return listOfProductFirstliveActiveProductsFromMongo;
    }

    private List<String> reconForFirstliveDeletedProducts(final Instant startTime, final Instant endTime) {
        List<String> productFirstliveEventQueryResultDeletedProducts = productFirstliveValidEventKSqlRepository.getFirstliveFullDocEventsDeletedProducts(startTime.toEpochMilli(), endTime.toEpochMilli());
        List<DeletedFirstliveProduct> productFirstliveDeletedProductsFromMongo =  deletedProductFirstliveRepository.findByLastUpdatedBetween(startTime, endTime);
        List<String> listOfProductFirstlivedDeletedProductsFromMongo =  productFirstliveDeletedProductsFromMongo.stream().map(DeletedFirstliveProduct::getProductId).distinct().collect(Collectors.toList());
        listOfProductFirstlivedDeletedProductsFromMongo.removeAll(productFirstliveEventQueryResultDeletedProducts);
        if (!listOfProductFirstlivedDeletedProductsFromMongo.isEmpty()) {
            logger.info("Missing Deleted products in firstlive events: {}", listOfProductFirstlivedDeletedProductsFromMongo);
        }
        return listOfProductFirstlivedDeletedProductsFromMongo;
    }
}
