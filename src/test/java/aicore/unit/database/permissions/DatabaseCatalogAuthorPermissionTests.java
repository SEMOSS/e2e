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
import org.junit.jupiter.api.function.Executable;

import com.microsoft.playwright.Page;

import aicore.utils.Steps;
import aicore.utils.CatalogSetupUtils;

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
	private String dbId;

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		deleteTestCatalog = true;

		loginAuthor(page);
		// Background: Create DataBase Using Zip File
		// TestDatabase is setup here, not under test: upload it through the API
		dbId = DatabaseTestUtils.uploadDatabaseZip(page, DB_NAME, TestResources.TEST_DATABASE_ZIP);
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

	/**
	 * One upload for all of the Author's checks (was 3 tests, each uploading the database). Each section starts from the
	 * database's page as the author; the first failing section ends the test. Deleting the database
	 * comes last.
	 */
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Database Catalog - Author - View tabs, Edit SMSS, Member setting, Export; Add and Delete editor and read Member; Delete Database")
	void permissions(@PWPage Page page) {
		Steps.run(
				section(page, "Database Catalog - Author - View Overview,Metadata,Usage,Access Control,SMSS,Edit SMSS,Member setting,Export", () -> authorCanViewTabsEditSmssMemberSettingAndExport(page)),
				section(page, "Database Catalog - Author - Add and Delete editor and read Member", () -> authorCanAddAndDeleteEditorAndReadMembers(page)),
				section(page, "Database Catalog - Author - Delete Database", () -> authorCanDeleteDatabase(page)));
	}

	/** A section that starts on the database's page as the author */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			loginAuthor(page);
			CatalogSetupUtils.openCatalogPage(page, TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, dbId, DB_NAME);
			body.execute();
		});
	}

	/** One upload for the Author's read-only checks: tabs, Export, Edit SMSS and the member setting */
	private void authorCanViewTabsEditSmssMemberSettingAndExport(Page page) {
		verifyAccess("Overview tab", "View", CatalogAccessPageUtility.canViewOverview(page));
		verifyAccess("Metadata tab", "View", CatalogAccessPageUtility.canViewMetadata(page));
		verifyAccess("Usage tab", "View", CatalogAccessPageUtility.canViewUsage(page));
		verifyAccess("Settings tab", "View", CatalogAccessPageUtility.canViewAccessControl(page));
		verifyAccess("SMSS tab", "View", CatalogAccessPageUtility.canViewSMSSDetails(page));
		// opens the header's Actions menu and closes it again with Escape
		verifyAccess("Export button", "view", CatalogAccessPageUtility.canViewExportOption(page));

		ModelPageUtils.clickOnSMSSTab(page);
		verifyAccess("Edit SMSS button", "View", CatalogAccessPageUtility.canViewEditSMSS(page));

		SettingsModelPageUtils.clickOnAccessControl(page);
		Assertions.assertTrue(SettingsModelPageUtils.isAddMemberButtonVisible(page),
				ROLE + " should be able to see the Add Member button, but it is not visible.");
	}

	private void authorCanAddAndDeleteEditorAndReadMembers(Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		for (String role : new String[] { "Editor", "Read" }) {
			SettingsModelPageUtils.clickOnAddMembersButton(page);
			SettingsModelPageUtils.addMember(page, role);
			CatalogAccessPageUtility.searchUserBasedOnRole(page, role);
			// clears the members search before deleting, so the next role starts from the full list
			SettingsModelPageUtils.deleteAddedMember(page, role);
		}
	}

	private void authorCanDeleteDatabase(Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		ModelAccessSettingsUtils.clickOnDeleteButton(page);
		Assertions.assertTrue(SettingsModelPageUtils.isDeleteSuccessful(page),
				ROLE + " should be able to delete the catalog, but permission error appeared.");
		// scenario is not tagged @DeleteTestCatalog - the test itself deleted the catalog
		deleteTestCatalog = false;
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
