package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.utils.SizeLookupKeyToStringConverter;
import com.marksandspencer.extractor.utils.StringToSizeLookupKeyConverter;
import com.marksandspencer.kafkaeventhub.service.KafkaEventIntegrityService;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.ArrayList;
import java.util.List;
import javax.net.ssl.SSLContext;


@Configuration
@EnableMongoAuditing
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor", "com.marksandspencer.kafkaeventhub" },
        excludeFilters = {@ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.json.*")})
//TODO Remove the above excludeFilter (of com.marksandspencer.utils.json.*) once the class is removed from com.marksandspencer.utils.json.ValidationJsonUtils from common-utils jar
public class ApplicationConfig {
    /**
     * This is used in the Product persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    /**
     * This is used in the ProductDeleted  persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.productDeletedCollectionName}")
    private String productDeletedCollectionName;

    @Value("${spring.data.mongodb.kafkaEventHistoryCollectionName}")
    private String kafkaEventHistoryCollectionName;

    @Value("${ibm.mq.sslBundle:}")
    private String sslBundle;

    @Bean
    public KafkaEventIntegrityService eventIntegrityService() {
        return new KafkaEventIntegrityService();
    }

    @Bean
    public XStream i0016XStream() {
        XStream xStream = XStreamFactory.buildXStream(I0016Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0016Message.class});
        return xStream;
    }

    @Bean
    public XStream i0022XStream() {
        XStream xStream = XStreamFactory.buildXStream(I0022Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0022Message.class});
        return xStream;
    }

    @Bean
    @ConditionalOnProperty(name = "ibm.mq.sslBundle")
    public SSLContext sslContext(SslBundles sslBundles) {
        SslBundle qmSslBundle = sslBundles.getBundle(sslBundle);
        return qmSslBundle.createSslContext();
    }

    @Bean
    public MongoCustomConversions customConversions(StringToSizeLookupKeyConverter stringToSizeLookupKeyConverter, SizeLookupKeyToStringConverter sizeLookupKeyToStringConverter,
                                                    EnumToStringConverter enumToStringConverter, EnumConverterFactory enumConverterFactory) {
        List<Object> converterList = new ArrayList<>(4);
        converterList.add(stringToSizeLookupKeyConverter);
        converterList.add(sizeLookupKeyToStringConverter);
        converterList.add(enumToStringConverter);
        converterList.add(enumConverterFactory);
        return new MongoCustomConversions(converterList);
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    public String getProductDeletedCollectionName() {
        return productDeletedCollectionName;
    }

    public void setProductDeletedCollectionName(String productDeletedCollectionName) {
        this.productDeletedCollectionName = productDeletedCollectionName;
    }

    public String getKafkaEventHistoryCollectionName() {
        return kafkaEventHistoryCollectionName;
    }

    public void setKafkaEventHistoryCollectionName(String kafkaEventHistoryCollectionName) {
        this.kafkaEventHistoryCollectionName = kafkaEventHistoryCollectionName;
    }

}
