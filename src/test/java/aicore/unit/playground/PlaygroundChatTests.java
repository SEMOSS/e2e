package aicore.unit.playground;

import aicore.utils.TestTags;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.CatalogSetupUtils;

/**
 * Converted from Features/playground/PlaygroundChat.feature.
 */
@Tag(TestTags.REGRESSION)
@Tag(TestTags.NEEDS_LLM)
public class PlaygroundChatTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundChatTests.class);

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();

		loginAdmin(page);
		// Background: Validate Playground Home page chat - check prompt response
		// the model, through the API (setup, not under test)
		CatalogSetupUtils.uploadCatalogZip(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL,
				TestResources.LLAMA3_70B_INSTRUCT_NAME, TestResources.LLAMA3_70B_INSTRUCT_ZIP);
		HomePageUtils.navigateToHomePage(page);
		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// @DeleteTestCatalog. The feature's "@DeleteCreatedTestApp." tag (trailing period) never matched the
		// app-delete hook, and this scenario creates no app, so there is no app cleanup.
		deleteTrackedCatalogs(page);
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@DisplayName("Validate Playground chat validations - add/remove history prompt")
	void validatePlaygroundChatPrompt(@PWPage Page page) {
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, "How can I help you today?");
		PlaygroundPageUtils.verifyButtonIsDisabled(page, "Ask the AI");
		PlaygroundPageUtils.enterPromptInTextarea(page, "tell me a joke");
		PlaygroundPageUtils.verifyButtonIsEnabled(page, "Ask the AI");
		PlaygroundPageUtils.clickOnChatInterfaceButton(page, "Ask the AI");
		PlaygroundPageUtils.waitForModelResponse(page);
		PlaygroundPageUtils.verifyModelResponseDisplayed(page);
		PlaygroundPageUtils.clickOnSidebarToggleButton(page);
		// The sidebar history verify/hover/delete steps are commented out in the source feature.
	}


	/** Deletes the catalogs created by this test */
	private void deleteTrackedCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (id != null && !id.isBlank()) {
					boolean deleted = CommonUtils.deleteCatalogForCleanup(page, id);
					if (deleted) {
						logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
					} else {
						logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
					}
				} else {
					logger.warn("Catalog ID not available for Type: {}", type);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
