package aicore.pages.model;

import java.util.List;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import aicore.utils.AICorePageUtils;

public class ModelViewLogsDashboardPageUtils {
	/** The logs dashboard is now the model's "Activity Log" tab (was a page opened from the catalog card) */
	private static final String ACTIVITY_LOG_TAB_DATATESTID = "engineLayout-Activity Log-tab";
	private static final String REFRESH_BUTTON_XPATH = "//button[contains(@aria-label, 'Refresh') or contains(text(), 'Refresh')]";
	private static final String EVENT_HISTORY_SECTION_XPATH = "//div//span[contains(text(), 'Event History')] | //h2[contains(text(), 'Event History')]";
	private static final String PROMPT_RESPONSE_TIMELINE_SECTION_XPATH = "//div//span[contains(text(), 'Prompt & Response Timeline')] | //h2[contains(text(), 'Prompt & Response Timeline')]";
	private static final String DASHBOARD_TABLE_XPATH = "//table | //div[@role='grid']";
	private static final String TABLE_HEADER_XPATH = "//th[normalize-space(.)='{columnName}'] | //div[@role='columnheader' and normalize-space(.)='{columnName}']";
	/** Shown in place of the dashboard's charts and table when the model has no logs for the selected range */
	private static final String NO_LOGS_XPATH = "//*[normalize-space(text())='No logs available.']";

	public static void navigateToModelInsightDashboard(Page page) {
		Locator activityLogTab = page.getByTestId(ACTIVITY_LOG_TAB_DATATESTID);
		AICorePageUtils.waitFor(activityLogTab);
		activityLogTab.click();
	}

	public static boolean verifyDashboardHeading(Page page) {
		// the embedded dashboard has no heading of its own; its tab is the heading
		Locator activityLogTab = page.getByTestId(ACTIVITY_LOG_TAB_DATATESTID);
		AICorePageUtils.waitFor(activityLogTab);
		PlaywrightAssertions.assertThat(activityLogTab).hasAttribute("data-state", "active");
		return true;
	}

	public static boolean verifyRefreshButton(Page page) {
		Locator refreshBtn = page.locator(REFRESH_BUTTON_XPATH);
		AICorePageUtils.waitFor(refreshBtn);
		PlaywrightAssertions.assertThat(refreshBtn).isVisible();
		return true;
	}

	public static boolean verifyEventHistorySection(Page page) {
		Locator eventHistorySection = page.locator(EVENT_HISTORY_SECTION_XPATH);
		AICorePageUtils.waitFor(eventHistorySection);
		PlaywrightAssertions.assertThat(eventHistorySection).isVisible();
		return true;
	}

	public static boolean verifyPromptResponseTimelineSection(Page page) {
		Locator timelineSection = page.locator(PROMPT_RESPONSE_TIMELINE_SECTION_XPATH);
		AICorePageUtils.waitFor(timelineSection);
		PlaywrightAssertions.assertThat(timelineSection).isVisible();
		return true;
	}

	/** Waits for the dashboard to load; true when it lists logs, false when it shows the no-logs message */
	public static boolean hasLogs(Page page) {
		Locator table = page.locator(DASHBOARD_TABLE_XPATH);
		AICorePageUtils.waitFor(table.or(page.locator(NO_LOGS_XPATH)).first());
		return table.first().isVisible();
	}

	public static boolean isNoLogsMessageVisible(Page page) {
		PlaywrightAssertions.assertThat(page.locator(NO_LOGS_XPATH).first()).isVisible();
		return true;
	}

	public static boolean verifyTableExists(Page page) {
		Locator table = page.locator(DASHBOARD_TABLE_XPATH);
		AICorePageUtils.waitFor(table);
		PlaywrightAssertions.assertThat(table).isVisible();
		return true;
	}

	public static boolean verifyTableColumnsExist(Page page, List<String> columnNames) {
		for (String columnName : columnNames) {
			String xpath = TABLE_HEADER_XPATH.replace("{columnName}", columnName);
			Locator columnHeader = page.locator(xpath);
			AICorePageUtils.waitFor(columnHeader);
			PlaywrightAssertions.assertThat(columnHeader).isVisible();
		}
		return true;
	}


}
