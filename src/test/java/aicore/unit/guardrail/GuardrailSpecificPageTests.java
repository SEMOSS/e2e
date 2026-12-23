package aicore.unit.guardrail;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.GuardrailTestUtils;
import aicore.utils.Steps;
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
	
	/**
	 * One guardrail for every check on its page (was 4 tests, each creating the same guardrail). Each section starts
	 * from the guardrail's page; the first failing section ends the test. The metadata edit comes last.
	 */
	@Test
	@DisplayName("Guardrail page: overview, usage, export, and tags edit")
	public void testGuardrailPage(@PWPage Page page) {
		Steps.run(
				section(page, "Overview", () -> testOverview(page)),
				section(page, "Usage", () -> testUsage(page)),
				section(page, "Export", () -> testExport(page)),
				section(page, "Edit metadata tags", () -> testViewMetadataTags(page)));
	}

	/** A section that starts on the guardrail's page, opened from the guardrail catalog */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			HomePageUtils.navigateToHomePage(page);
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnGuardrail(page);
			GuardrailPageUtils.searchGuardrailCatalog(page, GUARDRAIL_NAME);
			GuardrailPageUtils.selectTheGuardrailCatalog(page, GUARDRAIL_NAME);
			body.execute();
		});
	}

	private void testOverview(Page page) {
		AddDatabasePageUtils.clickOnOverview(page);
		// the Overview shows "None" for an empty description
		String catalogDescription = "None";
		assertTrue(AddCatalogPageBaseUtils.verifyCatalogDescription(page, catalogDescription));
	}
	
	private void testUsage(Page page) {
		ViewUsagePageUtils.clickOnUsageTab(page);
		// guardrails document two channels: the pipeline JSON and Pixel (no Python/Java tabs any more)
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in REST via Pixel"));
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to configure the guardrail pipeline JSON"));
	}
	
	/////////////////// EDIT
	
	private void testViewMetadataTags(Page page) {
		EditMetadataPageUtils.clickEditIcon(page);
		String tagName = "embeddings";
		EditMetadataPageUtils.enterTagName(page, tagName);
		EditMetadataPageUtils.clickOnSubmit(page);
		//TODO fix the toast message check
		List<String> tags = EditModelPageUtils.verifyTagNames(page);
		assertTrue(tags.contains(tagName));
	}
	
	private void testExport(Page page) {
		Path path = GuardrailPageUtils.downloadCatalog(page);
		assertTrue(path.toFile().exists());
		assertTrue( path.toAbsolutePath().getFileName().toString().contains(GUARDRAIL_ID));
	}

	@AfterEach
	void deleteGuardrail(@PWPage Page page) {
		CommonUtils.deleteCatalogForCleanup(page, GUARDRAIL_ID);
	}
}
