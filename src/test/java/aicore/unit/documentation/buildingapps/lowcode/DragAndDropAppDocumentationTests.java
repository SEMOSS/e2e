package aicore.unit.documentation.buildingapps.lowcode;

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
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.LayersPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDropAppDocumentation.feature
 * The first two scenarios have no login tag (native user); the last two are @LoginWithAdmin,
 * so login happens inside each test.
 */
@Tag(TestTags.DOCUMENTATION)
public class DragAndDropAppDocumentationTests extends AbstractPlaywrightTestBase {

	private String timestamp;
	private String appName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		timestamp = CommonUtils.getTimeStampName();
		appName = null;
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// leave any open dialog or editor so the sidebar is reachable for logout
		HomePageUtils.navigateToHomePage(page);
		// @DeleteCreatedTestApp (only the "New Page Icon" scenario creates an app)
		if (appName != null && !appName.isBlank()) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		logout(page);
	}

	private void skipIfVersionMatch(Page page) {
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
	}

	private void openAppLibraryFromHome(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
	}

	@Test
	@DisplayName("Drag and Drop app - Create New App screenshot")
	void createNewAppScreenshot(@PWPage Page page) throws Exception {
		loginNativeAdmin(page);
		skipIfVersionMatch(page);
		screenshots.start("DragAndDrop");
		openAppLibraryFromHome(page);
		screenshots.captureAndHighlight("testidelement", AppPageUtils.CREATE_NEW_APP_DATA_TEST_ID, "CreateNewApp");
		screenshots.completeAndCompare("DragAndDropApp");
	}

	@Test
	@DisplayName("Drag and Drop app - Landing screenshot")
	void landingScreenshot(@PWPage Page page) throws Exception {
		loginNativeAdmin(page);
		skipIfVersionMatch(page);
		screenshots.start("DragAndDrop");
		openAppLibraryFromHome(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		screenshots.captureScreenshot("DragAndDropLanding");
		screenshots.completeAndCompare("DragAndDropApp");
	}

	@Test
	@DisplayName("Documenation- New Page Icon - Drag and Drop app")
	void newPageIconScreenshot(@PWPage Page page) throws Exception {
		loginAdmin(page);
		skipIfVersionMatch(page);
		screenshots.start("DragAndDrop");
		openAppLibraryFromHome(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Accordion Settings Test App" + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
		DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		screenshots.captureAndHighlight("button", "Add page", "NewPage");
		screenshots.completeAndCompare("DragAndDropApp");
	}

	@Test
	@DisplayName("Documentation for Drag And Drop - Create App")
	void createAppFormScreenshot(@PWPage Page page) throws Exception {
		loginAdmin(page);
		skipIfVersionMatch(page);
		screenshots.start("DragAndDrop");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Drag and Drop test" + " " + timestamp);
		CreateAppPopupUtils.enterAppDescription(page, "Test app");
		CreateAppPopupUtils.enterTags(page, "test");
		screenshots.captureScreenshot("CreateApp");
		screenshots.completeAndCompare("DragAndDrop");
	}
}
