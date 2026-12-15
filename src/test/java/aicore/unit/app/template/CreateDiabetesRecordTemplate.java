package aicore.unit.app.template;

import java.util.ArrayList;
import java.util.List;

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
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.page.app.AppTemplatePageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;
import aicore.utils.TestResources;


public class CreateDiabetesRecordTemplate extends AbstractPlaywrightTestBase {
	
	String appName = "Default Name Test App";
	private final List<String> appNames = new ArrayList<>();
	
	private static final String TEMPLATE_NAME = "Create Diabetes Record";
	private static final String QUERY_NAME = "insert-diabetes-record";
	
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
		for (String createdAppName : appNames) {
			CommonUtils.deleteAppForCleanup(page, createdAppName);
		}
		CommonUtils.deleteCatalogForCleanup(page, TestResources.TEST_DATABASE_NAME
		    );
	    logout(page);
	}
	
	private void verifyHeaders(Page page, String... expectedHeaders) {
	    Assertions.assertEquals(
	            List.of(expectedHeaders),
	            NotebookPageUtils.getNotebookOutputTableHeader(page),
	            "Headers are not matching");
	}
	
	private void verifyAppCreated(Page page) {
	    String name = CreateAppPopupUtils.userFetchAppName(page);
	    Assertions.assertFalse(name.isEmpty(), "Fetched App Name is Empty");
	    Assertions.assertEquals(appName, name);
	}
	
	private void verifyQueryValue(Page page, String column, String value) {
	    Assertions.assertTrue(
	        NotebookPageUtils.validateQuery(page, column, value),
	        "Query output is not visible");
	}
	
	/**
	 * Both checks of the template on one upload of TestDatabase, each in a new app from the template. Replaces two
	 * tests that each uploaded TestDatabase: CreateDiabetesRecordTemplate_test and
	 * CreateDiabetesRecordTemplateQueryValidation_test. They run in order; the first failure ends the test.
	 */
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("Create Diabetes Record template: its notebook's query returns the DIABETES columns, and a record "
			+ "added from the preview is found by a query")
	public void CreateDiabetesRecordTemplate_test (@PWPage Page page) {
		TestEnvironment.assumeTemplateAvailable(page, TEMPLATE_NAME);
		runTemplateNotebookAndVerifyHeaders(page);
		addRecordFromPreviewAndQueryIt(page);
	}

	private void runTemplateNotebookAndVerifyHeaders(Page page) {
		appName = TemplateCreationUtils.createAppFromTemplate(page, TEMPLATE_NAME);
		appNames.add(appName);
		verifyAppCreated(page);
		BlockSettingsUtils.closeBlockSettings(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnQueryName(page, QUERY_NAME);
		NotebookPageUtils.selectDatabaseFromDropdown(page, TestResources.TEST_DATABASE_NAME);
		NotebookPageUtils.clickOnRunCellButton(page);
		verifyHeaders(
		        page,
		        "AGE",
		        "BLOODPRESSURE",
		        "BMI",
		        "DIABETES_UNIQUE_ROW_ID",
		        "DIABETESPEDIGREEFUNCTION",
		        "END_DATE",
		        "GLUCOSE",
		        "INSULIN",
		        "MILESTONE",
		        "OUTCOME",
		        "PREGNANCIES",
		        "SKINTHICKNESS",
		        "START_DATE",
		        "TASK_GROUP",
		        "TASK_NAME",
		        "TOOLTIP");
	}

	/** Adding a record from the preview (and its success message) is the first half; the query then finds it */
	private void addRecordFromPreviewAndQueryIt(Page page) {
		String query= "SELECT * from diabetes WHERE ID=16767 AND AGE=35 AND LOCATION='Pune' AND GENDER='Male'";

		appName = TemplateCreationUtils.createAppFromTemplate(page, TEMPLATE_NAME);
		appNames.add(appName);
		verifyAppCreated(page);
		AppTemplatePageUtils.clickPreviewButton(page);
		NotebookPageUtils.addValueInField(page, "ID", "16767");
		NotebookPageUtils.addValueInField(page, "AGE", "35");
		NotebookPageUtils.addValueInField(page, "GENDER", "Male");
		NotebookPageUtils.addValueInField(page, "LOCATION", "Pune");
		NotebookPageUtils.clickOnRecordButton(page, "Add record");
		NotebookPageUtils.checkSuccessMessage(page, "true");
		AppTemplatePageUtils.closePreviewWindow(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnQueryName(page, QUERY_NAME);
		NotebookPageUtils.selectDatabaseType(page, TestResources.TEST_DATABASE_NAME);
		NotebookPageUtils.clickOnRunCellButtonDatabase(page);
		NotebookPageUtils.checkDatabaseOutput(page);
		NotebookPageUtils.modifySqlQuery(page, query);
		NotebookPageUtils.clickOnRunCellButton(page);
		verifyQueryValue(page, "AGE", "35");
		verifyQueryValue(page, "LOCATION", "Pune");
		verifyQueryValue(page, "GENDER", "Male");
	}

}
