package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.reconciliation.ProductReconciliation;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductReconcilationHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private CommonUtils commonUtils;

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	public void createReconciliationData(List<I0016Message.Article> articles, final I0016Message message) {
		String idocNumber = getSourceTransactionId(message);
		String offSet = MDC.get("offset");
		String messageId = getMessageId(message);
		Instant lastUpdatedSource = getLastUpdatedSource(message);
		if (productReconciliationRepository.existsById(idocNumber)) {
			return;
		}

		ProductReconciliation productReconciliation = new ProductReconciliation();
		productReconciliation.setIdocNumber(idocNumber);
		productReconciliation.setOffSet(offSet);
		productReconciliation.setMessageId(messageId);
		productReconciliation.setLastUpdatedSource(lastUpdatedSource);
		productReconciliation.setReceivedOn(Instant.now());
		productReconciliation.setArticlesProcessed(createArticleList(articles));
		productReconciliationRepository.save(productReconciliation);
		logger.info("reconciliation done for idoc: " + idocNumber);
	}

	public List<ProductReconciliation.Article> createArticleList(List<I0016Message.Article> articles) {
		return articles.stream().map(article -> new ProductReconciliation.Article(article.getArticleNo(), article.getArticleCategory())).collect(Collectors.toList());
	}

	private Instant getLastUpdatedSource(final I0016Message i0016Message) {
		String createdAt = i0016Message.getHeader() != null ? i0016Message.getHeader().getCreatedAt() : null;
		return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
	}

	private String getSourceTransactionId(final I0016Message i0016Message) {
		String sourceTransactionId = i0016Message.getHeader() != null && i0016Message.getHeader().getIntegrationExtension() != null ? i0016Message.getHeader().getIntegrationExtension().getiDocNum() : null;
		return (String) commonUtils.requiredFieldConversion(sourceTransactionId, "IDocNum");
	}

	private String getMessageId(final I0016Message i0016Message) {
		String messageId = i0016Message.getHeader() != null ? i0016Message.getHeader().getMessageId() : null;
		return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
	}

}
