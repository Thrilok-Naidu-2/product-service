package com.marksandspencer.extractor.referencedata.processingorder.testclass;

import com.marksandspencer.extractor.cache.ColourCache;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.handler.referencedata.dataprocessor.ColoursDataProcessor;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.delta.processor.ColoursDeltaProcessor;
import com.marksandspencer.extractor.handler.referencedata.update.ColoursUpdater;
import com.marksandspencer.extractor.handler.referencedata.validate.ColoursChangeValidator;
import com.marksandspencer.extractor.parser.referencedata.ColourParser;
import com.marksandspencer.extractor.repository.referencedata.ColourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
@Profile("asyncTest")
public class ColoursDataProcessorTestClass extends ColoursDataProcessor {

	private static AtomicInteger delayInMs =  new AtomicInteger(2000);

	private static int delayReduceAmount = 1000;

	@Autowired
	public ColoursDataProcessorTestClass(
			final ColourRepository repository,
			final ColourParser parser,
			final ColoursUpdater updater,
			final ColourCache cache,
			final ColoursDeltaProcessor deltaProcessor,
			final ColoursDeltaExtractor deltaExtractor,
			final ColoursChangeValidator changeValidator) {

		super(repository, parser, updater, cache, deltaProcessor, deltaExtractor, changeValidator);
	}

	@Override
	public void processData(final I0022Message i0022Message) {

		try {
			Thread.sleep(getSleepTimeInMs());
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}

		super.processData(i0022Message);
	}

	private long getSleepTimeInMs() {
		return delayInMs.getAndAdd(-1 * delayReduceAmount);
	}

	public static void setDelayInMs(final int delay) {
		delayInMs = new AtomicInteger(delay);
	}

	public static void setDelayReduceAmount(final int amount) {
		delayReduceAmount = amount;
	}
}
