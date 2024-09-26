package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.Constant;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractQueries;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.WARN)
public class ChunkExtractorTest {

    private static final String JSON_EXTRACT_FILE_PATH = "JSON_EXTRACT_FILE_PATH";

    @Mock
    private DataExtractQueries<String> dataExtractQueries;

    @Mock
    private DataExtractUtils dataExtractUtils;

    @InjectMocks
    private ChunkExtractor<String> chunkExtractor;

    @Mock
    private    Pageable chunkRequest;

    @Mock
    private Page<String> dataChunk;

    @Mock
    private List<String> dataList;

    private ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>();

    @Test
    public void extractChunk_success() throws IOException {
        when(dataExtractQueries.findAll(chunkRequest, Constant.PRODUCT_LIVE_STATUS)).thenReturn(dataChunk);
        when(dataChunk.getContent()).thenReturn(dataList);
        when(dataExtractUtils.createJsonFile(dataList)).thenReturn(JSON_EXTRACT_FILE_PATH);

        chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles, Constant.PRODUCT_LIVE_STATUS);

        assertEquals(1, chunksWithExtractFiles.size());
        assertEquals(JSON_EXTRACT_FILE_PATH, chunksWithExtractFiles.get(chunkRequest));
    }

    @Test
    public void extractChunk_throwsRuntimeExceptionForCheckedExceptions() throws IOException {
        when(dataExtractQueries.findAll(chunkRequest, Constant.PRODUCT_LIVE_STATUS)).thenReturn(dataChunk);
        when(dataChunk.getContent()).thenReturn(dataList);

        when(dataExtractUtils.createJsonFile(dataList)).thenThrow(new IOException("Test"));

        Assertions.assertThrows(RuntimeExceptionWrapper.class, () -> {
            chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles, Constant.PRODUCT_LIVE_STATUS);
        });
    }

    //chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles, Constant.PRODUCT_LIVE_STATUS);

}