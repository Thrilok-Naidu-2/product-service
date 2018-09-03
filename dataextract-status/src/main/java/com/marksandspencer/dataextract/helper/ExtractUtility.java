package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.deliverydata.ProductWithDeliveryData;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.zip.GZIPOutputStream;

@Component
public class ExtractUtility {

    private final Log logger = LogFactory.getLog(getClass());

    private static final String JSON_FILE_NAME = "deliverydata.json";

    @Value("${java.io.tmpdir}")
    private String tempDir;

    public String createJsonFile(final List<Product> products) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        final File tempFile = new File(tempDir, JSON_FILE_NAME);

        mapper.writeValue(tempFile, products);

        return tempFile.getAbsolutePath();
    }

    public String createDeliveryJsonFile(final List<ProductWithDeliveryData> deliveryDataList) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        final File tempFile = new File(tempDir, JSON_FILE_NAME);

        mapper.writeValue(tempFile, deliveryDataList);

        return tempFile.getAbsolutePath();
    }


    public String compress(String fullExtractFileUrl) throws IOException {

        File fullExtractFile = validateAndGetFileFromPath(fullExtractFileUrl);

        File zipFile = File.createTempFile(fullExtractFile.getName(), ".gz");

        try (
                FileOutputStream outputStream = new FileOutputStream(zipFile);
                GZIPOutputStream gzipOutputStream = new GZIPOutputStream(outputStream);
                InputStream inputStream = new FileInputStream(fullExtractFile)
        ) {
            byte[] buf = new byte[1024 * 4];
            int len;
            while ((len = inputStream.read(buf)) > 0) {
                gzipOutputStream.write(buf, 0, len);
            }

        } catch (Throwable throwable) {
            // If the json file was not found we end up in this catch
            try {
                zipFile.delete();
            } catch (Throwable throwable1) {
                logger.warn("Error whilst deleting zipped dataextract file. The file is being deleted because there was an error during the dataextraction process");
            }
            throw throwable;
        }

        return zipFile.getAbsolutePath();
    }

    private File validateAndGetFileFromPath(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("File '" + filePath + "' does not exist.");
        }

        if (!file.canRead()) {
            throw new IllegalArgumentException("File '" + filePath + "' is not readable.");
        }
        return file;
    }
}
