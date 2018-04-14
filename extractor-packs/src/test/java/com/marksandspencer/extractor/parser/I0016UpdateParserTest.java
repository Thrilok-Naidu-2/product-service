package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductPackConstants;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.domain.persistence.ProductPackEnums;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.hamcrest.collection.IsEmptyCollection;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;

public class I0016UpdateParserTest {

	private static final String DIS = "DIS" ;

	private final String barcodeLong = "12312312312312";

	private I0016UpdateParser i0016UpdateParser = new I0016UpdateParser();

	private static final String PACK_ID = "111111220000000898DIS";

	private static final String PRODUCT_ID = "111111220000000898";

	private static final int ONE = 1;

	private static final int ZERO = 0;

	private static final String ONE_POINT_ZERO = "1.000";

	private static final String FOUR_HUNDRED_POINT_ZERO = "400.0000";

	private static final String UoDISO = "CMT";

	private static final String WEIGHT_UoM_ISO = "KGM";

	private static final String VOLUME_UoM_ISO = "CMQ";


	@Before
	public void setUp() {
		ReflectionTestUtils.setField(i0016UpdateParser, "commonUtils", new CommonUtils());
	}


	@Test
	public void shouldSetProductPack() {
		final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UoM_DIS);
		final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
		validateProductPackRequiredAttributes(resultProductPackList);
	}

	@Test
	public void shouldNotSetProductPackWhereUoMIsKG() {
		final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UoM_KG);
		final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
		assertThat(resultProductPackList, IsEmptyCollection.empty());
	}

	@Test
	public void shouldNotSetProductPackWhereUoMIsEA() {
		final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UoM_EA);
		final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
		assertThat(resultProductPackList, IsEmptyCollection.empty());
	}

	@Test
	public void shouldNotSetProductPackWhereUoMIsPOR() {
		final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UoM_POR);
		final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
		assertThat(resultProductPackList, IsEmptyCollection.empty());
	}

	private I0016Message createSapMessageForPack(final String uomName) {
		final I0016Message sapMessage = I0016MessageCreator.createBareMinimumI0016Message();
		final List<I0016Message.Uom> list = I0016MessageCreator.createUomListForPack(uomName);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setBaseUoM(DIS);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setPoUoM(DIS);
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setUomList(list);
		final List<I0016Message.FoodsTrayWeight> foodsTrayWeight = I0016MessageCreator.createFoodTrayWeight();
		sapMessage.getPayload().getArticleHeader().getArticle().get(0).setFoodsTrayWeight(foodsTrayWeight);
		return sapMessage;
	}

	private void validateProductPackRequiredAttributes(final List<ProductPack> resultProductPackList) {
		assertEquals(PACK_ID, resultProductPackList.get(0).getPackID());
		assertEquals(PRODUCT_ID, resultProductPackList.get(0).getProductId());
		assertEquals(ProductPackEnums.TradeItemFormat.DISPLAY_PACK, resultProductPackList.get(0).getTradeItemFormat());
		assertEquals(ONE, resultProductPackList.get(0).getQuantityUnits());
		validateProductPackVersionAttributes(resultProductPackList.get(0).getPackVersion());
	}

	private void validateProductPackVersionAttributes(final List<ProductPack.PackVersion> packVersion) {
		assertEquals(ZERO, packVersion.get(0).getVersion());
		assertEquals(ONE_POINT_ZERO, packVersion.get(0).getDepth());
		assertEquals(ONE_POINT_ZERO, packVersion.get(0).getHeight());
		assertEquals(ONE_POINT_ZERO, packVersion.get(0).getWidth());
		assertEquals(UoDISO, packVersion.get(0).getUnitsOfDimension());
		assertEquals(FOUR_HUNDRED_POINT_ZERO, packVersion.get(0).getNetWeight());
		assertEquals(FOUR_HUNDRED_POINT_ZERO, packVersion.get(0).getGrossWeight());
		assertEquals(WEIGHT_UoM_ISO, packVersion.get(0).getUnitsOfWeight());
		assertEquals(ONE_POINT_ZERO, packVersion.get(0).getVolume());
		assertEquals(VOLUME_UoM_ISO, packVersion.get(0).getUnitsOfVolume());
		assertEquals(barcodeLong, packVersion.get(0).getBarcodes().getgTIN().get(0));
	}

	@Test
	public void shouldNotSetPackIdForProductWhereUoMIsKG() {
		final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UoM_KG);
		final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
		assertThat(resultProductPackList, IsEmptyCollection.empty());
	}

	@Test
	public void shouldNotSetPackIdForProductWhereUoMIsEA() {
		final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UoM_EA);
		final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
		assertThat(resultProductPackList, IsEmptyCollection.empty());
	}

	@Test
	public void shouldNotSetPackIdForProductWhereUoMIsPOR() {
		final I0016Message sapMessage = createSapMessageForPack(ProductPackConstants.UoM_POR);
		final List<ProductPack> resultProductPackList = i0016UpdateParser.parseMessageToProductPack(sapMessage);
		assertThat(resultProductPackList, IsEmptyCollection.empty());
	}
}