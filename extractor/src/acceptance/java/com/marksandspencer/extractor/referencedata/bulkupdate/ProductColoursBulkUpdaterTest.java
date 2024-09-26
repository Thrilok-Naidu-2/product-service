package com.marksandspencer.extractor.referencedata.bulkupdate;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Resource;

import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colour;
import static com.marksandspencer.extractor.domain.persistence.referencedata.ColourFactory.colourDescription;
import static com.marksandspencer.utils.logging.LoggingConstants.STRING_NOT_DEFINED;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyMap;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@TestPropertySource(properties = {"kafka.referenceDataDeltaEvent.enabled=false"})
public class ProductColoursBulkUpdaterTest {

    private static final String LANG_EN = "EN";

    private static final String LANG_FR = "FR";

    private static final String PRODUCT_ID_1 = "productId_1";

    private static final String PRODUCT_ID_2 = "productId_2";

    private static final String PRODUCT_ID_3 = "productId_3";

    private static final String PRODUCT_ID_4 = "productId_4";

    private static final String PRODUCT_ID_5 = "productId_5";

    private static final String PRODUCT_ID_6 = "productId_6";

    private static final String COLOUR_CODE_1 = "colourCode_1";

    private static final String COLOUR_CODE_2 = "colourCode_2";

    private static final String COLOUR_CODE_3 = "colourCode_3";

    private static final String COLOUR_CODE_4 = "colourCode_4";

    private static final String COLOUR_CODE_5 = "colourCode_5";

    private static final String COLOUR_CODE_6 = "colourCode_6";

    private static final String COLOUR_CODE_7 = "colourCode_7";

    private static final String COLOUR_DESCRIPTION_1_1 = "colourDescription_1_1";

    private static final String COLOUR_DESCRIPTION_1_1_CHANGED = "colourDescription_1_1_changed";

    private static final String COLOUR_DESCRIPTION_1_2 = "colourDescription_1_2";

    private static final String COLOUR_DESCRIPTION_1_2_CHANGED = "colourDescription_1_2_changed";

    private static final String COLOUR_DESCRIPTION_2_1 = "colourDescription_2_1";

    private static final String COLOUR_DESCRIPTION_2_2 = "colourDescription_2_2";

    private static final String COLOUR_DESCRIPTION_4_1 = "colourDescription_4_1";

    private static final String COLOUR_DESCRIPTION_4_1_CHANGED = "colourDescription_4_1_changed";

    private static final String COLOUR_DESCRIPTION_4_2 = "colourDescription_4_2";

    private static final String COLOUR_DESCRIPTION_5_1 = "colourDescription_5_1";

    private static final String COLOUR_DESCRIPTION_5_2 = "colourDescription_5_2";

    private static final String COLOUR_DESCRIPTION_6_1 = "colourDescription_6_1";

    private static final String COLOUR_DESCRIPTION_7_1 = "colourDescription_7_1";

    private static final String OFFSET = "50";

    public static final String DUMMY_ID = "dummy_ID";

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

    @AfterEach
    public void tearDown() {
        deleteTestFixtures();
    }

    @Test
    public void bulkUpdateWithNoChange() {
        Collection<Product> testProducts = givenDefaultProducts();

        ColoursDelta delta = new ColoursDelta(emptyMap(), emptyMap(), emptyMap());

        productRepository.updateProductColours(delta);

        assertProductsAreSameAs(testProducts);
    }

    @Test
    public void bulkUpdateChangedColours() {
        givenDefaultProducts();

        Colour changedColourForCode1 = colour(
                COLOUR_CODE_1,
                colourDescription(
                        LANG_FR,
                        COLOUR_DESCRIPTION_1_1_CHANGED,
                        DUMMY_ID
                ),
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_1_2_CHANGED,
                        DUMMY_ID
                )
        );

        Colour changedColourForCode4 = colour(
                COLOUR_CODE_4,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_4_1_CHANGED,
                        DUMMY_ID
                )
        );

        Map<String, Colour> changedColours = new HashMap<>();
        changedColours.put(COLOUR_CODE_1, changedColourForCode1);
        changedColours.put(COLOUR_CODE_4, changedColourForCode4);

        ColoursDelta delta = new ColoursDelta(emptyMap(), emptyMap(), changedColours);

        productRepository.updateProductColours(delta);

        com.marksandspencer.extractor.domain.persistence.Colour changedProductColourForCode1 = ProductFactory.colour(
                COLOUR_CODE_1,
                ProductFactory.colourDescription(
                        COLOUR_DESCRIPTION_1_1_CHANGED,
                        LANG_FR
                ),
                ProductFactory.colourDescription(
                        COLOUR_DESCRIPTION_1_2_CHANGED,
                        LANG_EN
                )
        );

        com.marksandspencer.extractor.domain.persistence.Colour changedProductColourForCode4 = ProductFactory.colour(
                COLOUR_CODE_4,
                ProductFactory.colourDescription(
                        COLOUR_DESCRIPTION_4_1_CHANGED,
                        LANG_EN
                )
        );

        Collection<Product> expectedProducts =  getDefaultProducts();
        updateProductColourForCode(expectedProducts, changedProductColourForCode1);
        updateProductColourForCode(expectedProducts, changedProductColourForCode4);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void changedColourNotSetForAnyProduct() {
        Collection<Product> testProducts = givenDefaultProducts();

        Colour changedColourForCode7 = colour(
                COLOUR_CODE_7,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_7_1,
                        DUMMY_ID
                )
        );

        Map<String, Colour> changedColours = new HashMap<>();
        changedColours.put(COLOUR_CODE_7, changedColourForCode7);

        ColoursDelta delta = new ColoursDelta(emptyMap(), emptyMap(), changedColours);

        productRepository.updateProductColours(delta);

        assertProductsAreSameAs(testProducts);
    }

    @Test
    public void bulkUpdateAddedColours() {
        givenDefaultProducts();

        Colour addedColourForCode5 = colour(
                COLOUR_CODE_5,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_5_1,
                        DUMMY_ID
                ),
                colourDescription(
                        LANG_FR,
                        COLOUR_DESCRIPTION_5_2,
                        DUMMY_ID
                )
        );

        Colour addedColourForCode6 = colour(
                COLOUR_CODE_6,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_6_1,
                        DUMMY_ID
                )
        );

        Map<String, Colour> addedColours = new HashMap<>();
        addedColours.put(COLOUR_CODE_5, addedColourForCode5);
        addedColours.put(COLOUR_CODE_6, addedColourForCode6);

        ColoursDelta delta = new ColoursDelta(addedColours, emptyMap(), emptyMap());

        productRepository.updateProductColours(delta);

        com.marksandspencer.extractor.domain.persistence.Colour changedProductColourForCode5 = ProductFactory.colour(
                COLOUR_CODE_5,
                ProductFactory.colourDescription(
                        COLOUR_DESCRIPTION_5_1,
                        LANG_EN
                ),
                ProductFactory.colourDescription(
                        COLOUR_DESCRIPTION_5_2,
                        LANG_FR
                )
        );

        com.marksandspencer.extractor.domain.persistence.Colour changedProductColourForCode6 = ProductFactory.colour(
                COLOUR_CODE_6,
                ProductFactory.colourDescription(
                        COLOUR_DESCRIPTION_6_1,
                        LANG_EN
                )
        );

        Collection<Product> expectedProducts = getDefaultProducts();
        updateProductColourForCode(expectedProducts, changedProductColourForCode5);
        updateProductColourForCode(expectedProducts, changedProductColourForCode6);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void addedColourNotSetForAnyProduct() {
        Collection<Product> testProducts = givenDefaultProducts();

        Colour addedColourForCode7 = colour(
                COLOUR_CODE_7,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_7_1,
                        DUMMY_ID
                )
        );

        Map<String, Colour> addedColours = new HashMap<>();
        addedColours.put(COLOUR_CODE_7, addedColourForCode7);

        ColoursDelta delta = new ColoursDelta(addedColours, emptyMap(), emptyMap());

        productRepository.updateProductColours(delta);

        assertProductsAreSameAs(testProducts);
    }

    @Test
    public void bulkUpdateRemovedColours() {
        givenDefaultProducts();

        Colour removedColourForCode1 = colour(
                COLOUR_CODE_1,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_1_1,
                        DUMMY_ID
                ),
                colourDescription(
                        LANG_FR,
                        COLOUR_DESCRIPTION_1_2,
                        DUMMY_ID
                )
        );

        Colour removedColourForCode4 = colour(
                COLOUR_CODE_4,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_4_1,
                        DUMMY_ID
                )
        );

        Map<String, Colour> removedColours = new HashMap<>();
        removedColours.put(COLOUR_CODE_1, removedColourForCode1);
        removedColours.put(COLOUR_CODE_4, removedColourForCode4);

        ColoursDelta delta = new ColoursDelta(emptyMap(), removedColours, emptyMap());

        productRepository.updateProductColours(delta);

        com.marksandspencer.extractor.domain.persistence.Colour changedProductColourForCode1 = ProductFactory.colour(
                COLOUR_CODE_1,
                ProductFactory.colourDescription(
                        STRING_NOT_DEFINED,
                        LANG_EN
                )
        );

        com.marksandspencer.extractor.domain.persistence.Colour changedProductColourForCode4 = ProductFactory.colour(
                COLOUR_CODE_4,
                ProductFactory.colourDescription(
                        STRING_NOT_DEFINED,
                        LANG_EN
                )
        );

        Collection<Product> expectedProducts = getDefaultProducts();
        updateProductColourForCode(expectedProducts, changedProductColourForCode1);
        updateProductColourForCode(expectedProducts, changedProductColourForCode4);

        assertProductsAreSameAs(expectedProducts);
    }

    @Test
    public void removedColourNotRemovedFromAnyProduct() {
        Collection<Product> testProducts = givenDefaultProducts();

        Colour removedColourForCode7 = colour(
                COLOUR_CODE_7,
                colourDescription(
                        LANG_EN,
                        COLOUR_DESCRIPTION_7_1,
                        DUMMY_ID
                )
        );

        Map<String, Colour> removedColours = new HashMap<>();
        removedColours.put(COLOUR_CODE_7, removedColourForCode7);

        ColoursDelta delta = new ColoursDelta(emptyMap(), removedColours, emptyMap());

        productRepository.updateProductColours(delta);

        assertProductsAreSameAs(testProducts);
    }

    private void updateProductColourForCode(final Collection<Product> testProducts, final com.marksandspencer.extractor.domain.persistence.Colour changedProductColour) {
        testProducts.forEach(product ->
                product.getColours()
                        .stream()
                        .filter(colour -> colour.getCode().equals(changedProductColour.getCode()))
                        .forEach(colour -> colour.setDescriptions(changedProductColour.getDescriptions())));
    }

    private void assertProductsAreSameAs(final Collection<Product> expectedProducts) {
        Collection<Product> storedProducts = productRepository.findAll();
        assertEquals(expectedProducts, storedProducts);
    }

    private Collection<Product> givenDefaultProducts() {
        Collection<Product> testProducts = getDefaultProducts();
        productRepository.saveAll(testProducts);
        assertEquals(testProducts.size(), productRepository.count());
        return testProducts;
    }

    private void deleteTestFixtures() {
        productRepository.deleteAll();
    }

    private Product product(String productId, com.marksandspencer.extractor.domain.persistence.Colour... colours) {
        Product product = new Product();
        product.setProductId(productId);
        product.setColours(asList(colours));
        product.setOffset(OFFSET);
        return product;
    }

    private Collection<Product> getDefaultProducts() {
        return asList(
                //Involved in change and remove
                product(
                        PRODUCT_ID_1,
                        ProductFactory.colour(
                                COLOUR_CODE_1,
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_1_1,
                                        LANG_EN
                                ),
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_1_2,
                                        LANG_FR
                                )
                        )
                ),
                //Never changes
                product(
                        PRODUCT_ID_2,
                        ProductFactory.colour(
                                COLOUR_CODE_2,
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_2_1,
                                        LANG_EN
                                ),
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_2_2,
                                        LANG_FR
                                )
                        )
                ),
                //Involved in change and remove
                product(
                        PRODUCT_ID_3,
                        ProductFactory.colour(
                                COLOUR_CODE_1,
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_1_1,
                                        LANG_EN
                                ),
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_1_2,
                                        LANG_FR
                                )
                        )
                ),
                //Involved in change and remove
                product(
                        PRODUCT_ID_4,
                        ProductFactory.colour(
                                COLOUR_CODE_4,
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_4_1,
                                        LANG_EN
                                ),
                                ProductFactory.colourDescription(
                                        COLOUR_DESCRIPTION_4_2,
                                        LANG_FR
                                )
                        )
                ),
                //Involved in add
                product(
                        PRODUCT_ID_5,
                        ProductFactory.colour(
                                COLOUR_CODE_5,
                                ProductFactory.colourDescription(
                                        STRING_NOT_DEFINED,
                                        LANG_EN
                                )
                        )
                ),
                //Involved in add
                product(
                        PRODUCT_ID_6,
                        ProductFactory.colour(
                                COLOUR_CODE_6
                        )
                )
        );
    }

}