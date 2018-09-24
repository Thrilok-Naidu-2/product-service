package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;

/**
 * Created by 1462721 on 9/24/2018.
 */
public class CustomBlobManager extends BlobManager {

    private BlobContext blobContext;

    public CustomBlobManager(CloudBlobService blobService, BlobContext blobContext) {
        super(blobService, blobContext);
    }

    public void setCustomBlobContext(final BlobContext blobContext) {
        this.blobContext = blobContext;
    }
}
