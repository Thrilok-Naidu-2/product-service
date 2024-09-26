package com.marksandspencer.extractor.handler.referencedata.lookup.extractor;

import com.marksandspencer.extractor.domain.persistence.referencedata.Colour;
import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.marksandspencer.extractor.handler.referencedata.delta.extractor.DeltaExtractorUtils.listOf;
import static java.util.stream.Collectors.toMap;

@Component
public class ColoursLookupDataExtractor {

    public Map<String, Colour> extractLookupData(List<? extends ColourGroup> referenceData) {
        return referenceData.stream().flatMap(cg -> listOf(cg.getColours()).stream()).collect(toMap(Colour::getCode, Function.identity()));
    }

}
