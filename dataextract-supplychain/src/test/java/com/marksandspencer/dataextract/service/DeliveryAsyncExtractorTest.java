package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductWithDeliveryData;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.ProductRepository;
import com.marksandspencer.dataextract.repository.SupplyChainRepository;
import com.marksandspencer.dataextract.testutils.DeliveryFactory;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.IOException;
import java.util.List;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static java.util.Arrays.asList;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DeliveryAsyncExtractorTest {

    private static final String JSON_FILE_PATH = "jsonFilePath";

    @Mock
    private SupplyChainRepository supplyChainRepository;

    @Mock
    private BlobManager blobManagerJson;

    @Mock
    private BlobManager blobManagerZipped;

    @Mock
    private ExtractUtility extractUtility;

    @Mock
    private DataExtractStatusHelper statusHelper;

    private DeliveryAsyncExtractorData asyncExtractor;

    private List<ProductWithDeliveryData> ProductWithDeliveryData;

    private static final int WAITING_TIME_MS = 300000; //5 MIN

    private static final int SLEEPING_TIME_MS = 5000; // 5 Seconds

    @Before
    public void setup() {
        ProductWithDeliveryData = asList(DeliveryFactory.getProductWithDeliveryData());
        asyncExtractor = new DeliveryAsyncExtractorData(supplyChainRepository, blobManagerJson, blobManagerZipped, extractUtility, statusHelper);
    }

    @Test
    public void startDataExtract() throws IOException, InterruptedException {
        when(supplyChainRepository.findByDeliveryDataNotNull()).thenReturn(ProductWithDeliveryData);
        when(extractUtility.createDeliveryJsonFile(ProductWithDeliveryData)).thenReturn(JSON_FILE_PATH);

        asyncExtractor.startDataExtractAsync();

        final InOrder inOrder = inOrder(blobManagerJson, statusHelper);

        inOrder.verify(blobManagerJson, times(1)).uploadFileAndWaitForCompletion(JSON_FILE_PATH , WAITING_TIME_MS , SLEEPING_TIME_MS);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED, Constant.EXTRACT_NAME_DELIVERY_DATA);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingData() throws IOException, InterruptedException {
        when(supplyChainRepository.findByDeliveryDataNotNull()).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            asyncExtractor.startDataExtractAsync();
            Assert.fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(blobManagerJson, never()).uploadFileAndWaitForCompletion(anyString() , anyInt() , anyInt());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED,Constant.EXTRACT_NAME_DELIVERY_DATA);
    }

}