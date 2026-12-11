package aicore.unit.documentation.buildingapps.procode;

import java.util.ArrayList;
import java.util.List;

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

import aicore.pages.app.AppSettingsPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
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
@ExtendWith(DocumentationVersionCondition.class)
public class CodeAppDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String APP_NAME = "Pro Code App";

	private String timestamp;
	/** The app the current section works on */
	private String appName;
	/** Every app the test created, deleted afterwards */
	private final List<String> createdApps = new ArrayList<>();
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		appName = null;
		createdApps.clear();
		screenshots = new DocumentationScreenshots(page);
	}

	/** Background of the former tests: a new code app, which opens in the code editor */
	private void createCodeApp(Page page) {
		screenshots.start("Building Apps/ProCode");
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Develop in code");
		// a new timestamp per app, as each former test had its own: the apps share a name
		timestamp = CommonUtils.getTimeStampName();
		CreateAppPopupUtils.enterAppName(page, APP_NAME + " " + timestamp);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
		createdApps.add(appName);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// leave any open dialog or editor so the sidebar is reachable for logout
		HomePageUtils.navigateToHomePage(page);
		// @DeleteCreatedTestApp
		for (String createdApp : createdApps) {
			if (createdApp != null && !createdApp.isBlank()) {
				CommonUtils.deleteAppForCleanup(page, createdApp);
			}
		}
		createdApps.clear();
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

	/**
	 * The code editor of a new code app: settings, reactors, member permissions, update project, publishing and the
	 * app directory. Replaces the former tests codeEditorSettingsTab, customReactorAppSettings, openCodeEditorButton,
	 * codeEditorHomeScreen, codeEditorMemberPermission and codeEditorSettingsUpdateProject (one app: all but the first
	 * reopen the app from the App Library), and codeEditorPublishFiles and codeEditorAppDirectory (a second app: both
	 * open index.html in the new app's editor, so they share one).
	 */
	@Test
	@DisplayName("Code App - Documentation for the code editor, its settings, publishing and app directory")
	void codeAppDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("codeEditorSettingsTab", () -> {
					createCodeApp(page);
					// former codeEditorSettingsTab
					UploadCatalogUtils.clickOnSettingsTab(page);
					AddFunctionPageUtils.clickOnAccessControl(page);
					screenshots.captureAndHighlight("testidelement", AppWorkbenchUtils.PROJECT_SETTINGS_TOGGLE_TEST_ID, "Settings");
					screenshots.completeAndCompare("CodeAppSetting");
				}),
				Steps.step("customReactorAppSettings", () -> {
					openCreatedAppFromLibrary(page);
					// app settings are only reachable from the code editor; reactors have their own section
					DragAndDropBlocksPageUtils.clickOnEditButton(page);
					UploadCatalogUtils.clickOnSettingsTab(page);
					AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.REACTORS_SECTION);
					screenshots.captureAndHighlight("card", "Reactors", "AppSettings");
					screenshots.completeAndCompare("CodeAppSetting");
				}),
				Steps.step("openCodeEditorButton", () -> {
					openCreatedAppFromLibrary(page);
					screenshots.captureAndHighlight("testidelement", DragAndDropBlocksPageUtils.EDIT_BUTTON_DATATESTID, "OpenCodeEditor");
					screenshots.completeAndCompare("CodeEditor");
				}),
				Steps.step("codeEditorHomeScreen", () -> {
					openCreatedAppFromLibrary(page);
					DragAndDropBlocksPageUtils.clickOnEditButton(page);
					screenshots.captureScreenshot("CodeEditorHomeScreen");
					screenshots.completeAndCompare("CodeEditor");
				}),
				Steps.step("codeEditorMemberPermission", () -> {
					openCreatedAppFromLibrary(page);
					DragAndDropBlocksPageUtils.clickOnEditButton(page);
					CatalogAccessPageUtility.clickOnSettings(page);
					AddFunctionPageUtils.clickOnAccessControl(page);
					screenshots.captureAndHighlight("text", "Member Permissions", "MemberPermissions");
					screenshots.completeAndCompare("AccessControlMemberPermission");
				}),
				Steps.step("codeEditorSettingsUpdateProject", () -> {
					openCreatedAppFromLibrary(page);
					DragAndDropBlocksPageUtils.clickOnEditButton(page);
					CatalogAccessPageUtility.clickOnSettings(page);
					// "Update Project" is now the "Update App" card of the Import and Export settings
					AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.IMPORT_EXPORT_SECTION);
					screenshots.captureAndHighlight("card", "Update App", "UploadFiles");
					screenshots.completeAndCompare("SettingUpdateProject");
				}),
				Steps.step("codeEditorPublishFiles and codeEditorAppDirectory", () -> {
					// former codeEditorPublishFiles and codeEditorAppDirectory: index.html in a new app's editor
					createCodeApp(page);
					openIndexHtmlInPortalsFolder(page);
					screenshots.captureAndHighlight("button", "Compile and publish the app", "PublishFiles");
					screenshots.completeAndCompare("CodeAppSetting");
					screenshots.captureAndHighlight("role", "group", "AppDirectory");
					screenshots.completeAndCompare("CodeAppSetting");
				}));
	}
}
