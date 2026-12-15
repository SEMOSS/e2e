package aicore.catalog.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;

import aicore.catalog.api.ICatalog;
import aicore.pages.base.AbstractBasePage;
import aicore.pages.base.CommonSelectors;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.utils.AICorePageUtils;

public abstract class AbstractEngineCatalogPage extends AbstractBasePage implements ICatalog {
	private static final Logger logger = LogManager.getLogger(AbstractEngineCatalogPage.class);

	// TODO should move to separate file if this list starts to become too large
	/** create or add new catalog item constants */
	private static final String CATALOG_NAME_SELECTOR_TAG = "{catalog_name}";

	/** SEARCH */
	private static final String ENGINE_SEARCH_BAR_TESTID = "search-bar";
	private static final String APP_SEARCH_BAR_ARIA_LABEL = "Search apps"; /// app catalog search bar currently does not
																			/// have a test id
	/** catalog item (list row or card) whose name is {catalog_name} */
	private static final String ENGINE_SEARCHED_CARD_XPATH = "//a[starts-with(@data-testid,'catalogGridItem-')][.//p[@title='"
			+ CATALOG_NAME_SELECTOR_TAG + "']]";
	/** how long a search may take to show an existing item */
	private static final double SEARCH_RESULT_TIMEOUT_MS = 5000;
	private static final String APP_SEARCHED_CARD_TEST_ID = "appTileCard-" + CATALOG_NAME_SELECTOR_TAG + "-row";

	/** settings page tabs */
	private static final String ENGINE_SETTINGS_ACCESS_CONTROL_TAB_TST_ID = "engineLayout-Access Control-tab";
	private static final String APP_SETTINGS_ACCESS_CONTROL_TAB_TEXT = "Access Control";
	private static final String ACCESS_SETTINGS_DELETE_BUTTON_TEST_ID = CommonSelectors.DELETE_BUTTON_XPATH;
	private static final String DELETE_CONFIRMATION_POPUP_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH;
	private static final String ACCESS_SETTINGS_CONFIRM_DELETE_BUTTON_TEST_ID = CommonSelectors.CONFIRM_DELETE_BUTTON_XPATH;

	

	
	public static void deleteCatalogIfExists(Page page, CATALOG_TYPE catalogType, String catalogName) {
		// step 1. search for the catalog
		searchForCatalog(page, catalogType, catalogName);
		// step 2. click on the catalog
		if (selectCatalog(page, catalogType, catalogName)) { // if catalog exists, we click and continue, otherwise we are done deleting
		// step 3. open the delete section: Settings -> Dangerous for engines, Access Control for apps
		if (catalogType == CATALOG_TYPE.APP) {
			clickOnAccessControl(page, catalogType);
		} else {
			EditMetadataPageUtils.openDangerousSection(page);
		}
		// step 4. click delete button
		Locator locator = page.locator(ACCESS_SETTINGS_DELETE_BUTTON_TEST_ID);
		waitAndClick(locator);
		// step 5. click on the delete confirmation button
		Locator confirmPopup = page.locator(DELETE_CONFIRMATION_POPUP_XPATH);
		AICorePageUtils.waitFor(confirmPopup); /// wait for the confirmation popup to show before looking for
												/// confirm-delete button
		Locator confirmDeleteLocator = page.locator(ACCESS_SETTINGS_CONFIRM_DELETE_BUTTON_TEST_ID);
		waitAndClick(confirmDeleteLocator);
		}
	}

	
	public static void searchForCatalog(Page page, CATALOG_TYPE catalogType, String catalogName) {
		Locator searchBar = null;
		switch (catalogType) {
		case CATALOG_TYPE.APP:
			searchBar = page.getByLabel(APP_SEARCH_BAR_ARIA_LABEL);
			break;
		case CATALOG_TYPE.DATABASE:
		case CATALOG_TYPE.STORAGE:
		case CATALOG_TYPE.MODEL:
		case CATALOG_TYPE.VECTOR:
		case CATALOG_TYPE.FUNCTION:
		case CATALOG_TYPE.GUARDRAIL:
			searchBar = page.getByTestId(ENGINE_SEARCH_BAR_TESTID);
			break;
		}

		waitAndFill(searchBar, catalogName);
	}

	
	public static boolean selectCatalog(Page page, CATALOG_TYPE catalogType, String catalogName) {
		Locator catalogLocator = null;
		switch (catalogType) {
		case CATALOG_TYPE.APP:
			String formattedCatalogName = catalogName.replace(" ", "-");
			catalogLocator = page
					.getByTestId(APP_SEARCHED_CARD_TEST_ID.replace(CATALOG_NAME_SELECTOR_TAG, formattedCatalogName));
			break;
		case CATALOG_TYPE.DATABASE:
		case CATALOG_TYPE.STORAGE:
		case CATALOG_TYPE.MODEL:
		case CATALOG_TYPE.VECTOR:
		case CATALOG_TYPE.FUNCTION:
		case CATALOG_TYPE.GUARDRAIL:
			catalogLocator = page.locator(ENGINE_SEARCHED_CARD_XPATH.replace(CATALOG_NAME_SELECTOR_TAG, catalogName))
					.first();
			// the search filters as you type, so give an existing item time to show up
			try {
				catalogLocator.waitFor(new Locator.WaitForOptions().setTimeout(SEARCH_RESULT_TIMEOUT_MS));
			} catch (TimeoutError e) {
				logger.info("No " + catalogType.getType() + " named " + catalogName);
			}
			break;
		}
		if (catalogLocator.isVisible()) {
			waitAndClick(catalogLocator);
			return true;
		}
		return false;
	}

	

	

	

	

	

	

	

	public static void clickOnAccessControl(Page page, CATALOG_TYPE catalogType) {
		Locator btn = null;
		switch (catalogType) {
		case CATALOG_TYPE.APP:
			btn = page.getByRole(AriaRole.BUTTON,
					new Page.GetByRoleOptions().setName(APP_SETTINGS_ACCESS_CONTROL_TAB_TEXT));
			break;
		case CATALOG_TYPE.DATABASE:
		case CATALOG_TYPE.STORAGE:
		case CATALOG_TYPE.MODEL:
		case CATALOG_TYPE.VECTOR:
		case CATALOG_TYPE.FUNCTION:
		case CATALOG_TYPE.GUARDRAIL:
			btn = page.getByTestId(ENGINE_SETTINGS_ACCESS_CONTROL_TAB_TST_ID);
			break;
		}
		waitAndClick(btn);
	}

	

	

	

	

	
	public void openCatalog(Page page) {
		// TODO Auto-generated method stub

	}

	

	

	

	

	

	

	

}
