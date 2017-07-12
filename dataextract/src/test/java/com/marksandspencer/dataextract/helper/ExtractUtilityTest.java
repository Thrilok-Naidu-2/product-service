package com.marksandspencer.dataextract.helper;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class ExtractUtilityTest {

    public static final String TEST_TEXT_1 = "[{test:11},{test:12}]";

    public static final String TEST_TEXT_2 = "[{test:21},{test:22}]";

    public static final String MERGED_TEST_TEXT = "[{test:11},{test:12},{test:21},{test:22}]";

    private ExtractUtility extractUtility;

    @Before
    public void setup() {
        extractUtility = new ExtractUtility();
    }

    @Test
    public void createJsonFile() throws IOException {

        final List<Product> productList = asList(ProductFactory.getDefaultProduct());

        final String jsonFile = extractUtility.createJsonFile(productList);

        final List<Product> jsonFileContent = deserialize(jsonFile);

        assertEquals(productList, jsonFileContent);

        //cleanup
        new File(jsonFile).delete();
    }

    @Test
    public void mergeJsonArrayChunkFiles() throws IOException {

        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
        String tempfile2Path = createTempFileWithContent(TEST_TEXT_2);

        String mergedFilePath = extractUtility.mergeJsonArrayChunkFiles(asList(tempfile1Path, tempfile2Path));

        assertFileContent(mergedFilePath, MERGED_TEST_TEXT);

        //cleanup
        new File(tempfile1Path).delete();
        new File(tempfile2Path).delete();
        new File(mergedFilePath).delete();
    }

    @Test
    public void mergeSingleChunk() throws IOException {

        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);

        String mergedFilePath = extractUtility.mergeJsonArrayChunkFiles(asList(tempfile1Path));

        assertFileContent(mergedFilePath, TEST_TEXT_1);

        //cleanup
        new File(tempfile1Path).delete();
        new File(mergedFilePath).delete();
    }

    @Test(expected = IllegalArgumentException.class)
    public void mergeFailsWithExceptionIfFileDoesNotExist() throws IOException {

        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
        new File(tempfile1Path).delete();

        extractUtility.mergeJsonArrayChunkFiles(asList(tempfile1Path));
    }

    @Test
    public void debugginTestOnly() throws IOException {
        try {
            String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
            new File(tempfile1Path).setReadable(false);
        } catch (IllegalArgumentException exception) {
            exception.printStackTrace();
            System.out.println(exception);
            throw exception;
        }
    }

    @Test
    public void mergeFailsWithExceptionIfFileIsNotReadable() throws IOException {

        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
        new File(tempfile1Path).setReadable(false);

        try {
            extractUtility.mergeJsonArrayChunkFiles(asList(tempfile1Path));
        } catch (IllegalArgumentException exception) {
            new File(tempfile1Path).delete();
            return;
        }

        fail("IllegalArgumentException expected");
    }

    private List<Product> deserialize(final String jsonFile) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(new File(jsonFile), new TypeReference<List<Product>>() {
        });
    }

    private String createTempFileWithContent(String content) throws IOException {
        File tempfile = File.createTempFile("test_", ".txt");
        PrintWriter out = new PrintWriter(tempfile);
        out.println(content);
        out.flush();
        out.close();
        return tempfile.getAbsolutePath();
    }

    private void assertFileContent(String filePath, String expectedContent) throws IOException {
        byte[] encoded = Files.readAllBytes(Paths.get(filePath));
        String content = new String(encoded, "UTF-8");

        assertEquals(expectedContent, content);
    }

}