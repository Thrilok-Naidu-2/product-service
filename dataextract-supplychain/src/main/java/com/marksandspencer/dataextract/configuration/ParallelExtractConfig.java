package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.dataextract.helper.ProductRequestBuilder;
import com.marksandspencer.dataextract.helper.ProductStatusValidator;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataExtractService;
import com.marksandspencer.dataextract.service.ParallelProductQueryHelper;
import com.marksandspencer.dataextract.service.impl.ParallelDataExtractServiceImpl;
import com.marksandspencer.utils.serverless.domain.ContainerResource;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.domain.SecurityContext;
import com.marksandspencer.utils.serverless.helper.KubernetesHelper;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class ParallelExtractConfig {

    public static final String EXTRACT_STATUS_RECORD_NAME = "parallelProductSupplyChainList";

    @Value("${product.numberOfThreads}")
    private int numberOfThreads;

    @Autowired
    ParallelExtractProcessingConfig parallelExtractProcessingConfig;

    @Bean
    public Executor executorService() {
        return Executors.newFixedThreadPool(numberOfThreads);
    }

    @Bean
    public ResponseBuilder parallelExtractResponseBuilder(
            ParallelDataExtractUtils parallelDataExtractUtils) {
        return new ResponseBuilder(parallelDataExtractUtils, null, null);
    }

    @Bean
    public DataExtractStatusHelper parallelExtractDataExtractStatusHelper(
            final DataExtractStatusRepository dataExtractStatusRepository, final ParallelDataExtractUtils parallelDataExtractUtils) {
        return new DataExtractStatusHelper(dataExtractStatusRepository, EXTRACT_STATUS_RECORD_NAME, parallelDataExtractUtils);
    }

    @Bean
    public ParallelProductQueryHelper parallelProductQueryHelper() {
        return new ParallelProductQueryHelper();
    }

    @Bean
    public ProductRequestBuilder productRequestBuilder(ParallelProductQueryHelper parallelProductQueryHelper) {
        return new ProductRequestBuilder(parallelProductQueryHelper);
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
    public ProductStatusValidator productStatusValidator() {
        return new ProductStatusValidator();
    }


    @Bean
    public ParallelDataExtractService parallelDataExtractService(
            @Qualifier("parallelExtractDataExtractStatusHelper") final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
            final KubernetesPodService kubernetesPodService,
            final DataExtractHelper dataExtractHelper, final KubernetesParameters kubernetesParameters,
            final Executor executorService) {
        return new ParallelDataExtractServiceImpl(parallelExtractDataExtractStatusHelper, kubernetesPodService, dataExtractHelper,
                kubernetesParameters, executorService());
    }

    @Bean
    public SecurityContext securityContext(@Value("${dataextract.kubernetes.setSecurityContext.runAsNonRoot:true}") final boolean runAsNonRoot, @Value("${dataextract.kubernetes.setSecurityContext.runAsUser:5128}") final Long runAsUser) {
        SecurityContext securityContext = new SecurityContext();
        securityContext.setRunAsNonRoot(runAsNonRoot);
        securityContext.setRunAsUser(runAsUser);
        return securityContext;
    }

    @Bean
    public KubernetesParameters kubernetesParameters(@Value("${dataextract.kubernetes.configFileName}") final String configFileName, @Value("${dataextract.kubernetes.podName}") final String podName,
                                                     @Value("${dataextract.kubernetes.imagePullSecrets}") final String imagePullSecrets,
                                                     @Value("${dataextract.kubernetes.namespace}") final String namespace, @Value("${dataextract.kubernetes.service}") final String service,
                                                     @Value("${dataextract.kubernetes.image}") final String image, @Value("${dataextract.kubernetes.configFileLocation}") final String configFileLocation,
                                                     final ContainerResource resourceRequest, final ContainerResource resourceLimit, final SecurityContext securityContext) {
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
    public DataExtractHelper dataExtractHelper(final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
                                               final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                                               final ApplicationConfig applicationConfig,
                                               final ParallelDataExtractUtils parallelDataExtractUtils, KafkaConfig kafkaConfig) {
        return new DataExtractHelper(parallelExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, applicationConfig, parallelDataExtractUtils, kafkaConfig);
    }
}