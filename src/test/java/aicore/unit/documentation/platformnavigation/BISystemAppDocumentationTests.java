package aicore.unit.documentation.platformnavigation;

import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.TestResources;
import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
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
import aicore.utils.Steps;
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
@ExtendWith(DocumentationVersionCondition.class)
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

	/**
	 * The BI app card, project and insight buttons, importing data, visualizing it, and a chart's panel, presentation
	 * and export options, with TestDatabase uploaded once. Replaces the former tests
	 * biAppCardCreateProjectAndCreateInsightScreenshots, importDataScreenshots, editDatabaseScreenshotsInsight2,
	 * importDatabaseScreenshots and visualOptionsScreenshots (one insight: each is the next steps of the one before),
	 * editDatabaseScreenshotsInsight4, addPanelButtonScreenshots and exportFileButtonScreenshots (one chart: the export
	 * is the next steps after the panel screenshot), and presentingButtonScreenshots. Each insight starts by opening
	 * the BI app again, as each former test did.
	 */
	@Test
	@DisplayName("Capture screenshots of the BI app: projects, insights, import, visuals, panels, presenting and export")
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	void biSystemAppDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("biAppCardCreateProjectAndCreateInsightScreenshots", () -> {
					// former biAppCardCreateProjectAndCreateInsightScreenshots (the background ends on the system apps)
					HomePageUtils.clickOnSystemApp(page);
					screenshots.captureAndHighlight("tile", "BI", "AppLibrary_BI");
					HomePageUtils.clickOnBIApp(page);
					BISystemAppUtils.closeWelcomePopup(page);
					BISystemAppUtils.clickOnNewProjectButton(page);
					screenshots.captureAndHighlight("button", "New project", "CreateProject");
					StoragePageUtils.clickOnCancelButton(page);
					screenshots.captureAndHighlight("text", "Create the first insight", "CreateInsight");
					screenshots.completeAndCompare("BI App");
				}),
				Steps.step("importDataScreenshots, editDatabaseScreenshotsInsight2, importDatabaseScreenshots and visualOptionsScreenshots", () -> {
					// former importDataScreenshots
					HomePageUtils.clickOnBIApp(page);
					BISystemAppUtils.closeWelcomePopup(page);
					BISystemAppUtils.clickOnAppOption(page);
					screenshots.captureScreenshot("ImportData");
					screenshots.completeAndCompare("BI App");
					// former editDatabaseScreenshotsInsight2: the same steps and more
					BISystemAppUtils.searchDatabaseName(page, "TestDatabase");
					BISystemAppUtils.clickOnAddAllOption(page);
					screenshots.captureScreenshot("Insight2");
					screenshots.completeAndCompare("BI App");
					// former importDatabaseScreenshots: the same steps and more
					BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
					BISystemAppUtils.mouseHoverOnDatabaseFrame(page);
					screenshots.captureScreenshot("Insight3");
					screenshots.completeAndCompare("BI App");
					// former visualOptionsScreenshots: the same steps and more
					hoverDatabaseFrameAndVisualize(page);
					screenshots.captureAndHighlight("fullsection", "view__menu", "Insight5");
					screenshots.completeAndCompare("BI App");
				}),
				Steps.step("editDatabaseScreenshotsInsight4", () -> {
					openBIAndSelectAllColumns(page);
					BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
					BISystemAppUtils.clickOnWorkspaceSaveButton(page);
					screenshots.captureScreenshot("Insight4");
					screenshots.completeAndCompare("BI App");
				}),
				Steps.step("addPanelButtonScreenshots and exportFileButtonScreenshots", () -> {
					// former addPanelButtonScreenshots
					createBarChartAndAddPanel(page);
					screenshots.captureAndHighlight("button", "Add Panel", "panel");
					screenshots.completeAndCompare("BI App");
					// former exportFileButtonScreenshots: the same steps and more
					BISystemAppUtils.clickOnSideMenuOption(page);
					StoragePageUtils.clickOnButton(page, "Export File");
					screenshots.captureAndHighlight("buttontext", "Export", "exporting");
					screenshots.completeAndCompare("BI App");
				}),
				Steps.step("presentingButtonScreenshots", () -> {
					createBarChartAndAddPanel(page);
					BISystemAppUtils.clickOnPresentationModeOption(page);
					screenshots.captureAndHighlight("button", "Presenting", "Presentation");
					screenshots.completeAndCompare("BI App");
				}));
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
