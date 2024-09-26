package com.marksandspencer.dataextract.configuration;

import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.annotation.PostConstruct;

@EnableSpringDataWebSupport
@EnableWebMvc
@ComponentScan
@Configuration("DatabaseConfig")
public class DatabaseConfig {

    @Value("${spring.data.mongodb.host}")
    private String host;

    @NotNull
    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.username:}")
    private String username;

    @Value("${spring.data.mongodb.password:}")
    private String password;

    @Value("${spring.data.mongodb.replicaset:}")
    private String replicaSet;

    @Value("${spring.data.mongodb.customClusterUrl:#{null}}")
    private String clusterUrl;

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.productDeletedCollectionName}")
    private String productDeletedCollectionName;

    @Value("${spring.data.mongodb.dataExtractStatusCollectionName}")
    private String dataExtractStatusCollectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private long maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    private boolean azureConn;

    public String getProductDeletedCollectionName() {
        return productDeletedCollectionName;
    }

    private String uri;

    @PostConstruct
    public void setMongoUri() throws Exception {
        if (host.startsWith("localhost")) {
            this.uri = "mongodb://" + getHost();
        } else {
            this.uri = "mongodb+srv://" + getUsername() + ":" + getPassword() + "@" + getHost() + "/?replicaSet=" + getReplicaSet();
        }
    }

    public String getHost() {
        return host;
    }

    public String getDatabase() {
        return database;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getUri() {
        return this.uri;
    }

    public String getReplicaSet() {
        return replicaSet;
    }

    public String getClusterUrl() {
        return clusterUrl;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public String getDataExtractStatusCollectionName() {
        return dataExtractStatusCollectionName;
    }

    public long getMaxConnectionIdleTimeInMs() {
        return maxConnectionIdleTimeInMs;
    }

    public boolean isAzureConn() {
        return azureConn;
    }

}


