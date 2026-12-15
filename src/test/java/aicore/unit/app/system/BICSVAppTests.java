package aicore.unit.app.system;

import aicore.utils.TestTags;
import org.junit.jupiter.api.Tag;
import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import com.microsoft.playwright.Page;
import aicore.utils.AppTestUtils;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.page.app.BISystemAppUtils;

@Tag(TestTags.NEEDS_BI_APP)
public class BICSVAppTests extends AbstractPlaywrightTestBase {
	private String timestamp = CommonUtils.getTimeStampName();
	private String appName = "Test app " + timestamp;
	private String databaseNameCSV = "DB created from CSV " + timestamp;
	private String databaseCSV_ID = null;
	private String insightName = "Test Automation " + timestamp;

	@BeforeEach
	public void createApp(@PWPage Page page) {
		loginNativeAdmin(page);
		HomePageUtils.navigateToHomePage(page);
		AppTestUtils.createApp(page, appName);
	}
	
	@Test
	public void createDatabaseAndInsightFromCSV_test(@PWPage Page page) throws IOException {
		// add database from csv file
		BISystemAppUtils.navigateToBIApp(page);
		
		BISystemAppUtils.clickOnCatalogOption(page);
		BISystemAppUtils.clickOnAddDatabaseButton(page);
		BISystemAppUtils.enterDatabaseName(page, databaseNameCSV);
		BISystemAppUtils.uploadCSVFile(page);
		AICorePageUtils.clickOnButton(page, "Next");
		AICorePageUtils.clickOnButton(page, "Import");
		// TODO toast disappears quickly need a better way to validate
//		String expectedDBToastMessage = "Success";
//		String actualDBToastMessage = BISystemAppUtils.verifyDBCreatedToastMessage(page);
//		assertEquals(expectedDBToastMessage, actualDBToastMessage, "Database creation failed");
//		logger.info("the success toast is quick skipping for now");
		
		// get the database id from to delete resource after
		databaseCSV_ID = DatabaseTestUtils.getDatabaseID(page, databaseNameCSV);
		BISystemAppUtils.navigateToBIApp(page);
		
		// create an insight from the newly created database
		BISystemAppUtils.clickOnAppOption(page);
		BISystemAppUtils.searchDatabaseName(page, databaseNameCSV);
		BISystemAppUtils.clickOnAddAllOption(page);
		BISystemAppUtils.clickOnImportButtonOfSelectedColumns(page);
		BISystemAppUtils.mouseHoverOnDatabaseFrame(page);
		BISystemAppUtils.clickOnVisualizeDataOption(page);
		BISystemAppUtils.clickOnWorkspaceSaveButton(page);
		BISystemAppUtils.enterInsightName(page, insightName);
		BISystemAppUtils.selectProjectName(page, appName);

		// TODO toast message timing
//		String expectedInsightToastMessage = "Successfully saved insight(s)";
//		String actualInsightToastMessage = BISystemAppUtils.verifySavedInsightSuccessMsg(page);
//		assertEquals(actualInsightToastMessage, expectedInsightToastMessage, "Insights creation failed");
	}
	
	@AfterEach
	public void cleanUp(@PWPage Page page) {
		CommonUtils.deleteAppForCleanup(page, appName);
		CommonUtils.deleteCatalogForCleanup(page, databaseCSV_ID);
		logout(page);
	}

}
