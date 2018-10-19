package com.marksandspencer.dataextract.configuration;


import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.Collection;

@Configuration
public class ApplicationConfig {

    /**
     * This is used in the Product persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private String maxConnectionIdleTimeInMs;

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    @Bean
    @Profile("!test")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(true).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)));
        } else {
            return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(false).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)));
        }
    }

    @Bean
    @Profile("!test")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClient(mongoClientURI(databaseConfig, securityConfig));
    }

    @Bean
    @Profile("test")
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)).build();
        }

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

}
