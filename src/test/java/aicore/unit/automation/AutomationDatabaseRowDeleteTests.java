package aicore.unit.automation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import aicore.framework.SemossApi;
import aicore.pages.automation.AutomationPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.annotations.PWPage;

/**
 * An automation that works on a database created from diabetes.csv: it queries one row, deletes it, and queries it
 * again, and the run must show the row before the delete and none after it. The test then deletes the automation
 * from its settings.
 */
public class AutomationDatabaseRowDeleteTests extends AbstractPlaywrightTestBase {

	/** Matches exactly one row of diabetes.csv (its first data row) */
	private static final String ROW_FILTER = " FROM DIABETES WHERE GLUCOSE = 148 AND BLOODPRESSURE = 72 AND AGE = 50";

	private final String timestamp = CommonUtils.getTimeStampName();
	private final String dbName = "Automation CSV db" + timestamp;
	private final String automationName = "Automation delete row " + timestamp;
	private String dbId;
	private String automationId;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		dbId = DatabaseTestUtils.createDiabetesCsvDatabase(page, dbName);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the test deletes the automation itself; this only runs into it when the test stopped before that
		if (automationId != null && !SemossApi.appIdsByName(page, automationName).isEmpty()) {
			CommonUtils.deleteAppForCleanup(page, automationId);
		}
		CommonUtils.deleteCatalogForCleanup(page, dbId);
		logout(page);
	}

	@Test
	@DisplayName("Automation queries a row, deletes it, and the row is gone on the next query")
	void queryDeleteAndQueryAgain(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAutomation(page);
		automationId = AutomationPageUtils.createAutomation(page, automationName);

		// Start -> Query database -> Delete database rows -> Query database
		Locator query = AutomationPageUtils.addStepAfter(page, AutomationPageUtils.startNode(page),
				AutomationPageUtils.QUERY_DATABASE_STEP);
		AutomationPageUtils.configureDatabaseStep(page, dbId, "SELECT *" + ROW_FILTER);
		Locator delete = AutomationPageUtils.addStepAfter(page, query, AutomationPageUtils.DELETE_DATABASE_ROWS_STEP);
		AutomationPageUtils.configureDatabaseStep(page, dbId, "DELETE" + ROW_FILTER);
		AutomationPageUtils.addStepAfter(page, delete, AutomationPageUtils.QUERY_DATABASE_STEP);
		AutomationPageUtils.configureDatabaseStep(page, dbId, "SELECT *" + ROW_FILTER);

		AutomationPageUtils.save(page);
		AutomationPageUtils.run(page);

		// the Run details number the steps from Start (1)
		List<Map<String, String>> before = AutomationPageUtils.getStepOutputRows(page, 2,
				AutomationPageUtils.QUERY_DATABASE_STEP);
		assertEquals(1, before.size(), "The first query should find the row before it is deleted: " + before);
		Map<String, String> row = before.get(0);
		assertEquals("148", row.get("GLUCOSE"), "Unexpected row returned: " + row);
		assertEquals("72", row.get("BLOODPRESSURE"), "Unexpected row returned: " + row);
		assertEquals("50", row.get("AGE"), "Unexpected row returned: " + row);

		List<Map<String, String>> after = AutomationPageUtils.getStepOutputRows(page, 4,
				AutomationPageUtils.QUERY_DATABASE_STEP);
		assertTrue(after.isEmpty(), "The row should be gone after the delete step, but the query returned: " + after);

		AutomationPageUtils.deleteAutomation(page, automationName);
		assertTrue(SemossApi.appIdsByName(page, automationName).isEmpty(),
				"The automation " + automationName + " still exists after deleting it");
	}
}
