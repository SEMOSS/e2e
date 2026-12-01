package aicore.unit.documentation.platformnavigation;

import aicore.pages.app.AppSettingsPageUtils;
import aicore.utils.TestTags;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.database.AddDatabaseFormUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.settings.SettingsPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/AppLibraryDocumentation.feature
 * All scenarios: @LoginWithAdmin @SkipIfVersionMatch @Documentation. Scenarios that create resources carry
 * @DeleteCreatedTestApp and/or @DeleteTestCatalog; the cleanup in tearDown only deletes resources tracked during
 * the current test, so it is a no-op for the scenarios without those tags.
 */
@Tag(TestTags.DOCUMENTATION)
public class AppLibraryDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(AppLibraryDocumentationTests.class);

	private static final String APP_SETTINGS_CARD = "App, Agent, & Skill Settings";
	private static final String WELCOME_TEXT = "Welcome to the UI Builder! Drag and drop blocks to use in your app.";

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		TestResourceTrackerHelper.getInstance().setAppName(null);
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		deleteCreatedTestApp(page);
		deleteTestCatalogs(page);
		logout(page);
	}

	@Test
	@DisplayName("Creating a new app")
	void creatingANewApp(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/App Library");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Apps");
		MainMenuUtils.clickOnOpenAppLibrary(page);
		screenshots.captureAndHighlight("button", "Discoverable");
		screenshots.captureAndHighlight("testidelement", AppPageUtils.CREATE_NEW_APP_DATA_TEST_ID, "Create New App");
		screenshots.captureAndHighlight("SearchBar", "Search");
		AppPageUtils.clickOnCreateNewAppButton(page);
		screenshots.captureAndHighlight("appTypeTile", "Drag and drop blocks", "Start build with a template");
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Travel Itinerary" + " " + timestamp);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.enterTags(page, "travel planner, itinerary creator");
		screenshots.captureScreenshot("New App Popup");
		CreateAppPopupUtils.clickOnCreateButton(page);
		String appName = fetchAppName(page);
		screenshots.captureAndHighlight("button", "Preview App");
		screenshots.captureAndHighlight("button", "Save App");
		screenshots.captureAndHighlight("button", "Share App");
		CreateAppPopupUtils.clickOnShareAppButton(page);
		screenshots.captureAndHighlight("button", "Copy");
		CreateAppPopupUtils.clickOnIframeButton(page);
		screenshots.captureAndHighlight("copycta", "CopyURL");
		CreateAppPopupUtils.clickOnCloseButton(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		Assertions.assertTrue(AppPageUtils.isAppDisplayedOnPage(page, appName, ""), "Application is not displayed on page");
		AppPageUtils.clickOnAppCard(page, appName, "");
		// Export moved into the header's Actions menu
		screenshots.captureAndHighlight("button", "Actions", "Export");
		screenshots.captureAndHighlight("button", "Edit");
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		CatalogAccessPageUtility.clickOnSettings(page);
		screenshots.captureAndHighlight("button", "Access Control");
		AppSettingsPageUtils.clickOnAccessControlButton(page);
		screenshots.captureAndHighlight("text", "Pending Requests");
		// the app's details (description, tags) are edited in its Settings tab
		EditMetadataPageUtils.clickEditIcon(page);
		screenshots.captureFormScreenshot("App Edit Options");
		EditMetadataPageUtils.clickOnClose(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		screenshots.captureAndHighlight("button", "Upload");
		CreateAppPopupUtils.clickOnUploadButton(page);
		screenshots.captureScreenshot("Uploading App");
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Settings");
		MainMenuUtils.clickOnOpenSettings(page);
		screenshots.captureAndHighlight("button", "Skill Settings", "App Settings");
		SettingsPageUtils.checkCardVisible(page, APP_SETTINGS_CARD);
		SettingsPageUtils.clickOnCard(page, APP_SETTINGS_CARD);
		enablesAdminMode(page);
		screenshots.captureScreenshot("App Settings Page");
		CreateAppPopupUtils.selectApp(page, "Travel Itinerary", timestamp);
		screenshots.captureAndHighlight("button", "Delete");
		screenshots.completeAndCompare("Settings Overview");
	}

	@Test
	@DisplayName("Documentation for App Homepage")
	void documentationForAppHomepage(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		screenshots.captureAndHighlight("testidelement", AppPageUtils.CREATE_NEW_APP_DATA_TEST_ID, "AppHomepage");
		screenshots.completeAndCompare("App Homepage");
	}

	@Test
	@DisplayName("Documentation for Create New App - Home Page")
	void documentationForCreateNewAppHomePage(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		screenshots.captureAndHighlight("testidelement", AppPageUtils.CREATE_NEW_APP_DATA_TEST_ID, "AppHomepage");
		screenshots.completeAndCompare("AppHomePage");
	}

	@Test
	@DisplayName("Documentation for Create App Page")
	void documentationForCreateAppPage(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		screenshots.captureScreenshot("AB14");
	}

	@Test
	@DisplayName("Documentation for Create App Page")
	void documentationForCreateAppPageConstructAnAgent(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Construct an agent");
		screenshots.captureScreenshot("AB15");
	}

	@Test
	@DisplayName("Documentation for Create New App - Home Page")
	void documentationForCreateNewAppHomePageDuplicate(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		screenshots.captureAndHighlight("testidelement", AppPageUtils.CREATE_NEW_APP_DATA_TEST_ID, "AppHomepage");
		screenshots.completeAndCompare("AppHomePage");
	}

	@Test
	@DisplayName("Documentation for Create new App - NB5 screenshot")
	void documentationForCreateNewAppNB5Screenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		createDiabetesDatabaseAndDragAndDropApp(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "adding_numbs");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Query Builder");
		NotebookPageUtils.selectDatabaseFromDropdown(page, "diabetes");
		NotebookPageUtils.selectAllColumns(page);
		NotebookPageUtils.clickOnImportButton(page);
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.selectTypeFromDropdown(page, "Python");
		NotebookPageUtils.enterDataLimit(page, "20");
		NotebookPageUtils.clickOnRunCellButton(page);
		screenshots.captureScreenshot("NB5");
		screenshots.completeAndCompare("CreateNewAppNB5");
	}

	@Test
	@DisplayName("Documentation for App Library - Create new App - NB6 screenshot")
	void documentationForAppLibraryCreateNewAppNB6Screenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		createDiabetesDatabaseAndDragAndDropApp(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "adding_numbs");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		// The feature passes this code through a Cucumber {string}; "\n" is NOT unescaped there, so the literal
		// backslash-n characters are sent (only \" is unescaped).
		NotebookPageUtils.enterCodeInQuery(page, "from ai_server import ModelEngine\\nmodel = ModelEngine(engine_id =\\n\"4acbe913-df40-4ac0-b23a-da5ad91b172\")\\n\\n# Generation\\n5 question = \"{prompt}\"\\n6 output = model.ask(question = question, param_dict=");
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Query Builder");
		NotebookPageUtils.selectDatabaseFromDropdown(page, "diabetes");
		NotebookPageUtils.selectAllColumns(page);
		NotebookPageUtils.clickOnImportButton(page);
		NotebookPageUtils.selectTypeFromDropdown(page, "Python");
		NotebookPageUtils.enterDataLimit(page, "20");
		NotebookPageUtils.clickOnRunCellButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptionsOnCurrentCell(page);
		NotebookPageUtils.clickTransformationOnCurrentCell(page);
		screenshots.captureScreenshot("NB6");
		screenshots.completeAndCompare("CreateNewAppNB6");
	}

	@Test
	@DisplayName("Documentation for App Library - Create new App - NB7 screenshot")
	void documentationForAppLibraryCreateNewAppNB7Screenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		createDiabetesDatabaseAndDragAndDropApp(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "prompt_output");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Query Builder");
		NotebookPageUtils.selectDatabaseFromDropdown(page, "diabetes");
		NotebookPageUtils.selectAllColumns(page);
		NotebookPageUtils.clickOnImportButton(page);
		NotebookPageUtils.selectTypeFromDropdown(page, "Python");
		NotebookPageUtils.enterDataLimit(page, "20");
		NotebookPageUtils.clickOnRunCellButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptionsOnCurrentCell(page);
		NotebookPageUtils.clickTransformationOnCurrentCell(page);
		NotebookPageUtils.selectTransformationOptionDropdown(page, "Uppercase");
		NotebookPageUtils.deleteFirstCell(page);
		screenshots.captureScreenshot("NB7");
		screenshots.completeAndCompare("CreateNewAppNB7");
	}

	@Test
	@DisplayName("Documentation for App Use Case Images - App Building Options")
	void documentationForAppUseCaseImagesAppBuildingOptions(@PWPage Page page) throws Exception {
		screenshots.start("AppUseCaseImages");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		screenshots.captureScreenshot("app_building_options");
		screenshots.completeAndCompare("App Building Options");
	}

	/*
	 * Steps shared by the NB5/NB6/NB7 scenarios: upload the 'diabetes' database from zip, then create a Drag and
	 * Drop app and open its Block Settings.
	 */
	private void createDiabetesDatabaseAndDragAndDropApp(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddFunctionPageUtils.deleteCatalog(page, "Database", "diabetes");
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Database/diabetes.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		Assertions.assertTrue(AddDatabasePageUtils.verifyDatabaseTitle(page, "diabetes"), "Database title is not visible");
		AddDatabasePageUtils.clickOnMetadataTab(page);
		AddDatabasePageUtils.verifyMetaData(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Test app" + " " + timestamp);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.enterTags(page, "Test1, Test2");
		CreateAppPopupUtils.clickOnCreateButton(page);
		fetchAppName(page);
		verifyPage1WithWelcomeText(page, WELCOME_TEXT);
		DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
	}

	/** "User fetch the app name" */
	private String fetchAppName(Page page) {
		String fetchName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchName.isEmpty(), "Fetched App Name is Empty");
		return fetchName;
	}

	/** "User can see 'page-1' with the text '...'" */
	private void verifyPage1WithWelcomeText(Page page, String expectedWelcomeTextMessage) {
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyPage1IsVisible(page), "Page is not visible");
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page), "Welcome text box not visible");
		Assertions.assertEquals(expectedWelcomeTextMessage, DragAndDropBlocksPageUtils.verifyWelcomeText(page),
				"Mismatch between the expected and actual message");
	}

	/** "User uploads the file '...'" */
	private void uploadFile(Page page, String fileName) {
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		String expectedFileName = fileName.substring(fileName.lastIndexOf('/') + 1);
		Assertions.assertEquals(expectedFileName, uploadedFileName, "file is not uploaded successfully");
	}

	/** "User enables admin mode" */
	private void enablesAdminMode(Page page) {
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		}
	}

	/** Same cleanup as the @DeleteCreatedTestApp hook */
	private void deleteCreatedTestApp(Page page) {
		try {
			String appName = TestResourceTrackerHelper.getInstance().getAppName();
			if (appName != null && !appName.isBlank()) {
				if (!CommonUtils.deleteAppForCleanup(page, appName)) {
					logger.warn("Failed to delete App: " + appName);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().setAppName(null);
		}
	}

	/** Same cleanup as the @DeleteTestCatalog hook */
	private void deleteTestCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String id = entry.getValue();
				if (id != null && !id.isBlank()
						&& !CommonUtils.deleteCatalogForCleanup(page, id)) {
					logger.warn("Failed to Delete catalog: Type: " + entry.getKey() + ", ID = " + id);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
