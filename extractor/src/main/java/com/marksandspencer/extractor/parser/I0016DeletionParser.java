package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.product.ParserUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class I0016DeletionParser {
    @Autowired
    private ProductRepository repository;

    public List<String> parse(final I0016Message i0016Message) {
        final List<I0016Message.Article> messageArticles = ParserUtils.getArticlesFromI0016Message(i0016Message);
        return parseArticlesForProductIdsToDelete(messageArticles);
    }

    private List<String> parseArticlesForProductIdsToDelete(final List<I0016Message.Article> articles) {
        return articles.stream()
                .filter(article -> isArticleToDelete(article))
                .map(article -> article.getArticleNo())
                .collect(Collectors.toList());
    }

    private boolean isArticleToDelete(final I0016Message.Article article) {
        final Product existingProduct = repository.findByProductId(article.getArticleNo());
        return !ParserUtils.articleShouldBeSaved(article) && existingProduct != null;
    }
}
