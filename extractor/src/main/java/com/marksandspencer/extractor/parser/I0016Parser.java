package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by c2072347 on 08/05/2017.
 */

@Component
public class I0016Parser {

    public List<Product> parse(final I0016Message i0016Message) {
        final List<Product> productList = new ArrayList<>();
        if (i0016Message.getPayload() != null
                && i0016Message.getPayload().getArticleHeader() != null
                && i0016Message.getPayload().getArticleHeader().getArticle() != null
                && i0016Message.getPayload().getArticleHeader().getArticle().size() > 0) {

            final I0016Message.ArticleHeader articleHeader = i0016Message.getPayload().getArticleHeader();
            for ( I0016Message.Article article : articleHeader.getArticle()) {
                if (! article.getArticleCategory().equals("01")) {
                    final Product product = new Product();
                    product.setArticleType(articleHeader.getArticleType());
                    product.setArticleNo(article.getArticleNo());
                    product.setArticleCategory(ProductConstants.articleCategoryMap.get(article.getArticleCategory()));
                    product.setArticleDescription(article.getArticleDescription() != null ? article.getArticleDescription().getArticleDesc() : null);
                    product.setWeight(article.getNetWeight());
                    product.setParentArticleNo(articleHeader.getParentArticleNo());
                    product.setMerchandiseCat(articleHeader.getMerchandiseCat());
                    product.setArticleType(ProductConstants.articleTypeMap.get(articleHeader.getArticleType()));
                    product.setCreatedTimestamp(i0016Message.getHeader() != null ? i0016Message.getHeader().getCreatedAt() : null);
                    product.setCreatedOn(article.getCreatedOn());
                    product.setLastChange(article.getLastChange());
                    product.setStatus(ProductConstants.statusCodeMap.get(article.getCreationStatus()));

                    for (I0016Message.Uom uom : article.getUomList()) {
                        if (uom.getEan() != null) {
                            product.setBarcode(uom.getEan().getIntlArticleNo());
                        }
                    }
                    productList.add(product);
                }
            }
        }
        return productList;
    }

}
