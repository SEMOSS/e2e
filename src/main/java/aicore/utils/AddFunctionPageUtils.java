package aicore.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.BoundingBox;

import aicore.catalog.api.ICatalog.CATALOG_TYPE;
import aicore.catalog.impl.AbstractEngineCatalogPage;
import aicore.pages.base.AbstractBasePage;
import aicore.pages.function.AddFunctionFormUtils;
import aicore.utils.waitLayer.Waits;


public class AddFunctionPageUtils extends AbstractBasePage {
	private static final Logger logger = LogManager.getLogger(AddFunctionPageUtils.class);

	private static final String FUNCTION_OPTIONS_GRID_TEST_ID = "function-grid";
	private static final String CATALOG_FUNCTION = "{FunctionName}";
	/** name of a catalog item (list row or card) */
	private static final String CATALOG_FUNCTION_XPATH = "//a[starts-with(@data-testid,'catalogGridItem-')]//p[@title='{FunctionName}']";
	public static final String OPEN_FUNCTIONS_XPATH = "SwitchAccessShortcutOutlinedIcon";
	public static final String ACCESS_CONTROL_XPATH = "//button[text()='Access Control']";
	private static final String FILE_TAB_XPATH = "//button[text()='Files']";
	private static final String SETTINGS_TAB_XPATH = "//button[text()='Settings']";

	private static final String SELECT_FILTER_VALUE_XPATH = "//h6[text()='{filterCategory}']/ancestor::li/following-sibling::div//p[text()='{filterValue}']";
	private static final String FUNCTION_CATALOG_SEARCH_TEXTBOX_DATA_TESTID = "search-bar";
	private static final String FIRST_CATALOG_ITEM_MATCHING_XPATH = "(//a[starts-with(@data-testid,'catalogGridItem-')])[1]//p[contains(@title,'{catalogName}')]";
	private static final String SEARCHED_FUNCTION_XPATH = CATALOG_FUNCTION_XPATH.replace("{FunctionName}", "{catalogName}");
	private static final String SEARCHED_CATALOG_DATATESTID = "genericEngineCards-{catalogType}-{catalogName}";

	private static final String SEARCH_BAR_DATATESTID = "search-bar";
	private static final String TOASTER_MESSAGE_XPATH = "//*[text()='{toastMessage}']";
	public static final String DISCOVERABLE_FUNCTIONS_BUTTON_TESTID = "engineIndexPage-Functions-discoverable-switch";
	private static final String CHANGE_ACCESS_BUTTON_XPATH = "//span[text()='{ChangeAccessButton}']";


	public static boolean userCanSeeFunctionsGridOfOptions(Page page) {
		Locator locator = page.getByTestId(FUNCTION_OPTIONS_GRID_TEST_ID);
		AICorePageUtils.waitFor(locator);
		return locator.isVisible();
	}
	public static boolean userCanSeeOptionInFunctionsGrid(Page page, String functionOption) {
		Locator locator = page.getByText(functionOption).first();
		AICorePageUtils.waitFor(locator);
		return locator.isVisible();
	}
	public static boolean userCanSeeOptionIconInFunctionsGrid(Page page, String functionOption) {
		Locator icon = page.getByAltText(functionOption);
		AICorePageUtils.waitFor(icon);
		return icon.isVisible();
	}
	public static String getIconURL(Page page, String functionOption) {
		Locator icon = page.getByAltText(functionOption);
		AICorePageUtils.waitFor(icon);
		return icon.getAttribute("src");
	}
	public static void clickOnAddFunctionButton(Page page) {
		CatalogPageUtils.clickAddCatalogButton(page, "Function");
		logger.info("Clicked on Add Function Button");
	}

	public static String verifyFunctionNameInCatalog(Page page, String catalogName, String timestamp) {
		if (catalogName.contains("{Timestamp}")) {
			catalogName = catalogName.replace("{Timestamp}", " " + timestamp);
		}
		AICorePageUtils.waitFor(page.locator(CATALOG_FUNCTION_XPATH.replace("{FunctionName}", catalogName)));
		String functionNameInCatalog = page.locator(CATALOG_FUNCTION_XPATH.replace("{FunctionName}", catalogName))
				.textContent();
		return functionNameInCatalog;

	}

	public static void clickOnFunctionNameInCatalog(Page page, String functionName, String timestamp) {
		if (functionName.contains("{Timestamp}")) {
			functionName = functionName.replace("{Timestamp}", " " + timestamp);
		}
		Locator function = page.locator(CATALOG_FUNCTION_XPATH.replace("{FunctionName}", functionName));
		AICorePageUtils.waitFor(function);
		function.click();
	}

	public static void clickOnFileTab(Page page) {
		page.locator(FILE_TAB_XPATH).isVisible();
		page.locator(FILE_TAB_XPATH).click();
	}

	public static void clickOnAccessControl(Page page) {
		logger.info("Starting: clickOnAccessControl ");
		Locator btn = page.locator(ACCESS_CONTROL_XPATH);
		if (!btn.isVisible()) {
			//AICorePageUtils.waitFor(btn);
			Waits.waitForElementVisible(btn);
		}
		page.locator(ACCESS_CONTROL_XPATH).click();
		logger.info("Completed: clickOnAccessControl ");
	}

	public static void clickOnSettings(Page page) {
		Locator settingsTab = page.locator(SETTINGS_TAB_XPATH);
		AICorePageUtils.waitFor(settingsTab);
		settingsTab.click();
	}

	public static String verifySuccessToastMessage(Page page, String toastMessage) {
		Locator alert = page.locator(TOASTER_MESSAGE_XPATH.replace("{toastMessage}", toastMessage)).first();
		alert.scrollIntoViewIfNeeded();
		AICorePageUtils.waitFor(alert);
		return AICorePageUtils.verifySuccessToastMessage(page, alert);
	}

	public static boolean verifyFunctionIsVisibleInCatalog(Page page, String functionName) {
		boolean isFunctionVisible = page.getByText(CATALOG_FUNCTION.replace("{FunctionName}", functionName))
				.isVisible();
		return isFunctionVisible;
	}

	public static void searchFilterValue(Page page, String filterValue) {
		page.getByPlaceholder("Search by...").fill(filterValue);
	}

	public static void selectFilterValue(Page page, String filterCategory, String filterValue) {
		Locator filterValueLocator = page.locator(SELECT_FILTER_VALUE_XPATH.replace("{filterCategory}", filterCategory)
				.replace("{filterValue}", filterValue));
		filterValueLocator.waitFor();
		filterValueLocator.click();
	}

	public static void clickOnDiscoverableFunctionsButton(Page page) {
		page.getByTestId(DISCOVERABLE_FUNCTIONS_BUTTON_TESTID).click();
	}

	public static void searchFunctionCatalog(Page page, String catalogName) {
		Locator searchbox = page.getByTestId(FUNCTION_CATALOG_SEARCH_TEXTBOX_DATA_TESTID);
		AICorePageUtils.waitFor(searchbox);
		searchbox.click();
		searchbox.fill(catalogName);
		// the list filters after a debounce: wait until the first item is a match, so later steps
		// acting on the first card do not pick up an item from before the search
		AICorePageUtils.waitFor(page.locator(FIRST_CATALOG_ITEM_MATCHING_XPATH.replace("{catalogName}", catalogName)));
	}

	public static void selectFunctionFromSearchOptions(Page page, String catalogName) {
		Locator function = page.locator(SEARCHED_FUNCTION_XPATH.replace("{catalogName}", catalogName));
		AICorePageUtils.waitFor(function);
		function.click();
	}

	/**
	 * Deletes the catalog item when it exists (no-op otherwise). The catalog lists no longer use the
	 * "genericEngineCards" test ids, so this goes through the shared engine catalog page.
	 *
	 * @param catalog catalog type name, e.g. "Database", "Function", "Model"
	 */
	public static void deleteCatalog(Page page, String catalog, String catalogName) {
		CATALOG_TYPE catalogType;
		try {
			catalogType = CATALOG_TYPE.valueOf(catalog.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			logger.warn("Unknown catalog type '{}', not deleting {}", catalog, catalogName);
			return;
		}
		AbstractEngineCatalogPage.deleteCatalogIfExists(page, catalogType, catalogName);
	}

	public static Locator searchForAndLocateCatalog(Page page, String catalog, String catalogName) {
		Locator searchBar = page.getByTestId(SEARCH_BAR_DATATESTID);
		searchBar.click();
		// waits for the list request with this search (the box is debounced)
		CatalogPageUtils.fillCatalogSearch(page, searchBar, catalogName);
		Locator catalogLocator = page
				.getByTestId(SEARCHED_CATALOG_DATATESTID.replace("{catalogType}", catalog.toUpperCase())
						.replace("{catalogName}", catalogName.replace(" ", "-")));
		return catalogLocator;
	}

	public static void closeToastMessage(Page page) {
		// AICorePageUtils.closeToastMessage(page);
		Locator toast = page.locator("//li[@data-sonner-toast]").first();
		toast.waitFor();
		BoundingBox box = toast.boundingBox();
		double startX = box.x + 2;
		double startY = box.y + box.height / 2;
		page.mouse().move(startX, startY);
		page.mouse().down();
		page.mouse().move(startX + box.width + 300, startY, new Mouse.MoveOptions().setSteps(25));
		page.mouse().up();
	}

	public static boolean fieldUnderSection(Page page, String section, String field) {
		return AddFunctionFormUtils.fieldUnderSection(page, section, field);
	}

	public static boolean isFieldMandatory(Page page, String field) {
		return AddFunctionFormUtils.isFieldMandatory(page, field);
	}

	public static void fillFunctionCreationForm(Page page, String fieldName, String fieldValue, String timestamp) {
		AddFunctionFormUtils.fillFunctionCreationForm(page, fieldName, fieldValue, timestamp);
	}

	public static void verifyChangeAccessButton(Page page, String changeAccessButton) {
		page.getByText(CHANGE_ACCESS_BUTTON_XPATH.replace("{ChangeAccessButton}", changeAccessButton)).isVisible();
	}
}