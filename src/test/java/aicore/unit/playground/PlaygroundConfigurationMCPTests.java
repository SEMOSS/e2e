package aicore.unit.playground;

import aicore.utils.TestTags;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;

/**
 * Converted from Features/playground/PlaygroundConfigurationMCP.feature.
 */
@Tag(TestTags.REGRESSION)
public class PlaygroundConfigurationMCPTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundConfigurationMCPTests.class);

	private static final String APP_TYPE = "Drag and Drop";
	private static final String APP_NAME = "PlaygroundMCP app";

	private String timestamp;

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		TestResourceTrackerHelper.getInstance().setAppName(null);
		timestamp = CommonUtils.getTimeStampName();

		loginAdmin(page);
		// Background: Playground Configuration tab for Model - add model
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, APP_TYPE);
		addApps(page, 2, APP_TYPE, APP_NAME, "Created for Playground", "MCP");
		// stores the last created app (app1) for @DeleteCreatedTestApp cleanup
		String fetchName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchName.isEmpty(), "Fetched App Name is Empty");
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// @DeleteTestCatalog (no catalog is tracked by this feature, kept for parity)
		deleteTrackedCatalogs(page);
		// @DeleteCreatedTestApp: only the last app (app1) is tracked, delete app0 here
		String app0 = APP_NAME + "0 " + timestamp;
		if (!CommonUtils.deleteAppForCleanup(page, app0)) {
			logger.warn("Failed to delete App: {}", app0);
		}
		deleteCreatedApp(page);
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@DisplayName("Validate Playground Configuration tab for App - add/search MCP APP")
	void addAndSearchMcpAppInConfigurationTab(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.openSettingsPanel(page);
		// full names: earlier runs can leave other "PlaygroundMCP app0 ..." apps behind
		String app0 = APP_NAME + "0 " + timestamp;
		String app1 = APP_NAME + "1 " + timestamp;
		PlaygroundPageUtils.clickOnToolboxDropdown(page);
		PlaygroundPageUtils.clickOverifyMCPAppVisibleInAvailableTools(page, app1);
		PlaygroundPageUtils.verifyAddedMCPAppSelectedList(page, app1);
		PlaygroundPageUtils.saveAddedMCPList(page);
		PlaygroundPageUtils.verifyAddedMCPModelMCPSection(page, app1);
		PlaygroundPageUtils.deleteAddedMCPModelMCPSection(page, app1);
		PlaygroundPageUtils.verifyMCPRemovedToolboxSection(page, app1);
		PlaygroundPageUtils.clickOnToolboxDropdown(page);
		PlaygroundPageUtils.searchAndSelectMCPModel(page, app0);
		PlaygroundPageUtils.verifyAddedMCPAppSelectedList(page, app0);
		PlaygroundPageUtils.saveAddedMCPList(page);
		PlaygroundPageUtils.verifyAddedMCPModelMCPSection(page, app0);
	}

	/**
	 * Mirrors CreateAppUsingDragAndDropSteps "User add {string} app with details ..." - app names are
	 * appName + i + " " + timestamp (the timestamp is appended before CreateAppPopupUtils.enterAppName).
	 */
	private void addApps(Page page, int appCount, String appType, String appName, String appDescription,
			String tag) {
		for (int i = 0; i < appCount; i++) {
			CreateAppPopupUtils.enterAppName(page, appName + i + " " + timestamp);
			CreateAppPopupUtils.enterAppDescription(page, appDescription);
			CreateAppPopupUtils.enterTags(page, tag);
			CreateAppPopupUtils.clickOnCreateButton(page);
			if (i < appCount - 1) {
				MainMenuUtils.openMainMenu(page);
				MainMenuUtils.clickOnOpenAppLibrary(page);
				AppPageUtils.clickOnCreateNewAppButton(page);
				CreateAppPopupUtils.clickOnGetStartedButton(page, appType);
			}
		}
	}

	/** Deletes the app created by this test */
	private void deleteCreatedApp(Page page) {
		try {
			String appName = TestResourceTrackerHelper.getInstance().getAppName();
			if (appName != null && !appName.isBlank()) {
				boolean deleted = CommonUtils.deleteAppForCleanup(page, appName);
				if (deleted) {
					logger.info("App deleted successfully. Name: {}", appName);
				} else {
					logger.warn("Failed to delete App: {}", appName);
				}
			} else {
				logger.warn("App name not available for deletion.");
			}
		} finally {
			TestResourceTrackerHelper.getInstance().setAppName(null);
		}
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
