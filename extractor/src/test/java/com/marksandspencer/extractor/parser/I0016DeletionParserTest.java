package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class I0016DeletionParserTest {

    private static Product EXPECTED_PRODUCT = ProductFactory.getProduct_001();

    private static String CREATION_STATUS_NOT_TO_SAVE = "01";

    private static String CREATION_STATUS_TO_DELETE = "08";

    private static String CREATION_STATUS_TO_SAVE = "05";

    private static final String PRODUCT_ID = "000000021200085999";

    private static final String MESSAGE_ID = "58C5FE67";

    private static final String SOURCE_TRANSACTION_ID = "0001237";

    private static final String CREATION_TIME_STAMP = "2018-07-10T12:29:37.304Z";

    private static final String ARTICLE_CATEGORY = "02";

    private ProductRepository repository = mock(ProductRepository.class);

    private I0016DeletionParser i0016DeletionParser = new I0016DeletionParser(repository, new CommonUtils());

    private I0016Message message = createBareMinimumI0016Message();

    private List<String> deletionIds;

    private List<Product> deletedProducts;


    @Test
    public void shouldNotParseForDeletionProductWithExpectedAttributes() {
        parseMessage();

        assertResponseIsEmpty();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithCreationStatusToDelete() {
        mockExistingProduct(EXPECTED_PRODUCT);

        setMessageCreationStatus(CREATION_STATUS_TO_DELETE);

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    @Test
    public void shouldNotParseForDeletionExistingProductWithCreationStatusNotToSave() {
        mockExistingProduct(EXPECTED_PRODUCT);

        setMessageCreationStatus(CREATION_STATUS_NOT_TO_SAVE);

        parseMessage();

        assertResponseIsEmpty();
    }

    @Test
    public void testParsingMessageForDeletedProducts() {

        setMessageCreationStatus(CREATION_STATUS_TO_DELETE);

        parseMessageForDeletedProduct();

        assertResponseContainsExpectedProductValues(deletedProducts.get(0), "08");
    }

    @Test
    public void testParsingMessageForUPCRemovedProduct() {

        setMessageCreationStatus(CREATION_STATUS_TO_SAVE);

        setUPCEmpty();

        parseMessageForUpcRemovedProduct();

        assertResponseContainsExpectedProductValues(deletedProducts.get(0), "05");
    }

    private I0016Message createBareMinimumI0016Message() {
        final I0016Message message = new I0016Message();
        final I0016Message.Payload payload = new I0016Message.Payload();
        final I0016Message.ArticleHeader articleHeader = new I0016Message.ArticleHeader();
        final I0016Message.Header header = new I0016Message.Header();

        header.setMessageId(MESSAGE_ID);
        header.setCreatedAt(CREATION_TIME_STAMP);
        final I0016Message.IntegrationExtension integrationExtension = new I0016Message.IntegrationExtension();
        integrationExtension.setiDocNum(SOURCE_TRANSACTION_ID);
        header.setIntegrationExtension(integrationExtension);
        message.setHeader(header);
        final List<I0016Message.Article> articleList = new ArrayList<>();
        final I0016Message.Article article = createBareMinimumArticle();
        articleList.add(article);
        articleHeader.setArticles(articleList);
        payload.setArticleHeader(articleHeader);
        message.setPayload(payload);
        return message;
    }

    private I0016Message.Article createBareMinimumArticle() {
        final I0016Message.Article article = new I0016Message.Article();
        article.setArticleCategory(ARTICLE_CATEGORY);
        article.setArticleNo(EXPECTED_PRODUCT.getProductId());
        article.setCreationStatus(CREATION_STATUS_TO_SAVE);
        article.setAssortmentListType("A");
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

    private void parseMessageForDeletedProduct() {
        deletedProducts = i0016DeletionParser.parseMessageForDeletedProducts(message);
    }

    private void parseMessageForUpcRemovedProduct() {
        deletedProducts = i0016DeletionParser.parseMessageForUpcRemovedProducts(message);
    }

    private void setMessageCreationStatus(final String creationStatus) {
        final I0016Message.Article article = getArticleFromMessage();
        article.setCreationStatus(creationStatus);
    }

    private void setUPCEmpty() {
        final I0016Message.Article article = getArticleFromMessage();
        article.getUomList().get(0).getEan().get(0).setIntlArticleNo(null);
    }

    private I0016Message.Article getArticleFromMessage() {
        return message.getPayload().getArticleHeader().getArticles().get(0);
    }

    private void mockExistingProduct(final Product product) {
        when(repository.findByProductId(product.getProductId())).thenReturn(product);
    }

    private void assertResponseContainsOnlyExpectedProduct() {
        assertEquals(1, deletionIds.size());
        assertEquals(EXPECTED_PRODUCT.getProductId(), deletionIds.get(0));
    }

    private void assertResponseContainsExpectedProductValues(Product product, String status) {

        assertEquals(product.getProductId(), PRODUCT_ID);
        assertEquals(product.getMessageId(), MESSAGE_ID);
        assertEquals(product.getAssortmentListType(), ProductEnums.AssortmentListType.C_AND_H);
        assertEquals(product.getSourceTransactionId(), SOURCE_TRANSACTION_ID);
        assertEquals(product.getStatus(), status);
        assertEquals(product.getLastUpdatedSource(), Instant.parse(CREATION_TIME_STAMP));

    }

    private void assertResponseIsEmpty() {
        assertEquals(0, deletionIds.size());
    }
}
