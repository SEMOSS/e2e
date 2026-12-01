package aicore.utils.settings;

import java.util.List;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.utils.AICorePageUtils;
import aicore.utils.AddDatabasePageUtils;

/**
 * Settings > Admin Query: a Database select and, once a database is selected, the database query workbench
 * (Monaco query editor, Run, results panel) shared with the database catalog's Query page, whose selectors
 * {@link AddDatabasePageUtils} owns.
 */
public class AdminQueryPageUtils {

	///// SETTING ADMIN QUERY PAGE
	private static final String DATABASE_DROPDOWN_LABEL = "Database";
	private static final String QUERY_EXECUTED_TOAST_MESSAGE = "Successfully submitted query";
	private static final String TOAST_MESSAGE_ClOSE_DATA_XPATH = "//button[@aria-label='Close']";
	private static final String RESULTS_PANEL_DATA_TESTID = "query-results-panel";
	private static final String RESULTS_TABLE_HEADER_CSS = "thead th";
	private static final String RESULTS_TABLE_ROWS_CSS = "tbody tr";
	private static final String MAX_ROW_COUNT_XPATH = "//input[@type='number']";

	public static void clickOnSelectDatabase(Page page) {
		Locator databaseDropdown = page.getByLabel(DATABASE_DROPDOWN_LABEL, new Page.GetByLabelOptions().setExact(true));
		AICorePageUtils.waitFor(databaseDropdown);
		databaseDropdown.click();
	}

	/** System database, e.g. "Security" or "Local Master Database" (case insensitive) */
	public static void selectDatabase(Page page, String databaseName) {
		Locator databaseDropdownListOptions = page.getByRole(AriaRole.OPTION,
				new Page.GetByRoleOptions().setName(databaseName));
		AICorePageUtils.waitFor(databaseDropdownListOptions);
		databaseDropdownListOptions.click();
	}

	public static void enterQuery(Page page, String query) {
		AddDatabasePageUtils.enterQuery(page, query);
	}

	public static void clickOnExecuteQueryButton(Page page) {
		AddDatabasePageUtils.clickOnRunQueryButton(page);
	}

	private static Locator getResultHeaders(Page page) {
		Locator headers = page.getByTestId(RESULTS_PANEL_DATA_TESTID).locator(RESULTS_TABLE_HEADER_CSS);
		AICorePageUtils.waitFor(headers.first());
		return headers;
	}

	public static int getTableHeaderCount(Page page) {
		return getResultHeaders(page).count();
	}

	public static List<String> getTableHeaderNames(Page page) {
		return getResultHeaders(page).allInnerTexts();
	}

	public static String verifyQueryExecutedToastMessage(Page page) {
		Locator toastMessage = page.getByRole(AriaRole.ALERT)
				.filter(new Locator.FilterOptions().setHasText(QUERY_EXECUTED_TOAST_MESSAGE));
		toastMessage.isVisible();
		return toastMessage.textContent().trim();
	}

	public static void closeQueryExecutedToastMessage(Page page) {
		page.locator(TOAST_MESSAGE_ClOSE_DATA_XPATH).click();
	}

	public static void enterRowCount(Page page, String count) {
		Locator countTextbox = page.locator(MAX_ROW_COUNT_XPATH);
		countTextbox.fill(count);
	}

	public static int totalCountOfRows(Page page) {
		return page.getByTestId(RESULTS_PANEL_DATA_TESTID).locator(RESULTS_TABLE_ROWS_CSS).count();
	}
}
