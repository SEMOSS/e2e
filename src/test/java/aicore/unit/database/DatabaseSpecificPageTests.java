package aicore.unit.database;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CatalogSetupUtils;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.Steps;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestTags;
import aicore.utils.ViewUsagePageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

/**
 * A database's own page: Overview, Usage, Query, Metadata and MCP tabs, Export and metadata edit
 */
@Tag(TestTags.SMOKE)
public class DatabaseSpecificPageTests extends AbstractPlaywrightTestBase {

	private String dbName = null;
	private String dbID = null;

	@BeforeEach
	public void setup(@PWPage Page page) throws IOException {
		loginNativeAdmin(page);
		String timestamp = CommonUtils.getTimeStampName();
		dbName = "CSV db" + timestamp;
		// precondition, not under test: created through the API (AddFileUploadDatabaseTests covers the import page)
		dbID = DatabaseTestUtils.createDiabetesCsvDatabase(page, dbName);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, dbName);
		AddDatabasePageUtils.clickOnDatabaseNameInCatalog(page, dbName);
		boolean isTitleVisible = AddDatabasePageUtils.verifyDatabaseTitle(page, dbName);
		Assertions.assertTrue(isTitleVisible, "Database title is not visible");
	}

	@AfterEach
	public void tearDown(@PWPage Page page) {
		CommonUtils.deleteCatalogForCleanup(page, dbID);
		logout(page);
	}

	/**
	 * One database for every check on its page (was 6 tests here and 6 in DatabaseQueryPageTests, each creating the
	 * same database). Each section starts from the database's page; the sections run in order and the first failure
	 * ends the test. The metadata edit comes last.
	 */
	@Test
	@DisplayName("Database page: overview, usage, query tab (run query, columns, search, reset, refresh, collapse), metadata tab, export, tools after MCP generation, and tags edit")
	public void testDatabasePage(@PWPage Page page) {
		Steps.run(
				section(page, "Overview", () -> testOverview(page)),
				section(page, "Usage", () -> testUsage(page)),
				section(page, "Run query", () -> testRunQueryDB(page)),
				section(page, "View all columns", () -> testViewAllDBColumns(page)),
				section(page, "Search columns", () -> testSearchDBColumns(page)),
				section(page, "Reset query", () -> testResetButton(page)),
				section(page, "Refresh database structure", () -> testRefreshDatabaseStructure(page)),
				section(page, "Collapse and expand", () -> testCollapseButtons(page)),
				section(page, "Metadata tab", () -> testMetadata(page)),
				section(page, "Export", () -> testExport(page)),
				section(page, "Tools after MCP generation", () -> testValidateToolsAfterMCPGeneration(page)),
				section(page, "Edit metadata tags", () -> testViewMetadataTags(page)));
	}

	/** A section that starts on the database's page (loaded fresh, so earlier sections leave nothing behind) */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			CatalogSetupUtils.openCatalogPage(page, TestResourceTrackerHelper.CATALOG_TYPE_DATABASE, dbID, dbName);
			body.execute();
		});
	}

	private void testUsage(Page page) {
		ViewUsagePageUtils.clickOnUsageTab(page);
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in REST via Pixel"));
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in Python"));
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use with LangChain API"));
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in Java"));
	}

	private void testMetadata(Page page) {
		AddDatabasePageUtils.clickOnMetadataTab(page);
		AddDatabasePageUtils.clickOnRefreshButton(page);
		// TODO need to try to edit and sync the metadata tab to see a bigger change
		AddDatabasePageUtils.selectDatabaseFromDropdown(page, "DIABETES");
		AddDatabasePageUtils.selectDatabaseFromDropdown(page, "DIABETES");
		AddDatabasePageUtils.clickApplyDatabaseButton(page);
		AddDatabasePageUtils.verifyMetaData(page);
		AddDatabasePageUtils.clickOnSaveButton(page);
	}

	private void testOverview(Page page) {
		AddDatabasePageUtils.clickOnOverview(page);
		String catalogDescription = "None"; // shown for an empty description
		assertTrue(AddCatalogPageBaseUtils.verifyCatalogDescription(page, catalogDescription));
	}

	private void testExport(Page page) throws IOException {
		Path path = AddDatabasePageUtils.clickOnExportButton(page);
		assertTrue(path.toFile().exists());
		assertTrue(path.toAbsolutePath().getFileName().toString().contains(dbID));
	}

	/////////////////////// QUERY (was DatabaseQueryPageTests)

	private void testRunQueryDB(Page page) {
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

	private void testViewAllDBColumns(Page page) {
		AddDatabasePageUtils.clickOnOverview(page);
		AddDatabasePageUtils.clickOnQueryTab(page);

		// listed in the columns browser's order (case-sensitive)
		String columnNames = "Age, BMI, BloodPressure, DIABETES_UNIQUE_ROW_ID, DiabetesPedigreeFunction, Glucose, Insulin, Outcome, Pregnancies, SkinThickness";
		// validate headers
		List<String> expectedColumnNames = Arrays.asList(columnNames.split(", "));
		List<String> actualColumnNames = AddDatabasePageUtils.getDataColumns(page);
		Assertions.assertEquals(expectedColumnNames, actualColumnNames, "Columns are not matching");
	}

	private void testSearchDBColumns(Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);
		String columnName = "BMI";
		AddDatabasePageUtils.searchDataColumn(page, columnName);

		// validate
		boolean isColumnVisible = AddDatabasePageUtils.verifySearchedDataColumn(page, columnName);
		Assertions.assertTrue(isColumnVisible, "Searched " + columnName + " column is not visible in the list");
	}

	private void testResetButton(Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);
		String query = "SELECT AGE, BMI from DIABETES";
		AddDatabasePageUtils.enterQuery(page, query);
		AddDatabasePageUtils.clickOnResetButton(page);
		AddDatabasePageUtils.verifyQueryFieldIsEmpty(page);
	}

	private void testRefreshDatabaseStructure(Page page) {
		AddDatabasePageUtils.clickOnQueryTab(page);
		AddDatabasePageUtils.clickOnRefreshButtonForDataColumns(page);
		// the "Refreshing database structure" tile is now a spinner on the refresh button
		boolean isRefreshed = AddDatabasePageUtils.verifyDatabaseStructureRefreshed(page);
		Assertions.assertTrue(isRefreshed, "Database structure is not shown after refreshing");
	}

	private void testCollapseButtons(Page page) {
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

	/////////////////////// EDIT

	private void testViewMetadataTags(Page page) {
		EditMetadataPageUtils.clickEditIcon(page);
		String tagName = "embeddings";
		EditMetadataPageUtils.enterTagName(page, tagName);
		EditMetadataPageUtils.clickOnSubmit(page);
		// TODO fix the toast message check
		List<String> tags = EditModelPageUtils.verifyTagNames(page);
		assertTrue(tags.contains(tagName));
	}

	private void testValidateToolsAfterMCPGeneration(Page page) {
		String toastMessage = "MCP generated";
		AICorePageUtils.clickOnTabButton(page, "MCP");
		EditModelPageUtils.clickOnGenerateMCPButtonFromMCPUsageTab(page);
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, toastMessage);
		Assertions.assertEquals(actualMessage, toastMessage, "Generate MCP creation failed");
		Map<String, List<String>> toolData = new HashMap<>();
		toolData.put("Get Database Table Structure", Arrays.asList("database"));
		toolData.put("Sql Query", Arrays.asList("database", "limit", "query", "commit"));
		toolData.forEach((toolName, parameters) -> {
			boolean isToolPresent = EditModelPageUtils.verifyToolsInGeneratedMCP(page, toolName);
			Assertions.assertTrue(isToolPresent, "Tool not displayed: " + toolName);
			boolean isParamPresent = EditModelPageUtils.verifyInputParameters(page, toolName, parameters);
			Assertions.assertTrue(isParamPresent, "Parameters not correct for: " + toolName);
		});
	}
}
