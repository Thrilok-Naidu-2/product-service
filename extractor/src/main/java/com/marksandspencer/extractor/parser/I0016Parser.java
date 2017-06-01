package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductConstants;
import com.marksandspencer.extractor.domain.persistence.Product;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class I0016Parser {
    private String itemIdHierarchyLevel = "08";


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
                    product.setProductType(articleHeader.getArticleType());
                    product.setProductId(article.getArticleNo());
                    product.setProductCategory(ProductConstants.productCategoryMap.get(article.getArticleCategory()));
                    product.setProductDescription(article.getArticleDescription() != null ? article.getArticleDescription().getArticleDesc() : null);
                    product.setWeight(article.getNetWeight());
                    product.setParentProductId(articleHeader.getParentArticleNo());
                    product.setMerchandiseCat(articleHeader.getMerchandiseCat());
                    product.setProductType(ProductConstants.productTypeMap.get(articleHeader.getArticleType()));
                    product.setCreatedTimestamp(i0016Message.getHeader() != null ? i0016Message.getHeader().getCreatedAt() : null);
                    product.setCreatedOn(article.getCreatedOn());
                    product.setLastChange(article.getLastChange());
                    product.setStatus(ProductConstants.statusCodeMap.get(article.getCreationStatus()));
                    product.setStrokeNumber(article.getStrokeNumber());
                    product.setColourCode(getColourCode(article));
                    // If the article AnR field contains any value then set outlets to Y, otherwise it will be N
                    product.setOutletProduct(article.getAllocationReplenishmentMethodOutlets() != null && !article.getAllocationReplenishmentMethodOutlets().isEmpty() ? "Y" : "N");


                    for (I0016Message.Uom uom : article.getUomList()) {
                        if (uom.getEan() != null) {
                            product.setBarcode(uom.getEan().getIntlArticleNo());
                        }
                    }

                    for (I0016Message.HierarchyLevel hierarchyLevel : article.getHierarchyLevel()) {
                        if (hierarchyLevel.getHierarchyLevel().equals(itemIdHierarchyLevel)) {
                            product.setItemId(hierarchyLevel.getHierarchyNode());
                        }
                    }
                    productList.add(product);
                }
            }
        }
        return productList;
    }

    private String getColourCode( final I0016Message.Article article) {
        if ( article.getColourCode() != null) {
            return article.getColourCode().trim();
        }
        return null;
    }

}
