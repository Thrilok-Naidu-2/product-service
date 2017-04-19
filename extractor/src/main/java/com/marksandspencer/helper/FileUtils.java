package com.marksandspencer.helper;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.helper.date.LocalDateConverter;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;

/**
 * Created by b8966378 on 28/03/2017.
 */
public class FileUtils {
    public static File getFile(final String fileName) {
        final URL resource = FileUtils.class.getClassLoader().getResource(fileName);
        if (resource == null) {
            throw new RuntimeException("File \"" + fileName + "\" not found");
        }
        return new File(resource.getFile());
    }

    public static String readFile(final String fileName) {
        final StringBuilder builder = new StringBuilder();
        try (BufferedReader br = new BufferedReader((new FileReader(getFile(fileName))))) {
            String currentLine;
            while ((currentLine = br.readLine()) != null) {
                builder.append(currentLine);
            }
            return builder.toString();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Object convertXmlToObject(final String xml, final Class className) {
        final XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(className);
        xStream.ignoreUnknownElements();
        xStream.alias("Product", Product.class);

        final LocalDateConverter dateConverter = new LocalDateConverter();
        xStream.registerConverter(dateConverter);

        final LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();
        xStream.registerConverter(dateTimeConverter);

        return xStream.fromXML(xml);
    }

    public static Object convertXmlFileToObject(final String fileName, final Class className) {
        final String xml = readFile(fileName);
        return convertXmlToObject(xml, className);
    }
}