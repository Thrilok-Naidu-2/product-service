package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.extractor.service.impl.ProductVersionUpdaterService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;

import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithCorrectVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithIncorrectVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoCurrentVersion;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithNoVersion0;
import static com.marksandspencer.extractor.factory.ProductFactory.getProductsWithVersion0Removed;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductVersionUpdaterServiceTest {

	@Mock
	ProductRepository productRepository;

	@InjectMocks
	ProductVersionUpdaterService productVersionUpdaterService;

	@Test
	public void shouldUpdateVersionForFoodProductsWithIncorrectVersion0() {
		when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(getProductsWithIncorrectVersion0());
		when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(Collections.emptyList());
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();

		verify(productRepository, times(1)).save(getProductsWithCorrectVersion0().get(0));
	}

	@Test
	public void shouldUpdateVersionForFoodProductsWithNoVersion0() {
		when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(Collections.emptyList());
		when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(getProductsWithNoVersion0());
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();

		verify(productRepository, times(1)).save(getProductsWithCorrectVersion0().get(0));
	}

	@Test
	public void shouldRemoveVersion0ForFoodProductsIfNoCurrentVersionExists() {
		when(productRepository.findFoodProductsWithIncorrectCurrentVersion(LocalDate.now())).thenReturn(getProductsWithNoCurrentVersion());
		when(productRepository.findFoodProductsWithNoCurrentVersion()).thenReturn(Collections.emptyList());
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();

		verify(productRepository, times(1)).save(getProductsWithVersion0Removed().get(0));
	}
}