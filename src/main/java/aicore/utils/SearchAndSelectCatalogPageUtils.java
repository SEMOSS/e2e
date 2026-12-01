package aicore.utils;

import com.microsoft.playwright.Page;

public class SearchAndSelectCatalogPageUtils {
	private static final String SEARCHED_STORAGE_XPATH = "//p[text()='{catalogName}']";

	public static void selectCatalogFromSearchOptions(Page page, String catalogName) {
		page.locator((SEARCHED_STORAGE_XPATH.replace("{catalogName}", catalogName))).isVisible();
		page.locator(SEARCHED_STORAGE_XPATH.replace("{catalogName}", catalogName)).click();
	}

	public static void searchCatalog(Page page, String catalogName) {
		page.getByTestId("search-bar").click();
		// waits for the list request with this search (the box is debounced)
		CatalogPageUtils.fillCatalogSearch(page, page.getByTestId("search-bar"), catalogName);
	}
}
