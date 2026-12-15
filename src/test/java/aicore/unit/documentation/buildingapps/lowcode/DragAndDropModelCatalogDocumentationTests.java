package aicore.unit.documentation.buildingapps.lowcode;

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
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.pages.database.AddDatabaseFormUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.NotebookPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-ModelCatalog-Documentation.feature
 * (Feature: Add Zip Database). The scenario is not tagged @DeleteTestCatalog, so the uploaded
 * TestDatabase catalog is intentionally left in place; only the created app is deleted.
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DragAndDropModelCatalogDocumentationTests extends AbstractPlaywrightTestBase {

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

		// Background: Create Database using ZIP file
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddFunctionPageUtils.deleteCatalog(page, "Database", TestResources.TEST_DATABASE_NAME);
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, TestResources.TEST_DATABASE_ZIP);
		Assertions.assertEquals("TestDatabase.zip", uploadedFileName, "file is not uploaded successfully");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		String toastMessage = "Successfully Created Database";
		Assertions.assertEquals(toastMessage, AddFunctionPageUtils.verifySuccessToastMessage(page, toastMessage),
				"Toaster is not matching with expected");
		AddFunctionPageUtils.closeToastMessage(page);
		Assertions.assertTrue(AddDatabasePageUtils.verifyDatabaseTitle(page, TestResources.TEST_DATABASE_NAME),
				"Database title is not visible");
		AddDatabasePageUtils.clickOnMetadataTab(page);
		AddDatabasePageUtils.clickOnRefreshButton(page);
		// the Sync Changes dialog only syncs the tables picked in it
		AddDatabasePageUtils.selectDatabaseFromDropdown(page, "DIABETES");
		AddDatabasePageUtils.clickApplyDatabaseButton(page);
		AddDatabasePageUtils.clickOnSaveButton(page);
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

	private void createNotebook(Page page, String queryName) {
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, queryName);
		NotebookPageUtils.clickOnQuerySubmitButton(page);
	}

	@Test
	@DisplayName("Capture a screenshot of the notebook query entry for documentation")
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	void notebookImportDataFromCatalogScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Test App" + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
		BlockSettingsUtils.closeBlockSettings(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.deleteNotebook(page, "mcp_driver");
		createNotebook(page, "prompt output");
		createNotebook(page, "adding nums");
		NotebookPageUtils.clickOnNotebook(page, "prompt output");
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Query Builder");
		NotebookPageUtils.selectDatabaseFromDropdown(page, TestResources.TEST_DATABASE_NAME);
		NotebookPageUtils.clickOnImportDropdown(page);
		screenshots.captureAppScreensScreenshot("NB4");
		screenshots.completeAndCompare("Notebook");
	}
}
