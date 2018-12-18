package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.ProductIdWithCategory;
import com.marksandspencer.extractor.domain.projection.SourceTransactionIdCount;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.helper.product.ParserUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Qualifier("ProductDataIntegrityProcessor")
public class ProductDataIntegrityProcessor implements DataIntegrityProcessor {

	@Autowired
	ProductRepository productRepository;

	public ProductDataIntegrityProcessor(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	/**
	 * For Product Interface, Idocs list and Article list has been fetched from Mongo and compared with I0882 data.
	 */
	@Override
	public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

		final I0882Message.MdArticleStats articleStatus = mdInterface.getMdArticleStatus();

		if (null != articleStatus) {
			dataIntegrityResult.setVarArticleCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getMdArticleStatus().getVariantArticleCount()));
			dataIntegrityResult.setSingleOrSSArticleCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getMdArticleStatus().getSingleOrSalesSetArticleCount()));
		}

		Instant startDate = DataReconciliationHelper.resetFromDateTimeToZero(startTime);
		Instant endDate = DataReconciliationHelper.resetToDateTimeToMax(endTime);
		final List<String> iDocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
		logger.info("Count of IDocs from Sap {}", iDocsListFromSap.size());

		final List<ProductIdWithCategory> fullProductList = productRepository.findProductByLastUpdatedSourceBetweenAndSourceTransactionIdIn(startDate, endDate, iDocsListFromSap);
		logger.info("Count of products updated for date range {} - {} : {}", startDate, endDate, fullProductList.size());

		reconcileIDocDetails(mdInterface, startDate, endDate, iDocsListFromSap, dataIntegrityResult);
		reconcileSingleOrSalesSetArticles(mdInterface, fullProductList, dataIntegrityResult);
		reconcileVariantArticles(mdInterface, fullProductList, dataIntegrityResult);

		return dataIntegrityResult;
	}

	/**
	 * Below method compare SingleOrSS Articles of SAP and DB and store the delta in Reconciliation DB.
	 */
	private void reconcileSingleOrSalesSetArticles(final I0882Message.MdInterface mdInterface, final List<ProductIdWithCategory> fullProductList, final DataIntegrityResult dataIntegrityResult) {

		List<String> singleOrSalesSetArticleListFromMongo;
		List<String> singleOrSalesSetArticlesPresentInSapNotInMongo = new ArrayList<>();
		List<String> singleOrSalesSetArticlesPresentInMongoNotInSap = new ArrayList<>();

		final List<String> singleOrSalesSetArticleListFromSap = mdInterface.getMdInterfaceItems()
				.stream()
				.filter(ParserUtils.isItemSingleOrSSArticle())
				.distinct()
				.map(item -> item.getArticleNumber())
				.collect(Collectors.toList());

		singleOrSalesSetArticleListFromMongo =
				fullProductList.stream()
						.filter(ParserUtils.isProductCategorySingleOrSalesSet())
						.map(item -> item.getProductId())
						.distinct()
						.collect(Collectors.toList());

		singleOrSalesSetArticleListFromSap.sort(null);
		singleOrSalesSetArticleListFromMongo.sort(null);
		DataReconciliationHelper.compareSortedLists(singleOrSalesSetArticleListFromSap, singleOrSalesSetArticleListFromMongo, singleOrSalesSetArticlesPresentInSapNotInMongo, singleOrSalesSetArticlesPresentInMongoNotInSap);

		dataIntegrityResult.setSingleOrSSArticleCountInMongo(singleOrSalesSetArticleListFromMongo.size());
		dataIntegrityResult.setAdditionalSingleOrSSArticlesInMongo(singleOrSalesSetArticlesPresentInMongoNotInSap);
		dataIntegrityResult.setAdditionalSingleOrSSArticlesInSap(singleOrSalesSetArticlesPresentInSapNotInMongo);

	}

	/**
	 * Below method compare Variant Articles of SAP and DB and store the delta in Reconciliation DB.
	 */
	private void reconcileVariantArticles(final I0882Message.MdInterface mdInterface, final List<ProductIdWithCategory> fullProductList, final DataIntegrityResult dataIntegrityResult) {

		List<String> varArticleListFromSap;
		List<String> varArticleListFromMongo;
		List<String> varArticlesPresentInSapNotInMongo = new ArrayList<>();
		List<String> varArticlesPresentInMongoNotInSap = new ArrayList<>();

		varArticleListFromSap = mdInterface.getMdInterfaceItems()
				.stream()
				.filter(ParserUtils.isItemGenericArticle())
				.filter(ParserUtils.isMdArtVariantPresent())
				.flatMap(mdInt -> mdInt.getMdArtVariants().stream())
				.filter(Objects::nonNull)
				.map(art -> art.getVariantArticle())
				.distinct()
				.collect(Collectors.toList());

		varArticleListFromMongo = fullProductList
				.stream()
				.filter(ParserUtils.isProductCategoryVariant())
				.map(item -> item.getProductId())
				.distinct()
				.collect(Collectors.toList());

		varArticleListFromSap.sort(null);
		varArticleListFromMongo.sort(null);
		DataReconciliationHelper.compareSortedLists(varArticleListFromSap, varArticleListFromMongo, varArticlesPresentInSapNotInMongo, varArticlesPresentInMongoNotInSap);

		dataIntegrityResult.setVarArticleCountInMongo(varArticleListFromMongo.size());
		dataIntegrityResult.setAdditionalVarArticlesInMongo(varArticlesPresentInMongoNotInSap);
		dataIntegrityResult.setAdditionalVarArticlesInSap(varArticlesPresentInSapNotInMongo);

	}

	/**
	 * Below method compare Idoc numbers of SAP and DB and store the delta in Reconciliation DB.
	 */
	private void reconcileIDocDetails(final I0882Message.MdInterface mdInterface, final Instant startDate, final Instant endDate, List<String> iDocsListFromSap, final DataIntegrityResult dataIntegrityResult) {

		List<String> iDocsPresentInSapNotInMongo = new ArrayList<>();
		List<String> iDocsPresentInMongoNotInSap = new ArrayList<>();

		final List<SourceTransactionIdCount> sourceTransactionIds = productRepository.findSourceTransactionIdsBetweenDates(startDate, endDate, iDocsListFromSap);
		logger.info("Count of IDocs in Mongo {}", sourceTransactionIds.size());
		final List<String> iDocsListFromMongo = sourceTransactionIds.stream().map(item -> item.getSourceTransactionId()).collect(Collectors.toList());

		iDocsListFromMongo.sort(null);
		iDocsListFromSap.sort(null);

		DataReconciliationHelper.compareSortedLists(iDocsListFromSap, iDocsListFromMongo, iDocsPresentInSapNotInMongo, iDocsPresentInMongoNotInSap);

		dataIntegrityResult.setiDocCountInMongo(iDocsListFromMongo.size());
		dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));
		dataIntegrityResult.setAdditionalIDocsInMongo(iDocsPresentInMongoNotInSap);
		dataIntegrityResult.setAdditionalIDocsInSap(iDocsPresentInSapNotInMongo);
	}

}
