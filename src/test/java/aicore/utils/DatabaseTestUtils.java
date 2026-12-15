package aicore.utils;

import aicore.framework.SemossApi;
import aicore.catalog.api.ICatalog.CATALOG_TYPE;
import aicore.catalog.impl.AbstractEngineCatalogPage;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.commons.io.FilenameUtils;
import org.junit.jupiter.api.Assertions;

import com.microsoft.playwright.Page;

import aicore.pages.database.AddDatabaseFormUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;

public class DatabaseTestUtils {

	/**
	 * Test setup: uploads the database zip through the API (deleting a database left by an earlier run, the zips have
	 * a fixed id) and opens the new database's page. Returns its id.
	 */
	public static String uploadDatabaseZip(Page page, String dbName, String fileName) {
		return CatalogSetupUtils.uploadCatalogZip(page, TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, dbName, fileName);
	}

	/** Uploads the database zip through the Add Database page, for tests of that page */
	public static String uploadDatabaseZipThroughUi(Page page, String dbName, String fileName) {
		// delete db before
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AbstractEngineCatalogPage.deleteCatalogIfExists(page, CATALOG_TYPE.DATABASE, dbName);

		// click on add db
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		assertTrue(AddCatalogPageBaseUtils.isSearchBarPresent(page));

		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		CatalogCreationFromZipUtil.uploadFile(page, fileName);
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");		
		return getDatabaseID(page, dbName);
	}
	
	/** Column types of diabetes.csv, as the import page detects them */
	private static final String DIABETES_TYPES = "{\"Pregnancies\":\"INT\",\"Glucose\":\"INT\",\"BloodPressure\":\"INT\","
			+ "\"SkinThickness\":\"INT\",\"Insulin\":\"INT\",\"BMI\":\"DOUBLE\",\"DiabetesPedigreeFunction\":\"DOUBLE\","
			+ "\"Age\":\"INT\",\"Outcome\":\"INT\"}";

	/**
	 * Test setup: creates an H2 database with a DIABETES table from diabetes.csv through the API (the same import the
	 * file uploads page runs) and registers it for teardown. For tests that need such a database but don't test the
	 * import page itself.
	 */
	public static String createDiabetesCsvDatabase(Page page, String dbName) {
		String id = SemossApi.uploadDelimitedFileAsDatabase(page, dbName, TestResources.DIABETES_CSV, ",", DIABETES_TYPES,
				"diabetes");
		TestResourceTrackerHelper.getInstance().setCatalogId(TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, id);
		return id;
	}

	public static String addFlatCsv(Page page, String dbName, String fileName, String dbType, String metaModelType) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		String tabName = "file uploads";
		AddDatabaseFileUploadUtils.selectTab(page, tabName);
		
		String fileType = FilenameUtils.getExtension(fileName).toUpperCase();
		AddDatabaseFileUploadUtils.selectFileType(page, fileType);
		AddDatabaseFileUploadUtils.enterDatabaseName(page, dbName);
		AddDatabaseFileUploadUtils.selectDatabaseType(page, dbType);
		AddDatabaseFileUploadUtils.selectMetamodelType(page, metaModelType);
		AddDatabaseFileUploadUtils.uploadFile(page, fileName);
		AddDatabaseFormUtils.clickOnConnectButton(page);

		// validate the db created
		AddDatabaseFileUploadUtils.checkColumnsAreEditable(page);
		AICorePageUtils.clickOnButton(page, "Import");
		boolean isTitleVisible = AddDatabasePageUtils.verifyDatabaseTitle(page, dbName);
		Assertions.assertTrue(isTitleVisible, "Database title is not visible");
		String dbID = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		return dbID;
	}
	
	public static String getDatabaseID(Page page, String dbName) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, dbName);
		AddDatabasePageUtils.clickOnDatabaseNameInCatalog(page, dbName);
		boolean isTitleVisible = AddDatabasePageUtils.verifyDatabaseTitle(page, dbName);
		Assertions.assertTrue(isTitleVisible, "Database title is not visible");
		String dbID = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		return dbID;
	}

}
