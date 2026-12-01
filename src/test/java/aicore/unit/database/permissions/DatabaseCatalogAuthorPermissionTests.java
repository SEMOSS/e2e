package aicore.unit.database.permissions;

import aicore.utils.DatabaseTestUtils;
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

import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.model.settings.ModelAccessSettingsUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.page.model.ModelPageUtils;

/**
 * Converted from Features/database/permissions/DatabaseCatalogAuthorPermission.feature
 * (@LoginWithAuthor @Regression).
 */
@Tag(TestTags.REGRESSION)
public class DatabaseCatalogAuthorPermissionTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(DatabaseCatalogAuthorPermissionTests.class);

	private static final String ROLE = "Author";
	private static final String DB_NAME = TestResources.TEST_DATABASE_NAME;

	/** mirrors the @DeleteTestCatalog tag: true for every scenario except "Delete Database" */
	private boolean deleteTestCatalog;

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		deleteTestCatalog = true;

		loginAuthor(page);
		// Background: Create DataBase Using Zip File
		// TestDatabase is setup here, not under test: upload it through the API
		DatabaseTestUtils.uploadDatabaseZip(page, DB_NAME, TestResources.TEST_DATABASE_ZIP);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		if (deleteTestCatalog) {
			deleteTrackedCatalogs(page);
		} else {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
		logout(page);
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Author - View Overview,Metadata,Usage,Access Control,SMSS deatils")
	void authorCanViewOverviewMetadataUsageAccessControlSmss(@PWPage Page page) {
		verifyAccess("Overview tab", "View", CatalogAccessPageUtility.canViewOverview(page));
		verifyAccess("Metadata tab", "View", CatalogAccessPageUtility.canViewMetadata(page));
		verifyAccess("Usage tab", "View", CatalogAccessPageUtility.canViewUsage(page));
		verifyAccess("Settings tab", "View", CatalogAccessPageUtility.canViewAccessControl(page));
		verifyAccess("SMSS tab", "View", CatalogAccessPageUtility.canViewSMSSDetails(page));
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Author - View Edit SMSS")
	void authorCanViewEditSmss(@PWPage Page page) {
		ModelPageUtils.clickOnSMSSTab(page);
		verifyAccess("Edit SMSS button", "View", CatalogAccessPageUtility.canViewEditSMSS(page));
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Author - View Member setting")
	void authorCanSeeMemberSetting(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		Assertions.assertTrue(SettingsModelPageUtils.isAddMemberButtonVisible(page),
				ROLE + " should be able to see the Add Member button, but it is not visible.");
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Author - Add and Delete editor Member")
	void authorCanAddAndDeleteEditorMember(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Editor");
		CatalogAccessPageUtility.searchUserBasedOnRole(page, "Editor");
		SettingsModelPageUtils.deleteAddedMember(page, "Editor");
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Author - Add and Delete read Member")
	void authorCanAddAndDeleteReadMember(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Read");
		CatalogAccessPageUtility.searchUserBasedOnRole(page, "Read");
		SettingsModelPageUtils.deleteAddedMember(page, "Read");
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog-Autor-View Export button")
	void authorCanViewExportButton(@PWPage Page page) {
		verifyAccess("Export button", "view", CatalogAccessPageUtility.canViewExportOption(page));
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Author - Delete Database")
	void authorCanDeleteDatabase(@PWPage Page page) {
		// scenario is not tagged @DeleteTestCatalog - the test itself deletes the catalog
		deleteTestCatalog = false;
		SettingsModelPageUtils.clickOnAccessControl(page);
		ModelAccessSettingsUtils.clickOnDeleteButton(page);
		Assertions.assertTrue(SettingsModelPageUtils.isDeleteSuccessful(page),
				ROLE + " should be able to delete the catalog, but permission error appeared.");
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
