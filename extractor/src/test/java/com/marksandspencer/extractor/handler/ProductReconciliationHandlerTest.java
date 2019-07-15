package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.factory.ProductReconciliationFactory;
import com.marksandspencer.extractor.repository.ProductReconciliationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductReconciliationHandlerTest {

	@InjectMocks
	private ProductReconcilationHandler productReconcilationHandler;

	@Mock
	private ProductReconciliationRepository productReconciliationRepository;

	@BeforeEach
	public void init() {
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void testIfNewReconciliationDataIsAddedWhenExistingReconciledDataIsEmpty() {
		when(productReconciliationRepository.findByProductId(ProductReconciliationFactory.getProduct_01().getProductId())).thenReturn(null);
		productReconcilationHandler.createReconciliationData(ProductReconciliationFactory.getProduct_01());
		verify(productReconciliationRepository, times(1)).save(ProductReconciliationFactory.getReconciledProduct_01());
	}

	@Test
	public void testIfNewIdocIsAddedToExistingReconciledDataForAProduct() {
		when(productReconciliationRepository.findByProductId(ProductReconciliationFactory.getProduct_01().getProductId())).thenReturn(ProductReconciliationFactory.getReconciledProduct_01());
		productReconcilationHandler.createReconciliationData(ProductReconciliationFactory.getProduct_01_updated());
		verify(productReconciliationRepository, times(1)).save(ProductReconciliationFactory.getReconciledProduct_01_updated());
	}

	@Test
	public void testIfIdocIsSavedForProductWithStatus08() {
		when(productReconciliationRepository.findByProductId(ProductReconciliationFactory.getDeletedProducts().get(0).getProductId())).thenReturn(null);
		productReconcilationHandler.createReconciliationData(ProductReconciliationFactory.getDeletedProducts().get(0));
		verify(productReconciliationRepository, times(1)).save(ProductReconciliationFactory.getReconciledDataForDeletedProduct().get(0));
	}

	@Test
	public void testIfTimeStampIsUpdatedForSameIdoc() {
		when(productReconciliationRepository.findByProductId(ProductReconciliationFactory.getProduct_01().getProductId())).thenReturn(ProductReconciliationFactory.getReconciledProduct_01());
		productReconcilationHandler.createReconciliationData(ProductReconciliationFactory.getProduct_01_TimeStampUpdated());
		verify(productReconciliationRepository, times(1)).save(ProductReconciliationFactory.getReconciledProduct_01_TimeStampUpdated());

	}

	@Test
	public void testIfReconciliationDataAddedForProductsWithRemovedUpc() {
		when(productReconciliationRepository.findByProductId(ProductReconciliationFactory.getProduct_01_UpcRemoved().getProductId())).thenReturn(null);
		productReconcilationHandler.createReconciliationData(ProductReconciliationFactory.getProduct_01_UpcRemoved());
		verify(productReconciliationRepository, times(1)).save(ProductReconciliationFactory.getReconciledProduct_01());
	}
}
