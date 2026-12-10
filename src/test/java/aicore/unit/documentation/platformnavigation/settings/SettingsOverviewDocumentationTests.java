package aicore.unit.documentation.platformnavigation.settings;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.settings.SettingsPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/Settings/SettingsOverviewDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation
 * The created 'Test app' is deleted in tearDown.
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class SettingsOverviewDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String APP_SETTINGS_CARD = "App, Agent, & Skill Settings";

	private String timestamp;
	private String appName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		appName = null;
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		if (appName != null && !appName.isBlank()) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		logout(page);
	}

	@Test
	@DisplayName("View Settings Overview")
	void viewSettingsOverview(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Settings Overview");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Test app" + " " + timestamp);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.enterTags(page, "Test1, Test2");
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Settings");
		MainMenuUtils.clickOnOpenSettings(page);
		screenshots.captureAndHighlight("button", "Skill Settings", "App Settings");
		SettingsPageUtils.checkCardVisible(page, APP_SETTINGS_CARD);
		SettingsPageUtils.clickOnCard(page, APP_SETTINGS_CARD);
		// User enables admin mode
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		}
		screenshots.captureScreenshot("App Settings Page");
		CreateAppPopupUtils.selectApp(page, "Test app", timestamp);
		screenshots.captureAndHighlight("button", "Delete");
		screenshots.captureScreenshot("App Details");
		SettingsPageUtils.clickOnTab(page, "Pending Requests");
		screenshots.captureScreenshot("Pending Requests");
		SettingsPageUtils.clickOnTab(page, "Data Apps");
		screenshots.captureScreenshot("Data Apps");
		screenshots.captureAndHighlight("heading", "Update Project");
		screenshots.completeAndCompare("Settings Overview");
	}
}
