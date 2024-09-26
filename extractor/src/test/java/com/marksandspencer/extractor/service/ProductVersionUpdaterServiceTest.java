package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.repository.ProductVersionUpdater;
import com.marksandspencer.extractor.service.impl.ProductVersionUpdaterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;

import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithCorrectVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithExpiredVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoCurrentVersion;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoVersion0Weights;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithVersion0WeightsRemoved;
import static java.util.Arrays.asList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductVersionUpdaterServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductVersionUpdater productVersionUpdater;

    @InjectMocks
    private ProductVersionUpdaterService productVersionUpdaterService;

    @Test
    public void shouldUpdateVersionForExpiredVersion0() {
        when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(getProductsWithExpiredVersion0());
        when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(Collections.emptyList());
        productVersionUpdaterService.updateCurrentVersionForFoodProducts();

        verify(productVersionUpdater, times(1)).update(getProductsWithCorrectVersion0().get(0));
    }

    @Test
    public void shouldUpdateVersionForNoVersion0Weights() {
        when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(Collections.emptyList());
        when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(getProductsWithNoVersion0Weights());
        productVersionUpdaterService.updateCurrentVersionForFoodProducts();

        verify(productVersionUpdater, times(1)).update(getProductsWithCorrectVersion0().get(0));
    }

    @Test
    public void shouldRemoveVersion0WeightsIfNoCurrentVersionExists() {
        when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(getProductsWithNoCurrentVersion());
        when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(Collections.emptyList());
        productVersionUpdaterService.updateCurrentVersionForFoodProducts();

        verify(productVersionUpdater, times(1)).update(getProductsWithVersion0WeightsRemoved().get(0));
    }

    @Test
    public void shouldNotAddVersion0WeightsIfNoCurrentVersionExists() {
        when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(getProductsWithVersion0WeightsRemoved());
        when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(Collections.emptyList());
        productVersionUpdaterService.updateCurrentVersionForFoodProducts();

        verify(productVersionUpdater, times(1)).update(getProductsWithVersion0WeightsRemoved().get(0));
    }

    @Test
    public void shouldHandleMixedTypes() {

        String id1 = "ID1";
        String id2 = "ID2";

        String parentId1 = "PID1";
        final String parentId2 = "PID2";

        Product productWithExpiredVersion0 = getProductsWithExpiredVersion0().get(0);
        productWithExpiredVersion0.setProductId(id1);
        productWithExpiredVersion0.setParentProductId(parentId1);

        Product productWithNoVersion0 = getProductsWithNoVersion0Weights().get(0);
        productWithNoVersion0.setProductId(id2);
        productWithNoVersion0.setParentProductId(parentId2);

        when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(asList(productWithExpiredVersion0));
        when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(asList(productWithNoVersion0));
        productVersionUpdaterService.updateCurrentVersionForFoodProducts();

        Product expectedUpdatedProductForExpiredVersion0 = getProductsWithCorrectVersion0().get(0);
        expectedUpdatedProductForExpiredVersion0.setProductId(id1);
        expectedUpdatedProductForExpiredVersion0.setParentProductId(parentId1);

        Product expectedUpdatedProductForMissingVersion0 = getProductsWithCorrectVersion0().get(0);
        expectedUpdatedProductForMissingVersion0.setProductId(id2);
        expectedUpdatedProductForMissingVersion0.setParentProductId(parentId2);

        verify(productVersionUpdater, times(1)).update(expectedUpdatedProductForExpiredVersion0);
        verify(productVersionUpdater, times(1)).update(expectedUpdatedProductForMissingVersion0);
    }

}