package com.marksandspencer.dataextract.configuration;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "processing")
@Configuration
public class ParallelExtractProcessingConfig  {

    @NotNull
    private HashMap<String, Map<String, Integer>> parallelExtract;

    public HashMap<String, Map<String, Integer>> getParallelExtract() {
        return parallelExtract;
    }

    public void setParallelExtract(HashMap<String, Map<String, Integer>> parallelExtract) {
        this.parallelExtract = parallelExtract;
    }
}
