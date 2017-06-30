package com.marksandspencer.dataextract.helper;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ExtractUtilityTest {

    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir", ".");

    private ExtractUtility extractUtility;

    @Before
    public void setup() {
        extractUtility = new ExtractUtility();
        setField(extractUtility, "tempDir", TEMP_DIR);
    }

    @Test
    public void createJsonFile() throws IOException {

        final List<Product> productList = asList(ProductFactory.getDefaultProduct());

        final String jsonFile = extractUtility.createJsonFile(productList);

        final List<Product> jsonFileContent = deserialize(jsonFile);

        assertEquals(productList.toString(), jsonFileContent.toString());

        //cleanup
        new File(jsonFile).delete();
    }

    private List<Product> deserialize(final String jsonFile) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(new File(jsonFile), new TypeReference<List<Product>>() {
        });
    }

}