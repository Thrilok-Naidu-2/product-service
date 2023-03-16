package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.utils.interceptor.AppNameLoggerInterceptor;
import com.marksandspencer.utils.logging.LoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.handler.MappedInterceptor;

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

    @Value("${spring.data.mongodb.dataExtractStatusCollectionName}")
    private String dataExtractStatusCollectionName;

    @Value("${product.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Value("${spring.kafka.events-topic}")
    private String eventsTopic;

    public String getProductDeletedCollectionName() {
        return productDeletedCollectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    public String getDataExtractStatusCollectionName() {
        return dataExtractStatusCollectionName;
    }

    public String getEventsTopic() {
        return eventsTopic;
    }

    @Bean
    public BlobManagerHelper blobManagerHelper(final CommonProcessingConfig processingConfig) {
        return new BlobManagerHelper(processingConfig);
    }

    @Bean
    public FilterRegistrationBean<LoggingFilter> filterBean() {
        final FilterRegistrationBean<LoggingFilter> filterRegBean = new FilterRegistrationBean<>();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, true));
        filterRegBean.addUrlPatterns("/api/products/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

    @Bean
    public AppNameLoggerInterceptor appNameLoggerInterceptor() {
        return new AppNameLoggerInterceptor();
    }

    @Bean
    public MappedInterceptor getMappedInterceptor(AppNameLoggerInterceptor appNameLoggerInterceptor) {
        return new MappedInterceptor(new String[] { "/api/products/v1/dataextract/foods/deltas"}, appNameLoggerInterceptor);
    }
}
