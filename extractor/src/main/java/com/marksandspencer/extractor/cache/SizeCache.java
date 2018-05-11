package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.referencedata.Size;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCacheKey;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeDescription;
import com.marksandspencer.extractor.domain.persistence.referencedata.SizeRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.marksandspencer.extractor.utils.ReferenceDataUtils.as2PaddedIntegerString;
import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;
import static java.util.stream.Collectors.toList;

public abstract class SizeCache<T extends SizeCategory>  implements ApplicationListener<ApplicationReadyEvent>, ReferenceDataCache {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final MongoRepository<T, String> sizeRepository;

    private volatile Map<SizeCacheKey, Size> sizeDetails;


    public SizeCache(MongoRepository<T, String> sizeRepository) {
        this.sizeRepository = sizeRepository;

    }

    public Size getSize(final SizeCacheKey sizeCacheKey) {
        if (sizeDetails == null) {
            refresh();
        }
        return sizeDetails != null ? sizeDetails.get(sizeCacheKey) : null;

    }

    @Override
    public void refresh() {
        logger.info("Refreshing cache.");

        try {
            List<T> sizeCategories = sizeRepository.findAll();
            if (notEmptyCollection(sizeCategories)) {
                List<SizeRange> ranges = sizeCategories.parallelStream().flatMap(this::getRanges).collect(toList());
                final Map<SizeCacheKey, Size> sizeInfo = reconstructRangeWithSizes(ranges);
                sizeDetails = sizeInfo;

                logger.info("Cache refreshed.");
            } else {
                logger.error("No Size data is found to load/reload the cache");
            }
        } catch (Exception e) {
            logger.error("Error occurred while refreshing the Size Cache.", e);
            throw e;
        }
    }

    @Override
    public void clear() {
        sizeDetails = null;
    }

    private Stream<SizeRange> getRanges(final T sizeCategory) {
        Stream<SizeRange>  ranges = null;
        if (notEmptyCollection(sizeCategory.getRanges())) {
            ranges = sizeCategory.getRanges().stream().filter(range -> notEmptyCollection(range.getSizes()));
        }

        return ranges;
    }

    private Map<SizeCacheKey, Size> reconstructRangeWithSizes(final List<SizeRange> ranges) {

        final Map<SizeCacheKey, Size> sizeInfo = new HashMap<>();
        ranges.forEach(range -> constructSize(range, sizeInfo));

        return sizeInfo;
    }

    private void constructSize(final SizeRange range, final Map<SizeCacheKey, Size> sizeInfo) {

        range.getSizes().forEach(size -> mapSizeRangeKeyWithSize(range, size, sizeInfo));
    }

    private void mapSizeRangeKeyWithSize(final SizeRange range, final Size size, Map<SizeCacheKey, Size> sizeInfo) {

        size.getDescriptions().forEach(sizeDesc -> addSizeInfo(sizeInfo, range, sizeDesc, size));

    }

    private void addSizeInfo(final Map<SizeCacheKey, Size> sizeInfo, final SizeRange range, final SizeDescription sizeDesc, final Size size) {
        final SizeCacheKey sizeCacheKey = getSizeRangeKey(range, sizeDesc);

        if (!sizeInfo.containsKey(sizeCacheKey)) {
            sizeInfo.put(sizeCacheKey, size);
        } else {
            logger.error("Duplicate Range Code: " +  range.getRangeCode() + " and Size DescriptionId: " + sizeDesc.getId() + " exists.");
            sizeInfo.put(sizeCacheKey, null);
        }
    }

    /* The below code will strip of leading zeros from Description Id and return the value ex: 000009 will return as 09 .
       If any case the description id contains only zeros- Ex- 000000 it will return as 00.
       If the return value is single char , it will form the two char description id by appending '0' to compare against the I0016 PrimSizeIndex which is of 2 char value.
    */
    private SizeCacheKey getSizeRangeKey(final SizeRange range, final SizeDescription sizeDesc) {
        String sizeDescUpdated = null;

        if (sizeDesc != null) {
            sizeDescUpdated = as2PaddedIntegerString(sizeDesc.getId());
        }

        return new SizeCacheKey(range.getRangeCode(), sizeDescUpdated);
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        refresh();
    }

}

