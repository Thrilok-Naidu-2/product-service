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
import java.util.Collections;
import java.util.List;

@Component
public class ProductReconcilationHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private CommonUtils commonUtils;

	@Autowired
	private ProductReconciliationRepository productReconciliationRepository;

	public void parseProductForReconciliation(List<I0016Message.Article> articles, final I0016Message message) {
		articles.stream().forEach(article -> createReconciliationData(article, message));
	}

	public void createReconciliationData(I0016Message.Article article, I0016Message i0016Message) {
		String productId = ((String) commonUtils.requiredFieldConversion(article.getArticleNo(), "ArticleNo"));
		String idocNumber = getSourceTransactionId(i0016Message);
		String messageId = getMessageId(i0016Message);
		String offSet = MDC.get("offset");
		Instant receivedOn = Instant.now();

		ProductReconciliation reconciliation = productReconciliationRepository.findById(productId)
				.map(productReconciliation -> {
					createOrUpdateIdocList(idocNumber, offSet, messageId, receivedOn, productReconciliation);
					return productReconciliation;
				}).orElseGet(() -> {
					ProductReconciliation productReconciliation = new ProductReconciliation();
					productReconciliation.setProductId(productId);
					productReconciliation.setIdocsProcessed(Collections.singletonList(new ProductReconciliation.Idoc(idocNumber, offSet, messageId, receivedOn)));
					return productReconciliation;
				});
		reconciliation.setLastUpdatedSource(getLastUpdatedSource(i0016Message));
		productReconciliationRepository.save(reconciliation);
	}


	public void createOrUpdateIdocList(String idocNumber, String offSet, String messageId, Instant receivedOn, ProductReconciliation existingReconciledProduct) {
		List<ProductReconciliation.Idoc> idocList = existingReconciledProduct.getIdocsProcessed();
		idocList.stream().filter(idoc -> idoc.getIdocNumber().equals(idocNumber)).findFirst()
				.map(idoc -> {
					idoc.setOffSet(offSet);
					idoc.setMessageId(messageId);
					idoc.setReceivedOn(receivedOn);
					return idoc;
				}).orElseGet(() -> {
			        ProductReconciliation.Idoc idoc = new ProductReconciliation.Idoc(idocNumber, offSet, messageId, receivedOn);
			        idocList.add(idoc);
			        return idoc;
		        });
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
