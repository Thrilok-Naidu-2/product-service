package com.marksandspencer.extractor.domain.persistence.referencedata;

import java.time.Instant;
import java.util.List;

import static java.util.Arrays.asList;

public class ColoursFactory {

	public static ColourGroup colourGroup(Instant lastUpdatedSource, String messageId, String groupId, String groupCode, List<ColourGroupDescription> groupDescriptions, List<Colour> colours) {
		return new ColourGroup(groupId, groupCode, groupDescriptions, colours, lastUpdatedSource, messageId);
	}
	
	public static ColourGroupDescription groupDescription(String language, String description) {
		return new ColourGroupDescription(language, description);
	}
	
	public static Colour colour(String code, ColourDescription... descriptions) {
		return new Colour(code, asList(descriptions));
	}
	
	public static ColourDescription colourDescription(String language, String description, String id) {
		return new ColourDescription(language, description, id);
	}

}