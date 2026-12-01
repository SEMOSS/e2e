package aicore.unit.guardrail;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.GuardrailTestUtils;
import aicore.utils.ViewUsagePageUtils;
import aicore.utils.annotations.PWPage;

public class GuardrailSpecificPageTests extends AbstractPlaywrightTestBase {

	private String GUARDRAIL_ID = null;
	private String GUARDRAIL_NAME = null;


	@BeforeEach
	public void setup(@PWPage Page page) throws IOException {
		loginNativeAdmin(page);
		String timestamp = CommonUtils.getTimeStampName();
		GUARDRAIL_NAME = "guardrail" + timestamp;
		GUARDRAIL_ID = GuardrailTestUtils.createGlinerGuardrail(page, GUARDRAIL_NAME);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		// test search
		GuardrailPageUtils.searchGuardrailCatalog(page, GUARDRAIL_NAME);
		GuardrailPageUtils.selectTheGuardrailCatalog(page, GUARDRAIL_NAME);
	}
	
	@Test
	public void testOverview(@PWPage Page page) {
		AddDatabasePageUtils.clickOnOverview(page);
		// the Overview shows "None" for an empty description
		String catalogDescription = "None";
		assertTrue(AddCatalogPageBaseUtils.verifyCatalogDescription(page, catalogDescription));
	}
	
	@Test
	public void testUsage(@PWPage Page page) {
		ViewUsagePageUtils.clickOnUsageTab(page);
		// guardrails document two channels: the pipeline JSON and Pixel (no Python/Java tabs any more)
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in REST via Pixel"));
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to configure the guardrail pipeline JSON"));
	}
	
	/////////////////// EDIT
	
	@Test
	public void testEdit(@PWPage Page page) throws IOException, InterruptedException {
		EditMetadataPageUtils.clickEditIcon(page);
		EditMetadataPageUtils.clickOnClose(page);
	}
	
	@Test
	public void testViewMetadataTags(@PWPage Page page) throws IOException {
		EditMetadataPageUtils.clickEditIcon(page);
		String tagName = "embeddings";
		EditMetadataPageUtils.enterTagName(page, tagName);
		EditMetadataPageUtils.clickOnSubmit(page);
		//TODO fix the toast message check
//		AddCatalogPageBaseUtils.verifyEditSuccessfullToastMessage(page);
		List<String> tags = EditModelPageUtils.verifyTagNames(page);
		assertTrue(tags.contains(tagName));
	}
	
	@Test
	public void testExport(@PWPage Page page) {
		Path path = GuardrailPageUtils.downloadCatalog(page);
		assertTrue(path.toFile().exists());
		assertTrue( path.toAbsolutePath().getFileName().toString().contains(GUARDRAIL_ID));
	}

	@AfterEach
	void deleteGuardrail(@PWPage Page page) {
		CommonUtils.deleteCatalogForCleanup(page, GUARDRAIL_ID);
	}
}
