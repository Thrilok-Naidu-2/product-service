package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.thoughtworks.xstream.XStream;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.Collection;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"})
@EnableScheduling
public class ApplicationConfig extends WebMvcConfigurerAdapter {

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${scheduler.delay.failedStatusEventReprocessor}")
	private String failedStatusEventReprocessorDelay;

	@Bean
	@Profile(value = {"!test", "!acceptanceTest"})
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
		} else {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
		}
	}

	@Bean
	@Profile(value = {"!test", "!acceptanceTest"})
	public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClient(mongoClientURI(databaseConfig, securityConfig));
	}

	@Bean
	@Profile(value = {"test", "acceptanceTest"})
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		} else {
			return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		}

	}


	@Bean
	public XStream i0016XStream() {
		return XStreamFactory.buildXStream(I0016Message.class);
	}

	@Bean
	SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
		final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
		springBootMetricsCollector.register();
		return springBootMetricsCollector;
	}

	public String getFailedStatusEventReprocessorDelay() {
		return failedStatusEventReprocessorDelay;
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
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
	}
}
