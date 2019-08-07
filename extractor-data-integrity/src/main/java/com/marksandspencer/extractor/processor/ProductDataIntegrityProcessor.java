package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.ProductReconciliation;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.helper.product.ParserUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Qualifier("ProductDataIntegrityProcessor")
public class ProductDataIntegrityProcessor implements DataIntegrityProcessor {

	@Autowired
	ProductReconciliationRepository productReconciliationRepository;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public ProductDataIntegrityProcessor(final ProductReconciliationRepository productReconciliationRepository) {
		this.productReconciliationRepository = productReconciliationRepository;
	}

	/**
	 * For Product Interface, Idocs list and Article list has been fetched from Mongo and compared with I0882 data.
	 */
	@Override
	public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

		final List<String> iDocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
		logger.info("Count of IDocs from Sap {}", iDocsListFromSap.size());

		List<ProductReconciliation> productReconciliationList = new ArrayList<>();

		productReconciliationRepository.findAllById(iDocsListFromSap).forEach(productReconciliationList::add);

		List<String> iDocsListFromMongo = productReconciliationList.stream()
				.distinct()
				.map(productReconciliation -> productReconciliation.getIdocNumber())
				.distinct()
				.collect(Collectors.toList());

		final List<String> singleOrSSarticleListFromSap = mdInterface.getMdInterfaceItems()
				.stream()
				.filter(ParserUtils.isItemGenericArticle().negate())
				.map(item -> item.getArticleNumber())
				.distinct()
				.collect(Collectors.toList());

		final List<String> variantArticleListFromSap = mdInterface.getMdInterfaceItems()
				.stream()
				.map(I0882Message.MdInterfaceItem::getMdArtVariants)
				.filter(Objects::nonNull)
				.map(artVariantList -> getVariantArticles(artVariantList))
				.flatMap(List::stream)
				.distinct()
				.collect(Collectors.toList());

		final List<String> fullSingleOrSSArticleList = productReconciliationList
				.stream()
				.map(ProductReconciliation::getArticlesProcessed)
				.map(articleList -> getArticlesList(articleList, singleOrSSarticleListFromSap))
				.flatMap(List::stream)
				.distinct()
				.collect(Collectors.toList());

		final List<String> fullVarArticleList = productReconciliationList
				.stream()
				.map(ProductReconciliation::getArticlesProcessed)
				.map(articleList -> getArticlesList(articleList, variantArticleListFromSap))
				.flatMap(List::stream)
				.distinct()
				.collect(Collectors.toList());

		reconcileIDocDetails(mdInterface, iDocsListFromMongo, iDocsListFromSap, dataIntegrityResult);
		reconcileSingleOrSalesSetArticles(singleOrSSarticleListFromSap, fullSingleOrSSArticleList, dataIntegrityResult);
		reconcileVariantArticles(variantArticleListFromSap, fullVarArticleList, dataIntegrityResult);
		return dataIntegrityResult;
	}

	private void reconcileSingleOrSalesSetArticles(final List<String> articleListFromSap, final List<String> fullSingleOrSSArticleList, final DataIntegrityResult dataIntegrityResult) {
		logger.info("Count of variant articles in Mongo {}", fullSingleOrSSArticleList.size());
		logger.info("count of variant articles in sap {}", articleListFromSap.size());

		List<String> difference = new ArrayList<>(articleListFromSap);
		difference.removeAll(fullSingleOrSSArticleList);

		dataIntegrityResult.setSingleOrSSArticleCountInSap(articleListFromSap.size());
		dataIntegrityResult.setSingleOrSSArticleCountInMongo(fullSingleOrSSArticleList.size());
		dataIntegrityResult.setAdditionalSingleOrSSArticlesInSap(difference);
	}

	private void reconcileVariantArticles(final List<String> articleListFromSap, final List<String> fullVariantArticleList, final DataIntegrityResult dataIntegrityResult) {

		logger.info("Count of variant articles in Mongo {}", fullVariantArticleList.size());
		logger.info("count of variant articles in sap {}", articleListFromSap.size());

		List<String> difference = new ArrayList<>(articleListFromSap);

		difference.removeAll(fullVariantArticleList);
		dataIntegrityResult.setVarArticleCountInSap(articleListFromSap.size());
		dataIntegrityResult.setVarArticleCountInMongo(fullVariantArticleList.size());

		dataIntegrityResult.setAdditionalVarArticlesInSap(difference);
	}

	/**
	 * Below method compare Idoc numbers of SAP and DB and store the delta in Reconciliation DB.
	 */
	public void reconcileIDocDetails(final I0882Message.MdInterface mdInterface, List<String> iDocsListFromMongo, List<String> iDocsListFromSap, final DataIntegrityResult dataIntegrityResult) {

		logger.info("Count of IDocs in Mongo {}", iDocsListFromMongo.size());
		logger.info("count of IDOCs in sap {}", iDocsListFromSap.size());

		List<String> difference = new ArrayList<>(iDocsListFromSap);
		difference.removeAll(iDocsListFromMongo);

		dataIntegrityResult.setiDocCountInMongo(iDocsListFromMongo.size());
		dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));

		dataIntegrityResult.setAdditionalIDocsInSap(difference);
	}

	private List<String> getVariantArticles(List<I0882Message.MdArtVariant> artVariantList) {
		return artVariantList.stream().map(mdArtVariant -> mdArtVariant.getVariantArticle()).collect(Collectors.toList());
	}

	private List<String> getArticlesList(List<ProductReconciliation.Article> articleList, List<String> articleIdsFromSap) {
		return articleList.stream()
				.filter(article -> articleIdsFromSap.contains(article.getProductId()))
				.map(article -> article.getProductId())
				.collect(Collectors.toList());
	}

}

