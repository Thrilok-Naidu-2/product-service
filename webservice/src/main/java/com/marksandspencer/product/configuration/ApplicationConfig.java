package com.marksandspencer.product.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.product.logging.LoggingFilter;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.mongodb.MongoClientOptions;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.MongoDbFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.CustomConversions;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.mongodb.MongoClientURI;
import com.mongodb.MongoClient;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebMvc
@EnableCaching
@EnableSpringDataWebSupport
@Order(0)
@ComponentScan(value = {"com.marksandspencer.utils.enumconverters"})
public class ApplicationConfig implements WebMvcConfigurer {

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private String maxConnectionIdleTimeInMs;

	public static final String APPLICATION_NAME = "product-service-webservice";

	public static final String TEST_APPLICATION_NAME = "product-service-webservice-test";

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	@Override
	public void addResourceHandlers(final ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/static/**").addResourceLocations("/static/").setCachePeriod(3600);
		registry.addResourceHandler("swagger-ui.html")
				.addResourceLocations("classpath:/META-INF/resources/");
		registry.addResourceHandler("/webjars/**")
				.addResourceLocations("classpath:/META-INF/resources/webjars/");
	}

	@Override
	public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> argumentResolvers) {
		final PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
		resolver.setFallbackPageable(PageRequest.of(0, 7));
		argumentResolvers.add(resolver);
	}

	@Bean
	@Profile("!test")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().applicationName(APPLICATION_NAME).sslEnabled(true).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)));
		} else {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().applicationName(APPLICATION_NAME).sslEnabled(false).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)));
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
			return MongoClientOptions.builder().applicationName(TEST_APPLICATION_NAME).sslEnabled(true).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)).build();
		} else {
			return MongoClientOptions.builder().applicationName(TEST_APPLICATION_NAME).sslEnabled(false).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)).build();
		}

	}


	@Bean
	public FilterRegistrationBean filterBean() {
		final FilterRegistrationBean filterRegBean = new FilterRegistrationBean();
		filterRegBean.setFilter(new LoggingFilter());
		filterRegBean.addUrlPatterns("/api/products/v1/*");
		filterRegBean.setEnabled(Boolean.TRUE);
		filterRegBean.setName("Requestloggingfilter");
		return filterRegBean;
	}

	@Bean
	public WebServerFactory servletContainer() {
		final TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
		final LogbackValve logbackValve = new LogbackValve();
		logbackValve.setFilename("logback-access.xml");
		tomcat.addContextValves(logbackValve);
		return tomcat;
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
	public MongoTemplate mongoTemplate(MongoDbFactory mongoDbFactory, MongoMappingContext context,
									   EnumToStringConverter enumToStringConverter,
									   EnumConverterFactory converterFactory) {

		MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);

		mappingMongoConverter.setCustomConversions(new CustomConversions(Arrays.asList(enumToStringConverter, converterFactory)));

		MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
		mappingMongoConverter.afterPropertiesSet();

		return mongoTemplate;
	}
}
