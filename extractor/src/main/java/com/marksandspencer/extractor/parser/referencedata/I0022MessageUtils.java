package com.marksandspencer.extractor.parser.referencedata;

import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.domain.mq.I0022Message.CharacteristicsBasicData;
import com.marksandspencer.extractor.domain.mq.I0022Message.IDoc;
import com.marksandspencer.extractor.domain.persistence.referencedata.ReferenceDataType;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Component
public class I0022MessageUtils {

	public String getMessageTypeCode(I0022Message i0160Message) {
		//It is assumed that all message has at least 1 idocs and all idocs has the same <charType> that specified the message type (for the whole message)
		return i0160Message.getPayload().getCharacteristicsStorage().getIdocs().get(0).getCharacteristicsBasicData().getCharType().trim();
	}

	public ReferenceDataType getReferenceDataType(I0022Message i0160Message) {
		String charType = getMessageTypeCode(i0160Message);
		return ReferenceDataType.fromCode(charType);
	}

	public String getMessageId(I0022Message i0160Message) {
		return i0160Message.getHeader().getMessageId();
	}

	public String getCreatedAt(I0022Message i0160Message) {
		return i0160Message.getHeader().getCreatedAt();
	}

	public List<CharacteristicsBasicData> getBasicData(I0022Message i0160Message) {
		return i0160Message.getPayload().getCharacteristicsStorage().getIdocs().stream().map(IDoc::getCharacteristicsBasicData).collect(toList());
	}

}
