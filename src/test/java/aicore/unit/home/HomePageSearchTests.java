package aicore.unit.home;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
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

	@Test
	void testApp(@PWPage Page page) {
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

	@Test
	void testModel(@PWPage Page page) {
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

	@Test
	void testFunction(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String functionName = "Test function " + timestamp;

		try {
			String functionId = AddSpecificFunctionPageUtils.addFunction(page, functionName);
			
			searchTests(page, functionId);
		} finally {
			CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION, functionName);
		}
	}

	// TODO
//	@Test
	void testVector(@PWPage Page page) {

	}
	
	// TODO
//	@Test
	void testStorage(@PWPage Page page) {

	}


	@Test
	void testDatabase(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String dbName = "CSV db" + timestamp;
		String dbID = null;
		try {
			// a precondition of the search, so through the API (the import page is tested by the database tests;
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
