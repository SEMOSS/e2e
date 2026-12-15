package aicore.utils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.framework.ConfigUtils;
import aicore.pages.base.CommonSelectors;
import aicore.utils.page.app.AppWorkbenchUtils;
import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;

public class CatalogAccessPageUtility {
	private static final Logger logger = LogManager.getLogger(CatalogAccessPageUtility.class);
	private static final String ENGINE_HEADER_ID_CSS = "[data-testid^='engineHeader-'][data-testid$='-id']";
	private static final String VIEW_OVERVIEW_TAB_XPATH = "engineLayout-Overview-tab";
	private static final String VIEW_USAGE_TAB_XPATH = "engineLayout-Usage-tab";
	private static final String VIEW_SMSS_TAB_XPATH = "engineLayout-SMSS-tab";
	private static final String VIEW_EDIT_SMSS_BUTTON_XPATH = "//*[@data-test-id='updateSMSS-updateSNSS-btn']";
	// new database catalog
	private static final String VIEW_ACCESSCONTROL_DATA_TESTID = "engineLayout-Access Control-tab";
	private static final String VIEW_METADATA_TAB_Text = "Metadata";
	private static final String CLICK_ON_SEARCH_ICON_DATATESTID = "membersTable-searchIcon";
	private static final String SEARCH_MEMBER_PLACEHOLDER_TEXT = "Search";
	private static final String EDITOR_SEE_TOASTER_MESSAGE_XPATH = "//li[@data-type='error']";
	private static final String CLICK_ON_CANCEL_BUTTON_XPATH = "//button[contains(@data-testid,'confirmCancel-btn')]";
	// create app variable declaration
	private static final String CLICK_ON_DELETE_BUTTON_XPATH = "//button[text()='Delete']";
	private static final String CLICK_ON_MEMBER_XPATH = "//span[contains(@class, 'MuiTypography-root') and contains(text(), 'Member')]";
	private static final String CIICK_ON_GENERAL_XPATH = "//span[contains(@class, 'MuiTypography-root') and contains(text(), 'General')]";
	private static final String CLICK_ON_DATA_APPS_XPATH = "//span[contains(@class, 'MuiTypography-root') and contains(text(), 'Apps')]";
	private static final String CLICK_ON_EXPORT_ICON_XAPTH = "//button[@aria-label='Export']//*[name()='svg']";
	private static final String MAKE_PRIAVTE_TOOGLE_ENABLE_XPATH = "//button[contains(@title,'public')]";
	private static final String MAKE_DISCOVRABLE_ENABLE_XAPTH = "//button[contains(@title,'discoverable')]";
	private static final String TOASTER_MEASSAGE_XAPTH = CommonSelectors.SUCCESS_TOAST_XPATH;
	private static final String CATALOG_TYPE_XPATH = "//a[@data-slot='breadcrumb-link']";
	private static final String APP_SETTING_OPTION_XPATH = "//span[text()='Settings']";
	private static final String CATALOG_ID_XPATH = "//span[contains(@data-testid,'engineHeader')]";
	private static final String PENDING_REQUEST_ACCEPT_DATA_TESTID = "approve-pending-member-btn";
	private static final String PENDING_REQUEST_REJECT_DATA_TESTID = "deny-pending-member-btn";
	private static final String SEETING_OPTION_XPATH = "//div[@aria-label='{option}']";
	private static final String RIGHT_SIDE_OPEN_PAGE_XPATH = "//div[contains(@class,'flexlayout__tab_button_top')][.//div[normalize-space()='{pageName}']]";
	private static final String SETTING_SECTION_XPATH = "//h3[normalize-space()='{section}'] | //h2[normalize-space()='{section}'] | //h4[normalize-space()='{section}']";
	private static final String PUBLISH_ENABLE_TOGGLE_XPATH = "//div[h4[normalize-space()='Enable Publishing']]/following-sibling::button";
	private static final String CLICK_ON_PUBLISH_PORTAL_BUTTON_XPATH = "//button[normalize-space()='Publish']";
	private static final String SETTING_PAGE_APP_OPTION_XPATH = "//button[text()='{buttonName}']";
	private static final String CLICK_ON_TAB_XPATH = "//button[text()='{tabName}']";
	private static final String TOASTER_MESSAGE_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;
	private static final String MCP_USAGE_COPY_BUTTON_DATATESTID = "mcp-usage-copy-button-{sectionName}";
	private static final String COMMITS_TAB_XPATH = "//button[normalize-space()='Commits']";
	private static final String COMMIT_TAB_TITLE_XPATH = "//h4[normalize-space()='{title}']";
	private static final String COMMIT_MESSAGE_XPATH = "//h4[text()='Commit History']/ancestor::div//span[contains(text(),'{message}')]";
	/** The Access Control tab of an app's settings panel (shown to owners and editors) */
	private static final String APP_ACCESS_CONTROL_TAB_DATATESTID = "appDetail-Access Control-tab";
	/** Heading of the members part of an app's Access Control tab, rendered for every role that has the tab */
	private static final String MEMBER_PERMISSIONS_HEADING_XPATH = "//h2[normalize-space()='Member Permissions']";
	/** Heading of the app's access settings (private / non-discoverable toggles), rendered for owners only */
	private static final String ACCESS_SETTINGS_HEADING_XPATH = "//h2[normalize-space()='Access Settings']";
	private static final double ACCESS_CONTROL_RENDER_TIMEOUT_MS = 5000;
	/** Search term of a members list request: searchTerm for an engine's members, userId for an app's */
	private static final Pattern MEMBERS_SEARCH_TERM_PATTERN = Pattern.compile("[?&](?:searchTerm|userId)=([^&]*)");
	private static final double MEMBERS_SEARCH_RESPONSE_TIMEOUT_MS = 10000;

	
	private static final String PRIVATE_TOGGLE_XPATH = 
		    "//button[contains(@data-testid,'public-private-switch') or contains(@title,'public') or contains(@title,'private')]";

		private static final String DISCOVERABLE_TOGGLE_XPATH = 
		    "//button[contains(@data-testid,'makeDiscoverable-switch') or contains(@title,'discoverable') or contains(@title,'non-discoverable') or contains(@title,'undiscoverable')]";

	/** Waits for the catalog item's page to load (its header id), so tab checks do not race it */
	private static void waitForEnginePage(Page page) {
		AICorePageUtils.waitFor(page.locator(ENGINE_HEADER_ID_CSS));
	}

	public static boolean canViewOverview(Page page) {
		waitForEnginePage(page);
		return page.getByTestId(VIEW_OVERVIEW_TAB_XPATH).isVisible();
	}

	public static boolean canViewUsage(Page page) {
		waitForEnginePage(page);
		return page.getByTestId(VIEW_USAGE_TAB_XPATH).isVisible();
	}

	public static boolean canViewSMSSDetails(Page page) {
		waitForEnginePage(page);
		return page.getByTestId(VIEW_SMSS_TAB_XPATH).isVisible();
	}

	public static boolean canViewEditSMSS(Page page) {
		// the SMSS tab's editor (with this button) renders in the same pass as the engine header
		waitForEnginePage(page);
		return page.locator(VIEW_EDIT_SMSS_BUTTON_XPATH).isVisible();
	}

	public static boolean canViewAccessControl(Page page) {
		waitForEnginePage(page);
		Locator accessControl = page.getByTestId(VIEW_ACCESSCONTROL_DATA_TESTID);
		return accessControl.isVisible();
	}

	public static boolean canViewMetadata(Page page) {
		waitForEnginePage(page);
		return page.getByText(VIEW_METADATA_TAB_Text).isVisible();
	}

	public static void searchUserBasedOnRole(Page page, String role) {
	    logger.info("Starting: searchUserBasedOnRole ");
	    Locator searchIcon = page.getByTestId("pending-members-search-btn");
	    if (searchIcon.isVisible()) {
	        searchIcon.click();
	    }
	    Locator searchInput = page.locator("input[placeholder='Search']")
	                              .filter(new Locator.FilterOptions().setVisible(true))
	                              .first();
	    searchInput.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
	    fillMembersSearch(page, searchInput, role);

	    logger.info("Completed: searchUserBasedOnRole ");
	}


	/** Whether the engine header's Actions menu offers Export (was an Export button) */
	public static boolean canViewExportOption(Page page) {
		Locator actions = page.locator(CommonSelectors.ENGINE_ACTIONS_BUTTON_CSS);
		AICorePageUtils.waitFor(actions);
		actions.click();
		Locator export = page.locator(CommonSelectors.ENGINE_ACTIONS_ITEM_CSS.replace("{action}", "export"));
		AICorePageUtils.waitFor(export);
		boolean visible = export.isVisible();
		page.keyboard().press("Escape");
		return visible;
	}

	// create app class
	/** Opens the settings panel of an app in the app editor. */
	public static void clickOnSettings(Page page) {
		AppWorkbenchUtils.openProjectSettings(page);
	}

	public static boolean userCanSeeDeleteCatalog(Page page) {
		Locator deleteOption = page.locator(CLICK_ON_DELETE_BUTTON_XPATH);
		return deleteOption.isVisible();
	}

	public static boolean userCanSeeMember(Page page) {
		return page.locator(CLICK_ON_MEMBER_XPATH).isVisible();
	}


	public static boolean userCanSeeApps(Page page) {
		return page.locator(CLICK_ON_DATA_APPS_XPATH).isVisible();
	}

	public static boolean userCanSeeExportIcon(Page page) {
		return page.locator(CLICK_ON_EXPORT_ICON_XAPTH).isVisible();
	}

	public static boolean userCanSeeAndEnablePrivateToggle(Page page) {
		Locator privateToggle = page.locator(MAKE_PRIAVTE_TOOGLE_ENABLE_XPATH);
		waitForAppAccessSettings(page, privateToggle);
		return privateToggle.isVisible();
	}

	/**
	 * When an app's settings panel is open, waits for its Access Control tab to render before the access settings
	 * toggles are checked: the Member Permissions heading every role with the tab sees renders together with the
	 * owners-only Access Settings section. When that section is shown, the toggle's title (which the locators match)
	 * is set once the app's info has loaded, so it gets a bounded wait too. Without the panel the toggles cannot be
	 * shown, and nothing is waited for.
	 */
	private static void waitForAppAccessSettings(Page page, Locator toggle) {
		if (!page.getByTestId(APP_ACCESS_CONTROL_TAB_DATATESTID).isVisible()) {
			return;
		}
		Locator.WaitForOptions bounded = new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
				.setTimeout(ACCESS_CONTROL_RENDER_TIMEOUT_MS);
		try {
			page.locator(MEMBER_PERMISSIONS_HEADING_XPATH).first().waitFor(bounded);
		} catch (TimeoutError e) {
			logger.info("App settings panel shows another tab than Access Control");
			return;
		}
		if (page.locator(ACCESS_SETTINGS_HEADING_XPATH).first().isVisible()) {
			try {
				toggle.first().waitFor(bounded);
			} catch (TimeoutError e) {
				logger.info("Access setting toggle not shown");
			}
		}
	}

	public static void setToggleStateForPrivate(Page page) {
	    logger.info("Starting: setToggleStateForPrivate");
	    Locator toggle = page.locator(PRIVATE_TOGGLE_XPATH).first();
	    toggle.waitFor(new Locator.WaitForOptions()
	            .setState(WaitForSelectorState.VISIBLE)
	            .setTimeout(10000));
	    toggle.scrollIntoViewIfNeeded();
	    String checked = toggle.getAttribute("aria-checked");
	    toggle.click();
	    // the switch flips once the server accepted the change (together with the success toast)
	    PlaywrightAssertions.assertThat(toggle).not().hasAttribute("aria-checked", checked);
	    logger.info("Completed: setToggleStateForPrivate");
	}


	public static String getToasterMessage(Page page) {
		Locator toasterMessage = page.locator(TOASTER_MEASSAGE_XAPTH).first();
		AICorePageUtils.waitFor(toasterMessage);
		return toasterMessage.textContent();
	}

	public static boolean userCanSeeAndEnableNonDiscoverableToggle(Page page) {
		Locator discoverableToggle = page.locator(MAKE_DISCOVRABLE_ENABLE_XAPTH);
		waitForAppAccessSettings(page, discoverableToggle);
		return discoverableToggle.isVisible();
	}

	public static void setToggleStateForNonDiscovrable(Page page) {
	    logger.info("Starting: setToggleStateForNonDiscovrable");
	    Locator toggle = page.locator(DISCOVERABLE_TOGGLE_XPATH).first();
	    toggle.waitFor(new Locator.WaitForOptions()
	            .setState(WaitForSelectorState.VISIBLE)
	            .setTimeout(10000));
	    toggle.scrollIntoViewIfNeeded();
	    String checked = toggle.getAttribute("aria-checked");
	    toggle.click();
	    // the switch flips once the server accepted the change (together with the success toast)
	    PlaywrightAssertions.assertThat(toggle).not().hasAttribute("aria-checked", checked);
	    logger.info("Completed: setToggleStateForNonDiscovrable");
	}



	public static boolean canSeeSettingOption(Page page) {
		return page.locator(APP_SETTING_OPTION_XPATH).isVisible();
	}

	public static String editorUserSeeToastMessageText(Page page) {
		page.locator(EDITOR_SEE_TOASTER_MESSAGE_XPATH).first()
				.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		String toasterMessage = page.locator(EDITOR_SEE_TOASTER_MESSAGE_XPATH).first().innerText();
		page.locator(CLICK_ON_CANCEL_BUTTON_XPATH).click();
		return toasterMessage;
	}
	
	@Step("Get Catalog ID and copy it for type")
	public static String getCatalogAndCopyId(Page page) {
	    logger.info("To get catalog ID and copy it");
	        Waits.waitForPageLoad(page);
	        Locator idLocator = page.locator(CATALOG_ID_XPATH);
	        Waits.waitForElementVisible(idLocator, 60000);
	        String copiedId = idLocator.innerText();
	        Locator typeLocator = page.locator(CATALOG_TYPE_XPATH);
	        Waits.waitForElementVisible(typeLocator, 30000);
	        String catalogTypeText = typeLocator.innerText();
	        String catalogType = catalogTypeText.trim().split("\\s+")[0];
	        TestResourceTrackerHelper.getInstance().setCatalogId(catalogType, copiedId);
	        logger.info("Successfully retrieved and stored catalog ID: {} )", copiedId, catalogType);
	        return copiedId;
	}


	// as per new UI of setting page
	public static void clickOnMemberSettingOption(Page page) {
		page.locator(CLICK_ON_MEMBER_XPATH).click();
	}

	public static void clickOnGeneralSettingOption(Page page) {
		page.locator(CIICK_ON_GENERAL_XPATH).click();
	}

	// 🔹 Common reusable method

	public static void searchUser(Page page, String role) {
		Locator searchIcon = page.getByTestId(CLICK_ON_SEARCH_ICON_DATATESTID);
		if (searchIcon.isVisible()) {
			searchIcon.click();
		}
		String username = ConfigUtils.getValue(role.toUpperCase() + "_USERNAME").split("@")[0];
		fillMembersSearch(page, page.getByPlaceholder(SEARCH_MEMBER_PLACEHOLDER_TEXT).first(), username);
		try {
			page.locator("//div[contains(text(),'" + username + "')]").first().click();
		} catch (Exception e) {
			logger.info("User not clickable or not found: " + username);
		}
	}

	/**
	 * Types into a members table search box. The table filters on the server 300 ms after typing, so this waits for
	 * the members request with this search term (bounded, as other search boxes send none); an unchanged term sends
	 * no request.
	 */
	private static void fillMembersSearch(Page page, Locator searchInput, String term) {
		if (term.equals(searchInput.inputValue())) {
			return;
		}
		try {
			page.waitForResponse(response -> isMembersListResponse(response) && term.equals(getMembersSearchTerm(response.url())),
					new Page.WaitForResponseOptions().setTimeout(MEMBERS_SEARCH_RESPONSE_TIMEOUT_MS),
					() -> searchInput.fill(term));
		} catch (TimeoutError e) {
			logger.info("No members request seen for search '" + term + "'");
		}
	}

	private static boolean isMembersListResponse(Response response) {
		String url = response.url();
		return url.contains("/getEngineUsers?") || url.contains("/getProjectUsers?");
	}

	/** Decoded search term of a members list request url, or null when it is not filtered */
	private static String getMembersSearchTerm(String url) {
		Matcher matcher = MEMBERS_SEARCH_TERM_PATTERN.matcher(url);
		if (!matcher.find()) {
			return null;
		}
		// the client does not encode the term, so a literal '+' is not a space
		return URLDecoder.decode(matcher.group(1).replace("+", "%2B"), StandardCharsets.UTF_8);
	}

	public static void clickOnPendingRequestTab(Page page) {
		page.getByTestId("pending-requests-count").click();
	}

	public static void acceptPendingRequest(Page page) {
		Locator acceptButton = page.getByTestId(PENDING_REQUEST_ACCEPT_DATA_TESTID);
		AICorePageUtils.waitFor(acceptButton);
		acceptButton.click();
	}

	public static void rejectPendingRequest(Page page) {
		Locator rejectButton = page.getByTestId(PENDING_REQUEST_REJECT_DATA_TESTID);
		AICorePageUtils.waitFor(rejectButton);
		rejectButton.click();
	}

	public static void clickOnSettingsOption(Page page, String option) {
		page.locator(SEETING_OPTION_XPATH.replace("{option}", option)).click();
	}

	public static boolean userSeeThePageOpenOnRightSidePanel(Page page, String pageName) {
		Locator rightSidePage = page.locator(RIGHT_SIDE_OPEN_PAGE_XPATH.replace("{pageName}", pageName));
		AICorePageUtils.waitFor(rightSidePage);
		return rightSidePage.isVisible();
	}

	public static boolean userCanSeeSectionUnderSetting(Page page, String section) {
		logger.info("Starting: userCanSeeSectionUnderSetting ");
		Locator sectionLocator = page.locator(SETTING_SECTION_XPATH.replace("{section}", section));
		sectionLocator.scrollIntoViewIfNeeded();
		if (!sectionLocator.isVisible()) {
			sectionLocator = page.locator("//h6[normalize-space()='" + section + "']");
		}
		logger.info("Completed: userCanSeeSectionUnderSetting ");
		PlaywrightAssertions.assertThat(sectionLocator).isVisible();
		return true;
		
	}

	public static boolean isPortalToggleInExpectedState(Page page, String action) {
		Locator enableToggle = page.locator(PUBLISH_ENABLE_TOGGLE_XPATH);
		AICorePageUtils.waitFor(enableToggle);
		boolean shouldEnable = action.equalsIgnoreCase("enable");
		boolean isCurrentlyEnabled = enableToggle.isChecked();
		if (isCurrentlyEnabled != shouldEnable) {
			enableToggle.click();
		}
		return enableToggle.isChecked() == shouldEnable;
	}

	public static boolean clickOnPublishPortalButton(Page page) {
		Locator publishButton = page.locator(CLICK_ON_PUBLISH_PORTAL_BUTTON_XPATH);
		if (publishButton.isEnabled()) {
			publishButton.click();
			return true;
		} else {
			return false;
		}

	}

	public static void clickOnAppSettingsOption(Page page, String buttonName) {
		Locator selectOption = page.locator(SETTING_PAGE_APP_OPTION_XPATH.replace("{buttonName}", buttonName));
		selectOption.scrollIntoViewIfNeeded();
		selectOption.hover();
		selectOption.click(new Locator.ClickOptions().setForce(true));
	}

	public static boolean userCanSeeSectionUnderGeneralSetting(Page page, String sectionName) {
        logger.info("Starting: userCanSeeSectionUnderGeneralSetting ");
	    Locator sectionLocator = page.locator(
	            "//h2[normalize-space()='" + sectionName + "'] | //p[normalize-space()='" + sectionName + "'] | //h4[normalize-space()='" + sectionName + "']"
	    ).first();
	    sectionLocator.scrollIntoViewIfNeeded();
		logger.info("Completed: userCanSeeSectionUnderGeneralSetting ");
	    return sectionLocator.isVisible();
	}


	public static void changeBrowserWindowSize(Page page, int width, int height) {
		page.setViewportSize(width, height);
	}

	public static String getToastMessage(Page page, String toastMessage) {
		Locator toast = page.locator(TOASTER_MESSAGE_XPATH).first();
		AICorePageUtils.waitFor(toast);
		String actualToastMessage = toast.innerText().trim();
		return actualToastMessage;
	}

	public static void clickOnTab(Page page, String tabName) {
		page.locator(CLICK_ON_TAB_XPATH.replace("{tabName}", tabName)).click();
	}

	public static void clickOnCopyButtonForSection(Page page, String sectionName) {
        logger.info("Starting: clickOnCopyButtonForSection ");
		Locator copyButton = page.getByTestId(MCP_USAGE_COPY_BUTTON_DATATESTID.replace("{sectionName}", sectionName));
		copyButton.hover();
		copyButton.click();
		logger.info("Completed: clickOnCopyButtonForSection ");

	}

	public static boolean canSeeCommitsTab(Page page) {
		Locator commitsTab = page.locator(COMMITS_TAB_XPATH);
		PlaywrightAssertions.assertThat(commitsTab).isVisible();
		return true;
	}

	public static void clickOnCommitsTab(Page page) {
        logger.info("Starting: clickOnCommitsTab ");
		Locator commitsTab = page.locator(COMMITS_TAB_XPATH);
		commitsTab.click();		
		logger.info("Completed: clickOnCommitsTab ");
	}

	public static boolean getCommitMessage(Page page, String expectedMessage) {
		logger.info("Starting: getCommitMessage ");
		Locator commitMessageLocator = page.locator(COMMIT_MESSAGE_XPATH.replace("{message}", expectedMessage));
		PlaywrightAssertions.assertThat(commitMessageLocator).isVisible();
		logger.info("Completed: getCommitMessage ");
		return true;
	}

	public static boolean isCommitHistoryTitleVisible(Page page, String expectedTitle) {
		Locator titleLocator = page.locator(COMMIT_TAB_TITLE_XPATH.replace("{title}", expectedTitle));
		PlaywrightAssertions.assertThat(titleLocator).isVisible();
		return true;
	}

}