package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Product;

import java.io.IOException;
import java.util.List;

/**
 * Created by b8569616_Sachin_Shetty on 04/05/2017.
 */
public interface CsvExtractCreationService {

    String createCsv(List<Product> product) throws IOException;

}
