package aicore.utils.settings;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AICorePageUtils;

/**
 * Settings > Jobs page (pages/jobs in the UI): KPI cards, a Jobs/History tab pair, a jobs table with
 * per-row Run now/Edit/Delete buttons, and the Add/Edit job form (/settings/jobs/add-new-job).
 */
public class JobPageUtils {

	// jobs table
	private static final String JOB_ROW_XPATH = "//tbody/tr[.//*[normalize-space(text())='{jobName}']]";
	private static final String INACTIVE_STATUS_LABEL = "Inactive";
	private static final String EDIT_BUTTON_LABEL = "Edit";
	private static final String DELETE_BUTTON_LABEL = "Delete";
	private static final String RUN_NOW_BUTTON_LABEL = "Run now";
	private static final String DELETE_JOB_CONFIRMATION_BUTTON_DATATESTID = "deleteJobModal-delete-btn";
	private static final String JOBS_TABLE_COLUMNS_XPATH = "//table//thead//th[normalize-space(.)='{columnName}']";
	private static final String NO_JOBS_MESSAGE_XPATH = "//table//tbody//td[normalize-space(.)='{message}']";

	// page header and toolbar
	private static final String JOB_PAGE_SUB_TITLE_XPATH = "//p[normalize-space(.)='{subTitle}']";
	private static final String PAUSE_BUTTON_NAME = "Pause";
	private static final String RESUME_BUTTON_NAME = "Resume";
	private static final String ADD_NEW_JOB_BUTTON_NAME = "Add New";
	/** Notification shown at the top of the page (an Alert, not a toast) */
	private static final String NOTIFICATION_MESSAGE_XPATH = "//div[@role='alert']//*[@data-slot='alert-description']";
	private static final String TAB_XPATH = "//button[text()='{tabName}']";
	private static final String HISTORY_TAB_NAME = "History";
	private static final String HISTORY_SEARCHBOX_PLACEHOLDER = "Search history...";

	// add / edit job form
	private static final String NAME_PLACEHOLDER = "Enter the Name";
	private static final String PIXEL_PLACEHOLDER = "Enter Pixel";
	private static final String TAGS_PLACEHOLDER = "Press \"Enter\" to add tag";
	private static final String ADD_JOB_BUTTON_NAME = "Add Job";
	private static final String UPDATE_JOB_BUTTON_NAME = "Update Job";
	/** How long a job selection may take to clear after Pause/Resume */
	private static final double SELECTION_CLEAR_TIMEOUT_MS = 10000;

	public static void clickOnJobTile(Page page) {
		SettingsPageUtils.clickOnCard(page, "Jobs");
	}

	private static Locator getJobRow(Page page, String jobName) {
		return page.locator(JOB_ROW_XPATH.replace("{jobName}", jobName));
	}

	private static Locator getJobCheckbox(Page page, String jobName) {
		return getJobRow(page, jobName).locator("input[type='checkbox']");
	}

	private static Locator getJobRowButton(Page page, String jobName, String label) {
		return getJobRow(page, jobName)
				.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(label).setExact(true));
	}

	/** Toolbar / form button; the toolbar precedes the table, whose rows have their own "Delete" etc. */
	private static Locator getButton(Page page, String name) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name).setExact(true)).first();
	}

	/** "Add New" button on the jobs page, opens the add job form */
	public static void clickOnAddJobButton(Page page) {
		Locator addButton = getButton(page, ADD_NEW_JOB_BUTTON_NAME);
		AICorePageUtils.waitFor(addButton);
		addButton.click();
	}

	/** "Add Job" submit button of the add job form */
	public static void clickAddButton(Page page) {
		Locator addButton = getButton(page, ADD_JOB_BUTTON_NAME);
		AICorePageUtils.waitFor(addButton);
		addButton.click();
	}

	public static void clickEditIcon(Page page, String jobTitle) {
		Locator editButton = getJobRowButton(page, jobTitle, EDIT_BUTTON_LABEL);
		AICorePageUtils.waitFor(editButton);
		editButton.click();
	}

	/** "Update Job" submit button of the edit job form */
	public static void clickSaveButton(Page page) {
		Locator saveButton = getButton(page, UPDATE_JOB_BUTTON_NAME);
		AICorePageUtils.waitFor(saveButton);
		saveButton.click();
	}

	public static void clickDeleteIcon(Page page, String jobTitle) {
		Locator deleteButton = getJobRowButton(page, jobTitle, DELETE_BUTTON_LABEL);
		AICorePageUtils.waitFor(deleteButton);
		deleteButton.click();
		page.getByTestId(DELETE_JOB_CONFIRMATION_BUTTON_DATATESTID).click();
	}

	public static void clickJobCheckBox(Page page, String jobName) {
		Locator checkbox = getJobCheckbox(page, jobName);
		AICorePageUtils.waitFor(checkbox);
		checkbox.scrollIntoViewIfNeeded();
		checkbox.click();
	}

	public static void clickPauseButton(Page page) {
		Locator pauseButton = getButton(page, PAUSE_BUTTON_NAME);
		assertThat(pauseButton).isEnabled();
		pauseButton.click();
	}

	public static void clickResumeButton(Page page) {
		Locator resumeButton = getButton(page, RESUME_BUTTON_NAME);
		assertThat(resumeButton).isEnabled();
		resumeButton.click();
	}

	public static void clickCheckBox(Page page, String jobTitle) {
		clickJobCheckBox(page, jobTitle);
	}

	public static void fillName(Page page, String name) {
		Locator locator = page.getByPlaceholder(NAME_PLACEHOLDER);
		AICorePageUtils.waitFor(locator);
		locator.fill(name);
	}

	public static void fillPixel(Page page, String value) {
		Locator txtArea = page.getByPlaceholder(PIXEL_PLACEHOLDER);
		AICorePageUtils.waitFor(txtArea);
		txtArea.fill(value);
	}

	public static void editTags(Page page, int value) {
		Locator tags = page.getByPlaceholder(TAGS_PLACEHOLDER);
		AICorePageUtils.waitFor(tags);
		tags.fill(String.valueOf(value));
		tags.press("Enter");
	}

	public static void editPixel(Page page, String value) {
		fillPixel(page, value);
	}

	public static String jobDeletionToastMessage(Page page) {
		Locator message = page.locator(NOTIFICATION_MESSAGE_XPATH);
		AICorePageUtils.waitFor(message);
		return message.textContent().trim();
	}

	/** A paused job shows the "Inactive" status dot */
	public static boolean isJobStopped(Page page, String jobName) {
		Locator status = getJobRow(page, jobName)
				.getByRole(AriaRole.IMG, new Locator.GetByRoleOptions().setName(INACTIVE_STATUS_LABEL).setExact(true));
		AICorePageUtils.waitFor(status);
		return status.isVisible();
	}


	/** Whether the job is still selected; Pause/Resume reload the jobs, which clears the selection */
	public static boolean isCheckboxSelected(Page page, String jobName) {
		Locator checkbox = getJobCheckbox(page, jobName);
		AICorePageUtils.waitFor(checkbox);
		try {
			assertThat(checkbox).not().isChecked(new LocatorAssertions.IsCheckedOptions().setTimeout(SELECTION_CLEAR_TIMEOUT_MS));
		} catch (AssertionError e) {
			// still selected
		}
		return checkbox.isChecked();
	}

	/** The Pause button is disabled again once no job is selected */
	public static boolean isPauseButtonReverted(Page page) {
		Locator pauseButton = getButton(page, PAUSE_BUTTON_NAME);
		assertThat(pauseButton).isDisabled();
		return pauseButton.isDisabled();
	}

	public static boolean isResumeButtonReverted(Page page) {
		Locator resumeButton = getButton(page, RESUME_BUTTON_NAME);
		assertThat(resumeButton).isDisabled();
		return resumeButton.isDisabled();
	}

	public static void createJob(Page page, String name, String value) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		SettingsPageUtils.clickOnAdminButton(page);
		clickOnJobTile(page);
		clickOnAddJobButton(page);
		fillName(page, name);
		fillPixel(page, value);
		clickAddButton(page);
	}

	/** True when the job is listed while the given jobs sub tab (All, Active, Inactive) is selected */
	public static boolean verifyJobTitle(Page page, String jobTitle, String sectionName) {
		Locator tab = page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName(sectionName).setExact(true));
		assertThat(tab).hasAttribute("aria-selected", "true");
		Locator row = getJobRow(page, jobTitle);
		AICorePageUtils.waitFor(row);
		return row.isVisible();
	}

	public static void verifyAddedTag(Page page, String expectedText, String jobTitle) {
		Locator tag = getJobRow(page, jobTitle).getByText(expectedText, new Locator.GetByTextOptions().setExact(true));
		AICorePageUtils.waitFor(tag);
	}

	public static void verifyPauseButtonEnabled(Page page, String jobTitle) {
		getButton(page, PAUSE_BUTTON_NAME).isEnabled();
	}

	public static String verifyTitleOfJobPage(Page page, String expectedTitle) {
		return page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(expectedTitle)).textContent()
				.trim();
	}

	public static String verifySubtitleOfJobPage(Page page, String expectedSubtitle) {
		return page.locator(JOB_PAGE_SUB_TITLE_XPATH.replace("{subTitle}", expectedSubtitle)).textContent().trim();
	}

	/** KPI card label, e.g. "Active jobs" or "Failures (24h)" */
	public static boolean verifyStatusTilesVisibleOnJobPage(Page page, String tileName) {
		Locator tile = page.getByText(tileName, new Page.GetByTextOptions().setExact(true));
		AICorePageUtils.waitFor(tile);
		return tile.isVisible();
	}

	public static boolean verifyButtonsVisibleOnJobPage(Page page, String buttonName) {
		Locator button = getButton(page, buttonName);
		AICorePageUtils.waitFor(button);
		return button.isVisible();
	}

	public static boolean verifyButtonsDisabledOnJobPage(Page page, String buttonName) {
		Locator button = getButton(page, buttonName);
		AICorePageUtils.waitFor(button);
		assertThat(button).isDisabled();
		return true;
	}

	public static boolean verifyTabsVisibleOnJobPage(Page page, String tabName) {
		Locator tab = page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName(tabName).setExact(true)).first();
		AICorePageUtils.waitFor(tab);
		return tab.isVisible();
	}

	public static boolean verifyJobTableColumns(Page page, String columnName) {
		Locator column = page.locator(JOBS_TABLE_COLUMNS_XPATH.replace("{columnName}", columnName));
		AICorePageUtils.waitFor(column);
		return column.isVisible();
	}

	public static boolean verifyNoJobsMessageOnJobPage(Page page, String expectedMessage) {
		Locator message = page.locator(NO_JOBS_MESSAGE_XPATH.replace("{message}", expectedMessage));
		AICorePageUtils.waitFor(message);
		return message.isVisible();
	}

	/** Opens the History tab of the jobs page (job history moved from a collapsible table to a tab) */
	public static void openHistoryTab(Page page) {
		Locator historyTab = page.getByRole(AriaRole.TAB,
				new Page.GetByRoleOptions().setName(HISTORY_TAB_NAME).setExact(true));
		AICorePageUtils.waitFor(historyTab);
		if (!"true".equals(historyTab.getAttribute("aria-selected"))) {
			historyTab.click();
		}
	}

	public static boolean verifyHistoryTableColumns(Page page, String columnName) {
		openHistoryTab(page);
		return verifyJobTableColumns(page, columnName);
	}

	public static boolean verifySearchBoxVisibleOnHistoryTable(Page page) {
		openHistoryTab(page);
		Locator searchBox = page.getByPlaceholder(HISTORY_SEARCHBOX_PLACEHOLDER);
		AICorePageUtils.waitFor(searchBox);
		return searchBox.isVisible();
	}

	public static boolean verifyNoJobHistoryMessageOnJobPage(Page page, String expectedMessage) {
		openHistoryTab(page);
		return verifyNoJobsMessageOnJobPage(page, expectedMessage);
	}


	public static void clickOnTab(Page page, String tabName) {
		page.locator(TAB_XPATH.replace("{tabName}", tabName)).isVisible();
		page.locator(TAB_XPATH.replace("{tabName}", tabName)).click();
	}


	public static void clickOnRunJobIcon(Page page, String jobName) {
		Locator runButton = getJobRowButton(page, jobName, RUN_NOW_BUTTON_LABEL);
		AICorePageUtils.waitFor(runButton);
		runButton.click();
	}
}
