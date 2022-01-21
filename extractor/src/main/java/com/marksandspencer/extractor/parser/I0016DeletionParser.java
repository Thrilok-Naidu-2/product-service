package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.exception.ValidationException;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.product.ParserUtils;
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
public class I0016DeletionParser {

    private final ProductRepository repository;

    private final CommonUtils commonUtils;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public I0016DeletionParser(final ProductRepository repository, final CommonUtils commonUtils) {
        this.repository = repository;
        this.commonUtils = commonUtils;
    }

    public List<String> parse(final I0016Message i0016Message) {
        final List<I0016Message.Article> messageArticles = ParserUtils.getArticlesFromI0016Message(i0016Message);
        return parseArticlesForProductIdsToDelete(messageArticles);
    }

    private List<String> parseArticlesForProductIdsToDelete(final List<I0016Message.Article> articles) {
        return articles.stream()
                .filter(this::isArticleToDelete)
                .map(I0016Message.Article::getArticleNo)
                .collect(Collectors.toList());
    }

    private boolean isArticleToDelete(final I0016Message.Article article) {
        try {
            return ParserUtils.articleShouldBeDeletedByStatus(article) && ParserUtils.isArticleCategoryToProcess(article.getArticleCategory());
        } catch (ValidationException validationException) {
            logger.info(validationException.getMessage());
            return false;
        }
    }

    public List<Product> parseMessageForDeletedProducts(final I0016Message i0016Message) {
        try {
            final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(i0016Message);
            final List<Product> products = articles.stream().filter(this::isArticleToDelete).map(article -> parseArticleToDelete(i0016Message, article)).collect(Collectors.toList());
            return products;
        } catch (Exception e) {
            throw e;
        }
    }

    /*public List<Product> parseMessageForUpcRemovedProducts(final I0016Message i0016Message) {
        try {
            final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(i0016Message);
            final List<Product> products = articles.stream().filter(this::isArticleUpcRemovedAndNotInDeletedStatus).map(article -> parseArticleToDelete(i0016Message, article)).collect(Collectors.toList());
            return products;
        } catch (Exception e) {
            throw e;
        }
    }*/

    /*private boolean isArticleUpcRemovedAndNotInDeletedStatus(final I0016Message.Article article) {
        try {
            return !ParserUtils.articleHasUpcBarcode(article) && !ParserUtils.articleShouldBeDeletedByStatus(article) && ParserUtils.isArticleCategoryToProcess(article.getArticleCategory());
        } catch (ValidationException validationException) {
            logger.info(validationException.getMessage());
            return false;
        }
    }*/

    private Product parseArticleToDelete(final I0016Message message, final I0016Message.Article article) {
        Product product = new Product();
        product.setProductId((String) commonUtils.requiredFieldConversion(article.getArticleNo(), "ArticleNo"));
        product.setSourceTransactionId(getSourceTransactionId(message));
        product.setLastUpdatedSource(getLastUpdatedSource(message));
        product.setStatus(getStatus(article));
        product.setMessageId(getMessageId(message));
        product.setOffset(MDC.get("offset"));
        product.setPartition(MDC.get("partition"));
        product.setAssortmentListType(ParserUtils.parseAssortmentListType(article.getAssortmentListType()));
        return product;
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

    private String getStatus(final I0016Message.Article article) {
        return commonUtils.requiredShortFieldConversion(article.getCreationStatus(), "CreationStatus");
    }
}
