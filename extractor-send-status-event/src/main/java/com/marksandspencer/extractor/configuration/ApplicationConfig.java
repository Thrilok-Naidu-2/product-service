package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"},
        excludeFilters = {@ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.json.*")})
//TODO Remove the above excludeFilter (of com.marksandspencer.utils.json.*) once the class is removed from com.marksandspencer.utils.json.ValidationJsonUtils from common-utils jar
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = "com.marksandspencer.extractor.repository")
@EnableScheduling
public class ApplicationConfig {

    @Value("${scheduler.delay.failedStatusEventReprocessor}")
    private String failedStatusEventReprocessorDelay;

    @Bean
    public XStream i0016XStream() {
        XStream xStream = XStreamFactory.buildXStream(I0016Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0016Message.class});
        return  xStream;
    }

    public String getFailedStatusEventReprocessorDelay() {
        return failedStatusEventReprocessorDelay;
    }

}
