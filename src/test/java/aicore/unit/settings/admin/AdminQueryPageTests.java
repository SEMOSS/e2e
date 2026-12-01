package aicore.unit.settings.admin;

import aicore.utils.TestTags;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.AdminQueryPageUtils;
import aicore.utils.settings.SettingsPageUtils;

@Tag(TestTags.REGRESSION)
public class AdminQueryPageTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		SettingsPageUtils.clickOnAdminButton(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	@ParameterizedTest(name = "[{index}] DB={0}, Query={1}")
	@MethodSource("queryTestData")
	void testQueries(String databaseName, String query, int expectedColumnCount, String expectedNames,
			@PWPage Page page) {
		SettingsPageUtils.clickOnCard(page, "Admin Query");
		AdminQueryPageUtils.clickOnSelectDatabase(page);
		AdminQueryPageUtils.selectDatabase(page, databaseName);
		AdminQueryPageUtils.enterQuery(page, query);
		AdminQueryPageUtils.clickOnExecuteQueryButton(page);

		int actualColumnCount = AdminQueryPageUtils.getTableHeaderCount(page);
		List<String> actualHeaderNamesList = AdminQueryPageUtils.getTableHeaderNames(page);
		List<String> expectedHeaderNamesList = Arrays.asList(expectedNames.split(",\\s*"));

		Assertions.assertEquals(expectedColumnCount, actualColumnCount, "Column count is not matching");
		Assertions.assertEquals(expectedHeaderNamesList, actualHeaderNamesList, "Column names are not matching");
	}

	/** The results table shows the column names as the database returns them (upper case for these H2 databases) */
	Stream<Arguments> queryTestData() {
		return Stream.of(
				Arguments.of("Local Master Database", "select * from ENGINECONCEPT", 14,
				"ENGINE, PARENTSEMOSSNAME, SEMOSSNAME, PARENTPHYSICALNAME, PARENTPHYSICALNAMEID, PHYSICALNAME, PHYSICALNAMEID, PARENTLOCALCONCEPTID, LOCALCONCEPTID, PK, IGNORE_DATA, ORIGINAL_TYPE, PROPERTY_TYPE, ADDITIONAL_TYPE"),
				Arguments.of("security", "select * from ENGINEMETA", 4, "ENGINEID, METAKEY, METAVALUE, METAORDER"),
				Arguments.of("scheduler", "select * from SMSS_JOB_RECIPES", 11,
						"USER_ID, JOB_ID, JOB_NAME, JOB_GROUP, CRON_EXPRESSION, CRON_TIMEZONE, PIXEL_RECIPE, PIXEL_RECIPE_PARAMETERS, JOB_CATEGORY, TRIGGER_ON_LOAD, UI_STATE"),
				Arguments.of("themes", "select * from ADMIN_THEME", 4, "ID, THEME_NAME, THEME_MAP, IS_ACTIVE"),
				Arguments.of("User Tracking Database", "select * from INSIGHT_OPENS", 4,
						"INSIGHTID, USERID, OPENED_ON, ORIGIN"));
	}

}
