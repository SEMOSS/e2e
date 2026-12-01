package aicore.unit.settings.admin;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.JobPageUtils;
import aicore.utils.settings.SettingsPageUtils;

public class JobPageLoadingTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		SettingsPageUtils.clickOnAdminButton(page);
		JobPageUtils.clickOnJobTile(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	@Test
	void testLoadPage(@PWPage Page page) {
		String title = "Jobs";
		String actualTitle = JobPageUtils.verifyTitleOfJobPage(page, title);
		Assertions.assertEquals(actualTitle, title, "Job page title mismatch");

		String subtitle = "Manage and schedule cron jobs for the platform";
		String actualSubtitle = JobPageUtils.verifySubtitleOfJobPage(page, subtitle);
		Assertions.assertEquals(actualSubtitle, subtitle, "Job page subtitle mismatch");

		// the jobs table no longer has a search box (only the History tab has one)

		String message = "No jobs found";
		boolean isMessageVisible = JobPageUtils.verifyNoJobsMessageOnJobPage(page, message);
		Assertions.assertTrue(isMessageVisible, "No jobs message not visible: " + message);

		boolean isSearchBoxVisible = JobPageUtils.verifySearchBoxVisibleOnHistoryTable(page);
		Assertions.assertTrue(isSearchBoxVisible, "Search box not visible on History table");

		message = "No job history.";
		isMessageVisible = JobPageUtils.verifyNoJobHistoryMessageOnJobPage(page, message);
		Assertions.assertTrue(isMessageVisible, "No job history message not visible: " + message);
	}

	@ParameterizedTest
	@ValueSource(strings = { "Active jobs", "Runs (24h)", "Success rate (24h)", "Failures (24h)" })
	void testPageStatusTiles(String tile, @PWPage Page page) {
		boolean isTileVisible = JobPageUtils.verifyStatusTilesVisibleOnJobPage(page, tile);
		Assertions.assertTrue(isTileVisible, "Tile not visible: " + tile);
	}

	@ParameterizedTest
	@ValueSource(strings = { "All", "Active", "Inactive" })
	void testPageStatusTabs(String tab, @PWPage Page page) {
		boolean isTabVisible = JobPageUtils.verifyTabsVisibleOnJobPage(page, tab);
		Assertions.assertTrue(isTabVisible, "Tab not visible: " + tab);
	}

	@ParameterizedTest
	@ValueSource(strings = { "Pause", "Resume", "Delete", "Add New" })
	void testViewButtons(String btn, @PWPage Page page) {
		boolean isButtonVisible = JobPageUtils.verifyButtonsVisibleOnJobPage(page, btn);
		Assertions.assertTrue(isButtonVisible, "Button not visible: " + btn);
	}

	@ParameterizedTest
	@ValueSource(strings = { "Pause", "Resume", "Delete" })
	void testViewDisabledButtons(String btn, @PWPage Page page) {
		boolean isButtonDisabled = JobPageUtils.verifyButtonsDisabledOnJobPage(page, btn);
		Assertions.assertTrue(isButtonDisabled, "Button is not disabled: " + btn);
	}

	@ParameterizedTest
	@ValueSource(strings = { "Name", "Frequency", "Time Zone", "Tags", "Last Run", "Modified By", "Actions" })
	void testJobTable(String column, @PWPage Page page) {
		boolean isColumnVisible = JobPageUtils.verifyJobTableColumns(page, column);
		Assertions.assertTrue(isColumnVisible, "Column not visible: " + column);
	}

	@ParameterizedTest
	@ValueSource(strings = { "Name", "Run Date", "Duration" })
	void testJobHistoryTable(String column, @PWPage Page page) {
		boolean isColumnVisible = JobPageUtils.verifyHistoryTableColumns(page, column);
		Assertions.assertTrue(isColumnVisible, "Column not visible: " + column);
	}

}
