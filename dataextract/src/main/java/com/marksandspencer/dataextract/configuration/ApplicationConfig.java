package com.marksandspencer.dataextract.configuration;


import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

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

    @Bean
    SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
        final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
        springBootMetricsCollector.register();
        return springBootMetricsCollector;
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

 /*   @Bean
    public BlobManagerHelper blobManagerHelper(final CommonProcessingConfig processingConfig) {
        return new BlobManagerHelper(processingConfig);
    }*/

/*    	@Bean
	public DataExtractHelper dataExtractHelper(final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
                                                   final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                                                   final EventHubConfig eventHubConfig,
                                                   final BlobManagerHelper blobManagerHelper) {
		return new DataExtractHelper(parallelExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, blobManagerHelper);
	}*/
}
