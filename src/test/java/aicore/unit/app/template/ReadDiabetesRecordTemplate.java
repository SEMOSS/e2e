package aicore.unit.app.template;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.microsoft.playwright.Page;
import aicore.utils.TestEnvironment;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.Steps;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.page.app.AppTemplatePageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class ReadDiabetesRecordTemplate extends AbstractPlaywrightTestBase {
	
	String timestamp = CommonUtils.getTimeStampName();
	String appName = "Test app " + timestamp;	
	String secondAppName = "";

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		String databaseId = DatabaseTestUtils.uploadDatabaseZip(
		        page,
		        TestResources.TEST_DATABASE_NAME, 
		        TestResources.TEST_DATABASE_ZIP);   

		Assertions.assertNotNull(databaseId);
		Assertions.assertFalse(databaseId.isBlank());
	}	
	@AfterEach
	void tearDown(@PWPage Page page) {
		CommonUtils.deleteAppForCleanup(page, appName);
		CommonUtils.deleteAppForCleanup(page, secondAppName);
		CommonUtils.deleteCatalogForCleanup(page, TestResources.TEST_DATABASE_NAME
		    );
	    logout(page);
	}
	
	private void verifyAppCreated(Page page) {
	    String appName = CreateAppPopupUtils.userFetchAppName(page);
	    Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
	}
	
	
	/**
	 * Both checks of the template on one upload of TestDatabase, each in a new app from the template. Replaces two
	 * tests that each uploaded TestDatabase: CreateAppUsingReadDiabetesRecordTemplate_test and
	 * CreateAppUsingReadDiabetesRecordTemplateExisting_test. They run in order; the first failure ends the test.
	 */
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Read Diabetes Record template: its on-page-load notebook reads TestDatabase, and the preview shows "
			+ "the record picked by its unique id")
	public void CreateAppUsingReadDiabetesRecordTemplate_test (@PWPage Page page) {
		TestEnvironment.assumeTemplateAvailable(page, "Read Diabetes Record");
		Steps.run(
				Steps.step("On-page-load notebook reads TestDatabase", () -> {
					appName = TemplateCreationUtils.createAppFromTemplate(page, "Read Diabetes Record");
					verifyAppCreated(page);
					NotebookPageUtils.clickOnNotebooksOption(page);
					NotebookPageUtils.clickOnQueryName(page, "on-page-load");
					NotebookPageUtils.selectDatabaseType(page, TestResources.TEST_DATABASE_NAME);
					NotebookPageUtils.clickOnRunCellButtonDatabase(page);
					NotebookPageUtils.checkDatabaseOutput(page);
				}),
				Steps.step("Preview shows the record picked by its unique id", () -> {
					secondAppName = TemplateCreationUtils.createAppFromTemplate(page, "Read Diabetes Record");
					verifyAppCreated(page);
					AppTemplatePageUtils.clickPreviewButton(page);
					NotebookPageUtils.selectValueFromDropdown(page, "4", "Select Unique ID");
					NotebookPageUtils.checkRecordWithUniqueId(page, "4");
				}));
	}

}
