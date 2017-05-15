package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;


/**
 * Created by b8569616_Sachin_Shetty on 01/05/2017.
 */
public class DataExtractControllerTest {

    private static final String LOCATION_PATH = "/api/product/v1/extractdata";

    private MockMvc mockMvc;

    @InjectMocks
    private DataExtractController mockDataExtractController;

    @Mock
    private DataExtractService mockDataExtractService;

    @Mock
    private CloudBlobService mockCloudBlobService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(mockDataExtractController).build();
    }


    @Test
    public void whenNoExtractIsRunning() throws Exception {
        final String result = Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.getLatestExtract()).thenReturn(true);
        final MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        Assert.assertEquals(mvcResult.getResponse().getContentAsString(), result);
    }

    @Test
    public void whenExtractIsRunning() throws Exception {
        final String result = Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(true);
        when(mockDataExtractService.getLatestExtract()).thenReturn(true);
        final MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        Assert.assertEquals(mvcResult.getResponse().getContentAsString(), result);
    }

    @Test
    public void whenSharedAccessSignatureisCreated() throws Exception {
        final String sharedAccessSignature = "https://devdataextractblob.blob.core.windows.net/productextractcontainer/product.csv?sig=C4gtKgjw3qsQM4FdiJYq7nagKuAm%2BNBqEYNVDfhmJnc%3D&sv=2016-05-31&si=productExtractSasPolicy&sr=b";
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.getLatestExtract()).thenReturn(false);
        when(mockCloudBlobService.getSharedAccessSignatureUriWithPolicy()).thenReturn(sharedAccessSignature);

        final MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        System.out.println(mvcResult.getResponse().getContentAsString());
        Assert.assertEquals(mvcResult.getResponse().getContentAsString(), sharedAccessSignature);
        verify(mockCloudBlobService, times(1)).getSharedAccessSignatureUriWithPolicy();
    }

    @Test
    public void whenDataIsExtracted() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.getLatestExtract()).thenReturn(true);
        final MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get(LOCATION_PATH)).andReturn();
        verify(mockDataExtractService, times(1)).extractData();
    }
}
