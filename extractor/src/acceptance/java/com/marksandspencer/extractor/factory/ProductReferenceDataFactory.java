package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.files.FileUtils;
import org.springframework.stereotype.Component;

@Component
public class ProductReferenceDataFactory {

    private static final String i0022Message_colour_insertMessage = "referencedata/persistence/colour/messages/I0022-colour-default.xml";

    private static final String i0022Message_primarySize_insertMessage = "referencedata/persistence/size/primary/messages/I022-primary-size-default.xml";

    private static final String i0022Message_secondarySize_insertMessage = "referencedata/persistence/size/secondary/messages/I022-secondary-size-default.xml";


    public static String getI022Message_colourCompleteMessage() {
        return  FileUtils.readFile(i0022Message_colour_insertMessage);
    }

    public static String getI022Message_primarySizeCompleteMessage() {
        return  FileUtils.readFile(i0022Message_primarySize_insertMessage);
    }

    public static String getI022Message_secondarySizeCompleteMessage() {
        return  FileUtils.readFile(i0022Message_secondarySize_insertMessage);
    }


}
