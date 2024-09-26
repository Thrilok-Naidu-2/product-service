package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.logging.SupplyChainConstants;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataExtractService;
import com.marksandspencer.utils.logging.LoggingUtils;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

public class ParallelDataExtractServiceImpl implements ParallelDataExtractService {

    private final Logger logger = LoggerFactory.getLogger(ParallelDataExtractServiceImpl.class);

    private final Executor executor;

    private final KubernetesPodService kubernetesPodService;

    private final KubernetesParameters kubernetesParameters;

    private final DataExtractStatusHelper statusHelper;

    private final DataExtractHelper dataExtractHelper;

    @Value("${product.dataExtractStatusCheckInterval}")
    private int dataExtractStatusCheckInterval;

    @Value("${product.uuid.key:x-transaction-id}")
    private String appUuidKey;

    public void setDataExtractStatusCheckInterval(int dataExtractStatusCheckInterval) {
        this.dataExtractStatusCheckInterval = dataExtractStatusCheckInterval;
    }

    public ParallelDataExtractServiceImpl(final DataExtractStatusHelper statusHelper, final KubernetesPodService kubernetesPodService, final DataExtractHelper dataExtractHelper, KubernetesParameters kubernetesParameters, final Executor executor) {
        this.statusHelper = statusHelper;
        this.dataExtractHelper = dataExtractHelper;
        this.kubernetesPodService = kubernetesPodService;
        this.kubernetesParameters = kubernetesParameters;
        this.executor = executor;
    }

    @Override
    public DataExtractStatus extractData(final ProductRequest productRequest) {

        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productRequest.getUrl());
        if (statusHelper.needNewExtract(dataExtractStatus, productRequest.getExtractType())) {
            dataExtractStatus = startDataExtract(productRequest);
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                if (statusHelper.isDataExtractFailed(dataExtractStatus, productRequest.getExtractType())) {
                    logger.error("Data extract has failed for " + productRequest + "; restarting.");
                    dataExtractStatus = restartDataExtract(productRequest, dataExtractStatus);
                    dataExtractStatus.setExtractStatus(RESTARTED);
                } else {
                    dataExtractStatus.setExtractStatus(IN_PROGRESS);
                }
            }
        }
        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract(final ProductRequest productRequest) {
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productRequest.getUrl(), transactionId);
        triggerDataExtract(productRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    private DataExtractStatus restartDataExtract(final ProductRequest productRequest, final DataExtractStatus previousDataExtractStatus) {
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productRequest.getUrl(), previousDataExtractStatus, transactionId);
        triggerDataExtract(productRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    public void triggerDataExtract(final ProductRequest productRequest, final DataExtractStatus dataExtractStatus) {
        logger.info("Starting Kubernetes client");
        DynamicPodAppProperties dynamicPodAppProperties = dataExtractHelper.populateDataExtractVariables(productRequest, dataExtractStatus.getId(), this.appUuidKey, dataExtractStatus.getTransactionId());
        KubernetesParameters customisedKubeParameters = getCustomisedKubeParameter(productRequest);
        kubernetesPodService.createKubernetesPod(dynamicPodAppProperties, customisedKubeParameters, Arrays.asList(this.appUuidKey), this.appUuidKey);
        executor.execute(() -> {
            try {
                logger.info("BeforeSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
                TimeUnit.SECONDS.sleep(dataExtractStatusCheckInterval);
                logger.info("AfterSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
            } catch (InterruptedException exception) {
                logger.error("Exception while waiting for " + exception.getMessage(), exception);
                Thread.currentThread().interrupt();
            }
            DataExtractStatus newDataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(dataExtractStatus.getExtractUrl());
            if (statusHelper.isDataExtractionRunningOrRestarted(newDataExtractStatus) && statusHelper.isDataExtractFailed(newDataExtractStatus, productRequest.getExtractType())) {
                logger.error(SupplyChainConstants.DATAEXTRACT_NOT_RESPONDING + dataExtractStatus.getExtractUrl());
            } else {
                logger.info("DataExtract pods is Running");
            }
        });
    }

    private KubernetesParameters getCustomisedKubeParameter(final ProductRequest productRequest) {
        StringBuilder podNameBuilder = new StringBuilder();
        podNameBuilder.append(this.kubernetesParameters.getPodName());

        podNameBuilder.append(productRequest.getUrl().contains("delta") ? "-delta" : "-full");
        return new KubernetesParameters(this.kubernetesParameters.getConfigFileName(),
                podNameBuilder.toString(),
                this.kubernetesParameters.getNamespace(),
                this.kubernetesParameters.getService(),
                this.kubernetesParameters.getImage(),
                this.kubernetesParameters.getImagePullSecrets(),
                this.kubernetesParameters.getConfigFileLocation(),
                this.kubernetesParameters.getResourceRequest(),
                this.kubernetesParameters.getResourceLimit(),
                this.kubernetesParameters.getSecurityContext());
    }


}
