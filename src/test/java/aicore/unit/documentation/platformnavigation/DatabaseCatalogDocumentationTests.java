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

import aicore.pages.app.AppSettingsPageUtils;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.database.AddDatabaseFormUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.SettingsPageUtils;
import aicore.pages.EmbedDocumentPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/DatabaseCatalogDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation (+ @DeleteTestCatalog on the first scenario;
 * the second scenario creates no catalog, so the shared tearDown cleanup is a no-op for it).
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DatabaseCatalogDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(DatabaseCatalogDocumentationTests.class);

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

	/**
	 * The database connection form, then creating, sharing and requesting access to a database. Replaces the former
	 * tests databaseCatalogConnectionDocumentation and databaseCatalogDocumentation.
	 */
	@Test
	@DisplayName("Database Catalog Connection and Database Catalog Documentation")
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	void databaseCatalogDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("databaseCatalogConnectionDocumentation", () -> {
					screenshots.start("RAG");
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenDatabase(page);
					AddDatabaseFormUtils.clickAddDatabaseButton(page);
					screenshots.captureFormScreenshot("SelectingDBConnection");
					screenshots.completeAndCompare("Database Catalog");
				}),
				Steps.step("databaseCatalogDocumentation", () -> {
					// former databaseCatalogDocumentation, from the home page
					screenshots.resetViewport();
					HomePageUtils.navigateToHomePage(page);
					screenshots.start("PlatformNavigation/Database Catalog");
					MainMenuUtils.openMainMenu(page);
					screenshots.captureAndHighlight("button", "Database");
					MainMenuUtils.clickOnOpenDatabase(page);
					AddFunctionPageUtils.deleteCatalog(page, "Database", "TestDatabase");
					screenshots.captureAndHighlight("button", "Add Database");
					AddDatabaseFormUtils.clickAddDatabaseButton(page);
					screenshots.captureScreenshot("Database Options");
					screenshots.captureAndHighlight("List Item", "Postgres");
					AddDatabaseFormUtils.selectDatabaseFromConnectionTypes(page, "Postgres");
					screenshots.captureScreenshot("Postgres Database");
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenDatabase(page);
					AddDatabaseFormUtils.clickAddDatabaseButton(page);
					CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
					uploadFile(page, "Database/TestDatabase.zip");
					CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
					verifySuccessToastMessage(page, "Successfully Created Database");
					Assertions.assertTrue(AddDatabasePageUtils.verifyDatabaseTitle(page, "TestDatabase"), "Database title is not visible");
					CatalogAccessPageUtility.getCatalogAndCopyId(page);
					// Export is in the header's Actions menu; details are edited in the Settings tab
					screenshots.captureAndHighlight("button", "Actions", "Export");
					screenshots.captureAndHighlight("tab", "Settings", "Edit");
					screenshots.captureAndHighlight("button", "Access Control");
					AppSettingsPageUtils.clickOnAccessControlButton(page);
					screenshots.captureAndHighlight("text", "Pending Requests");
					AICorePageUtils.clickOnTabButton(page, "Usage");
					screenshots.captureAndHighlight("tab", "Usage");
					EditMetadataPageUtils.clickEditIcon(page);
					screenshots.captureFormScreenshot("Database Edit Options");
					EditMetadataPageUtils.clickOnClose(page);
					AddFunctionPageUtils.clickOnAccessControl(page);
					FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Database");
					logout(page);
					loginEditor(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenDatabase(page);
					screenshots.captureAndHighlight("button", "Discoverable Databases");
					SettingsPageUtils.clickOnTab(page, "Discoverable");
					AddDatabasePageUtils.clickOnDatabaseNameInCatalog(page, "TestDatabase");
					screenshots.captureScreenshot("Database Resource");
					screenshots.captureScreenshot("Request Access");
					EmbedDocumentPageUtils.clickOnRequestAccessButton(page);
					RequestAccessPopupUtils.selectAccessType(page, "author");
					screenshots.captureScreenshot("Access Request");
					RequestAccessPopupUtils.clickOnRequestButton(page);
					screenshots.completeAndCompare("Database Catalog");
					logout(page);
					loginAdmin(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenDatabase(page);
					screenshots.completeAndCompare("Database Catalog");
				}));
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
