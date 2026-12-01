package aicore.utils.page.app;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.base.CommonSelectors;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;

public class AppPageUtils {

	private static final Logger logger = LogManager.getLogger(AppPageUtils.class);

	public static final String CREATE_NEW_APP_DATA_TEST_ID = "ProjectPage-create-new-app-btn";
	/** Catalog item (list row or grid card) - a link whose test id is catalogGridItem-{id} */
	public static final String CATALOG_ITEM_XPATH = "//a[starts-with(@data-testid,'catalogGridItem-')]";
	/** Catalog item for an app; replace {appName} */
	public static final String APP_CARD_XPATH = CATALOG_ITEM_XPATH + "[.//p[@title='{appName}']]";
	public static final String APP_NAME_ON_CARD_XPATH = APP_CARD_XPATH + "//p[@title='{appName}']";
	/** Relative last-edited date ("2 days ago") shown on each catalog item */
	private static final String RELATIVE_DATE_XPATH = "//span[contains(@class,'whitespace-nowrap') or contains(@class,'text-xs')][contains(.,' ago')]";
	public static final String APP_DESCRIPTION_XPATH = CATALOG_ITEM_XPATH + "//p[text()='{description}']";
	/** "Actions for {name}" menu (Clone / Delete) on a catalog item; replace {appName} */
	public static final String MORE_VERTICAL_OPTIONS_ICON_XPATH = "//button[starts-with(@aria-label,'Actions for ')]";
	public static final String APP_ACTIONS_BUTTON_LABEL = "Actions for {appName}";
	public static final String ID_COPY_TOAST_MESSAGE_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;
	private static final String SELECT_FILTER_VALUE_XPATH = "//span[text()='{filterCategory}']/ancestor::button/following-sibling::div//span[text()='{filterValue}']";
	/** Info button on catalog items (opens the app detail page in a new tab) */
	private static final String INFO_BUTTON_LABEL = "Open Details in a New Tab";
	private static final String APP_BOOKMARK_BUTTON_XPATH = "//button[starts-with(@aria-label,'Bookmark ')]";
	private static final String PUBLISHED_DATE_XPATH = "//p[text()='{publishedDate}']";
	private static final String LAST_EDITED_DATE_XPATH = "//p[text()='{lastEditedDate}']";
	private static final String MENU_ITEM_XPATH = "//div[@role='menuitem' and normalize-space()='{optionName}']";
	private static final String FILTER_OPTION_XPATH = "//button[@data-slot='popover-trigger']";
	private static final String APPS_NAME_XPATH = CATALOG_ITEM_XPATH + "//p[@title]";
	private static final String SORT_BY_DROPDOWN_XPATH = "[aria-label='Sort By']";
	private static final String SORT_BY_OPTION_XPATH = "//div[@role='option']//span[text()='{optionName}']";
	private static final String CARDS_VIEW_OPTIONS_XPATH = "//button[@aria-label='{view}']";
	private static final String COPY_ID_XPATH = "//button[@aria-label='{icon}']";
	// list items show their dates only in a hover card ("Created: Nov 3, 2026 at 3:10 PM")
	private static final String HOVER_CARD_CREATED_DATE_XPATH = "//*[@data-slot='hover-card-content']//span[normalize-space()='Created:']/following-sibling::span[1]";
	private static final DateTimeFormatter HOVER_CARD_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a", Locale.ENGLISH);
	/** how many items to read dates from (each needs a hover) */
	private static final int MAX_ITEMS_TO_CHECK_DATE = 5;
	private static final String CREATED_BY_ME_FILTER_BUTTON_XPATH = "//button[@data-testid='filterbox-access-CREATED_BY_ME-filterBtn']";
	/** Delete confirmation dialog (DeleteEntityDialog) */
	private static final String DELETE_DIALOG_CONFIRM_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH + "//button[normalize-space()='Delete']";
	private static final String DELETED_TOAST_TEXT = "Successfully deleted {appName}";
	private static final String APP_DETAIL_OPEN_BUTTON_TEST_ID = "appDetail-open-btn";
	// app catalog tabs
	public static final String MY_APPS_TAB_DATA_TESTID = "ProjectPage-myApps-tab";
	public static final String DISCOVERABLE_APPS_TAB_DATA_TESTID = "ProjectPage-discoverable-tab";
	public static final String SYSTEM_APPS_TAB_DATA_TESTID = "ProjectPage-systemApps-tab";
	/** Heading above the bookmarked items on the "My App" tab */
	private static final String BOOKMARKED_SECTION_XPATH = "//p[normalize-space()='Bookmarked']/following-sibling::div[1]";
	/** Heading above the non-bookmarked items on the "My App" tab */
	private static final String ALL_APPS_SECTION_XPATH = "//p[normalize-space()='All Apps']/following-sibling::div[1]";


	@Step("Click on Create New App button")
	public static void clickOnCreateNewAppButton(Page page) {
	    logger.info("Attempting to click on 'Create New App' button with testId: {}");
	        Locator locator = page.getByTestId(CREATE_NEW_APP_DATA_TEST_ID);
	        Waits.waitForElementClickable(locator);
	        locator.click();
	        logger.info("Successfully clicked on 'Create New App' button");
	}

	

	
	@Step("Search for app: {appName}")
	public static void searchApp(Page page, String appName, String timestamp) {
		String searchTerm = (timestamp != null && !timestamp.isEmpty()) ? appName + " " + timestamp : appName;
		logger.info("Starting: Searching for app: {}", searchTerm);
		fillCatalogSearch(page, searchTerm);
		logger.info("Completed: Search completed for: {}", searchTerm);
	}

	/** Types into the catalog search bar; the catalog filters as you type (debounced). */
	private static void fillCatalogSearch(Page page, String searchTerm) {
		Locator searchBox = page.getByTestId(CommonSelectors.CATALOG_SEARCH_BAR_TEST_ID);
		Waits.waitForElementVisible(searchBox);
		searchBox.click();
		if (searchTerm.equals(searchBox.inputValue())) {
			// already searched for: the list is not fetched again
			searchBox.fill(searchTerm);
		} else {
			// the catalog re-fetches its list (MyProjects-style pixel with the search term as filterWord)
			// once the debounced search value changes
			page.waitForResponse(response -> isCatalogSearchFetch(response, searchTerm),
					() -> searchBox.fill(searchTerm));
		}
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	private static boolean isCatalogSearchFetch(Response response, String searchTerm) {
		if (!response.url().contains("/api/engine/runPixel")) {
			return false;
		}
		String body = response.request().postData();
		return body != null && URLDecoder.decode(body, StandardCharsets.UTF_8)
				.contains("filterWord=[\"" + searchTerm + "\"]");
	}

	
	
	

	public static void selectAppCardsView(Page page, String view) {
		page.locator(CARDS_VIEW_OPTIONS_XPATH.replace("{view}", view)).click();
	}

	/** In the app editor's settings panel: opens the Settings tab, where the app's metadata is edited. */
	public static void clickOnEditButtoninSettings(Page page) {
		AppWorkbenchUtils.openProjectSettingsTab(page, "Settings");
	}

	public static void enterTagNameinAppSettings(Page page, String tagName) {
		EditMetadataPageUtils.enterTagName(page, tagName);
	}

	public static void enterDomainNameinAppSettings(Page page, String domainName) {
		EditMetadataPageUtils.enterDomainName(page, domainName);
	}


	

	public static void selectDataClassificationOptioninAppSettings(Page page, String option) {
		EditMetadataPageUtils.selectDataClassificationOption(page, option);
	}

	public static void selectDataRestrictionsOptioninAppSettings(Page page, String option) {
		EditMetadataPageUtils.selectDataRestrictionsOption(page, option);
	}



	/** Saves the app's metadata (Tags section) and waits for the confirmation toast. */
	public static void clickOnSubmitButtoninAppSettings(Page page) {
		logger.info("Starting: clickOnSubmitButtoninAppSettings ");
		EditMetadataPageUtils.clickOnSubmit(page);
		AICorePageUtils.waitFor(page.getByText(EditMetadataPageUtils.METADATA_SAVED_TOAST).first());
		logger.info("Completed: clickOnSubmitButtoninAppSettings ");
	}

	public static void searchAppId(Page page, String appId) {
		fillCatalogSearch(page, appId);
	}
	
	
	@Step("Click on App Card: {appName}")
	public static void clickOnAppCard(Page page, String appName, String timestamp) {
		logger.info("Starting:Clicking on app card: {}", appName);
		String expectedAppName = appName + "" + timestamp;
		Locator appCard = getAppCard(page, expectedAppName);
		Waits.waitForElementVisible(appCard);
		appCard.click();
		logger.info("Completed :App card clicked: {}", expectedAppName);
	}

	/** Catalog item (row or card) of the given app. */
	public static Locator getAppCard(Page page, String appName) {
		return page.locator(APP_CARD_XPATH.replace("{appName}", appName)).first();
	}


	public static void clickOnMoreVertIcon(Page page, String appName, String timestamp) {
		String expectedAppName = appName + "" + timestamp;
		Locator appCard = getAppCard(page, expectedAppName);
		AICorePageUtils.waitFor(appCard);
		appCard.scrollIntoViewIfNeeded();
		Locator iconLocator = appCard.getByLabel(APP_ACTIONS_BUTTON_LABEL.replace("{appName}", expectedAppName));
		iconLocator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		iconLocator.click();
	}

	/** Clicks an option of the app actions menu ("Clone", "Delete"). */
	public static String clickOnOption(Page page, String optionName) {
		Locator optionLocator = page.locator(MENU_ITEM_XPATH.replace("{optionName}", optionName));
		optionLocator.waitFor();
		optionLocator.click();
		return null;
	}

	/**
	 * Deletes an app from the app catalog (search, actions menu, Delete, confirm). Expects the app
	 * catalog to be open.
	 *
	 * @return true when the delete success toast was shown
	 */
	@Step("Delete app {appName} from the app catalog")
	public static boolean deleteAppFromCatalog(Page page, String appName) {
		fillCatalogSearch(page, appName);
		clickOnMoreVertIcon(page, appName, "");
		clickOnOption(page, "Delete");
		page.locator(DELETE_DIALOG_CONFIRM_XPATH).click();
		Locator toast = page.locator(CommonSelectors.SUCCESS_TOAST_XPATH)
				.filter(new Locator.FilterOptions().setHasText(DELETED_TOAST_TEXT.replace("{appName}", appName)));
		toast.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return true;
	}

	public static String getCopiedId(Page page, String icon) {
		// visible one only: while the app page re-renders a second (hidden) copy of the header can be in the DOM
		page.locator(COPY_ID_XPATH.replace("{icon}", icon) + " >> visible=true").first().click();
		return CommonUtils.readCopiedTextFromClipboard(page);
	}

	public static String getAppIdCopiedToastMessage(Page page) {
		Locator toast = page.locator(ID_COPY_TOAST_MESSAGE_XPATH).first();
		toast.waitFor();
		return toast.textContent().trim();
	}

	public static void enterCloneAppName(Page page, String appName, String timestamp) {
		String name = (timestamp == null || timestamp.isEmpty()) ? appName : appName + " " + timestamp;
		Locator nameInput = page.locator(CommonSelectors.DIALOG_CONTENT_XPATH).getByLabel("Name");
		Waits.waitForElementVisible(nameInput);
		nameInput.fill(name);
	}

	public static void enterCloneAppDescription(Page page, String appDescription) {
		page.locator(CommonSelectors.DIALOG_CONTENT_XPATH).getByLabel("Description").fill(appDescription);
	}

	public static void clickOnButton(Page page, String buttonName) {
		AICorePageUtils.clickOnButton(page, buttonName);
	}

	public static boolean isAppDisplayedOnPage(Page page, String appName, String timestamp) {
		String expectedAppName = appName + "" + timestamp;
		Locator appCard = getAppCard(page, expectedAppName);
		AICorePageUtils.waitFor(appCard);
		return appCard.isVisible();
	}

	
	//** delete method **//
	public static boolean isContentVisibleOnAppCard(Page page, String contentName, String contentValue,
			String timestamp) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);
		String expectedDate = LocalDate.now().format(formatter);
		Locator locator = null;
		switch (contentName) {
		case "App Name":
			String name = contentValue + " " + timestamp;
			locator = page.locator(APP_NAME_ON_CARD_XPATH.replace("{appName}", name));
			break;
		case "App Description":
			locator = page.locator(APP_DESCRIPTION_XPATH.replace("{description}", contentValue));
			break;
		case "Open App button":
			// the whole catalog item is the link that opens the app
			locator = page.locator(CATALOG_ITEM_XPATH + "[contains(@href,'/view')]");
			break;
		case "Info button":
			locator = page.getByLabel(INFO_BUTTON_LABEL);
			break;
		case "More Vert Icon":
			locator = page.locator(MORE_VERTICAL_OPTIONS_ICON_XPATH);
			break;
		case "Bookmark Icon":
			locator = page.locator(APP_BOOKMARK_BUTTON_XPATH);
			break;
		case "Published date":
			locator = page.locator(
					PUBLISHED_DATE_XPATH.replace("{publishedDate}", contentValue.replace("{date}", expectedDate)));
			break;
		case "Last Edited date":
			locator = page.locator(
					LAST_EDITED_DATE_XPATH.replace("{lastEditedDate}", contentValue.replace("{date}", expectedDate)));
			break;
		default:
			logger.error("Invalid option name: " + contentName);
			throw new IllegalArgumentException("Invalid option name: " + contentName);
		}
		locator = locator.first();
		locator.scrollIntoViewIfNeeded();
		PlaywrightAssertions.assertThat(locator).isVisible();
		return true;
	}

	/** Whether the app is (or within a few seconds becomes) absent from the catalog list. */
	public static boolean isAppNotDisplayedOnPage(Page page, String appName, String timestamp) {
		String expectedAppName = (timestamp == null || timestamp.isEmpty()) ? appName : appName + " " + timestamp;
		Locator appCard = getAppCard(page, expectedAppName);
		PlaywrightAssertions.assertThat(appCard).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(10000));
		return true;
	}

	public static void clickOnFilterOption(Page page) {
		page.locator(FILTER_OPTION_XPATH).click();
	}

	public static void searchFilterValueOnAppPage(Page page, String filterValue) {
        logger.info("Starting: searchFilterValueOnAppPage ");
		page.getByPlaceholder("Search filters...").fill(filterValue);
		logger.info("Completed: searchFilterValueOnAppPage ");
	}

	public static void selectFilterValueOnAppPage(Page page, String filterCategory, String filterValue) {
        logger.info("Starting: searchFilterValueOnAppPage ");
		Locator filterValueLocator = page.locator(SELECT_FILTER_VALUE_XPATH.replace("{filterCategory}", filterCategory)
				.replace("{filterValue}", filterValue));
		filterValueLocator.waitFor();
		filterValueLocator.click();
		logger.info("Completed: searchFilterValueOnAppPage ");
	}

	/**
	 * Clicks the Info button of the (first) catalog item. The UI opens the app detail page in a
	 * new tab; that URL is opened in the current page so the test keeps working on {@code page}.
	 */
	public static void clickOnInfoButton(Page page, String buttonName) {
		Locator infoButton = page.getByLabel(INFO_BUTTON_LABEL).first();
		AICorePageUtils.waitFor(infoButton);
		Page detailsTab = page.waitForPopup(() -> infoButton.click());
		String detailsUrl = detailsTab.url();
		detailsTab.close();
		page.navigate(detailsUrl);
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	@Step("Bookmark app {appName}")
	public static void clickOnBookmarkIcon(Page page, String appName) {
		Locator bookmark = getAppCard(page, appName).getByLabel("Bookmark " + appName,
				new Locator.GetByLabelOptions().setExact(true));
		AICorePageUtils.waitFor(bookmark);
		bookmark.click();
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	@Step("Unbookmark app {appName}")
	public static void clickOnUnbookmarkIcon(Page page, String appName) {
		Locator unbookmark = page.getByLabel("Unbookmark " + appName, new Page.GetByLabelOptions().setExact(true))
				.first();
		AICorePageUtils.waitFor(unbookmark);
		unbookmark.click();
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	/** Whether the app is listed in the "Bookmarked" section of the My Apps tab (waits briefly). */
	public static boolean isAppInBookmarkedSection(Page page, String appName) {
		Locator app = page.locator(BOOKMARKED_SECTION_XPATH + APP_CARD_XPATH.replace("{appName}", appName)).first();
		// anchor: the app's card is on My Apps either way (in Bookmarked or, once unbookmarked, in All Apps);
		// waiting for it means the catalog has loaded before a missing Bookmarked card is taken as "not there"
		AICorePageUtils.waitFor(getAppCard(page, appName));
		try {
			app.waitFor(new Locator.WaitForOptions().setTimeout(5000));
		} catch (PlaywrightException e) {
			return false;
		}
		return app.isVisible();
	}

	/** Whether the app is listed in the "All Apps" section of the My Apps tab. */
	public static boolean isAppInAllAppsSection(Page page, String appName) {
		Locator app = page.locator(ALL_APPS_SECTION_XPATH + APP_CARD_XPATH.replace("{appName}", appName)).first();
		AICorePageUtils.waitFor(app);
		return app.isVisible();
	}

	/** Whether the app's catalog item shows the "Unbookmark" button, i.e. the app is bookmarked. */
	public static boolean isAppBookmarked(Page page, String appName) {
		Locator unbookmark = page.getByLabel("Unbookmark " + appName, new Page.GetByLabelOptions().setExact(true))
				.first();
		// anchor: the card's bookmark toggle is rendered in one of its two states ("Bookmark x" / "Unbookmark x");
		// once it is there a missing "Unbookmark" means not bookmarked rather than not rendered yet
		AICorePageUtils.waitFor(page.getByLabel("Bookmark " + appName, new Page.GetByLabelOptions().setExact(true))
				.or(unbookmark).first());
		try {
			unbookmark.waitFor(new Locator.WaitForOptions().setTimeout(5000));
		} catch (PlaywrightException e) {
			return false;
		}
		return unbookmark.isVisible();
	}

	/** "Open App" button on the app detail (overview) page; opens the app in view mode. */
	@Step("Click on Open App on the app detail page")
	public static void clickOnOpenAppButtonOnDetailPage(Page page) {
		Locator openButton = page.getByTestId(APP_DETAIL_OPEN_BUTTON_TEST_ID);
		Waits.waitForElementClickable(openButton);
		openButton.click();
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	public static void clickOnMyAppsTab(Page page) {
		Locator tab = page.getByTestId(MY_APPS_TAB_DATA_TESTID);
		AICorePageUtils.waitFor(tab);
		tab.click();
	}

	public static void clickOnSystemAppsTab(Page page) {
		Locator tab = page.getByTestId(SYSTEM_APPS_TAB_DATA_TESTID);
		AICorePageUtils.waitFor(tab);
		tab.click();
	}

	/**
	 * Opens a system app ("BI", "Terminal", "Playground", ...) from the System Apps tab of the app
	 * catalog. The UI opens it in a new tab; its URL is opened in the current page instead so the
	 * test keeps working on {@code page}.
	 */
	@Step("Open system app {systemAppName}")
	public static void openSystemApp(Page page, String systemAppName) {
		clickOnSystemAppsTab(page);
		Locator systemApp = getAppCard(page, systemAppName);
		AICorePageUtils.waitFor(systemApp);
		Page appTab = page.waitForPopup(() -> systemApp.click());
		appTab.waitForLoadState();
		String appUrl = appTab.url();
		appTab.close();
		page.navigate(appUrl);
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	public static void clickOnDiscoverableAppsButton(Page page) {
		page.waitForLoadState(LoadState.NETWORKIDLE);
		Locator discoverableButton = page.getByTestId(DISCOVERABLE_APPS_TAB_DATA_TESTID);
		AICorePageUtils.waitFor(discoverableButton);
		discoverableButton.click();
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	/** Clicks the sort order button; filterName is "Ascending" or "Descending". */
	public static void clickOnFilterButton(Page page, String filterName) {
		page.getByLabel(filterName + " Order", new Page.GetByLabelOptions().setExact(true)).click();
		// the catalog reloads in the new order
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	public static boolean verifySortedInAscendingOrder(Page page) {
		Locator appNamesLocator = page.locator(APPS_NAME_XPATH);
		// anchor: count() does not wait; let the catalog list render so an empty read cannot pass as sorted
		AICorePageUtils.waitFor(appNamesLocator.first());
		int appCount = appNamesLocator.count();
		String previousAppName = "";
		for (int i = 0; i < appCount; i++) {
			String currentAppName = appNamesLocator.nth(i).textContent().trim();
			if (currentAppName.compareToIgnoreCase(previousAppName) < 0) {
				return false;
			}
			previousAppName = currentAppName;
		}
		return true;
	}

	public static boolean verifySortedInDescendingOrder(Page page) {
		Locator appNamesLocator = page.locator(APPS_NAME_XPATH);
		// anchor: count() does not wait; let the catalog list render so an empty read cannot pass as sorted
		AICorePageUtils.waitFor(appNamesLocator.first());
		int appCount = appNamesLocator.count();
		String previousAppName = null;
		for (int i = 0; i < appCount; i++) {
			String currentAppName = appNamesLocator.nth(i).textContent().trim();
			if (previousAppName != null && currentAppName.compareToIgnoreCase(previousAppName) > 0) {
				return false;
			}
			previousAppName = currentAppName;
		}
		return true;
	}

	/**
	 * Whether the apps under "All Apps" are ordered by last edit for the active (default
	 * ascending) sort order, i.e. oldest edit first. Items show the edit time relative to now
	 * ("5 minutes ago", "2 days ago").
	 */
	public static boolean verifyAppsSortedByDateLastEdited(Page page) {
		page.waitForLoadState(LoadState.NETWORKIDLE);
		Locator relativeDates = page.locator(ALL_APPS_SECTION_XPATH + CATALOG_ITEM_XPATH + RELATIVE_DATE_XPATH);
		Waits.waitForElementVisible(relativeDates.first());
		long previousAge = Long.MAX_VALUE;
		for (String text : relativeDates.allTextContents()) {
			long age = parseRelativeDateToSeconds(text.trim());
			if (age > previousAge) {
				logger.warn("App edited '{}' is listed after a more recently edited app", text);
				return false;
			}
			previousAge = age;
		}
		return true;
	}

	/** Age in seconds of a dayjs "fromNow" text such as "a few seconds ago" or "3 days ago". */
	private static long parseRelativeDateToSeconds(String text) {
		String lower = text.toLowerCase(Locale.ENGLISH);
		long amount = lower.matches("^(a|an) .*") ? 1 : extractNumber(lower);
		if (lower.contains("second")) {
			return amount;
		} else if (lower.contains("minute")) {
			return amount * 60;
		} else if (lower.contains("hour")) {
			return amount * 3600;
		} else if (lower.contains("day")) {
			return amount * 86400;
		} else if (lower.contains("month")) {
			return amount * 30 * 86400;
		} else if (lower.contains("year")) {
			return amount * 365 * 86400;
		}
		throw new IllegalArgumentException("Unexpected relative date: " + text);
	}

	public static boolean verifyAppsSortedByUpdatedAgo(Page page) {
		return verifyAppsSortedByUpdatedAgo(page, false);
	}

	
	public static boolean verifyAppsSortedByUpdatedAgo(Page page, boolean descending) {
		Locator dateLocators = page.locator("//p[contains(text(),'Updated')]");
		int appCount = dateLocators.count();
		int previousDaysAgo = descending ? Integer.MIN_VALUE : Integer.MAX_VALUE;
		for (int i = 0; i < appCount; i++) {
			String dateText = dateLocators.nth(i).textContent().trim().toLowerCase(Locale.ENGLISH);
			int daysAgo = parseUpdatedAgoToDays(dateText);
			if (descending) {
				if (daysAgo < previousDaysAgo) {
					return false;
				}
			} else {
				if (daysAgo > previousDaysAgo) {
					return false;
				}
			}
			previousDaysAgo = daysAgo;
		}
		return true;
	}

	private static int parseUpdatedAgoToDays(String dateText) {
		if (dateText.contains("today")) {
			return 0;
		} else if (dateText.contains("day")) {
			return extractNumber(dateText);
		} else if (dateText.contains("month")) {
			return extractNumber(dateText) * 30; 
		}
		return Integer.MAX_VALUE;
	}

	private static int extractNumber(String text) {
		java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+").matcher(text);
		if (matcher.find()) {
			return Integer.parseInt(matcher.group());
		}
		return 0;
	}

	public static void selectSortByOption(Page page, String optionName) {
		Locator sortDropdown = page.locator(SORT_BY_DROPDOWN_XPATH);
		sortDropdown.click();
		Locator optionLocator = page.locator(SORT_BY_OPTION_XPATH.replace("{optionName}", optionName));
		optionLocator.waitFor();
		optionLocator.click();
	}

	/** Clicks the "List view" / "Grid view" toggle (label matched case-insensitively). */
	public static void clickOnViewFilterButton(Page page, String view) {
		page.getByLabel(view).first().click();
	}

	/** Grid view: catalog items render as cards with a header. */
	public static boolean verifyAppsInTheGridView(Page page) {
		PlaywrightAssertions.assertThat(page.locator(CATALOG_ITEM_XPATH + "//div[@data-slot='card-header']")).not()
				.hasCount(0);
		return true;
	}

	/** List view: catalog items render as rows (no card header). */
	public static boolean verifyAppsInTheListView(Page page) {
		PlaywrightAssertions.assertThat(page.locator(CATALOG_ITEM_XPATH)).not().hasCount(0);
		PlaywrightAssertions.assertThat(page.locator(CATALOG_ITEM_XPATH + "//div[@data-slot='card-header']"))
				.hasCount(0);
		return true;
	}

	/**
	 * Checks the created dates of the first items listed (list view), read from each item's hover
	 * card, are in the given order. Fails when no item is listed.
	 */
	public static boolean verifySortedByDateCreated(Page page, boolean ascending) {
		Locator items = page.locator(CATALOG_ITEM_XPATH);
		AICorePageUtils.waitFor(items.first());
		int count = Math.min(items.count(), MAX_ITEMS_TO_CHECK_DATE);
		LocalDateTime previous = null;
		for (int i = 0; i < count; i++) {
			items.nth(i).hover();
			Locator createdDate = page.locator(HOVER_CARD_CREATED_DATE_XPATH);
			AICorePageUtils.waitFor(createdDate);
			LocalDateTime current = LocalDateTime.parse(createdDate.innerText().trim(), HOVER_CARD_DATE_FORMAT);
			// move away so the hover card closes before the next item is hovered
			page.mouse().move(0, 0);
			createdDate.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
			if (previous != null && (ascending ? current.isBefore(previous) : current.isAfter(previous))) {
				logger.info("Item {} created {} is out of order after {}", i, current, previous);
				return false;
			}
			previous = current;
		}
		return true;
	}

	public static void clickOnCreatedByMeToggleSwitch(Page page) {
		page.locator(CREATED_BY_ME_FILTER_BUTTON_XPATH).click();
	}
}
