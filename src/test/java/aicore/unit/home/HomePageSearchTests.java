package aicore.unit.home;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.function.AddSpecificFunctionPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AppTestUtils;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.ModelTestUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.CreateAppPopupUtils;

/**
 * Test search page for every catalog type
 */
public class HomePageSearchTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	/**
	 * Creates an app, a model, a function and a database and finds each with the home page search, after one login
	 * (replaces testApp, testModel, testFunction and testDatabase). One section per catalog type, in order; the first
	 * failure ends the test. Each section deletes what it created.
	 */
	@Test
	@DisplayName("Home page search finds a new app, model, function and database")
	void testSearchEveryCatalogType(@PWPage Page page) {
		searchApp(page);
		searchModel(page);
		searchFunction(page);
		searchDatabase(page);
	}

	private void searchApp(Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String appName = "Test app " + timestamp;
		try {
			AppTestUtils.createApp(page, appName);

			String appNameActual = CreateAppPopupUtils.userFetchAppName(page);
			assertEquals(appName, appNameActual);
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnHome(page);

			searchTests(page, appName);
		} finally {
			// clean up
			CommonUtils.navigateAndDeleteApp(page, appName);
		}

	}

	private void searchModel(Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String modelName = "Test model " + timestamp;

		try {

			String modelId = ModelTestUtils.addModel(page, modelName);
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnHome(page);

			searchTests(page, modelName);
		} finally {
			CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelName);
		}
	}

	private void searchFunction(Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String functionName = "Test function " + timestamp;

		try {
			String functionId = AddSpecificFunctionPageUtils.addFunction(page, functionName);
			
			searchTests(page, functionId);
		} finally {
			CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION, functionName);
		}
	}

	private void searchDatabase(Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String dbName = "CSV db" + timestamp;
		String dbID = null;
		try {
			// it currently creates the database but then fails on its metadata step and stays on the form)
			dbID = DatabaseTestUtils.createDiabetesCsvDatabase(page, dbName);
			searchTests(page, dbID);
		} finally {
			if (dbID != null) {
				CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, dbID);
			}
		}
	}
	
	private void searchTests(Page page, String catalogName) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnHome(page);

		// search
		HomePageUtils.searchCatalog(page, catalogName);
		boolean isCardVisible = HomePageUtils.verifySearchResultIsVisible(page, catalogName);
		Assertions.assertTrue(isCardVisible, "Searched data is not visible in search result list");
		// selecting a result opens it (and closes the search popup)
		HomePageUtils.selectSearchResultFilterOption(page, catalogName);
	}

}
