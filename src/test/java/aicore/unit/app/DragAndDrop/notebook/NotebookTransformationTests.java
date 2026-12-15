package aicore.unit.app.DragAndDrop.notebook;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.utils.DatabaseTestUtils;
import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;
import aicore.utils.TestResources;

public class NotebookTransformationTests extends AbstractPlaywrightTestBase {
	private static final Logger logger = LogManager.getLogger(NotebookTransformationTests.class);
    SoftAssertions softAssert = new SoftAssertions();
	private static final String TEST_DATABASE_NAME = "TestDatabase"; 
	private final List<String> appNames = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
	    logger.info("BEFORE ALL: creating DataBase");
	    loginAdmin(page);
	    HomePageUtils.navigateToHomePage(page);
	    // TestDatabase is setup here, not under test: upload it through the API
	    DatabaseTestUtils.uploadDatabaseZip(page, TEST_DATABASE_NAME, TestResources.TEST_DATABASE_ZIP);

	    CatalogPageUtils.clickOnMetadataTab(page);
	}

	/**
	 * A new app with a "Test" notebook whose first cell is a Custom Query on TestDatabase. Each transformation gets
	 * its own app: hidden cells of another notebook stay in the page and NotebookPageUtils reads the first match.
	 */
	private void createAppWithCustomQueryNotebook(Page page) {
	    logger.info("creating App");
	    String appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
	    appNames.add(appName);

	    softAssert.assertThat(DragAndDropBlocksPageUtils.verifyPage1IsVisible(page))
	            .as("Page is not visible")
	            .isTrue();
	    softAssert.assertThat(DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page))
	            .as("Welcome text box not visible")
	            .isTrue();
	    softAssert.assertThat(DragAndDropBlocksPageUtils.verifyWelcomeText(page))
	          .as("Mismatch between the expected and actual message")
	          .isEqualTo("Welcome to the UI Builder! Drag and drop blocks to use in your app.");

	    BlockSettingsUtils.closeBlockSettings(page);

	    logger.info("clickOnNotebooksOption");
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Custom Query");
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.selectDatabaseType(page, TEST_DATABASE_NAME);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logger.info("AFTER ALL: Deleting App and Catalog");
		for (String appName : appNames) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		CommonUtils.deleteCatalogForCleanup(page, TEST_DATABASE_NAME );	
		logout(page);
	}

	
	private void verifyColumnValuesAreTodaysDateWithCurrentTime(Page page, String columnName) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		LocalDate today = LocalDate.now();
		List<String> columnValues = NotebookPageUtils.getColumnValues(page, columnName);
		for (String columnValue : columnValues) {
			LocalDateTime actual = LocalDateTime.parse(columnValue.trim(), formatter);
			if (!actual.toLocalDate().equals(today)) {
				throw new AssertionError("Value '" + columnValue + "' does not match today's date: " + today);
			}
			LocalDateTime expected = LocalDateTime.now();
			long diffSeconds = Math.abs(Duration.between(actual, expected).getSeconds());
			Assertions.assertTrue(diffSeconds <= 5, "time differs by more than 5 seconds");
		}
	}

	
	private void verifyColumnValuesAreTodaysDateWithTimestamp(Page page, String columnName, String expectedTimestamp) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		List<String> columnValues = NotebookPageUtils.getColumnValues(page, columnName);
		for (String columnValue : columnValues) {
			String cleaned = columnValue.replace("T", " ");
			LocalDateTime actual = LocalDateTime.parse(cleaned, formatter);
			String expected = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " " + expectedTimestamp;
			Assertions.assertEquals(expected, actual.format(formatter), "timestamp values not matching");
		}
	}

	
	private void verifyColumnValuesGreaterThanOrEqualTo(Page page, String columnName, String minValue) {
		List<String> columnValues = NotebookPageUtils.getColumnValues(page, columnName);
		double min = Double.parseDouble(minValue);
		for (String val : columnValues) {
			String cleaned = val.trim();
			double numericValue;
			try {
				numericValue = Double.parseDouble(cleaned);
			} catch (NumberFormatException e) {
				Assertions.fail("Column value for " + columnName + " is not numeric: " + cleaned);
				return;
			}
			Assertions.assertTrue(numericValue >= min, "Expected " + columnName
					+ " value to be greater than or equal to " + minValue + " but found " + numericValue);
		}
	}

	
	/**
	 * The notebook transformations on one upload of TestDatabase, each in a new app of its own. Replaces three
	 * tests that each uploaded TestDatabase and created an app: TC01 (Timestamp), TC02 (Date Difference) and
	 * NotebookQueryUppercaseTests TC01 (Uppercase). They run in order; the first failure ends the test.
	 */
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@DisplayName("TC01-TC03_Validate notebook transformations: Timestamp, Date Difference using UI fields, Uppercase")
	void testValidateNotebookTransformations(@PWPage Page page) {
		validateTimestampFunctionInTransformation(page);
		validateDateDifferenceTransformationUsingUiFields(page);
		validateUppercaseFunctionInTransformation(page);
	}

	private void validateTimestampFunctionInTransformation(Page page) {
		createAppWithCustomQueryNotebook(page);
		NotebookPageUtils.writeQuery(page, "SELECT BMI FROM DIABETES LIMIT 20");
		NotebookPageUtils.clickOnRunCellButton(page);
		String frameID = NotebookPageUtils.getFrameID(page);
	
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptionsOnCurrentCell(page);
		NotebookPageUtils.clickTransformationOnCurrentCell(page);
		NotebookPageUtils.selectTransformationOptionDropdown(page, "Timestamp");
		
		
		BlockSettingsUtils.selectFrame(page, frameID);
		NotebookPageUtils.enterColumnName(page, "BMI_IncludeTime");
		NotebookPageUtils.clickOnIncludeTimeCheckbox(page);
		NotebookPageUtils.clickOnRunAllCellButton(page);

//		Assertions.assertEquals(expectedHeaderNamesIncludeTime, actualHeaderNamesIncludeTime,
//				"Headers are not matching");

		NotebookPageUtils.clickOnIncludeTimeCheckbox(page);
		NotebookPageUtils.enterColumnName(page, "BMI_ExcludeTime");
		NotebookPageUtils.clickOnRunAllCellButton(page);

		List<String> expectedHeaderNamesExcludeTime = Arrays.asList("BMI", "BMI_ExcludeTime");
		List<String> actualHeaderNamesExcludeTime = NotebookPageUtils.getNotebookOutputTableHeader(page);
		Assertions.assertEquals(expectedHeaderNamesExcludeTime, actualHeaderNamesExcludeTime,
				"Headers are not matching");
		verifyColumnValuesAreTodaysDateWithTimestamp(page, "BMI_ExcludeTime", "00:00:00");
	}

	private void validateDateDifferenceTransformationUsingUiFields(Page page) {
		createAppWithCustomQueryNotebook(page);
		NotebookPageUtils.writeQuery(page, "SELECT START_DATE, END_DATE FROM DIABETES LIMIT 20");
		NotebookPageUtils.clickOnRunCellButton(page);
		String frameID = NotebookPageUtils.getFrameID(page);

		NotebookPageUtils.mouseHoverOnNotebookHiddenOptionsOnCurrentCell(page);
		NotebookPageUtils.clickTransformationOnCurrentCell(page);
		NotebookPageUtils.selectTransformationOptionDropdown(page, "Date Difference");
		
		BlockSettingsUtils.selectFrame(page, frameID);
		
		NotebookPageUtils.selectTransformationValueFromDropdown(page, "START_DATE", "Start Date Column");
		NotebookPageUtils.selectTransformationValueFromDropdown(page, "END_DATE", "End Date Column");
		
		NotebookPageUtils.enterColumnName(page, "DATE_DIFF_DAYS");
		NotebookPageUtils.clickOnRunAllCellButton(page);

		List<String> expectedHeaderNames = Arrays.asList("DATE_DIFF_DAYS", "END_DATE", "START_DATE");
		List<String> actualHeaderNames = NotebookPageUtils.getNotebookOutputTableHeader(page);
		Assertions.assertEquals(expectedHeaderNames, actualHeaderNames, "Headers are not matching");

		verifyColumnValuesGreaterThanOrEqualTo(page, "DATE_DIFF_DAYS", "0");
	}

	/** Was NotebookQueryUppercaseTests#testValidateUppercaseFunctionInTransformation, with the same setup */
	private void validateUppercaseFunctionInTransformation(Page page) {
		createAppWithCustomQueryNotebook(page);
		NotebookPageUtils.writeQuery(page, "SELECT TASK_GROUP FROM DIABETES LIMIT 20");
		NotebookPageUtils.clickOnRunCellButton(page);
		String frameID = NotebookPageUtils.getFrameID(page);

		NotebookPageUtils.mouseHoverOnNotebookHiddenOptionsOnCurrentCell(page);
		NotebookPageUtils.clickTransformationOnCurrentCell(page);
		NotebookPageUtils.selectTransformationOptionDropdown(page, "Uppercase");
		BlockSettingsUtils.selectFrame(page, frameID);
		NotebookPageUtils.selectColumnForTransformation(page, "TASK_GROUP");
		NotebookPageUtils.clickOnRunAllCellButton(page);

		List<String> expectedHeaderNames = Arrays.asList("TASK_GROUP");
		List<String> actualHeaderNames = NotebookPageUtils.getNotebookOutputTableHeader(page);
		Assertions.assertEquals(expectedHeaderNames, actualHeaderNames, "Headers are not matching");

		Assertions.assertTrue(NotebookPageUtils.isColumnDataInUppercase(page, "TASK_GROUP"),
				"Column data is not in uppercase format for column: TASK_GROUP");
	}
}
