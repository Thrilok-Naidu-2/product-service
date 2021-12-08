package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.product.ParserUtils;
import com.marksandspencer.utils.datetime.InstantUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class I0016MessageHandler {

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private ProductUpdateHandler productUpdateHandler;

    @Autowired
    private ProductDeletionHandler productDeletionHandler;

    @Autowired
    private ProductRepository productRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            I0016Message i0016Message = kafkaMessageParser.unmarshalI0016Message(record);
            process(i0016Message);
        } catch (Exception e) {
            logger.error("Processing message failed.");
            throw e;
        }
    }

    private void process(final I0016Message message) {
        logWithMessageId(message);
        logWithIDocNum(message);
        logger.info("Processing message.");
        final List<I0016Message.Article> articles = ParserUtils.getArticlesFromI0016Message(message);
        List<String> articlesToBeDeleted = articles.stream().filter( article -> ParserUtils.articleShouldBeDeletedByStatus(article) || !ParserUtils.articleHasUpcBarcode(article)).map(article -> article.getArticleNo()).collect(Collectors.toList());
        List<Product> existingProductsToBeDeleted = productRepository.findAllByProductIdIn(articlesToBeDeleted);
        if (shouldProcessMessage(articles, message)) {
            productUpdateHandler.processMessage(message);
            if (shouldProcessDeletion(articles)) {
                productDeletionHandler.processMessage(message, existingProductsToBeDeleted);
            }
        } else {
            logger.info("Message not most recent Ignoring");
        }
    }

    private void logWithMessageId(final I0016Message i0016Message) {
        if (i0016Message != null && i0016Message.getHeader() != null) {
            String messageId = i0016Message.getHeader().getMessageId();
            MDC.put("messageId", messageId);
        } else {
            logger.info("No Message ID found for message");
        }
    }

    private void logWithIDocNum(final I0016Message i0016Message) {
        if (i0016Message != null && i0016Message.getHeader() != null && i0016Message.getHeader().getIntegrationExtension() != null ) {
            String iDocNum = i0016Message.getHeader().getIntegrationExtension().getiDocNum();
            MDC.put("sourceTransactionId", iDocNum);
        } else {
            logger.info("No IDocNum found for message");
        }
    }
    /**
     * We will only want to process a message if we are going to change the database.
     * This means only if there is no article in the db already, or if the new article has a later timestamp than the one in the db, will we update.
     *
     * @param articles List of articles pulled from the xml message.
     * @return true if will edit database
     */

    private boolean shouldProcessMessage(List<I0016Message.Article> articles, final I0016Message message) {
        List<String> articleIds = articles.stream().map(I0016Message.Article::getArticleNo).distinct().collect(Collectors.toList());
        List<Product> products = productRepository.findAllByProductIdIn(articleIds);
        // there were some articles not in db. So we have to process message
        if (articleIds.size() != products.size()) {
            return true;
        }
        // Say all products are in the db. We only process message if db date is older or same as new date.
        return products.stream().anyMatch(prod -> productIsOlderOrSameAsArticle(prod, message));
    }

    private boolean shouldProcessDeletion(List<I0016Message.Article> articles) {
        return articles.stream().anyMatch(art -> (!ParserUtils.articleShouldBeSavedByCreationStatus(art) || !ParserUtils.articleHasUpcBarcode(art)));
    }

    private boolean productIsOlderOrSameAsArticle(final Product product, final I0016Message message) {
        // if message later than product, result will be greater than 0
        return ! product.getLastUpdatedSource().isAfter(InstantUtils.fromIsoDateTime(message.getHeader().getCreatedAt()));
    }
}