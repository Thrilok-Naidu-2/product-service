package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class I0016DeletionParserTest {
    private I0016DeletionParser i0016DeletionParser = new I0016DeletionParser();

    @Test
    public void shouldParseForDeletionProductWithCreationStatus08() {
        final ProductRepository repository = mock(ProductRepository.class);
        i0016DeletionParser.setRepository(repository);

        Product expectedProduct = ProductFactory.getProduct_001();

        when(repository.findByProductId(expectedProduct.getProductId())).thenReturn(expectedProduct);

        final I0016Message sapMessage = createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticle().get(0).setCreationStatus("08");
        final List<String> resultProductList = i0016DeletionParser.parse(sapMessage);
        assertEquals(resultProductList.size(), 1);
        assertEquals(resultProductList.get(0), expectedProduct.getProductId());
    }

    @Test
    public void shouldNotParseForDeletionNonExistingProductWithCreationStatus08() {
        final ProductRepository repository = mock(ProductRepository.class);
        i0016DeletionParser.setRepository(repository);

        Product expectedProduct = ProductFactory.getProduct_001();

        when(repository.findByProductId(expectedProduct.getProductId())).thenReturn(null);

        final I0016Message sapMessage = createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticle().get(0).setCreationStatus("08");
        final List<String> resultProductList = i0016DeletionParser.parse(sapMessage);
        assertEquals(resultProductList.size(), 0);
    }

    @Test
    public void shouldNotParseForDeletionProductWithCreationStatus05() {
        final I0016Message sapMessage = createBareMinimumI0016Message();
        sapMessage.getPayload().getArticleHeader().getArticle().get(0).setCreationStatus("05");
        final List<String> resultProductList = i0016DeletionParser.parse(sapMessage);
        assertEquals(resultProductList.size(), 0);
    }

    private I0016Message createBareMinimumI0016Message() {
        final I0016Message message = new I0016Message();
        final I0016Message.Payload payload = new I0016Message.Payload();
        final I0016Message.ArticleHeader articleHeader = new I0016Message.ArticleHeader();
        final List<I0016Message.Article> articleList = new ArrayList<>();
        final I0016Message.Article article = createBareMinimumArticle();
        articleList.add(article);
        articleHeader.setArticle(articleList);
        payload.setArticleHeader(articleHeader);
        message.setPayload(payload);
        return message;
    }

    private I0016Message.Article createBareMinimumArticle() {
        final I0016Message.Article article = new I0016Message.Article();
        article.setArticleNo("000000021200085999");
        article.setArticleCategory("02");
        article.setUomList(new ArrayList<>());
        article.setHierarchyLevel(new ArrayList<>());
        return article;
    }

    private List<I0016Message.Uom> createUomList() {
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo("12345678");
        uom.setEan(Arrays.asList(ean));
        uomList.add(uom);
        return uomList;
    }
}
