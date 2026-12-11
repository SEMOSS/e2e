package aicore.unit.documentation.platformnavigation;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.pages.app.AppSettingsPageUtils;
import aicore.utils.TestTags;
import java.util.ArrayList;
import java.util.List;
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
import aicore.utils.Steps;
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
@ExtendWith(DocumentationVersionCondition.class)
public class AppLibraryDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(AppLibraryDocumentationTests.class);

	private static final String APP_SETTINGS_CARD = "App, Agent, & Skill Settings";
	private static final String WELCOME_TEXT = "Welcome to the UI Builder! Drag and drop blocks to use in your app.";

	private String timestamp;
	/** Every app the test created, deleted afterwards */
	private final List<String> createdApps = new ArrayList<>();
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		TestResourceTrackerHelper.getInstance().setAppName(null);
		createdApps.clear();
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

	/**
	 * The App Library and Create New App pages, creating and sharing an app, and notebooks of new apps reading the
	 * diabetes database. Replaces the former tests documentationForAppHomepage,
	 * documentationForCreateAppPageConstructAnAgent and documentationForAppUseCaseImagesAppBuildingOptions (the same
	 * App Library and Create New App pages), creatingANewApp, and documentationForCreateNewAppNB5Screenshot,
	 * documentationForAppLibraryCreateNewAppNB6Screenshot and documentationForAppLibraryCreateNewAppNB7Screenshot
	 * (the diabetes database is now uploaded once; each still gets its own new app).
	 */
	@Test
	@DisplayName("App Library, Creating a new app and notebook (NB5-NB7) documentation")
	void appLibraryDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("documentationForAppHomepage, documentationForCreateAppPageConstructAnAgent and documentationForAppUseCaseImagesAppBuildingOptions", () -> {
					// former documentationForAppHomepage
					screenshots.start("Navigating/Create New App");
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenAppLibrary(page);
					screenshots.captureAndHighlight("testidelement", AppPageUtils.CREATE_NEW_APP_DATA_TEST_ID, "AppHomepage");
					screenshots.completeAndCompare("App Homepage");

					// former documentationForCreateAppPageConstructAnAgent and documentationForAppUseCaseImagesAppBuildingOptions:
					// the same Create New App page
					AppPageUtils.clickOnCreateNewAppButton(page);
					screenshots.captureScreenshot("AB14");
					screenshots.start("AppUseCaseImages");
					screenshots.captureScreenshot("app_building_options");
					screenshots.completeAndCompare("App Building Options");
					screenshots.start("Navigating/Create New App");
					CreateAppPopupUtils.clickOnGetStartedButton(page, "Construct an agent");
					screenshots.captureScreenshot("AB15");
				}),
				Steps.step("documentationForCreateNewAppNB5Screenshot", () -> {
					startSection(page);
					screenshots.start("Navigating/Create New App");
					uploadDiabetesDatabase(page);
					createDragAndDropAppWithBlockSettings(page);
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
				}),
				Steps.step("documentationForAppLibraryCreateNewAppNB6Screenshot", () -> {
					// former documentationForAppLibraryCreateNewAppNB6Screenshot, with the database uploaded above
					startSection(page);
					createDragAndDropAppWithBlockSettings(page);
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
				}),
				Steps.step("documentationForAppLibraryCreateNewAppNB7Screenshot", () -> {
					// former documentationForAppLibraryCreateNewAppNB7Screenshot, with the database uploaded above
					startSection(page);
					createDragAndDropAppWithBlockSettings(page);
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
				}),
				Steps.step("creatingANewApp", () -> {
					// former creatingANewApp, from the home page
					startSection(page);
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
				}));
	}

	/** Back to the state a former test started in: the home page at the default viewport */
	private void startSection(Page page) {
		screenshots.resetViewport();
		HomePageUtils.navigateToHomePage(page);
		// a new timestamp per section, as each former test had its own: some apps share a name
		timestamp = CommonUtils.getTimeStampName();
	}

	/* Steps the NB5/NB6/NB7 scenarios started with: upload the 'diabetes' database from zip */
	private void uploadDiabetesDatabase(Page page) {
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
	}

	/* Steps the NB5/NB6/NB7 scenarios did next: create a Drag and Drop app and open its Block Settings */
	private void createDragAndDropAppWithBlockSettings(Page page) {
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
		createdApps.add(fetchName);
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

	/** Same cleanup as the @DeleteCreatedTestApp hook, for every app the test created */
	private void deleteCreatedTestApp(Page page) {
		try {
			for (String appName : createdApps) {
				if (appName != null && !appName.isBlank() && !CommonUtils.deleteAppForCleanup(page, appName)) {
					logger.warn("Failed to delete App: " + appName);
				}
			}
		} finally {
			createdApps.clear();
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
