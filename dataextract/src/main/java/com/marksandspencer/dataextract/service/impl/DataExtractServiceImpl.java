package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.UUID;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractServiceImpl implements DataExtractService {

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractStatusHelper statusHelper;

    private final DataExtractHelper dataExtractHelper;

    private final KubernetesPodService kubernetesPodService;

    private final KubernetesParameters kubernetesParameters;

   // private final AsyncExtractor asyncExtractor;

/*    public DataExtractServiceImpl(
            final DataExtractStatusHelper statusHelper,
            final AsyncExtractor asyncExtractor) {
        this.statusHelper = statusHelper;
        this.asyncExtractor = asyncExtractor;
    }*/

    public DataExtractServiceImpl(final DataExtractStatusHelper statusHelper, final KubernetesPodService kubernetesPodService,
                                          final DataExtractHelper dataExtractHelper, final KubernetesParameters kubernetesParameters) {
        this.statusHelper = statusHelper;
        this.kubernetesPodService = kubernetesPodService;
        this.dataExtractHelper = dataExtractHelper;
        this.kubernetesParameters = kubernetesParameters;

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
		final String transactionId = generateTransactionId();
       // final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatus(productRequest, STARTED);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productRequest.getUrl(), productRequest.getExtractName(), transactionId);
        triggerDataExtract(productRequest, dataExtractStatus);

       // asyncExtractor.startDataExtractAsync();

        return dataExtractStatus;
    }

    private void triggerDataExtract(final ProductRequest productAssemblyRequest, final DataExtractStatus dataExtractStatus) {
        DataExtractVariables dataExtractVariables = dataExtractHelper.populateDataExtractVariables(productAssemblyRequest, dataExtractStatus.getId());
        kubernetesPodService.createKubernetesPod(dataExtractVariables, kubernetesParameters);
    }

    private DataExtractStatus restartDataExtract(final ProductRequest productRequest, final DataExtractStatus previousDataExtractStatus) {
		final String transactionId = generateTransactionId();
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, productRequest.getUrl(), previousDataExtractStatus, productRequest.getExtractName(), transactionId);
        triggerDataExtract(productRequest, dataExtractStatus);
        return dataExtractStatus;
    }

	private String generateTransactionId() {
		return UUID.randomUUID().toString();
	}

}
