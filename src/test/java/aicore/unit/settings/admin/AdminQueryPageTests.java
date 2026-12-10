package aicore.unit.settings.admin;

import aicore.utils.TestTags;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.AdminQueryPageUtils;
import aicore.utils.settings.SettingsPageUtils;

@Tag(TestTags.REGRESSION)
public class AdminQueryPageTests extends AbstractPlaywrightTestBase {

	private record QueryRow(String databaseName, String query, int expectedColumnCount, String expectedNames) {
	}

	/** The results table shows the column names as the database returns them (upper case for these H2 databases) */
	private static final List<QueryRow> QUERY_ROWS = List.of(
			new QueryRow("Local Master Database", "select * from ENGINECONCEPT", 14,
					"ENGINE, PARENTSEMOSSNAME, SEMOSSNAME, PARENTPHYSICALNAME, PARENTPHYSICALNAMEID, PHYSICALNAME, PHYSICALNAMEID, PARENTLOCALCONCEPTID, LOCALCONCEPTID, PK, IGNORE_DATA, ORIGINAL_TYPE, PROPERTY_TYPE, ADDITIONAL_TYPE"),
			new QueryRow("security", "select * from ENGINEMETA", 4, "ENGINEID, METAKEY, METAVALUE, METAORDER"),
			new QueryRow("scheduler", "select * from SMSS_JOB_RECIPES", 11,
					"USER_ID, JOB_ID, JOB_NAME, JOB_GROUP, CRON_EXPRESSION, CRON_TIMEZONE, PIXEL_RECIPE, PIXEL_RECIPE_PARAMETERS, JOB_CATEGORY, TRIGGER_ON_LOAD, UI_STATE"),
			new QueryRow("themes", "select * from ADMIN_THEME", 4, "ID, THEME_NAME, THEME_MAP, IS_ACTIVE"),
			new QueryRow("User Tracking Database", "select * from INSIGHT_OPENS", 4,
					"INSIGHTID, USERID, OPENED_ON, ORIGIN"));

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	/**
	 * Runs every query row after one login, in order; the first failing row ends the test.
	 * Each row opens Admin Query afresh, so its results cannot be confused with the previous row's table.
	 */
	@Test
	void testQueries(@PWPage Page page) {
		Steps.forEachCase(QUERY_ROWS, QueryRow::databaseName, row -> {
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenSettings(page);
			SettingsPageUtils.clickOnAdminButton(page);
			SettingsPageUtils.clickOnCard(page, "Admin Query");
			AdminQueryPageUtils.clickOnSelectDatabase(page);
			AdminQueryPageUtils.selectDatabase(page, row.databaseName());
			AdminQueryPageUtils.enterQuery(page, row.query());
			AdminQueryPageUtils.clickOnExecuteQueryButton(page);

			int actualColumnCount = AdminQueryPageUtils.getTableHeaderCount(page);
			List<String> actualHeaderNamesList = AdminQueryPageUtils.getTableHeaderNames(page);
			List<String> expectedHeaderNamesList = Arrays.asList(row.expectedNames().split(",\\s*"));

			String context = " (DB=" + row.databaseName() + ", Query=" + row.query() + ")";
			Assertions.assertEquals(row.expectedColumnCount(), actualColumnCount,
					"Column count is not matching" + context);
			Assertions.assertEquals(expectedHeaderNamesList, actualHeaderNamesList,
					"Column names are not matching" + context);
		});
	}

}
