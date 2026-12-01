package aicore.unit.database.permissions;

import aicore.utils.DatabaseTestUtils;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.utils.TestTags;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;

/**
 * Converted from Features/database/permissions/DatabaseCatalogEditorPermission.feature
 * (@LoginWithAuthor @Regression @DeleteTestCatalog).
 */
@Tag(TestTags.REGRESSION)
public class DatabaseCatalogEditorPermissionTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(DatabaseCatalogEditorPermissionTests.class);

	private static final String ROLE = "Editor";
	private static final String DB_NAME = TestResources.TEST_DATABASE_NAME;

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();

		loginAuthor(page);
		// Background: Create DataBase Using Zip File
		// TestDatabase is setup here, not under test: upload it through the API
		DatabaseTestUtils.uploadDatabaseZip(page, DB_NAME, TestResources.TEST_DATABASE_ZIP);
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Editor");
		logout(page);
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, DB_NAME);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// @DeleteTestCatalog (feature level) - every scenario switches back to the Author before ending
		deleteTrackedCatalogs(page);
		logout(page);
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Editor - View Overview,Usage,Metadat,Access Control")
	void editorCanViewOverviewUsageMetadataAccessControl(@PWPage Page page) {
		AddDatabasePageUtils.selectDatabaseFromSearchOptions(page, DB_NAME);
		verifyAccess("Overview tab", "View", CatalogAccessPageUtility.canViewOverview(page));
		verifyAccess("Usage tab", "View", CatalogAccessPageUtility.canViewUsage(page));
		verifyAccess("Metadata tab", "View", CatalogAccessPageUtility.canViewMetadata(page));
		verifyAccess("Settings tab", "View", CatalogAccessPageUtility.canViewAccessControl(page));
		logout(page);
		loginAuthor(page);
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Editor - Not View SMSS Deatils,Edit SMSS")
	void editorCannotViewSmssDetailsOrEditSmss(@PWPage Page page) {
		AddDatabasePageUtils.selectDatabaseFromSearchOptions(page, DB_NAME);
		verifyAccess("SMSS tab", "Not View", CatalogAccessPageUtility.canViewSMSSDetails(page));
		verifyAccess("Edit SMSS button", "Not View", CatalogAccessPageUtility.canViewEditSMSS(page));
		logout(page);
		loginAuthor(page);
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Editor - Add and Delete read Member")
	void editorCanAddAndDeleteReadMember(@PWPage Page page) {
		AddDatabasePageUtils.selectDatabaseFromSearchOptions(page, DB_NAME);
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Read");
		CatalogAccessPageUtility.searchUserBasedOnRole(page, "Read");
		SettingsModelPageUtils.deleteAddedMember(page, "Read");
		logout(page);
		loginAuthor(page);
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Editor - Delete Database")
	void editorCannotDeleteDatabase(@PWPage Page page) {
		AddDatabasePageUtils.selectDatabaseFromSearchOptions(page, DB_NAME);
		// delete is offered to owners only (Settings -> Dangerous), so an editor cannot start it
		Assertions.assertFalse(EditMetadataPageUtils.isDangerousSectionAvailable(page),
				ROLE + " should not be offered to delete the database");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, DB_NAME);
		String databaseNameInCatalog = AddDatabasePageUtils.verifyDatabaseNameInCatalog(page, DB_NAME);
		Assertions.assertTrue(databaseNameInCatalog.contains(DB_NAME),
				"Database name is not visible in the database catalog");
		logout(page);
		loginAuthor(page);
	}


	private void verifySuccessToastMessage(Page page, String toastMessage) {
		String actualMessage = AddFunctionPageUtils.verifySuccessToastMessage(page, toastMessage);
		Assertions.assertEquals(toastMessage, actualMessage, "Toaster is not matching with expected");
		AddFunctionPageUtils.closeToastMessage(page);
	}

	/** Mirrors CatalogAccessStep "{role} user can {action} ..." assertions. */
	private void verifyAccess(String section, String action, boolean visible) {
		if (action.equalsIgnoreCase("view")) {
			Assertions.assertTrue(visible, ROLE + " user cannot view the " + section);
		} else if (action.equalsIgnoreCase("not view")) {
			Assertions.assertFalse(visible, ROLE + " user should not view the " + section);
		} else {
			Assertions.fail("Invalid action: " + action);
		}
	}

	/** Deletes the catalogs created by this test */
	private void deleteTrackedCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (id != null && !id.isBlank()) {
					boolean deleted = CommonUtils.deleteCatalogForCleanup(page, id);
					if (deleted) {
						logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
					} else {
						logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
					}
				} else {
					logger.warn("Catalog ID not available for Type: {}", type);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
