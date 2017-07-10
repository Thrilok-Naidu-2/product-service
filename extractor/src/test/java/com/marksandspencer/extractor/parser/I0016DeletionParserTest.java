package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class I0016DeletionParserTest {

    private static Product EXPECTED_PRODUCT = ProductFactory.getProduct_001();

    private static String CREATION_STATUS_NOT_TO_SAVE = "08";

    private static String CREATION_STATUS_TO_SAVE = "05";

    private I0016DeletionParser i0016DeletionParser = new I0016DeletionParser();

    private ProductRepository repository = mock(ProductRepository.class);

    private I0016Message message = createBareMinimumI0016Message();

    private List<String> deletionIds;

    @Before
    public void setup() {
        i0016DeletionParser.setRepository(repository);
    }

    @Test
    public void shouldNotParseForDeletionProductWithExpectedAttributes() {
        parseMessage();

        assertResponseIsEmpty();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithCreationStatusNotToSave() {
        mockExistingProduct(EXPECTED_PRODUCT);

        setMessageCreationStatus(CREATION_STATUS_NOT_TO_SAVE);

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    @Test
    public void shouldNotParseForDeletionNonExistingProductWithCreationStatusNotToSave() {
        mockNonExistingProduct(EXPECTED_PRODUCT);

        setMessageCreationStatus(CREATION_STATUS_NOT_TO_SAVE);

        parseMessage();

        assertResponseIsEmpty();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithoutUom() {
        mockExistingProduct(EXPECTED_PRODUCT);

        emptyMessageUomList();

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithoutIntlArticleNo() {
        mockExistingProduct(EXPECTED_PRODUCT);

        setMessageIntlArticleNo(null);

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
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
        article.setArticleNo(EXPECTED_PRODUCT.getProductId());
        article.setArticleCategory(CREATION_STATUS_TO_SAVE);
        article.setUomList(createUomList());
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

    private void parseMessage() {
        deletionIds = i0016DeletionParser.parse(message);
    }

    private void setMessageCreationStatus(final String creationStatus) {
        final I0016Message.Article article = getArticleFromMessage();
        article.setCreationStatus(creationStatus);
    }

    private void emptyMessageUomList() {
        final I0016Message.Article article = getArticleFromMessage();
        article.setUomList(Collections.emptyList());
    }

    private void setMessageIntlArticleNo(final String intlArticleNo) {
        final I0016Message.Article article = getArticleFromMessage();
        article.getUomList().get(0).getEan().get(0).setIntlArticleNo(intlArticleNo);
    }

    private I0016Message.Article getArticleFromMessage() {
        return message.getPayload().getArticleHeader().getArticle().get(0);
    }

    private void mockExistingProduct(final Product product) {
        when(repository.findByProductId(product.getProductId())).thenReturn(product);
    }

    private void mockNonExistingProduct(final Product product) {
        when(repository.findByProductId(product.getProductId())).thenReturn(null);
    }

    private void assertResponseContainsOnlyExpectedProduct() {
        assertEquals(1, deletionIds.size());
        assertEquals(EXPECTED_PRODUCT.getProductId(), deletionIds.get(0));
    }

    private void assertResponseIsEmpty() {
        assertEquals(0, deletionIds.size());
    }
}
