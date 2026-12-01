package aicore.unit.database;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;

public class DatabaseQueryPageTests extends AbstractPlaywrightTestBase {
	private String dbName = null;
	private String dbID = null;

	@BeforeEach
	public void setup(@PWPage Page page) throws IOException {
		loginNativeAdmin(page);
		
		String timestamp = CommonUtils.getTimeStampName();
		dbName = "CSV db" + timestamp;
		String fileName = TestResources.DIABETES_CSV;
		String dbType = "h2";
		String metaModelType = "asFlatTable";
		// precondition, not under test: created through the API (AddFileUploadDatabaseTests covers the import page)
		dbID = DatabaseTestUtils.createDiabetesCsvDatabase(page, dbName);
		
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, dbName);
		AddDatabasePageUtils.clickOnDatabaseNameInCatalog(page, dbName);
		boolean isTitleVisible = AddDatabasePageUtils.verifyDatabaseTitle(page, dbName);
		Assertions.assertTrue(isTitleVisible, "Database title is not visible");
	}

	@Test
	public void testRunQueryDB(@PWPage Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);
		String query = "SELECT AGE, BMI from DIABETES";
		AddDatabasePageUtils.enterQuery(page, query);
		AddDatabasePageUtils.clickOnRunQueryButton(page);

		// validate headers
		String headerNames = "AGE, BMI";
		List<String> expectedHeaderNames = Arrays.asList(headerNames.split(", "));
		List<String> actualHeaderNames = AddDatabasePageUtils.getQueryResponseTableHeader(page);
		Assertions.assertEquals(expectedHeaderNames, actualHeaderNames, "Headers are not matching");
	}

	@Test
	public void testViewAllDBColumns(@PWPage Page page) {
		AddDatabasePageUtils.clickOnOverview(page);
		AddDatabasePageUtils.clickOnQueryTab(page);

		// listed in the columns browser's order (case-sensitive)
		String columnNames = "Age, BMI, BloodPressure, DIABETES_UNIQUE_ROW_ID, DiabetesPedigreeFunction, Glucose, Insulin, Outcome, Pregnancies, SkinThickness";
		// validate headers
		List<String> expectedColumnNames = Arrays.asList(columnNames.split(", "));
		List<String> actualColumnNames = AddDatabasePageUtils.getDataColumns(page);
		Assertions.assertEquals(expectedColumnNames, actualColumnNames, "Columns are not matching");
	}

	@Test
	public void testSearchDBColumns(@PWPage Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);
		String columnName = "BMI";
		AddDatabasePageUtils.searchDataColumn(page, columnName);

		// validate
		boolean isColumnVisible = AddDatabasePageUtils.verifySearchedDataColumn(page, columnName);
		Assertions.assertTrue(isColumnVisible, "Searched " + columnName + " column is not visible in the list");
	}

	@Test
	public void testResetButton(@PWPage Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);
		String query = "SELECT AGE, BMI from DIABETES";
		AddDatabasePageUtils.enterQuery(page, query);
		AddDatabasePageUtils.clickOnResetButton(page);
		AddDatabasePageUtils.verifyQueryFieldIsEmpty(page);
	}

	@Test
	public void testRefreshDatabaseStructure(@PWPage Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);
		AddDatabasePageUtils.clickOnRefreshButtonForDataColumns(page);
		// the "Refreshing database structure" tile is now a spinner on the refresh button
		boolean isRefreshed = AddDatabasePageUtils.verifyDatabaseStructureRefreshed(page);
		Assertions.assertTrue(isRefreshed, "Database structure is not shown after refreshing");
	}

	@Test
	public void testCollapseButtons(@PWPage Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);

		// collapse
		String collapseButtonName = "Collapse all";
		AddDatabasePageUtils.clickOnCollapseAllButton(page);
		assertTrue(AddDatabasePageUtils.verifyAllColumnsAreCollapsed(page));
		assertTrue(AddDatabasePageUtils.verifyButtonNameChanged(page, "Expand all"));

		// expand
		AddDatabasePageUtils.clickOnExpandTableArrow(page, "DIABETES");
		assertTrue(AddDatabasePageUtils.verifyButtonNameChanged(page, collapseButtonName));

		// collapse again
		AddDatabasePageUtils.clickOnCollapseAllButton(page);
		assertTrue(AddDatabasePageUtils.verifyAllColumnsAreCollapsed(page));
	}

	@AfterEach
	public void tearDown(@PWPage Page page) {
		CommonUtils.deleteCatalogForCleanup(page, dbID);
		logout(page);
	}
}