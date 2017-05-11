package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.marksandspencer.dataextract.domain.Product;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.File;

import java.io.OutputStreamWriter;
import java.util.List;

/**
 * Created by b8569616_Sachin_Shetty on 07/05/2017.
 */
public class CsvExtractUtility {

    public static String createCsv(final List<Product> location) throws IOException {
        final CsvMapper mapper = new CsvMapper();
        CsvSchema schema = mapper.schemaFor(Product.class);
        schema = schema.withColumnSeparator(',');
        schema = schema.withHeader();

        final ObjectWriter myObjectWriter = mapper.writer(schema);
        final File tempFile = new File("products.csv");

        final FileOutputStream tempFileOutputStream = new FileOutputStream(tempFile);
        final BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(tempFileOutputStream, 1024);
        final OutputStreamWriter writerOutputStream = new OutputStreamWriter(bufferedOutputStream, "UTF-8");
        myObjectWriter.writeValue(writerOutputStream, location);
        return tempFile.getName();
    }
}
