package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ProductAlreadyExistsException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.ProductServiceImpl;
import com.microsoft.azure.documentdb.DocumentClientException;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductServiceTest {

	private static final String PRODUCT_ID = "1234";

	private static final String PRODUCT_ID_2 = "5678";

	private static final String HIERARCHY_LEVEL_8_1 = "G8-T0441V";

	private static final String HIERARCHY_LEVEL_8_2 = "G8-T1440V";

	private static final String PRODUCT_TYPE = "General";

    private static final String PRODUCT_DESCRIPTION = "Flared trousers";

    private static final String ACTIVE = "Active";

    private static final String BARCODE = "999999";

    private static final String BARCODE_2 = "999999";

    private static final String STROKE = "100";

	private static final String STROKE_2 = "2245";

    private static final String COLOUR_CODE = "Y0";

	private static final String PRODUCT_ID_REGEX = "dummyRegex1";

	private static final String PRODUCT_DESCRIPTION_REGEX = "dummyRegex2";

	private static final String BARCODE_REGEX = "dummyRegex3";

	private static final String STROKE_REGEX = "dummyRegex4";

	private static final String COLOUR_CODE_REGEX = "dummyRegex5";

	private static final String PRODUCT_CATEGORY = "Casual Wear";

	private static final String ATTRIBUTE_STROKE = "strokeNumber";

	private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

	private static final String ATTRIBUTE_HIERARCHY_LEVEL_8 = "hierarchyLevel8";

	private static final String ATTRIBUTE_REPLENISHMENT_METHOD = "outletProduct";

	private static final String ATTRIBUTE_COLOUR_CODE = "colourCode";

	private static final int PAGE_NO = 0;

	private static final int PAGE_SIZE = 2;

	private static final long PAGE_TOTAL_ELEMENTS = 2L;

	private static final String PARAMETER_GROUPING = "grouping";

	private static final String PARAMETER_GROUPING_TOP = "topGrouping";

	private static final String PARAMETER_GROUPING_NESTED = "nestedGrouping";

	private static final String PARAMETER_SEARCH_ATTRIBUTE = "searchAttribute";

	private static final String PARAMETER_SEARCH_VALUES = "searchValues";

	private static final String PARAMETER_FILTER_ATTRIBUTE = "filterAttribute";

	private static final String PARAMETER_FILTER_VALUE = "filterValue";

	private static final String REGEX_ALL_CHAR = ".*";

	private final PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

	private final Page<Product> defaultPageProductsList = new PageImpl<>(ProductFactory.getPageProductsList().getContent(), defaultPageRequest, PAGE_TOTAL_ELEMENTS);

	private final List<String> productIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

	private final List<String> hierarchyLevel8Values = Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2);

	private final List<String> strokeNumbers = Arrays.asList(STROKE, STROKE_2);

	private final List<String> barcodes =  Arrays.asList(BARCODE, BARCODE_2);

	private final Product defaultProduct = ProductFactory.getProduct();

	private final ProductRepository productRepository = mock(ProductRepository.class);

	private final HashMap<String, Object> parameters = new HashMap<>();

	private final HashMap<String, Object> expected = new HashMap<>();

	private ProductService productService;

	@Before
	public void setup() {
		productService = new ProductServiceImpl(productRepository);
	}

	@Test
	public void shouldGetProductListing() {
		final Page<Product> pageProduct = new PageImpl<>(Collections.singletonList(defaultProduct));
		when(productRepository.findAll(defaultPageRequest)).thenReturn(pageProduct);

		final Page<ProductListing> listing = productService.getProductsListings(defaultPageRequest);

		assertThat(listing.getContent().size(), is(1));
		assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
		assertThat(listing.getContent().get(0).getProductType(), is(PRODUCT_TYPE));
		assertThat(listing.getContent().get(0).getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
	}

	@Test
	public void shouldGetProductByProductId() {
		when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

		final Product product = productService.getProductByProductId(PRODUCT_ID);

		assertNotNull(product);
        assertThat(product.getProductId(), is(PRODUCT_ID));
        assertThat(product.getProductType(), is(PRODUCT_TYPE));
        assertThat(product.getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(product.getProductCategory(), is(PRODUCT_CATEGORY));
    }

	@Test
	public void shouldThrowNoProductFoundException() {
		final String id = ProductFactory.getProduct().getProductId();
		when(productRepository.findByProductId(id)).thenReturn(null);

		try {
			productService.getProductByProductId(id);
			fail("Expected an exception to be thrown as the product does not exist" );
		} catch (NoProductFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Product with id " + id + " could not be found."));
		}
	}

	@Test
	public void shouldAddProductToRepository() {
        when(productRepository.save(ProductFactory.getProduct())).thenReturn(defaultProduct);

        final Product product = productService.addProduct(ProductFactory.getProduct());

        assertNotNull(product);
        assertThat(product.getProductId(), is(PRODUCT_ID));
        assertThat(product.getProductType(), is(PRODUCT_TYPE));
        assertThat(product.getProductDescriptions().get(0).getTextDesc(), is(PRODUCT_DESCRIPTION));
        assertThat(product.getProductCategory(), is("Casual Wear"));
	}

	@Test
	public void shouldUpdateProduct() {
        final Product product = ProductFactory.getProduct();
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(product);

        productService.updateProduct(product);
		verify(productRepository, times(1)).save(product);
    }

	@Test
	public void shouldDeleteProductByProductId() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        productService.deleteByProductId(PRODUCT_ID);

        verify(productRepository, atLeastOnce()).delete(PRODUCT_ID);
	}

	@Test
	public void shouldCheckIfProductExistsByProductId_IsTrue() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultProduct);

        final boolean exists = productService.existsByProductId(PRODUCT_ID);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfProductExistsByProductId_IsFalse() {
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(null);

        final boolean exists = productService.existsByProductId(PRODUCT_ID);

        assertThat(exists, is(false));
    }

	@Test
	public void shouldGetProductByBarcodeAndStatus() {
		when(productRepository.findProductByBarcodeAndStatus(BARCODE, ACTIVE)).thenReturn(defaultProduct);

		productService.getProductByBarcodeAndStatus(BARCODE, ACTIVE);
        verify(productRepository, times(1)).findProductByBarcodeAndStatus(BARCODE, ACTIVE);
	}

	@Test
	public void shouldGetProductByBarcode() {
		when(productRepository.findProductByBarcode(BARCODE)).thenReturn(defaultProduct);

		productService.getProductByBarcodeAndStatus(BARCODE, null);
		verify(productRepository, times(1)).findProductByBarcode(BARCODE);
	}

	@Test
	public void shouldThrowProductAlreadyExistsException() {
		final Product product = new Product();
		product.setProductId(PRODUCT_ID);
		when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(product);
		try {
			productService.addProduct(product);
			fail("Expected an exception to be thrown as the service already exists" );
		} catch (ProductAlreadyExistsException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("The given product already exists"));
		}

	}

	@Test
	public void shouldThrowProductNotFoundException() {
		final Product product = new Product();
		product.setProductId(PRODUCT_ID);
		when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(null);
		try {
			productService.updateProduct(product);
			fail("Expected an exception to be thrown as unable to find the service" );
		} catch (NoProductFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Unable to find the given Product:1234"));
		}
	}

	@Test
	public void shouldThrowNoProductFoundExceptionForBarcodeAndStatus() {
		final Product product = ProductFactory.getProduct();
		final String barcode = product.getBarcodes().getUpc();
		final String status = product.getStatus();
		when(productRepository.findProductByBarcodeAndStatus(barcode, status)).thenReturn(null);
		try {
			productService.getProductByBarcodeAndStatus(barcode, status);
			fail("Expected an exception to be thrown as the product does not exist" );
		} catch (NoProductFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Product with barcode " + barcode + " and status " + status + " could not be found."));
		}
	}

	@Test
	public void shouldThrowNoProductFoundExceptionForBarcode() {
		final Product product = ProductFactory.getProduct();
		final String barcode = product.getBarcodes().getUpc();
		when(productRepository.findProductByBarcode(barcode)).thenReturn(null);
		try {
			productService.getProductByBarcodeAndStatus(barcode, null);
			fail("Expected an exception to be thrown as the product does not exist" );
		} catch (NoProductFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Product with barcode " + barcode + " could not be found."));
		}
	}

	@Test
	public void shouldGetProductListingForParameterValuesRegex() {
		when(productRepository.findByParamsMatchRegex(PRODUCT_ID_REGEX, PRODUCT_DESCRIPTION_REGEX, BARCODE_REGEX, STROKE_REGEX, COLOUR_CODE_REGEX, defaultPageRequest)).thenReturn(defaultPageProductsList);

		final Page<ProductListing> listing = productService.searchProductsByParamValueRegex(PRODUCT_ID_REGEX, PRODUCT_DESCRIPTION_REGEX, BARCODE_REGEX, STROKE_REGEX, COLOUR_CODE_REGEX, defaultPageRequest);

		assertPagedListingSimilarToPagedList(listing, defaultPageProductsList);
	}

	@Test
	public void shouldReplaceNullParamValuesWithRegexAllCharStringWhenSearchProductsByParamValueRegex() {
		when(productRepository.findByParamsMatchRegex(REGEX_ALL_CHAR, REGEX_ALL_CHAR, REGEX_ALL_CHAR, REGEX_ALL_CHAR, REGEX_ALL_CHAR, defaultPageRequest)).thenReturn(defaultPageProductsList);

		final Page<ProductListing> listing = productService.searchProductsByParamValueRegex(null, null, null, null, null, defaultPageRequest);

		assertPagedListingSimilarToPagedList(listing, defaultPageProductsList);
	}

	@Test
	public void shouldGetProductByProductIdList() {
		when(productRepository.findByAttributeIn("productId", productIds)).thenReturn(ProductFactory.getProductsList());

		final List<Product> listing = productService.getProductByAttribute("productId", productIds);

		assertTrue(listing.size() == 2);
	}

	@Test
	public void shouldGetProductByItemIdList() {
		when(productRepository.findByAttributeIn(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values)).thenReturn(defaultPageProductsList);

		final Page<ProductListing> listing = productService.getProductListingByAttribute(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values);

		assertPagedListingSimilarToPagedList(listing, defaultPageProductsList);
	}


	@Test
	public void shouldGetProductByItemIdListAndStroke() {
		when(productRepository.findByFilteredAttributeIn(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values, ATTRIBUTE_STROKE, STROKE)).thenReturn(defaultPageProductsList);

		final Page<ProductListing> listing = productService.getProductListingByAttributeWithOptionalFilter(defaultPageRequest, ATTRIBUTE_HIERARCHY_LEVEL_8, hierarchyLevel8Values, ATTRIBUTE_STROKE, STROKE, ATTRIBUTE_REPLENISHMENT_METHOD, "");

		assertPagedListingSimilarToPagedList(listing, defaultPageProductsList);
	}

	@Test
	public void shouldGetProductsByBarcodeList() {
		when(productRepository.findByBarcodeIn(barcodes)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", "", "");

		verify(productRepository, times(1)).findByBarcodeIn(anyList());
		assertTrue(products.size() == 2);
	}

	@Test
	public void shouldGetProductsByBarcodeListAndStroke() {
		when(productRepository.findByBarcodeInAndStrokeNumber(barcodes, STROKE)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, "", "");

		verify(productRepository, times(1)).findByBarcodeInAndStrokeNumber(anyList(), anyString());
		assertTrue(products.size() == 2);
	}

	@Test
	public void shouldGetProductsByBarcodeListAndColourCode() {
		when(productRepository.findByBarcodeInAndColourCode(barcodes, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, "", COLOUR_CODE, "");

		verify(productRepository, times(1)).findByBarcodeInAndColourCode(anyList(), anyString());
		assertTrue(products.size() == 2);
	}

	@Test
	public void shouldGetProductsByBarcodeListAndStrokeAndColourCode() {
		when(productRepository.findByBarcodeInAndStrokeNumberAndColourCode(barcodes, STROKE, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByBarcodesFilterStrokeColourCodeAndReplenishmentMethod(barcodes, STROKE, COLOUR_CODE, "");

		verify(productRepository, times(1)).findByBarcodeInAndStrokeNumberAndColourCode(anyList(), anyString(), anyString());
		assertTrue(products.size() == 2);
	}

	@Test
	public void shouldGetGroupsGroupedByStrokeNumberForPostedHierarchyLevel8ValuesForJson() throws DocumentClientException {
		withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE);
		withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_HIERARCHY_LEVEL_8);
		withParameter(PARAMETER_SEARCH_VALUES, hierarchyLevel8Values);
		withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_STROKE);
		withParameter(PARAMETER_FILTER_VALUE, "");

		expect(PARAMETER_GROUPING, ATTRIBUTE_STROKE);

		assertGroupsByGroupingWithOptionalFilterMatchGroups();
	}

	@Test
	public void shouldGetGroupsGroupedByParentProductIdFilteredByStrokeNumberForPostedHierarchyLevel8ValuesForJson() throws DocumentClientException {
		withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
		withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_HIERARCHY_LEVEL_8);
		withParameter(PARAMETER_SEARCH_VALUES, hierarchyLevel8Values);
		withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_STROKE);
		withParameter(PARAMETER_FILTER_VALUE, STROKE);

		expect(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);

		assertGroupsByGroupingWithOptionalFilterMatchGroups();
	}

	@Test
	public void shouldGetGroupsGroupedByParentProductIdFilteredByColourCodeForPostedStrokeNumbersForJson() throws DocumentClientException {
		withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
		withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_STROKE);
		withParameter(PARAMETER_SEARCH_VALUES, strokeNumbers);
		withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_COLOUR_CODE);
		withParameter(PARAMETER_FILTER_VALUE, COLOUR_CODE);

		expect(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);

		assertGroupsByGroupingWithOptionalFilterMatchGroups();
	}

	@Test
	public void shouldGetGroupsGroupedByColourCodeAndStrokeNumberFilteredByStrokeNumberForPostedHierarchyLevel8ValuesForJson() throws DocumentClientException {
		withParameter(PARAMETER_GROUPING_TOP, ATTRIBUTE_STROKE);
		withParameter(PARAMETER_GROUPING_NESTED, ATTRIBUTE_COLOUR_CODE);
		withParameter(PARAMETER_SEARCH_ATTRIBUTE, ATTRIBUTE_HIERARCHY_LEVEL_8);
		withParameter(PARAMETER_SEARCH_VALUES, hierarchyLevel8Values);
		withParameter(PARAMETER_FILTER_ATTRIBUTE, ATTRIBUTE_STROKE);
		withParameter(PARAMETER_FILTER_VALUE, STROKE);

		expect(PARAMETER_GROUPING_NESTED, ATTRIBUTE_COLOUR_CODE);

		assertNestedGroupsByGroupingsWithOptionalFilterMatchGroups();
	}

	private void withParameter(final String name, final Object value) {
		parameters.put(name, value);
	}

	private void expect(final String name, final Object value) {
		expected.put(name, value);
	}

	private void assertGroupsMatchesListOfGroups(final GroupList actualGroups, final List<Group> expectedGroups) {
		final List<Group> actualGroupList = actualGroups.getGroups();
		final int actualGroupsSize = actualGroupList.size();
		assertThat(actualGroupsSize, is(expectedGroups.size()));
		for (int i = 0; i < actualGroupsSize; i++) {
			assertThat(actualGroupList.get(i), is(expectedGroups.get(i)));
		}
	}

	@Test
	public void shouldGetProductsByProductIdList() {
		when(productRepository.findByProductIdIn(productIds)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, "", "", "");

		verify(productRepository, times(1)).findByProductIdIn(anyList());
		assertTrue(products.size() == 2);
	}

	@Test
	public void shouldGetProductsByProductIdListAndStroke() {
		when(productRepository.findByProductIdInAndStrokeNumber(productIds, STROKE)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, STROKE, "", "");

		verify(productRepository, times(1)).findByProductIdInAndStrokeNumber(anyList(), anyString());
		assertTrue(products.size() == 2);
	}

	@Test
	public void shouldGetProductsByProductIdListAndColourCode() {
		when(productRepository.findByProductIdInAndColourCode(productIds, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, "", COLOUR_CODE, "");

		verify(productRepository, times(1)).findByProductIdInAndColourCode(anyList(), anyString());
		assertTrue(products.size() == 2);
	}

	@Test
	public void shouldGetProductsByProductIdListAndStrokeAndColourCode() {
		when(productRepository.findByProductIdInAndStrokeNumberAndColourCode(productIds, STROKE, COLOUR_CODE)).thenReturn(ProductFactory.getProductsList());
		final List<Product> products = productService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, STROKE, COLOUR_CODE, "");

		verify(productRepository, times(1)).findByProductIdInAndStrokeNumberAndColourCode(anyList(), anyString(), anyString());
		assertTrue(products.size() == 2);
	}

	private void assertGroupsByGroupingWithOptionalFilterMatchGroups() throws DocumentClientException {
		final String grouping = (String) parameters.get(PARAMETER_GROUPING);
		final String searchAttribute = (String) parameters.get(PARAMETER_SEARCH_ATTRIBUTE);
		final List<String> searchValues = (List<String>) parameters.get(PARAMETER_SEARCH_VALUES);
		final String filterAttribute = (String) parameters.get(PARAMETER_FILTER_ATTRIBUTE);
		final String filterValue = (String) parameters.get(PARAMETER_FILTER_VALUE);

		final List<Group> groups = ProductFactory.getGroups();
		when(productRepository.findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(grouping, searchAttribute, searchValues, filterAttribute, filterValue))
				.thenReturn(groups);

		final GroupList groupList = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(grouping, searchAttribute, searchValues, filterAttribute, filterValue);

		verify(productRepository, times(1)).findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(anyString(), anyString(), anyList(), anyString(), anyString());
		assertThat(groupList.getGroupName(), is(expected.get(PARAMETER_GROUPING)));
		assertGroupsMatchesListOfGroups(groupList, groups);
	}

	private void assertNestedGroupsByGroupingsWithOptionalFilterMatchGroups() throws DocumentClientException {
		final String topGrouping = (String) parameters.get(PARAMETER_GROUPING_TOP);
		final String nestedGrouping = (String) parameters.get(PARAMETER_GROUPING_NESTED);
		final String searchAttribute = (String) parameters.get(PARAMETER_SEARCH_ATTRIBUTE);
		final List<String> searchValues = (List<String>) parameters.get(PARAMETER_SEARCH_VALUES);
		final String filterAttribute = (String) parameters.get(PARAMETER_FILTER_ATTRIBUTE);
		final String filterValue = (String) parameters.get(PARAMETER_FILTER_VALUE);

		final List<Group> nestedGroups = ProductFactory.getNestedGroups();
		when(productRepository.findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(topGrouping, nestedGrouping, searchAttribute, searchValues, filterAttribute, filterValue))
				.thenReturn(nestedGroups);

		final GroupList groupList = productService.getGroupsByGroupingWithAttributeWithOptionalFilter(nestedGrouping, searchAttribute, searchValues, filterAttribute, filterValue);

		verify(productRepository, times(1)).findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(anyString(), anyString(), anyString(), anyList(), anyString(), anyString());
		assertThat(groupList.getGroupName(), is(expected.get(PARAMETER_GROUPING_NESTED)));
		assertGroupsMatchesListOfGroups(groupList, nestedGroups);
	}

	private void assertPagedListingSimilarToPagedList(final Page<ProductListing> pagedListing, final Page<Product> pagedProductsList) {
		assertThat(pagedListing.getNumber(), is(pagedProductsList.getNumber()));
		assertThat(pagedListing.getSize(), is(pagedProductsList.getSize()));
		assertThat(pagedListing.getTotalElements(), is(pagedProductsList.getTotalElements()));

		assertThat(pagedListing.getContent().size(), is(pagedProductsList.getContent().size()));

		final int size = pagedListing.getContent().size();
		for (int i = 0; i  < size; i++) {
			assertThat(pagedListing.getContent().get(i).getProductId(), is(pagedProductsList.getContent().get(i).getProductId()));
			assertThat(pagedListing.getContent().get(i).getProductType(), is(pagedProductsList.getContent().get(i).getProductType()));
			assertThat(pagedListing.getContent().get(i).getProductDescriptions(), is(pagedProductsList.getContent().get(i).getProductDescriptions()));
			assertThat(pagedListing.getContent().get(i).getBarcodes(), is(pagedProductsList.getContent().get(i).getBarcodes()));
			assertThat(pagedListing.getContent().get(i).getStrokeNumber(), is(pagedProductsList.getContent().get(i).getStrokeNumber()));
			assertThat(pagedListing.getContent().get(i).getColourCode(), is(pagedProductsList.getContent().get(i).getColourCode()));
		}
	}

}
