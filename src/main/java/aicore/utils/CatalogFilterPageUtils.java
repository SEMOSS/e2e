package aicore.utils;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

import aicore.pages.base.CommonSelectors;
import io.qameta.allure.Step;

public class CatalogFilterPageUtils {

	private static final String SELECT_FILTER_VALUE_XPATH = "filterbox-{FilterValue}-filterBtn";
	/** Narrows the filter box options; each section only lists its first few values until expanded */
	private static final String FILTER_SEARCH_DATATESTID = "filterbox-search";
	private static final String CATALOG_NAME = "{CatalogName}";
	private static final String CATALOG_CARD_CSS = "[data-testid^='catalogGridItem-']";
	private static final String CATALOG_UNDER_BOOKMARKED_SECTION_XPATH = "//p[text()='Bookmarked']//following-sibling::div[1]//p[contains(text(),'{catalogName}')]";

	public static void searchFilterValue(Page page, String filterValue) {
		page.getByTestId(FILTER_SEARCH_DATATESTID).fill(filterValue);
	}

	public static void selectFilterValue(Page page, String filterValue) {
		// search first: values beyond a section's first few are hidden behind "+N more"
		searchFilterValue(page, filterValue);
		Locator filterValueLocator = page.getByTestId(filterValueTestId(filterValue));
		AICorePageUtils.waitFor(filterValueLocator);
		filterValueLocator.click();
		try {
			PlaywrightAssertions.assertThat(filterValueLocator).hasAttribute("aria-pressed", "true");
		} catch (AssertionError e) {
			filterValueLocator.click();
			PlaywrightAssertions.assertThat(filterValueLocator).hasAttribute("aria-pressed", "true");
		}
		searchFilterValue(page, "");
	}

	/**
	 * Turns a filter value off (selectFilterValue always leaves it on, so calling it again does not de-select); does
	 * nothing if it is already off
	 */
	@Step("De-select catalog filter value {filterValue}")
	public static void deselectFilterValue(Page page, String filterValue) {
		searchFilterValue(page, filterValue);
		Locator filterValueLocator = page.getByTestId(filterValueTestId(filterValue));
		AICorePageUtils.waitFor(filterValueLocator);
		if ("true".equals(filterValueLocator.getAttribute("aria-pressed"))) {
			filterValueLocator.click();
		}
		PlaywrightAssertions.assertThat(filterValueLocator).not().hasAttribute("aria-pressed", "true");
		searchFilterValue(page, "");
	}

	private static String filterValueTestId(String filterValue) {
		return SELECT_FILTER_VALUE_XPATH.replace("{FilterValue}", CommonSelectors.formatToDataTestId(filterValue));
	}



	public static boolean verifyCatalogIsVisibleOnCatalogPage(Page page, String catalogName) {
		// only the catalog cards: the name can also show elsewhere on the page (e.g. a details panel)
		Locator catalogLocator = page.locator(CATALOG_CARD_CSS).getByText(CATALOG_NAME.replace("{CatalogName}", catalogName),
				new Locator.GetByTextOptions().setExact(true)).first();
		try {
			AICorePageUtils.waitFor(catalogLocator);
		} catch (com.microsoft.playwright.TimeoutError e) {
			return false;
		}
		return catalogLocator.isVisible();
	}

	public static void clickOnBookmark(Page page, String catalogName) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Bookmark " + catalogName).setExact(true))
				.first().click();
	}

	public static void clickOnUnbookmark(Page page, String catalogName) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Unbookmark " + catalogName).setExact(true))
				.first().click();
	}

	public static boolean verifyCatalogDisplayedUnderBookmarkedSection(Page page, String catalogName) {
		Locator bookmarkedSectio = page
				.locator(CATALOG_UNDER_BOOKMARKED_SECTION_XPATH.replace("{catalogName}", catalogName));
		AICorePageUtils.waitFor(bookmarkedSectio);
		return bookmarkedSectio.isVisible();
	}
}
