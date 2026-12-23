package aicore.utils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import aicore.pages.base.CommonSelectors;
import io.qameta.allure.Step;

/**
 * Every Catalog shares same behavior need to move similar utils here
 */
public class CatalogPageUtils {
    
    private static final Logger logger = LogManager.getLogger(CatalogPageUtils.class);
    
    private static final String METADATA_TAB_DATA_TESTID = "engineLayout-Metadata-tab";

    // catalog search bar: sort field, sort order buttons ("Ascending Order"/"Descending Order")
    private static final String SORT_BY_LABEL = "Sort By";
    private static final String SORT_ORDER_BUTTON_NAME = "{order} Order";
    /** Names of the items listed on an engine catalog page, in display order */
    private static final String CATALOG_ITEM_NAMES_XPATH = "//a[starts-with(@data-testid,'catalogGridItem-')]//p[@title]";
    private static final String CATALOG_ITEMS_XPATH = "//a[starts-with(@data-testid,'catalogGridItem-')]";
    /** Created date in a catalog item's hover details, e.g. "Nov 4, 2026 at 4:05 PM" */
    private static final String HOVER_CREATED_DATE_XPATH = "//span[text()='Created:']/following-sibling::span";
    private static final DateTimeFormatter CREATED_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a", Locale.ENGLISH);
    /** Shown in place of the catalog items when the (filtered) list is empty */
    private static final String NO_RESULTS_TEXT = "No results found";
    /** How long a catalog search may take to send its request (300 ms debounce, then the pixel call) */
    private static final double CATALOG_SEARCH_RESPONSE_TIMEOUT_MS = 10000;
    
    /** Clicks "Add <catalog>" on a catalog index page, e.g. catalogName "Database" */
    @Step("Click on Add {catalogName} button")
    public static void clickAddCatalogButton(Page page, String catalogName) {
        logger.info("Clicking on Add " + catalogName + " button");
        Locator locator = page.getByTestId(CommonSelectors.addCatalogButtonTestId(catalogName));
        AICorePageUtils.waitFor(locator);
        locator.click();
        // wait until the add page replaced the catalog page, so callers do not race the navigation
        locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    /** @param order "Ascending" or "Descending" */
    @Step("Sort catalog in {order} order")
    public static void clickSortOrder(Page page, String order) {
        logger.info("Sort catalog in " + order + " order");
        Locator button = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName(SORT_ORDER_BUTTON_NAME.replace("{order}", order)).setExact(true));
        AICorePageUtils.waitFor(button);
        String sortOrder = order.toLowerCase(Locale.ROOT).startsWith("desc") ? "DESC" : "ASC";
        page.waitForResponse(response -> isCatalogListFetch(response, "\"" + sortOrder + "\"}]"), button::click);
        waitForCatalogListLoaded(page);
    }

    /** @param option sort field, e.g. "Name" or "Date Created" */
    @Step("Sort catalog by {option}")
    public static void selectSortBy(Page page, String option) {
        logger.info("Sort catalog by " + option);
        page.getByLabel(SORT_BY_LABEL).click();
        Locator optionLocator = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(option).setExact(true));
        AICorePageUtils.waitFor(optionLocator);
        page.waitForResponse(response -> isCatalogListFetch(response, null), optionLocator::click);
        waitForCatalogListLoaded(page);
    }

    /**
     * Whether this is the catalog list re-fetching its first page after a sort change (a MyEngines-style pixel
     * with sort=[{...}] and offset=[0]), optionally containing {@code expected}
     */
    private static boolean isCatalogListFetch(Response response, String expected) {
        if (!response.url().contains("/api/engine/runPixel")) {
            return false;
        }
        String body = response.request().postData();
        if (body == null) {
            return false;
        }
        String pixel = URLDecoder.decode(body, StandardCharsets.UTF_8);
        return pixel.contains("sort=[{") && pixel.contains("offset=[0]") && (expected == null || pixel.contains(expected));
    }

    /**
     * Types into a catalog search bar. The catalog re-fetches its list (a MyEngines/MyProjects-style pixel with the
     * term as filterWord) once the debounced search value changes, so this waits for that request; an unchanged term
     * sends none. The wait is bounded, so a search box that filters differently only costs the timeout.
     */
    public static void fillCatalogSearch(Page page, Locator searchBox, String searchText) {
        if (searchText.equals(searchBox.inputValue())) {
            // already searched for: the list is not fetched again
            searchBox.fill(searchText);
            return;
        }
        try {
            page.waitForResponse(response -> isCatalogSearchFetch(response, searchText),
                    new Page.WaitForResponseOptions().setTimeout(CATALOG_SEARCH_RESPONSE_TIMEOUT_MS),
                    () -> searchBox.fill(searchText));
        } catch (TimeoutError e) {
            logger.info("No catalog list request seen for search '" + searchText + "'");
        }
    }

    /** Whether this is the catalog list fetched for {@code searchText} (unfiltered when it is empty) */
    private static boolean isCatalogSearchFetch(Response response, String searchText) {
        if (!response.url().contains("/api/engine/runPixel")) {
            return false;
        }
        String body = response.request().postData();
        if (body == null) {
            return false;
        }
        String pixel = URLDecoder.decode(body, StandardCharsets.UTF_8);
        if (searchText.isEmpty()) {
            return pixel.contains("sort=[{") && !pixel.contains("filterWord=");
        }
        return pixel.contains("filterWord=[\"" + searchText + "\"]");
    }

    /**
     * Waits until an engine catalog list has rendered: it shows its items or "No results found" (while loading it
     * shows only a spinner)
     */
    public static void waitForCatalogListShown(Page page) {
        AICorePageUtils.waitFor(page.locator(CATALOG_ITEMS_XPATH)
                .or(page.getByText(NO_RESULTS_TEXT, new Page.GetByTextOptions().setExact(true))).first());
    }

    /** The list shows a loading spinner until the re-fetched page has replaced the old rows */
    private static void waitForCatalogListLoaded(Page page) {
        PlaywrightAssertions.assertThat(page.getByRole(AriaRole.STATUS, new Page.GetByRoleOptions().setName("Loading")))
                .hasCount(0);
    }

    /** Names of the items shown on the catalog page, in display order */
    public static List<String> getCatalogItemNames(Page page) {
        Locator names = page.locator(CATALOG_ITEM_NAMES_XPATH);
        AICorePageUtils.waitFor(names.first());
        List<String> itemNames = new ArrayList<>();
        for (Object name : (List<?>) names.evaluateAll("els => els.map(e => e.getAttribute('title'))")) {
            itemNames.add(String.valueOf(name));
        }
        return itemNames;
    }

    /**
     * Created dates of the items shown on the catalog page, in display order, read from each item's
     * hover details (the list itself only shows a relative date)
     */
    public static List<LocalDateTime> getCatalogItemCreatedDates(Page page) {
        Locator items = page.locator(CATALOG_ITEMS_XPATH);
        AICorePageUtils.waitFor(items.first());
        List<LocalDateTime> dates = new ArrayList<>();
        for (int i = 0; i < items.count(); i++) {
            items.nth(i).hover();
            Locator created = page.locator(HOVER_CREATED_DATE_XPATH);
            AICorePageUtils.waitFor(created);
            dates.add(LocalDateTime.parse(created.innerText().trim().replace(' ', ' '), CREATED_DATE_FORMAT));
            page.mouse().move(0, 0);
            created.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        }
        return dates;
    }

    @Step("Click on Metadata tab")
    public static void clickOnMetadataTab(Page page) {
        logger.info("Clicking on Metadata tab");
        Locator locator = page.getByTestId(METADATA_TAB_DATA_TESTID);
        AICorePageUtils.waitFor(locator);
        locator.isVisible();
        locator.click();
        logger.info("Successfully clicked on Metadata tab");
    }
    
    @Step("Check if Metadata tab is visible")
    public static boolean isMetadataTabVisible(Page page) {
        logger.info("Checking if Metadata tab is visible");
        Locator locator = page.getByTestId(METADATA_TAB_DATA_TESTID);
        boolean isVisible = locator.isVisible();
        return isVisible;
    }
    
}

