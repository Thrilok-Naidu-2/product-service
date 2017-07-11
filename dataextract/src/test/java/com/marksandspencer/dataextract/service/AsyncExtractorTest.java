package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.IOException;
import java.util.List;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static java.util.Arrays.asList;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@Ignore //TODO update
public class AsyncExtractorTest {

    private static final String JSON_FILE_PATH = "jsonFilePath";

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CloudBlobService cloudBlobService;

    @Mock
    private ExtractUtility extractUtility;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @InjectMocks
    private AsyncExtractor asyncExtractor;

    private List<Product> products;

    @Before
    public void setup() {
        products = asList(ProductFactory.getDefaultProduct());
    }

    @Test
    public void startDataExtract() throws IOException {
        when(productRepository.findAll()).thenReturn(products);
        when(extractUtility.createJsonFile(products)).thenReturn(JSON_FILE_PATH);

        asyncExtractor.startDataExtractAsync();

        final InOrder inOrder = inOrder(cloudBlobService, statusHelper);

        inOrder.verify(cloudBlobService, times(1)).uploadDataExtract(JSON_FILE_PATH);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingData() throws IOException {
        when(productRepository.findAll()).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            asyncExtractor.startDataExtractAsync();
            Assert.fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(cloudBlobService, never()).uploadDataExtract(anyString());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

}