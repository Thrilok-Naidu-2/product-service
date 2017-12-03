package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.helper.converter.CustomDoubleConverter;
import com.marksandspencer.helper.converter.CustomIntConverter;
import com.marksandspencer.helper.converter.CustomStringConverter;
import com.marksandspencer.helper.date.CustomInstantConverter;
import com.marksandspencer.helper.date.LocalDateConverter;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.marksandspencer.location.service.EventHubService;
import com.mongodb.MongoClientOptions;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;

import java.util.Collection;

/**
 * Created by c2072347 on 18/04/2017.
 */
@EnableWebMvc
@EnableCaching
@Configuration
public class ApplicationConfig extends WebMvcConfigurerAdapter {

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Bean
	public EventHubService eventHubService(@Value("${eventhub.sasKey}") final String sasKey,
	                                       @Value("${eventhub.sasKeyName}") final String sasKeyName,
	                                       @Value("${eventhub.storageAccountName}") final String storageAccountName,
	                                       @Value("${eventhub.storageAccountKey}") final String storageAccountKey,
	                                       @Value("${eventhub.nameSpaceName}") final String nameSpaceName,
	                                       @Value("${eventhub.eventHubName}") final String eventHubName) {
		return new EventHubService(sasKey, sasKeyName, storageAccountName, storageAccountKey, nameSpaceName, eventHubName);
	}

	@Bean
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		} else {
			return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		}
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	@Bean
	public XStream xStream() {
		final XStream xStream = new XStream(new StaxDriver());
		xStream.processAnnotations(I0016Message.class);
		xStream.ignoreUnknownElements();
		final CustomStringConverter customStringConverter = new CustomStringConverter();
		xStream.registerConverter(customStringConverter);
		final CustomDoubleConverter customDoubleConverter = new CustomDoubleConverter();
		xStream.registerConverter(customDoubleConverter);
		final CustomIntConverter intConverter = new CustomIntConverter();
		xStream.registerConverter(intConverter);
		final CustomInstantConverter instantConverter = new CustomInstantConverter();
		xStream.registerConverter(instantConverter);
		final LocalDateConverter dateConverter = new LocalDateConverter();
		xStream.registerConverter(dateConverter);
		final LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();
		xStream.registerConverter(dateTimeConverter);

		return xStream;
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
