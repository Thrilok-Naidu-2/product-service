package com.marksandspencer.extractor.cache;


import com.marksandspencer.extractor.domain.persistence.referencedata.SecondarySizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRangeKey;
import com.marksandspencer.extractor.repository.SecondarySizeRepository;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;
import static java.util.stream.Collectors.toList;

@Component
public class SecondarySizeCache implements ApplicationListener<ApplicationReadyEvent> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final SecondarySizeRepository secondarySizeRepository;

    private volatile Map<SizeRangeKey, Size> sizeDetails;

    @Autowired
    public SecondarySizeCache(SecondarySizeRepository secondarySizeRepository) {
        this.secondarySizeRepository = secondarySizeRepository;
    }


    public Size getSize(final SizeRangeKey sizeRangeKey) {
        if (sizeDetails == null) {
            refresh();
        }
        Size size =  sizeDetails.get(sizeRangeKey);

        return size;
    }

    public void refresh() {

        List<SecondarySizeCategory> secondarySizeCategories = secondarySizeRepository.findAll();

        List<SizeRange> ranges = secondarySizeCategories.parallelStream().flatMap(this::getRanges).filter(Objects::nonNull).collect(toList());

        final Map<SizeRangeKey, Size> sizeInfo = reconstructRangeWithSizes(ranges);

        sizeDetails = sizeInfo;

    }

    private Stream<SizeRange> getRanges(final SecondarySizeCategory secondarySizeCategory) {
        Stream<SizeRange>  ranges = null;
        if (notEmptyCollection(secondarySizeCategory.getRanges())) {
            ranges = secondarySizeCategory.getRanges().stream().filter(range -> notEmptyCollection(range.getSizes()));
        }

        return ranges;
    }

    private Map<SizeRangeKey, Size> reconstructRangeWithSizes(final List<SizeRange> ranges) {

        final Map<SizeRangeKey, Size> sizeInfo = new HashMap<>();
        ranges.forEach(range -> constructSize(range, sizeInfo));

        return sizeInfo;
    }


    private void constructSize(final SizeRange range, final Map<SizeRangeKey, Size> sizeInfo) {

        range.getSizes().forEach(size -> mapSizeRangeKeyWithSize(range, size, sizeInfo));
    }



    private void mapSizeRangeKeyWithSize(final SizeRange range, final Size size, Map<SizeRangeKey, Size> sizeInfo) {

        size.getDescriptions().forEach(sizeDesc -> addSizeInfo(sizeInfo, range, sizeDesc, size));

    }



    private void addSizeInfo(final Map<SizeRangeKey, Size> sizeInfo,  final SizeRange range, final SizeDescription sizeDesc, final Size size) {
        final SizeRangeKey sizeRangeKey = getSizeRangeKey(range, sizeDesc);
        if (!sizeInfo.containsKey(sizeRangeKey)) {
            sizeInfo.put(sizeRangeKey, size);
        } else {
            logger.error("Duplicate Secondary Range Code: " +  range.getRangeCode() + " and Size DescriptionId: " + sizeDesc.getId() + " exists.");
            sizeInfo.put(sizeRangeKey, null);
        }
    }

    /* The below code will strip of leading zeros from Description Id and return the value ex: 000009 will return as 09 .
       If any case the description id contains only zeros- Ex- 000000 it will return as 00.
       If the return value is single char , it will form the two char description id by appending '0' to compare against the I0016 PrimSizeIndex which is of 2 char value.
    */
    private SizeRangeKey getSizeRangeKey(final SizeRange range, final SizeDescription sizeDesc) {
        String strPattern = "^0+(?!$)";
        String sizeDescUpdated = null;
        String zeroStr = "0";

        if (sizeDesc != null && StringUtils.isNotBlank(sizeDesc.getId())) {
            sizeDescUpdated =   sizeDesc.getId().replaceAll(strPattern, "");
            if (sizeDescUpdated.length() == 1) {
                sizeDescUpdated = zeroStr + sizeDescUpdated;
            }
        }

        return new SizeRangeKey(range.getRangeCode(), sizeDescUpdated);
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }

}
