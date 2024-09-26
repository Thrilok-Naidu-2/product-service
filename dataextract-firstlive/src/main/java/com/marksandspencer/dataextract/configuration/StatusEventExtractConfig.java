package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import com.marksandspencer.dataextract.helper.Constant;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.StatusEventExtractQueries;
import com.marksandspencer.dataextract.service.AsyncExtractor;
import com.marksandspencer.dataextract.service.ChunkExtractor;
import com.marksandspencer.dataextract.service.ChunkedAsyncExtractor;
import com.marksandspencer.dataextract.service.Chunker;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.FailSafeChunkExtractor;
import com.marksandspencer.dataextract.service.FailSafeDataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StatusEventExtractConfig {

    @Bean("statusEventExtractBlobContext")
    public DataExtractBlobContext statusEventExtractBlobContext(@Value("${storage.blob.resourceContext.statusEventExtract.blobName}") String blobName,
                                                          @Value("${storage.blob.resourceContext.statusEventExtract.storageAccessPolicyName}") String storageAccessPolicyName,
                                                          @Value("${storage.blob.resourceContext.statusEventExtract.containerName}") String containerName,
                                                          StatusEventExtractProcessingConfig processingConfig) {
        return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
    }

    @Bean("statusEventExtractZippedBlobContext")
    public DataExtractBlobContext statusEventExtractZippedBlobContext(@Value("${storage.blob.resourceContext.statusEventExtract.blobNameZipped}") String blobName,
                                                          @Value("${storage.blob.resourceContext.statusEventExtract.storageAccessPolicyName}") String storageAccessPolicyName,
                                                          @Value("${storage.blob.resourceContext.statusEventExtract.containerName}") String containerName,
                                                          StatusEventExtractProcessingConfig processingConfig) {
        return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
    }

    @Bean("statusEventExtractBlobManager")
    public BlobManager statusEventExtractBlobManager(CloudBlobService cloudBlobService,
                                               @Qualifier("statusEventExtractBlobContext") BlobContext statusEventExtractBlobContext) {
        return new BlobManager(cloudBlobService, statusEventExtractBlobContext);
    }

    @Bean("statusEventExtractZippedBlobManager")
    public BlobManager statusEventExtractZippedBlobManager(CloudBlobService cloudBlobService,
                                                     @Qualifier("statusEventExtractZippedBlobContext") BlobContext statusEventExtractZippedBlobContext) {
        return new BlobManager(cloudBlobService, statusEventExtractZippedBlobContext);
    }

    @Bean
    public DataExtractTimeUtils statusEventExtractDataExtractTimeUtils(StatusEventExtractProcessingConfig processingConfig) {
        return new DataExtractTimeUtils(processingConfig);
    }

    @Bean
    public DataExtractUtils statusEventExtractDataExtractUtils() {
        return new DataExtractUtils(Constant.TEMP_FILE_PREFIX);
    }

    @Bean
    public ResponseBuilder statusEventExtractResponseBuilder(DataExtractTimeUtils statusEventExtractDataExtractTimeUtils,
                                                       @Qualifier("statusEventExtractBlobManager") BlobManager statusEventExtractBlobManager,
                                                       @Qualifier("statusEventExtractZippedBlobManager") BlobManager statusEventExtractZippedBlobManager) {
        return new ResponseBuilder(statusEventExtractDataExtractTimeUtils, statusEventExtractBlobManager, statusEventExtractZippedBlobManager);
    }

    @Bean
    public DataExtractStatusHelper statusEventExtractDataExtractStatusHelper(DataExtractStatusRepository dataExtractStatusRepository, DataExtractTimeUtils statusEventExtractDataExtractTimeUtils) {
        return new DataExtractStatusHelper(dataExtractStatusRepository, statusEventExtractDataExtractTimeUtils, Constant.EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public FailSafeProcessor statusEventExtractFailSafeProcessor(StatusEventExtractProcessingConfig processingConfig) {
        return new FailSafeProcessor(processingConfig);
    }

    @Bean
    public FailSafeDataExtractStatusHelper statusEventExtractFailSafeDataExtractStatusHelper(DataExtractStatusHelper statusEventExtractDataExtractStatusHelper, FailSafeProcessor statusEventExtractFailSafeProcessor) {
        return new FailSafeDataExtractStatusHelper(statusEventExtractDataExtractStatusHelper, statusEventExtractFailSafeProcessor);
    }

    @Bean
    public Chunker<ProductStatusEvent> statusEventExtractChunker(StatusEventExtractQueries dataExtractQueries, StatusEventExtractProcessingConfig processingConfig) {
        return new Chunker<>(dataExtractQueries, processingConfig);
    }

    @Bean
    public ChunkExtractor<ProductStatusEvent> statusEventExtractChunkExtractor(StatusEventExtractQueries dataExtractQueries, DataExtractUtils statusEventExtractDataExtractUtils) {
        return new ChunkExtractor<>(dataExtractQueries, statusEventExtractDataExtractUtils);
    }

    @Bean
    public FailSafeChunkExtractor<ProductStatusEvent> statusEventExtractFailSafeChunkExtractor(ChunkExtractor<ProductStatusEvent> statusEventExtractChunkExtractor, FailSafeProcessor statusEventExtractFailSafeProcessor) {
        return new FailSafeChunkExtractor<>(statusEventExtractChunkExtractor, statusEventExtractFailSafeProcessor);
    }

    @Bean
    public ChunkedAsyncExtractor<ProductStatusEvent> statusEventExtractChunkedAsyncExtractor(
            @Qualifier("statusEventExtractBlobManager") BlobManager statusEventExtractBlobManager,
            @Qualifier("statusEventExtractZippedBlobManager") BlobManager statusEventExtractZippedBlobManager,
            FailSafeDataExtractStatusHelper statusEventExtractFailSafeDataExtractStatusHelper,
            DataExtractUtils statusEventExtractDataExtractUtils,
            Chunker<ProductStatusEvent> statusEventExtractChunker,
            FailSafeChunkExtractor<ProductStatusEvent> statusEventExtractFailSafeChunkExtractor,
            StatusEventExtractProcessingConfig processingConfig) {
        return new ChunkedAsyncExtractor<>(statusEventExtractBlobManager, statusEventExtractZippedBlobManager, statusEventExtractFailSafeDataExtractStatusHelper, statusEventExtractDataExtractUtils, statusEventExtractChunker, statusEventExtractFailSafeChunkExtractor, processingConfig);
    }

    @Bean
    public DataExtractService statusEventExtractDataExtractService(DataExtractStatusHelper statusEventExtractDataExtractStatusHelper, AsyncExtractor statusEventExtractChunkedAsyncExtractor) {
        return new DataExtractServiceImpl(statusEventExtractDataExtractStatusHelper, statusEventExtractChunkedAsyncExtractor);
    }

}
