package aicore.unit.documentation.platformnavigation;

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
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.storage.AddStorageFormUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.pages.EmbedDocumentPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/StorageCatalogDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation. There is no cleanup tag: the scenario deletes
 * the storage it created as its last steps; tearDown deletes it only when the test failed before that.
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class StorageCatalogDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String STORAGE_NAME = "Test Storage";

	private String timestamp;
	private boolean storageDeleted;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		storageDeleted = false;
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		if (!storageDeleted) {
			// the test failed before deleting its storage
			String storageId = TestResourceTrackerHelper.getInstance().getCatalogType()
					.get(TestResourceTrackerHelper.CATALOG_TYPE_STORAGE);
			if (storageId != null && !storageId.isBlank()) {
				CommonUtils.deleteCatalogForCleanup(page, storageId);
			}
		}
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		logout(page);
	}

	@Test
	@DisplayName("Storage Catalog Documentation")
	void storageCatalogDocumentation(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Storage Catalog");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Storage");
		MainMenuUtils.clickOnOpenStorage(page);
		screenshots.captureAndHighlight("button", "Add Storage");
		StoragePageUtils.clickOnAddStorageButton(page);
		screenshots.captureAndHighlight("list item", "Amazon S3");
		AddStorageFormUtils.selectStorage(page, "Amazon S3");
		AddStorageFormUtils.enterCatalogName(page, STORAGE_NAME + timestamp);
		AddStorageFormUtils.enterRegionName(page, "India");
		AddStorageFormUtils.enterBucket(page, "BucketTest");
		AddStorageFormUtils.enterAccessKey(page, "Test123");
		AddStorageFormUtils.enterSecretKey(page, "Test123");
		screenshots.captureAndHighlight("buttontype", "submit", "Create storage");
		StoragePageUtils.clickOnConnectButton(page);
		String expectedCreatedMessage = "Successfully added new storage to catalog";
		Assertions.assertEquals(expectedCreatedMessage,
				StoragePageUtils.verifyStorageCreatedToastMessage(page, expectedCreatedMessage), "Storage creation is failed");
		Assertions.assertTrue(AddCatalogPageBaseUtils.verifyCatalogName(page, STORAGE_NAME + timestamp),
				"Storage title is not visible");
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
		screenshots.captureScreenshot("Edit Storage Options");
		EditMetadataPageUtils.clickOnClose(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Storage");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		screenshots.captureScreenshot("Storage Catalog");
		logout(page);
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		screenshots.captureAndHighlight("button", "Discoverable Storages");
		StoragePageUtils.clickOnDiscoverableStoragesButton(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, STORAGE_NAME + timestamp);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, STORAGE_NAME + timestamp);
		screenshots.captureAndHighlight("button", "Request Access");
		EmbedDocumentPageUtils.clickOnRequestAccessButton(page);
		RequestAccessPopupUtils.selectAccessType(page, "author");
		screenshots.captureScreenshot("Access Request");
		RequestAccessPopupUtils.clickOnRequestButton(page);
		logout(page);
		loginAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, STORAGE_NAME + timestamp);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, STORAGE_NAME + timestamp);
		// deleting moved from Access Control to the Settings tab's Dangerous section
		EditMetadataPageUtils.openDangerousSection(page);
		StoragePageUtils.clickOnDeleteButton(page);
		StoragePageUtils.clickOnDeleteConfirmationButton(page);
		Assertions.assertEquals("Successfully deleted engine", StoragePageUtils.verifyDeleteToastMessage(page),
				"Delete Message is not matching with expected");
		storageDeleted = true;
		screenshots.completeAndCompare("Storage Catalog");
	}
}
