package aicore.unit.settings.admin;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.JobPageUtils;
import aicore.utils.settings.SettingsPageUtils;

/**
 * The Jobs page in one test (one login): first the checks of the empty page (the former JobPageLoadingTests), then a
 * job is added, edited, paused and resumed, and deleted (the former testEditJob and testPauseJob, which each added
 * and deleted their own job). Locked with the other "jobs" tests: the empty-page checks expect "No jobs found".
 */
@ResourceLock("jobs")
public class JobPageTests extends AbstractPlaywrightTestBase {

	private static final List<String> STATUS_TILES = List.of("Active jobs", "Runs (24h)", "Success rate (24h)",
			"Failures (24h)");
	private static final List<String> TABS = List.of("All", "Active", "Inactive");
	private static final List<String> BUTTONS = List.of("Pause", "Resume", "Delete", "Add New");
	private static final List<String> DISABLED_BUTTONS = List.of("Pause", "Resume", "Delete");
	private static final List<String> JOB_TABLE_COLUMNS = List.of("Name", "Frequency", "Time Zone", "Tags", "Last Run",
			"Modified By", "Actions");
	private static final List<String> HISTORY_TABLE_COLUMNS = List.of("Name", "Run Date", "Duration");

	/** The job the test added, deleted in teardown */
	private String jobName = null;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		openJobs(page);
	}

	@AfterEach
	void deleteJob(@PWPage Page page) {
		try {
			if (jobName != null) {
				HomePageUtils.navigateToHomePage(page);
				openJobs(page);
				JobPageUtils.clickDeleteIcon(page, jobName);
				JobPageUtils.verifyPauseButtonEnabled(page, jobName);

				String actualMessage = JobPageUtils.jobDeletionToastMessage(page);
				Assertions.assertEquals(actualMessage, "Successfully deleted all selected jobs", "Job deletion failed");
			}
		} finally {
			jobName = null;
			logout(page);
		}
	}

	@Test
	@DisplayName("Jobs page: empty page loads (title, tiles, tabs, buttons, job and history tables), then add, edit, "
			+ "pause and resume a job")
	void testJobPage(@PWPage Page page) {
		Steps.run(Steps.step("Empty jobs page", () -> emptyJobPageLoads(page)), Steps.step("Add job", () -> {
			openJobs(page);
			JobPageUtils.clickOnAddJobButton(page);
			jobName = "test job " + CommonUtils.getTimeStampName();
			JobPageUtils.fillName(page, jobName);

			JobPageUtils.fillPixel(page, "1+2;");
			JobPageUtils.clickAddButton(page);

			String sectionName = "All";
			boolean isJobVisible = JobPageUtils.verifyJobTitle(page, jobName, sectionName);
			Assertions.assertTrue(isJobVisible, "Job title not visible: " + jobName);
		}), Steps.step("Edit job", () -> editJob(page)), Steps.step("Pause and resume job", () -> {
			// from a freshly loaded jobs page, whatever the edit left open
			HomePageUtils.navigateToHomePage(page);
			openJobs(page);
			pauseAndResumeJob(page);
		}));
	}

	private void openJobs(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		SettingsPageUtils.clickOnAdminButton(page);
		JobPageUtils.clickOnJobTile(page);
	}

	/**
	 * The former JobPageLoadingTests#testJobPageLoads. The checks run in order: the jobs tab first, then the History
	 * tab (which the history checks open)
	 */
	private void emptyJobPageLoads(Page page) {
		String title = "Jobs";
		String actualTitle = JobPageUtils.verifyTitleOfJobPage(page, title);
		Assertions.assertEquals(actualTitle, title, "Job page title mismatch");

		String subtitle = "Manage and schedule cron jobs for the platform";
		String actualSubtitle = JobPageUtils.verifySubtitleOfJobPage(page, subtitle);
		Assertions.assertEquals(actualSubtitle, subtitle, "Job page subtitle mismatch");

		// the jobs table no longer has a search box (only the History tab has one)
		String message = "No jobs found";
		Assertions.assertTrue(JobPageUtils.verifyNoJobsMessageOnJobPage(page, message),
				"No jobs message not visible: " + message);
		for (String tile : STATUS_TILES) {
			Assertions.assertTrue(JobPageUtils.verifyStatusTilesVisibleOnJobPage(page, tile),
					"Tile not visible: " + tile);
		}
		for (String tab : TABS) {
			Assertions.assertTrue(JobPageUtils.verifyTabsVisibleOnJobPage(page, tab), "Tab not visible: " + tab);
		}
		for (String btn : BUTTONS) {
			Assertions.assertTrue(JobPageUtils.verifyButtonsVisibleOnJobPage(page, btn), "Button not visible: " + btn);
		}
		for (String btn : DISABLED_BUTTONS) {
			Assertions.assertTrue(JobPageUtils.verifyButtonsDisabledOnJobPage(page, btn),
					"Button is not disabled: " + btn);
		}
		for (String column : JOB_TABLE_COLUMNS) {
			Assertions.assertTrue(JobPageUtils.verifyJobTableColumns(page, column), "Column not visible: " + column);
		}
		Assertions.assertTrue(JobPageUtils.verifySearchBoxVisibleOnHistoryTable(page),
				"Search box not visible on History table");
		String historyMessage = "No job history.";
		Assertions.assertTrue(JobPageUtils.verifyNoJobHistoryMessageOnJobPage(page, historyMessage),
				"No job history message not visible: " + historyMessage);
		for (String column : HISTORY_TABLE_COLUMNS) {
			Assertions.assertTrue(JobPageUtils.verifyHistoryTableColumns(page, column),
					"History column not visible: " + column);
		}
	}

	/** The former testEditJob */
	private void editJob(Page page) {
		// add tags
		JobPageUtils.clickEditIcon(page, jobName);
		JobPageUtils.editTags(page, 2);
		JobPageUtils.editPixel(page, "2+3;");
		JobPageUtils.clickSaveButton(page);

		// validate tags
		JobPageUtils.verifyAddedTag(page, "2", jobName);
	}

	/** The former testPauseJob */
	private void pauseAndResumeJob(Page page) {
		// start
		JobPageUtils.clickCheckBox(page, jobName);

		// pause
		JobPageUtils.clickPauseButton(page);
		boolean isStopped = JobPageUtils.isJobStopped(page, jobName);
		assertTrue(isStopped, "Test Job not stopped: " + jobName);

		boolean isSelected = JobPageUtils.isCheckboxSelected(page, jobName);
		assertFalse(isSelected, "Checkbox is still selected: " + isSelected);

		boolean isReverted = JobPageUtils.isPauseButtonReverted(page);
		assertTrue(isReverted, "The button is not reverted: " + isReverted);

		// resume
		JobPageUtils.clickJobCheckBox(page, jobName);
		JobPageUtils.clickResumeButton(page);
		JobPageUtils.verifyPauseButtonEnabled(page, jobName);
		isSelected = JobPageUtils.isCheckboxSelected(page, jobName);
		assertFalse(isSelected, "Checkbox is still selected: " + isSelected);
		isReverted = JobPageUtils.isResumeButtonReverted(page);
		assertTrue(isReverted, "The button is not reverted: " + isReverted);
	}
}
