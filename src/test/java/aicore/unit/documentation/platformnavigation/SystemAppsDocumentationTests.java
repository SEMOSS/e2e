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
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.BISystemAppUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/SystemAppsDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @DeleteTestCatalog @Documentation
 */
@Tag(TestTags.NEEDS_BI_APP) // the legacy BI system app is not deployed on every server (404 on dev)
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class SystemAppsDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(SystemAppsDocumentationTests.class);

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		deleteTestCatalogs(page);
		logout(page);
	}

	@Test
	@DisplayName("Capture screenshots of BI system app for Platform Navigation documentation")
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	void captureBISystemAppScreenshots(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/System Apps");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddFunctionPageUtils.deleteCatalog(page, "Database", "TestDatabase");
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Database/TestDatabase.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		AddDatabasePageUtils.clickOnMetadataTab(page);
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		HomePageUtils.clickOnSystemApp(page);
		screenshots.captureAndHighlight("tile", "BI");
		HomePageUtils.clickOnBIApp(page);
		BISystemAppUtils.closeWelcomePopup(page);
		BISystemAppUtils.clickOnNewProjectButton(page);
		screenshots.captureAndHighlight("button", "New project");
		screenshots.captureScreenshot("New Project form");
		StoragePageUtils.clickOnCancelButton(page);
		screenshots.captureAndHighlight("button", "Create the first insight");
		BISystemAppUtils.clickOnAppOption(page);
		screenshots.captureScreenshot("Add Data form");
		BISystemAppUtils.searchDatabaseName(page, "TestDatabase");
		BISystemAppUtils.clickOnAddAllOption(page);
		screenshots.captureScreenshot("Selected Columns section");
		BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
		BISystemAppUtils.mouseHoverOnDatabaseFrame(page);
		BISystemAppUtils.clickOnVisualizeDataOption(page);
		screenshots.captureAndHighlight("button", "VISUAL");
		BISystemAppUtils.clickOnWorkspaceSaveButton(page);
		screenshots.captureFormScreenshot("Save Insight form");
		StoragePageUtils.clickOnCancelButton(page);
		BISystemAppUtils.selectVisualizationType(page, "Bar");
		screenshots.captureScreenshot("Visualization type options");
		BISystemAppUtils.dragFieldToXAxis(page, "Age", "X-Axis");
		screenshots.captureScreenshot("Data selection tab");
		BISystemAppUtils.dragFieldToXAxis(page, "BloodPressure", "Y-Axis");
		BISystemAppUtils.clickOnToolsOption(page);
		BISystemAppUtils.selectToolOption(page, "Color");
		screenshots.captureScreenshot("Color option selected");
		BISystemAppUtils.hoverAddPanelAndSelectAddChart(page, "Add Chart");
		screenshots.captureAndHighlight("button", "Add Panel");
		BISystemAppUtils.clickOnPresentationModeOption(page);
		screenshots.captureAndHighlight("button", "Presenting");
		BISystemAppUtils.clickOnPresentationModeOption(page);
		BISystemAppUtils.clickOnSideMenuOption(page);
		StoragePageUtils.clickOnButton(page, "Export File");
		screenshots.captureScreenshot("Export Insight options");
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
