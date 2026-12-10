package aicore.unit.database.add;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.database.AddDatabaseFormUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AICoreAllureLabels;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.Steps;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;

@Epic(AICoreAllureLabels.DATABASE_EPIC)
@Feature(AICoreAllureLabels.ADD_DATABASE_FEATURE)
public class AddDatabaseTests extends AbstractPlaywrightTestBase {

	/** Databases this test created, deleted in teardown in case the test stopped before deleting them */
	private final List<String> createdDbIds = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		assertTrue(AddCatalogPageBaseUtils.isSearchBarPresent(page));
	}	
	
	@AfterEach
	void tearDown(@PWPage Page page) {
		for (String id : createdDbIds) {
			CommonUtils.deleteCatalogForCleanup(page, id); // failures are logged
		}
		createdDbIds.clear();
		logout(page);
	}
	
	/**
	 * Both connection databases in one test (was testAddH2 and testAddSQLite, each logging in and opening the add
	 * page). The SQLite one starts from a fresh add page. A failure in the first ends the test.
	 */
	@DisplayName("Add H2 and SQLite Databases")
	@Test
	public void testAddH2AndSQLite(@PWPage Page page) {
		Steps.run(
				Steps.step("Add H2 Database", () -> testAddH2(page)),
				Steps.step("Add SQLite Database", () -> {
					HomePageUtils.navigateToHomePage(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenDatabase(page);
					AddDatabaseFormUtils.clickAddDatabaseButton(page);
					assertTrue(AddCatalogPageBaseUtils.isSearchBarPresent(page));
					testAddSQLite(page);
				}));
	}

	private void testAddH2(Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String dbType = "H2";

		// add db options
		String dbName = "h2 test" + timestamp;
		String hostName = "localhost";
		String schemaName = "PUBLIC";
		String userName = "sa";
		String jdbcUrl = "h2";
		AddDatabaseFormUtils.selectDatabaseFromConnectionTypes(page, dbType);
		AddDatabaseFormUtils.enterCatalogName(page, dbName);
		AddDatabaseFormUtils.enterHostName(page, hostName);
		AddDatabaseFormUtils.clearPortNumber(page);
		AddDatabaseFormUtils.enterSchemaName(page, schemaName);
		AddDatabaseFormUtils.enterUserName(page, userName);
		String url = AddDatabaseFormUtils.getJDBCUrl(jdbcUrl, dbType);
		assertTrue(url.startsWith("jdbc:h2"));
		assertTrue(url.endsWith("/src/test/resources/data/Database/H2"));
		AddDatabaseFormUtils.enterJDBCUrl(page, url);

		// create db
		AddDatabaseFormUtils.clickOnConnectButton(page);
		// H2.mv.db has the DIABETES table, so the connection offers its tables, then the metamodel to import
		AddDatabasePageUtils.clickOnApplyButton(page);
		AddDatabasePageUtils.clickOnImportDatabaseButton(page);

		// validation of the db created
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, dbName);
		AddDatabasePageUtils.clickOnDatabaseNameInCatalog(page, dbName);
		boolean isTitleVisible = AddDatabasePageUtils.verifyDatabaseTitle(page, dbName);
		Assertions.assertTrue(isTitleVisible, "Database title is not visible");
		String dbID = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		createdDbIds.add(dbID);

		// delete db
		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, dbID);
	}

	private void testAddSQLite(Page page) {
		String timestamp = CommonUtils.getTimeStampName();

		// add db options
		String dbType = "SQLITE";
		String dbName = "SqliteDB test" + timestamp;
		String hostName = "localhost";
		String jdbcUrl = "sqlite.db";
		AddDatabaseFormUtils.selectDatabaseFromConnectionTypes(page, dbType);
		AddDatabaseFormUtils.enterCatalogName(page, dbName);
		AddDatabaseFormUtils.enterHostName(page, hostName);
		AddDatabaseFormUtils.clearPortNumber(page);
		String url = AddDatabaseFormUtils.getJDBCUrl("sqlite", jdbcUrl);
		assertTrue(url.startsWith("jdbc:sqlite"));
		assertTrue(url.endsWith("/src/test/resources/data/Database/sqlite.db"));
		AddDatabaseFormUtils.enterJDBCUrl(page, url);

		// create db
		AddDatabaseFormUtils.clickOnConnectButton(page);
		// sqlite.db has a table, so the connection offers its tables, then the metamodel to import
		AddDatabasePageUtils.clickOnApplyButton(page);
		AddDatabasePageUtils.clickOnImportDatabaseButton(page);

		// validation of the db created
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, dbName);
		AddDatabasePageUtils.clickOnDatabaseNameInCatalog(page, dbName);
		boolean isTitleVisible = AddDatabasePageUtils.verifyDatabaseTitle(page, dbName);
		Assertions.assertTrue(isTitleVisible, "Database title is not visible");
		String dbID = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		createdDbIds.add(dbID);

		// delete db
		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, dbID);
	}

    @DisplayName("Add Shared Zip Database")
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	public void testAddZip(@PWPage Page page) throws IOException {
		// delete zip db before upload
		String dbName = "TestDatabase";

		String fileName = TestResources.TEST_DATABASE_ZIP;
//		acquireTestDatabaseZipLock(()-> 
		String dbID = DatabaseTestUtils.uploadDatabaseZipThroughUi(page, dbName, fileName);
		createdDbIds.add(dbID);

		// delete db
//		releaseTestDatabaseZipLock(() ->
		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, dbID);
	}

}
