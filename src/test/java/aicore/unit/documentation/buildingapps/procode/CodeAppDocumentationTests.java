package aicore.unit.documentation.buildingapps.procode;

import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.app.AppSettingsPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.AppWorkbenchUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.UploadCatalogUtils;
import aicore.utils.page.app.CreateAppPopupUtils;

/*
 * Converted from Features/Documentation/Building Apps/ProCode/CodeAppDocumentation.feature
 */
@Tag(TestTags.DOCUMENTATION)
public class CodeAppDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String APP_NAME = "Pro Code App";

	private String timestamp;
	private String appName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		appName = null;
		screenshots = new DocumentationScreenshots(page);

		// Background: Create code app
		screenshots.start("Building Apps/ProCode");
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Develop in code");
		CreateAppPopupUtils.enterAppName(page, APP_NAME + " " + timestamp);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// leave any open dialog or editor so the sidebar is reachable for logout
		HomePageUtils.navigateToHomePage(page);
		// @DeleteCreatedTestApp
		if (appName != null && !appName.isBlank()) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		logout(page);
	}

	private void skipIfVersionMatch(Page page) {
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
	}

	private void openCreatedAppFromLibrary(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnAppCard(page, appName, "");
	}

	private void openIndexHtmlInPortalsFolder(Page page) {
		UploadCatalogUtils.userCanSeeFolder(page, "portals");
		UploadCatalogUtils.userSelectTheFolder(page, "portals");
		UploadCatalogUtils.userCanSeeFile(page, "index.html");
		UploadCatalogUtils.userSelectTheFile(page, "index.html");
	}

	@Test
	@DisplayName("Code App - Documentation for Custom Reactor App Settings")
	void customReactorAppSettings(@PWPage Page page) throws Exception {
		openCreatedAppFromLibrary(page);
		// app settings are only reachable from the code editor; reactors have their own section
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		UploadCatalogUtils.clickOnSettingsTab(page);
		AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.REACTORS_SECTION);
		screenshots.captureAndHighlight("card", "Reactors", "AppSettings");
		screenshots.completeAndCompare("CodeAppSetting");
	}

	@Test
	@DisplayName("Capture a screenshot of the OpenCodeEditor for documentation.")
	void openCodeEditorButton(@PWPage Page page) throws Exception {
		openCreatedAppFromLibrary(page);
		screenshots.captureAndHighlight("testidelement", DragAndDropBlocksPageUtils.EDIT_BUTTON_DATATESTID, "OpenCodeEditor");
		screenshots.completeAndCompare("CodeEditor");
	}

	@Test
	@DisplayName("Capture a screenshot of the OpenCodeEditor for documentation.")
	void codeEditorHomeScreen(@PWPage Page page) throws Exception {
		openCreatedAppFromLibrary(page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		screenshots.captureScreenshot("CodeEditorHomeScreen");
		screenshots.completeAndCompare("CodeEditor");
	}

	@Test
	@DisplayName("Capture the screenshot of Code Editor - Member Permission for code app")
	void codeEditorMemberPermission(@PWPage Page page) throws Exception {
		openCreatedAppFromLibrary(page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		CatalogAccessPageUtility.clickOnSettings(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		screenshots.captureAndHighlight("text", "Member Permissions", "MemberPermissions");
		screenshots.completeAndCompare("AccessControlMemberPermission");
	}

	@Test
	@DisplayName("Capture the screenshot of Code Editor - Upload File for code app")
	void codeEditorSettingsUpdateProject(@PWPage Page page) throws Exception {
		openCreatedAppFromLibrary(page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		CatalogAccessPageUtility.clickOnSettings(page);
		// "Update Project" is now the "Update App" card of the Import and Export settings
		AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.IMPORT_EXPORT_SECTION);
		screenshots.captureAndHighlight("card", "Update App", "UploadFiles");
		screenshots.completeAndCompare("SettingUpdateProject");
	}

	@Test
	@DisplayName("Capture the screenshot of Code Editor - Upload File for code app")
	void codeEditorSettingsTab(@PWPage Page page) throws Exception {
		UploadCatalogUtils.clickOnSettingsTab(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		screenshots.captureAndHighlight("testidelement", AppWorkbenchUtils.PROJECT_SETTINGS_TOGGLE_TEST_ID, "Settings");
		screenshots.completeAndCompare("CodeAppSetting");
	}

	@Test
	@DisplayName("Capture the screenshot of Code Editor - Upload File for code app")
	void codeEditorPublishFiles(@PWPage Page page) throws Exception {
		openIndexHtmlInPortalsFolder(page);
		screenshots.captureAndHighlight("button", "Compile and publish the app", "PublishFiles");
		screenshots.completeAndCompare("CodeAppSetting");
	}

	@Test
	@DisplayName("Capture the screenshot of Code Editor - Upload File for code app")
	void codeEditorAppDirectory(@PWPage Page page) throws Exception {
		openIndexHtmlInPortalsFolder(page);
		screenshots.captureAndHighlight("role", "group", "AppDirectory");
		screenshots.completeAndCompare("CodeAppSetting");
	}
}
