package aicore.unit.documentation.platformnavigation.adminsettings;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.AdminQueryPageUtils;
import aicore.utils.settings.SettingsPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/AdminSettings/AdminQueryDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class AdminQueryDocumentationTests extends AbstractPlaywrightTestBase {

	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	static Stream<Arguments> adminQueryData() {
		return Stream.of(
				Arguments.of("Local Master Database", "select * from ENGINECONCEPT", "14",
						"ENGINE, PARENTSEMOSSNAME, SEMOSSNAME, PARENTPHYSICALNAME, PARENTPHYSICALNAMEID, PHYSICALNAME, PHYSICALNAMEID, PARENTLOCALCONCEPTID, LOCALCONCEPTID, PK, IGNORE_DATA, ORIGINAL_TYPE, PROPERTY_TYPE, ADDITIONAL_TYPE"),
				Arguments.of("security", "select * from ENGINEMETA", "4", "ENGINEID, METAKEY, METAVALUE, METAORDER"),
				Arguments.of("scheduler", "select * from SMSS_JOB_RECIPES", "11",
						"USER_ID, JOB_ID, JOB_NAME, JOB_GROUP, CRON_EXPRESSION, CRON_TIMEZONE, PIXEL_RECIPE, PIXEL_RECIPE_PARAMETERS, JOB_CATEGORY, TRIGGER_ON_LOAD, UI_STATE"),
				Arguments.of("themes", "select * from ADMIN_THEME", "4", "ID, THEME_NAME, THEME_MAP, IS_ACTIVE"));
	}

	@ParameterizedTest(name = "Validate ''{0}'' Admin query")
	@MethodSource("adminQueryData")
	@DisplayName("Validate '<DATABASE_NAME>' Admin query")
	void validateAdminQuery(String databaseName, String query, String columnCount, String columnNames,
			@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Admin Query");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Settings");
		MainMenuUtils.clickOnOpenSettings(page);
		// User enables admin mode
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		}
		screenshots.captureAndHighlight("button", "Admin On");
		screenshots.captureAndHighlight("button", "Admin Query");
		clickOnCard(page, "Admin Query");
		AdminQueryPageUtils.clickOnSelectDatabase(page);
		screenshots.captureAndHighlight("List Item", databaseName);
		AdminQueryPageUtils.selectDatabase(page, databaseName);
		AdminQueryPageUtils.enterQuery(page, query);
		AdminQueryPageUtils.clickOnExecuteQueryButton(page);
		verifyTableColumns(page, columnCount, columnNames);
		screenshots.captureScreenshot(databaseName + "Query Results");
	}

	private void clickOnCard(Page page, String cardName) {
		SettingsPageUtils.checkCardVisible(page, cardName);
		SettingsPageUtils.clickOnCard(page, cardName);
	}

	private void verifyTableColumns(Page page, String columnCount, String expectedNames) {
		int expectedColumnCount = Integer.parseInt(columnCount);
		int actualColumnCount = AdminQueryPageUtils.getTableHeaderCount(page);
		List<String> actualHeaderNamesList = AdminQueryPageUtils.getTableHeaderNames(page);
		List<String> expectedHeaderNamesList = Arrays.asList(expectedNames.split(",\\s*"));
		Assertions.assertEquals(expectedColumnCount, actualColumnCount, "Column count is not matching");
		Assertions.assertEquals(expectedHeaderNamesList, actualHeaderNamesList, "Column names are not matching");
	}
}
