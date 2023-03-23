package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.controller.ResponseBuilder;

import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;

import com.marksandspencer.dataextract.helper.ProductRequestBuilder;

import com.marksandspencer.dataextract.helper.ProductRequestValidator;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;

import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;

import com.marksandspencer.dataextract.service.ProductQueryHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.utils.serverless.domain.ContainerResource;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.helper.KubernetesHelper;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import io.kubernetes.client.openapi.models.V1PodSecurityContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class ProductExtractConfig {

    @Value("${product.numberOfThreads}")
    private int numberOfThreads;

    private static final String TEMP_FILE_PREFIX = "bom_products_";

    @Bean
    public Executor executorService() {
        return Executors.newFixedThreadPool(numberOfThreads);
    }

    @Bean
    public DataExtractTimeUtils productExtractDataExtractTimeUtils(CommonProcessingConfig processingConfig, BlobAccountConfig blobAccountConfig) {
        return new DataExtractTimeUtils(processingConfig, blobAccountConfig);
    }

    @Bean
    public ResponseBuilder productExtractResponseBuilder(DataExtractTimeUtils productExtractDataExtractTimeUtils,
                                                         BlobManagerHelper blobManagerHelper) {
        return new ResponseBuilder(productExtractDataExtractTimeUtils, blobManagerHelper);
    }

    @Bean
    public DataExtractStatusHelper productExtractDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            DataExtractTimeUtils productExtractDataExtractTimeUtils,
            final CommonProcessingConfig processingConfig) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, productExtractDataExtractTimeUtils, processingConfig);
    }

    @Bean
    public ProductQueryHelper productQueryHelper() {
        return new ProductQueryHelper();
    }

    @Bean
    public ProductRequestBuilder productRequestBuilder(ProductQueryHelper productQueryHelper) {
        return new ProductRequestBuilder(productQueryHelper);
    }

    @Bean
    public ContainerResource resourceRequest(@Value("${dataextract.kubernetes.resourceRequest.cpu:1}") final String resourceRequestCpu, @Value("${dataextract.kubernetes.resourceRequest.memory:1Gi}") final String resourceRequestMemory) {
        return new ContainerResource(resourceRequestCpu, resourceRequestMemory);
    }

    @Bean
    public ContainerResource resourceLimit(@Value("${dataextract.kubernetes.resourceLimit.cpu:2}") final String resourceLimitCpu, @Value("${dataextract.kubernetes.resourceLimit.memory:5Gi}") final String resourceLimitMemory) {
        return new ContainerResource(resourceLimitCpu, resourceLimitMemory);
    }

    @Bean
    public V1PodSecurityContext securityContext(@Value("${dataextract.kubernetes.setSecurityContext.runAsNonRoot:true}") final boolean runAsNonRoot, @Value("${dataextract.kubernetes.setSecurityContext.runAsUser:5128}") final Long runAsUser ) {
        V1PodSecurityContext v1PodSecurityContext = new V1PodSecurityContext();
        v1PodSecurityContext.setRunAsNonRoot(runAsNonRoot);
        v1PodSecurityContext.setRunAsUser(runAsUser);
        return v1PodSecurityContext;
    }

    @Bean
    public KubernetesParameters kubernetesParameters(@Value("${dataextract.kubernetes.configFileName}") final String configFileName, @Value("${dataextract.kubernetes.podName}") final String podName,
                                                     @Value("${dataextract.kubernetes.imagePullSecrets}") final String imagePullSecrets,
                                                     @Value("${dataextract.kubernetes.namespace}") final String namespace, @Value("${dataextract.kubernetes.service}") final String service,
                                                     @Value("${dataextract.kubernetes.image}") final String image, @Value("${dataextract.kubernetes.configFileLocation}") final String configFileLocation,
                                                     final ContainerResource resourceRequest, final ContainerResource resourceLimit, final V1PodSecurityContext securityContext) {
        String[] imagePullSecretsArray = StringUtils.split(imagePullSecrets, ",");
        return new KubernetesParameters(configFileName, podName, namespace, service, image, Arrays.asList(imagePullSecretsArray), configFileLocation, resourceRequest, resourceLimit,  securityContext);
    }


    @Bean
    public KubernetesPodService kubernetesPodService(final KubernetesHelper kubernetesHelper) {
        return new KubernetesPodService(kubernetesHelper);
    }

    @Bean
    public KubernetesHelper kubernetesHelper() {
        return new KubernetesHelper();
    }

    @Bean
    public DataExtractService productDataExtractService(

            @Qualifier("productExtractDataExtractStatusHelper") final DataExtractStatusHelper productExtractDataExtractStatusHelper,
            final KubernetesPodService kubernetesPodService,
            final DataExtractHelper productdataExtractHelper, final KubernetesParameters kubernetesParameters) {
        return new DataExtractServiceImpl(productExtractDataExtractStatusHelper, kubernetesPodService, productdataExtractHelper,
                kubernetesParameters, executorService());
    }

    @Bean
    public DataExtractHelper productdataExtractHelper(final DataExtractStatusHelper productExtractDataExtractStatusHelper,
                                                      final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                                                      final EventHubConfig eventHubConfig,
                                                      final BlobManagerHelper productBlobManagerHelper, KafkaConfig kafkaConfig,
                                                      @Value("${logging.level.root:ERROR}") final String rootLogLevel, @Value("${logging.level.com.marksandspencer:INFO}") final String mnsLogLevel) {
        return new DataExtractHelper(productExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, productBlobManagerHelper, kafkaConfig, rootLogLevel, mnsLogLevel);
    }

    @Bean
    public ProductRequestValidator productRequestValidator() {
        return new ProductRequestValidator();
    }


}
