package com.marksandspencer.extractor.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeLookupKey;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Resource;

import static com.marksandspencer.extractor.domain.persistence.referencedata.SizeFactory.size;
import static com.marksandspencer.utils.logging.LoggingConstants.INT_NOT_DEFINED;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static java.lang.Integer.valueOf;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyMap;
import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class ProductSecondarySizesBulkUpdaterTest {

    private static final String LANG_EN = "EN";

    private static final String PRODUCT_ID_1 = "productId_1";

    private static final String PRODUCT_ID_2 = "productId_2";

    private static final String PRODUCT_ID_3 = "productId_3";

    private static final String PRODUCT_ID_4 = "productId_4";

    private static final String PRODUCT_ID_5 = "productId_5";

    private static final String PRODUCT_ID_6 = "productId_6";

    private static final String PRODUCT_ID_7 = "productId_7";

    private static final String PRODUCT_ID_8 = "productId_8";

    private static final String RANGE_CODE_1 = "rangeCode_1";

    private static final String RANGE_CODE_2 = "rangeCode_2";

    private static final String RANGE_CODE_4 = "rangeCode_4";

    private static final String RANGE_CODE_5 = "rangeCode_5";

    private static final String RANGE_CODE_7 = "rangeCode_7";

    private static final String SIZE_INDEX_1_1 = "111";

    private static final String SIZE_INDEX_4_1 = "411";

    private static final String SIZE_INDEX_5_1 = "511";

    private static final String SIZE_INDEX_7_1 = "711";

    private static final String SIZE_POSITION_1_1 = "11";

    private static final String SIZE_POSITION_1_1_CHANGED = "11111";

    private static final String SIZE_POSITION_2_1 = "21";

    private static final String SIZE_POSITION_4_1 = "41";

    private static final String SIZE_POSITION_4_1_CHANGED = "41111";

    private static final String SIZE_POSITION_5_1 = "51";

    private static final String SIZE_POSITION_7_1 = "71";

    private static final String SIZE_DESCRIPTION_1_1_1 = "sizeDescription_1_1_1";

    private static final String SIZE_DESCRIPTION_1_1_1_CHANGED = "sizeDescription_1_1_1_changed";

    private static final String SIZE_DESCRIPTION_2_1_1 = "sizeDescription_2_1_1";

    private static final String SIZE_DESCRIPTION_4_1_1 = "sizeDescription_4_1_1";

    private static final String SIZE_DESCRIPTION_4_1_1_CHANGED = "sizeDescription_4_1_1_changed";

    private static final String SIZE_DESCRIPTION_5_1_1 = "sizeDescription_5_1_1";

    private static final String SIZE_DESCRIPTION_7_1_1 = "sizeDescription_7_1_1";

    private static final String SIZE_DESCRIPTION_ID_1_1_1 = "01";

    private static final String SIZE_DESCRIPTION_ID_2_1_1 = "02";

    private static final String SIZE_DESCRIPTION_ID_4_1_1 = "04";

    private static final String SIZE_DESCRIPTION_ID_5_1_1 = "05";

    private static final String SIZE_DESCRIPTION_ID_7_1_1 = "07";

    @Resource
    private ProductRepository productRepository;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("spring.kafka.bootstrap-servers", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
    }

    @AfterEach
    public void tearDown() {
        deleteTestFixtures();
    }

    @Test
    public void bulkUpdateWithNoChange() {
        Collection<Product> testProducts = givenDefaultProducts();

        SizesDelta delta = new SizesDelta(emptyMap(), emptyMap(), emptyMap());

        productRepository.updateProductSecondarySizes(delta);

        assertProductsAreSameAs(testProducts);
    }

    @Test
    public void bulkUpdateChangedSizes() {
        givenDefaultProducts();

        Size changedSizeForRangeCode1Id1 = size(
                SIZE_INDEX_1_1,
                SIZE_POSITION_1_1_CHANGED,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_1_1_1_CHANGED,
                        SIZE_DESCRIPTION_ID_1_1_1
                ));

        Size changedSizeForRangeCode4Id4 = size(
                SIZE_INDEX_4_1,
                SIZE_POSITION_4_1_CHANGED,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_4_1_1_CHANGED,
                        SIZE_DESCRIPTION_ID_4_1_1
                ));

        Map<SizeLookupKey, Size> changedSizes = new HashMap<>();
        changedSizes.put(new SizeLookupKey(RANGE_CODE_1, SIZE_DESCRIPTION_ID_1_1_1), changedSizeForRangeCode1Id1);
        changedSizes.put(new SizeLookupKey(RANGE_CODE_4, SIZE_DESCRIPTION_ID_4_1_1), changedSizeForRangeCode4Id4);

        SizesDelta delta = new SizesDelta(emptyMap(), emptyMap(), changedSizes);

        productRepository.updateProductSecondarySizes(delta);

        Product.Size changedProductSizeForRangeCode1Id1 = ProductFactory.size(
                STRING_NOT_DEFINED,
                INT_NOT_DEFINED,
                SIZE_DESCRIPTION_1_1_1_CHANGED,
                valueOf(SIZE_POSITION_1_1_CHANGED)
        );

        Product.Size changedProductSizeForRangeCode1Id4 = ProductFactory.size(
                STRING_NOT_DEFINED,
                INT_NOT_DEFINED,
                SIZE_DESCRIPTION_4_1_1_CHANGED,
                valueOf(SIZE_POSITION_4_1_CHANGED)
        );

        Collection<Product> expectedProducts =  getDefaultProducts();
        changeSizeForProduct(expectedProducts, PRODUCT_ID_1, changedProductSizeForRangeCode1Id1);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_3, changedProductSizeForRangeCode1Id1);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_4, changedProductSizeForRangeCode1Id4);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void bulkUpdateChangedSizesWhenValueIsMissing() {
        givenDefaultProducts();

        Size changedSizeForRangeCode1Id1 = size(
                SIZE_INDEX_1_1,
                null,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        null,
                        SIZE_DESCRIPTION_ID_1_1_1
                ));

        Map<SizeLookupKey, Size> changedSizes = new HashMap<>();
        changedSizes.put(new SizeLookupKey(RANGE_CODE_1, SIZE_DESCRIPTION_ID_1_1_1), changedSizeForRangeCode1Id1);

        SizesDelta delta = new SizesDelta(emptyMap(), emptyMap(), changedSizes);

        productRepository.updateProductSecondarySizes(delta);

        Product.Size changedProductSizeForRangeCode1Id1 = ProductFactory.size(
                STRING_NOT_DEFINED,
                INT_NOT_DEFINED,
                null,
                null
        );

        Collection<Product> expectedProducts =  getDefaultProducts();
        changeSizeForProduct(expectedProducts, PRODUCT_ID_1, changedProductSizeForRangeCode1Id1);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_3, changedProductSizeForRangeCode1Id1);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void changedSizeNotSetForAnyProduct() {
        Collection<Product> testProducts = givenDefaultProducts();

        Size sizeForRangeCode2Id1 = size(
                SIZE_INDEX_1_1,
                SIZE_POSITION_1_1_CHANGED,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_1_1_1_CHANGED,
                        SIZE_DESCRIPTION_ID_1_1_1
                ));

        Map<SizeLookupKey, Size> changedSizes = new HashMap<>();
        changedSizes.put(new SizeLookupKey(RANGE_CODE_2, SIZE_DESCRIPTION_ID_1_1_1), sizeForRangeCode2Id1);

        SizesDelta delta = new SizesDelta(emptyMap(), emptyMap(), changedSizes);

        productRepository.updateProductSecondarySizes(delta);

        assertProductsAreSameAs(testProducts);
    }

    @Test
    public void bulkUpdateAddedSizes() {
        givenDefaultProducts();

        Size addedSizeForRangeCode5Id5 = size(
                SIZE_INDEX_5_1,
                SIZE_POSITION_5_1,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_5_1_1,
                        SIZE_DESCRIPTION_ID_5_1_1
                ));

        Size addedSizeForRangeCode7Id7 = size(
                SIZE_INDEX_7_1,
                SIZE_POSITION_7_1,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_7_1_1,
                        SIZE_DESCRIPTION_ID_7_1_1
                ));

        Map<SizeLookupKey, Size> addedSizes = new HashMap<>();
        addedSizes.put(new SizeLookupKey(RANGE_CODE_5, SIZE_DESCRIPTION_ID_5_1_1), addedSizeForRangeCode5Id5);
        addedSizes.put(new SizeLookupKey(RANGE_CODE_7, SIZE_DESCRIPTION_ID_7_1_1), addedSizeForRangeCode7Id7);

        SizesDelta delta = new SizesDelta(addedSizes, emptyMap(), emptyMap());

        productRepository.updateProductSecondarySizes(delta);

        Product.Size addedProductSizeForRangeCode1Id5 = ProductFactory.size(
                STRING_NOT_DEFINED,
                INT_NOT_DEFINED,
                SIZE_DESCRIPTION_5_1_1,
                valueOf(SIZE_POSITION_5_1)
        );

        Product.Size addedProductSizeForRangeCode1Id7 = ProductFactory.size(
                STRING_NOT_DEFINED,
                INT_NOT_DEFINED,
                SIZE_DESCRIPTION_7_1_1,
                valueOf(SIZE_POSITION_7_1)
        );

        Collection<Product> expectedProducts =  getDefaultProducts();
        changeSizeForProduct(expectedProducts, PRODUCT_ID_5, addedProductSizeForRangeCode1Id5);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_6, addedProductSizeForRangeCode1Id5);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_7, addedProductSizeForRangeCode1Id7);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_8, addedProductSizeForRangeCode1Id7);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void bulkUpdateAddedSizesWhenValueIsMissing() {
        givenDefaultProducts();

        Size addedSizeForRangeCode5Id5 = size(
                SIZE_INDEX_5_1,
                null,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        null,
                        SIZE_DESCRIPTION_ID_5_1_1
                ));

        Map<SizeLookupKey, Size> addedSizes = new HashMap<>();
        addedSizes.put(new SizeLookupKey(RANGE_CODE_5, SIZE_DESCRIPTION_ID_5_1_1), addedSizeForRangeCode5Id5);

        SizesDelta delta = new SizesDelta(addedSizes, emptyMap(), emptyMap());

        productRepository.updateProductSecondarySizes(delta);

        Product.Size addedProductSizeForRangeCode1Id5 = ProductFactory.size(
                STRING_NOT_DEFINED,
                INT_NOT_DEFINED,
                null,
                null
        );

        Collection<Product> expectedProducts =  getDefaultProducts();
        changeSizeForProduct(expectedProducts, PRODUCT_ID_5, addedProductSizeForRangeCode1Id5);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_6, addedProductSizeForRangeCode1Id5);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void addedSizeNotSetForAnyProduct() {
        Collection<Product> testProducts = givenDefaultProducts();

        Size sizeForRangeCode2Id1 = size(
                SIZE_INDEX_1_1,
                SIZE_POSITION_1_1_CHANGED,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_1_1_1_CHANGED,
                        SIZE_DESCRIPTION_ID_1_1_1
                ));

        Map<SizeLookupKey, Size> addedSizes = new HashMap<>();
        addedSizes.put(new SizeLookupKey(RANGE_CODE_2, SIZE_DESCRIPTION_ID_1_1_1), sizeForRangeCode2Id1);

        SizesDelta delta = new SizesDelta(addedSizes, emptyMap(), emptyMap());

        productRepository.updateProductSecondarySizes(delta);

        assertProductsAreSameAs(testProducts);
    }

    @Test
    public void bulkUpdateRemovedSizes() {
        givenDefaultProducts();

        Size removedSizeForRangeCode1Id1 = size(
                SIZE_INDEX_1_1,
                SIZE_POSITION_1_1,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_1_1_1,
                        SIZE_DESCRIPTION_ID_1_1_1
                ));

        Size removedSizeForRangeCode4Id4 = size(
                SIZE_INDEX_4_1,
                SIZE_POSITION_4_1,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_4_1_1,
                        SIZE_DESCRIPTION_ID_4_1_1
                ));

        Map<SizeLookupKey, Size> removedSizes = new HashMap<>();
        removedSizes.put(new SizeLookupKey(RANGE_CODE_1, SIZE_DESCRIPTION_ID_1_1_1), removedSizeForRangeCode1Id1);
        removedSizes.put(new SizeLookupKey(RANGE_CODE_4, SIZE_DESCRIPTION_ID_4_1_1), removedSizeForRangeCode4Id4);

        SizesDelta delta = new SizesDelta(emptyMap(), removedSizes, emptyMap());

        productRepository.updateProductSecondarySizes(delta);

        Product.Size removedProductSize = ProductFactory.size(
                STRING_NOT_DEFINED,
                INT_NOT_DEFINED,
                null,
                null
        );

        Collection<Product> expectedProducts =  getDefaultProducts();
        changeSizeForProduct(expectedProducts, PRODUCT_ID_1, removedProductSize);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_3, removedProductSize);
        changeSizeForProduct(expectedProducts, PRODUCT_ID_4, removedProductSize);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void removedSizeNotRemovedFromAnyProduct() {
        Collection<Product> testProducts = givenDefaultProducts();

        Size sizeForRangeCode2Id1 = size(
                SIZE_INDEX_1_1,
                SIZE_POSITION_1_1_CHANGED,
                SizeFactory.sizeDescription(
                        LANG_EN,
                        SIZE_DESCRIPTION_1_1_1_CHANGED,
                        SIZE_DESCRIPTION_ID_1_1_1
                ));

        Map<SizeLookupKey, Size> removedSizes = new HashMap<>();
        removedSizes.put(new SizeLookupKey(RANGE_CODE_2, SIZE_DESCRIPTION_ID_1_1_1), sizeForRangeCode2Id1);

        SizesDelta delta = new SizesDelta(emptyMap(), removedSizes, emptyMap());

        productRepository.updateProductSecondarySizes(delta);

        assertProductsAreSameAs(testProducts);
    }

    private void changeSizeForProduct(Collection<Product> testProducts, String productId, Product.Size newSize) {
        testProducts.stream().filter(p -> p.getProductId().equals(productId)).forEach(p -> p.setSize(newSize));
    }

    private void deleteTestFixtures() {
        productRepository.deleteAll();
    }

    private Product product(String productId, Product.Size size, LegacySize legacySize) {
        Product product = new Product();
        product.setProductId(productId);
        product.setSize(size);
        product.setLegacySize(legacySize);
        return product;
    }

    private Collection<Product> givenDefaultProducts() {
        Collection<Product> testProducts = getDefaultProducts();
        productRepository.saveAll(testProducts);
        assertEquals(testProducts.size(), productRepository.count());
        return testProducts;
    }

    private void assertProductsAreSameAs(final Collection<Product> expectedProducts) {
        Collection<Product> storedProducts = productRepository.findAll();
        assertEquals(expectedProducts, storedProducts);
    }

    private Collection<Product> getDefaultProducts() {
        return asList(
                //Involved in change and remove
                product(
                        PRODUCT_ID_1,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                SIZE_DESCRIPTION_1_1_1,
                                valueOf(SIZE_POSITION_1_1)
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_1,
                                valueOf(SIZE_DESCRIPTION_ID_1_1_1)
                        )
                ),
                //Never changes
                product(
                        PRODUCT_ID_2,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                SIZE_DESCRIPTION_2_1_1,
                                valueOf(SIZE_POSITION_2_1)
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_2,
                                valueOf(SIZE_DESCRIPTION_ID_2_1_1)
                        )
                ),
                //Involved in change and remove
                product(
                        PRODUCT_ID_3,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                SIZE_DESCRIPTION_1_1_1,
                                valueOf(SIZE_POSITION_1_1)
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_1,
                                valueOf(SIZE_DESCRIPTION_ID_1_1_1)
                        )
                ),
                //Involved in change and remove
                product(
                        PRODUCT_ID_4,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                SIZE_DESCRIPTION_4_1_1,
                                valueOf(SIZE_POSITION_4_1)
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_4,
                                valueOf(SIZE_DESCRIPTION_ID_4_1_1)
                        )
                ),
                //Involved in add
                product(
                        PRODUCT_ID_5,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                null,
                                null
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_5,
                                valueOf(SIZE_DESCRIPTION_ID_5_1_1)
                        )
                ),
                //Involved in add
                product(
                        PRODUCT_ID_6,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                null,
                                null
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_5,
                                valueOf(SIZE_DESCRIPTION_ID_5_1_1)
                        )
                ),
                //Involved in add
                product(
                        PRODUCT_ID_7,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                null,
                                null
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_7,
                                valueOf(SIZE_DESCRIPTION_ID_7_1_1)
                        )
                ),
                //Involved in add
                product(
                        PRODUCT_ID_8,
                        ProductFactory.size(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                null,
                                null
                        ),
                        ProductFactory.legacySize(
                                STRING_NOT_DEFINED,
                                INT_NOT_DEFINED,
                                RANGE_CODE_7,
                                valueOf(SIZE_DESCRIPTION_ID_7_1_1)
                        )
                )
        );
    }

}