package com.marksandspencer.dataextract.configuration;


import com.marksandspencer.dataextract.helper.BlobManagerHelper;

import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    /**
     * This is used in the Product persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    public String getCollectionName() {
        return collectionName;
    }

    @Value("${spring.data.mongodb.productDeletedCollectionName}")
    private String productDeletedCollectionName;

    public String getProductDeletedCollectionName() {
        return productDeletedCollectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    /**
     * Servlet registration bean.
     *
     * @return the servlet registration bean
     */
    @Bean
    ServletRegistrationBean servletRegistrationBean() {
        DefaultExports.initialize();
        return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
    }

    @Bean
    public BlobManagerHelper blobManagerHelper(final CommonProcessingConfig processingConfig) {
        return new BlobManagerHelper(processingConfig);
    }
}
