package com.marksandspencer.extractor.service;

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
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithVersion0Removed;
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
	public void shouldUpdateVersionForExpiredVersion0() throws CloneNotSupportedException {
		when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(getProductsWithExpiredVersion0());
		when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(Collections.emptyList());
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();

		verify(productVersionUpdater, times(1)).update(getProductsWithCorrectVersion0().get(0));
	}

	@Test
	public void shouldUpdateVersionForNoVersion0() throws CloneNotSupportedException {
		when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(Collections.emptyList());
		when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(getProductsWithNoVersion0());
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();

		verify(productVersionUpdater, times(1)).update(getProductsWithCorrectVersion0().get(0));
	}

	@Test
	public void shouldRemoveVersion0IfNoCurrentVersionExists() {
		when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(getProductsWithNoCurrentVersion());
		when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(Collections.emptyList());
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();

		verify(productVersionUpdater, times(1)).update(getProductsWithVersion0Removed().get(0));
	}
}