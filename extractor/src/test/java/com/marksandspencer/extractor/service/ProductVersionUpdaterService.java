package com.marksandspencer.extractor.service;

import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ProductVersionUpdaterService {

	@Mock
	ProductRepository productRepository;

	@InjectMocks
	ProductVersionUpdaterService productVersionUpdaterService;



}
