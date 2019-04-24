package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.files.FileUtils;
import org.springframework.stereotype.Component;

@Component
public class ProductReferenceDataFactory {

    private static final String colourSizeOutOfSequenceFile = "referencedata/persistence/colour/messages/I0022_colourOutOfSequence.xml";

    private static final String primarySizeOutOfSequenceFile = "referencedata/persistence/size/primary/messages/I0022_primarySizeOutOfSequence.xml";

    private static final String secondarySizeOutOfSequenceFile = "referencedata/persistence/size/secondary/messages/I0022_secondarySizeOutOfSequence.xml";

    private static final String flexibleAttributeOutOfSequenceFile = "referencedata/persistence/flexibleattribute/messages/I0022_flexibleAttributeOutOfSequence.xml";

    public static String getColourOutOfSequenceMessage() {
        return  FileUtils.readFile(colourSizeOutOfSequenceFile);
    }

    public static String getPrimarySizeOutOfSequenceMessage() {
        return  FileUtils.readFile(primarySizeOutOfSequenceFile);
    }

    public static String getSecondarySizeOutOfSequenceMessage() {
        return  FileUtils.readFile(secondarySizeOutOfSequenceFile);
    }

    public static String getFlexibleAttributeOutOfSequenceMessage() {
        return  FileUtils.readFile(flexibleAttributeOutOfSequenceFile);
    }

}
