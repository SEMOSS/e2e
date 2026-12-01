package aicore.unit.documentation.platformnavigation;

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
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.BISystemAppUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/BISystemAppDocumentation.feature
 * Feature tags (apply to every scenario): @LoginWithAdmin @SkipIfVersionMatch @DeleteTestCatalog @Documentation
 */
@Tag(TestTags.NEEDS_BI_APP) // the legacy BI system app is not deployed on every server (404 on dev)
@Tag(TestTags.DOCUMENTATION)
public class BISystemAppDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(BISystemAppDocumentationTests.class);

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) throws Exception {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);

		// Background: Create Database and open System app
		screenshots.start("Navigating");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddFunctionPageUtils.deleteCatalog(page, "Database", "TestDatabase");
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Database/TestDatabase.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		AddDatabasePageUtils.clickOnMetadataTab(page);
		verifySuccessToastMessage(page, "Successfully saved changes.");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		HomePageUtils.clickOnSystemApp(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		deleteTestCatalogs(page);
		logout(page);
	}

	@Test
	@DisplayName("Capture screenshots of BI app card, Create Project, and Create Insight buttons for documentation")
	void biAppCardCreateProjectAndCreateInsightScreenshots(@PWPage Page page) throws Exception {
		HomePageUtils.clickOnSystemApp(page);
		screenshots.captureAndHighlight("tile", "BI", "AppLibrary_BI");
		HomePageUtils.clickOnBIApp(page);
		BISystemAppUtils.closeWelcomePopup(page);
		BISystemAppUtils.clickOnNewProjectButton(page);
		screenshots.captureAndHighlight("button", "New project", "CreateProject");
		StoragePageUtils.clickOnCancelButton(page);
		screenshots.captureAndHighlight("text", "Create the first insight", "CreateInsight");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Import Data screen for documentation")
	void importDataScreenshots(@PWPage Page page) throws Exception {
		HomePageUtils.clickOnBIApp(page);
		BISystemAppUtils.closeWelcomePopup(page);
		BISystemAppUtils.clickOnAppOption(page);
		screenshots.captureScreenshot("ImportData");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Edit Database screen for documentation")
	void editDatabaseScreenshotsInsight2(@PWPage Page page) throws Exception {
		openBIAndSelectAllColumns(page);
		screenshots.captureScreenshot("Insight2");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Edit Database screen for documentation")
	void editDatabaseScreenshotsInsight4(@PWPage Page page) throws Exception {
		openBIAndSelectAllColumns(page);
		BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
		BISystemAppUtils.clickOnWorkspaceSaveButton(page);
		screenshots.captureScreenshot("Insight4");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Import Database screen for documentation")
	void importDatabaseScreenshots(@PWPage Page page) throws Exception {
		openBIAndSelectAllColumns(page);
		BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
		BISystemAppUtils.mouseHoverOnDatabaseFrame(page);
		screenshots.captureScreenshot("Insight3");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Visual options for documentation")
	void visualOptionsScreenshots(@PWPage Page page) throws Exception {
		openBIAndSelectAllColumns(page);
		BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
		hoverDatabaseFrameAndVisualize(page);
		screenshots.captureAndHighlight("fullsection", "view__menu", "Insight5");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Add Panel button for documentation")
	void addPanelButtonScreenshots(@PWPage Page page) throws Exception {
		createBarChartAndAddPanel(page);
		screenshots.captureAndHighlight("button", "Add Panel", "panel");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Presenting button for documentation")
	void presentingButtonScreenshots(@PWPage Page page) throws Exception {
		createBarChartAndAddPanel(page);
		BISystemAppUtils.clickOnPresentationModeOption(page);
		screenshots.captureAndHighlight("button", "Presenting", "Presentation");
		screenshots.completeAndCompare("BI App");
	}

	@Test
	@DisplayName("Capture screenshots of Export file button for documentation")
	void exportFileButtonScreenshots(@PWPage Page page) throws Exception {
		createBarChartAndAddPanel(page);
		BISystemAppUtils.clickOnSideMenuOption(page);
		StoragePageUtils.clickOnButton(page, "Export File");
		screenshots.captureAndHighlight("buttontext", "Export", "exporting");
		screenshots.completeAndCompare("BI App");
	}

	/** BI -> close welcome popup -> Add -> search 'TestDatabase' -> Add All */
	private void openBIAndSelectAllColumns(Page page) {
		HomePageUtils.clickOnBIApp(page);
		BISystemAppUtils.closeWelcomePopup(page);
		BISystemAppUtils.clickOnAppOption(page);
		BISystemAppUtils.searchDatabaseName(page, "TestDatabase");
		BISystemAppUtils.clickOnAddAllOption(page);
	}

	/** "User mouse hover on database frame and click on Visualize this data option" */
	private void hoverDatabaseFrameAndVisualize(Page page) {
		BISystemAppUtils.mouseHoverOnDatabaseFrame(page);
		BISystemAppUtils.clickOnVisualizeDataOption(page);
	}

	/** Import, visualize as Bar with Age/BloodPressure and add a chart panel */
	private void createBarChartAndAddPanel(Page page) {
		openBIAndSelectAllColumns(page);
		BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
		hoverDatabaseFrameAndVisualize(page);
		BISystemAppUtils.selectVisualizationType(page, "Bar");
		BISystemAppUtils.dragFieldToXAxis(page, "Age", "X-Axis");
		BISystemAppUtils.dragFieldToXAxis(page, "BloodPressure", "Y-Axis");
		BISystemAppUtils.hoverAddPanelAndSelectAddChart(page, "Add Chart");
	}

	/** "User sees success toast message '...'" */
	private void verifySuccessToastMessage(Page page, String toastMessage) {
		String actualMessage = AddFunctionPageUtils.verifySuccessToastMessage(page, toastMessage);
		Assertions.assertEquals(toastMessage, actualMessage, "Toaster is not matching with expected");
		AddFunctionPageUtils.closeToastMessage(page);
	}

	/** "User uploads the file '...'" */
	private void uploadFile(Page page, String fileName) {
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		String expectedFileName = fileName.substring(fileName.lastIndexOf('/') + 1);
		Assertions.assertEquals(expectedFileName, uploadedFileName, "file is not uploaded successfully");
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
