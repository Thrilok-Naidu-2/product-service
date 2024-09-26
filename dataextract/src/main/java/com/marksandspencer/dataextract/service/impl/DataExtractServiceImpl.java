package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.logging.ProductLoggingConstants;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.utils.logging.LoggingUtils;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractServiceImpl implements DataExtractService {

    @Value("${product.uuid.key:x-transaction-id}")
    private String appUuidKey;

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractStatusHelper statusHelper;

    private final DataExtractHelper dataExtractHelper;

    private final KubernetesPodService kubernetesPodService;

    private final KubernetesParameters kubernetesParameters;

    private final Executor executor;

    @Value("${product.dataExtractStatusCheckInterval}")
    private int dataExtractStatusCheckInterval;

    public void setDataExtractStatusCheckInterval(int dataExtractStatusCheckInterval) {
        this.dataExtractStatusCheckInterval = dataExtractStatusCheckInterval;
    }

    public DataExtractServiceImpl(final DataExtractStatusHelper statusHelper, final KubernetesPodService kubernetesPodService,
                                          final DataExtractHelper dataExtractHelper, final KubernetesParameters kubernetesParameters, final Executor executor) {
        this.statusHelper = statusHelper;
        this.kubernetesPodService = kubernetesPodService;
        this.dataExtractHelper = dataExtractHelper;
        this.kubernetesParameters = kubernetesParameters;
        this.executor = executor;

    }

    @Override
    public DataExtractStatus extractData(ProductRequest productRequest) {
        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productRequest.getExtractName(), productRequest.getUrl());
        logger.debug("Extract status at the current data extract request: " + dataExtractStatus);

        if (statusHelper.needNewExtract(dataExtractStatus)) {
            logger.debug("Need new extract");
            dataExtractStatus = startDataExtract(productRequest);
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                if (statusHelper.isDataExtractFailed(dataExtractStatus)) {
                    logger.error("Data extract has failed for " + productRequest.getUrl() + "; restarting.");
                    dataExtractStatus = restartDataExtract(productRequest, dataExtractStatus);
                    dataExtractStatus.setExtractStatus(RESTARTED);
                } else {
                    dataExtractStatus.setExtractStatus(IN_PROGRESS);
                }
                //We dont set IN_PROGRESS status in the db but want to indicate it to the client
                //therefore translating the state in this case
                logger.debug("Setting extract status to " + IN_PROGRESS);
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }

        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract(ProductRequest productRequest) {
        //The STARTED status is set here and not in the async extractor because we need to return the
        //status that was already set at the status check or what is set as a result of the check. That is needed
        //to be able to return the right status and timing information in the response.
        //While encapsulating it in the async method would be a primary choice it would not make possible (easily) to
        //return the right status on time dues to the async nature.
        logger.debug("Setting extract status to " + STARTED);
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productRequest.getUrl(), productRequest.getExtractName(), transactionId);
        triggerDataExtract(productRequest, dataExtractStatus);

        return dataExtractStatus;
    }


    private void triggerDataExtract(final ProductRequest productRequest, final DataExtractStatus dataExtractStatus) {
        DynamicPodAppProperties dataExtractVariables = dataExtractHelper.populateDataExtractVariables(productRequest, dataExtractStatus.getId(), this.appUuidKey, dataExtractStatus.getTransactionId());
        KubernetesParameters customisedKubeParameters = getCustomisedKubeParameter(productRequest);
        kubernetesPodService.createKubernetesPod(dataExtractVariables, customisedKubeParameters, Arrays.asList(this.appUuidKey), this.appUuidKey);
        executor.execute(() -> {
            do {
                try {
                    logger.info("BeforeSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
                    TimeUnit.SECONDS.sleep(dataExtractStatusCheckInterval);
                    logger.info("AfterSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
                } catch (InterruptedException exception) {
                    logger.error("Exception while waiting for " + exception.getMessage(), exception);
                    Thread.currentThread().interrupt();
                }
                DataExtractStatus newDataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productRequest.getExtractName(), dataExtractStatus.getExtractUrl());
                if (statusHelper.isDataExtractionRunningOrRestarted(newDataExtractStatus) && statusHelper.isDataExtractFailed(newDataExtractStatus)) {
                    logger.error(ProductLoggingConstants.DATAEXTRACT_NOT_RESPONDING + dataExtractStatus.getExtractUrl());
                    break;
                } else {
                    logger.info("DataExtract pod is Running");
                }
            } while (statusHelper.getDataExtractStatusByRequestUrl(productRequest.getExtractName(), dataExtractStatus.getExtractUrl()).getExtractStatus() != COMPLETED);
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

    private DataExtractStatus restartDataExtract(final ProductRequest productRequest, final DataExtractStatus previousDataExtractStatus) {
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productRequest.getUrl(), previousDataExtractStatus, productRequest.getExtractName(), transactionId);
        triggerDataExtract(productRequest, dataExtractStatus);
        return dataExtractStatus;
    }

}
