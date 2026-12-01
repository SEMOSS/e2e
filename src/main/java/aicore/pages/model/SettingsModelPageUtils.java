package aicore.pages.model;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.framework.ConfigUtils;
import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.ViewUsagePageUtils;
import aicore.utils.page.model.ModelPageUtils;

public class SettingsModelPageUtils {

	
	private static final Logger logger = LogManager.getLogger(SettingsModelPageUtils.class);

	private static final String MODEL_GROUP_TAB_XPATH = "//span[text()='{groupTabName}']";
	private static final String MODELS_OPTIONS_XPATH = "//p[text()='{modelOptionName}']";
	private static final String EDIT_SMSS_BUTTON_XPATH = "//button[@aria-label='Unlock Editor']";
	private static final String UPDATE_SMSS_BUTTON_XPATH = "//button[@aria-label='Update SMSS Properties']";
	private static final String SETTINGS_TAB_XPATH = "//button[text()='Access Control']";

	private static final String PENDING_REQUESTS_SECTION_TITLE_XPATH = "//h4[text()='Pending Requests']";
	private static final String PENDING_REQUESTS_SECTION_TEXT_MESSAGE_XPATH = "//div[h4[text()='Pending Requests']]/following-sibling::div//p[contains(text(),'0 pending requests')]";
	private static final String PENDING_REQUESTS_COUNT_DATA_DATATESTID = "pending-requests-count";
	private static final String MEMBER_SECTION_TITLE_XPATH = "//h2[text()='Member Permissions']";
	private static final String SEARCH_MEMBER_PLACEHOLDER_TEXT = "Search";
	private static final String ADD_MEMBERS_BUTTON_XPATH = "//span[text()='Add Members']";
	private static final String ROWS_PER_PAGE_DROPDOWN_XPATH = "//span[text()='Rows per page:']/parent::div//button";
	private static final String ROWS_PER_PAGE_DROPDOWN_OPTIONS_LIST_XPATH = "//ul[contains(@class,'MuiList-root MuiList-padding MuiMenu-list')]//li";
	private static final String SEARCH_USER_XPATH = "//input[contains(@placeholder,'Search by name')]";
	private static final String ADD_MEMBER_XPATH = "//input[contains(@placeholder,'Search by name')]";
	private static final String ADD_MEMBERS_DIALOG_XPATH = "//div[@role='dialog'][.//h2[text()='Add Members']]";
	/** Access level of the selected user (defaults to Read-Only) */
	private static final String ROLE_SELECT_DROPDOWN_XPATH = ADD_MEMBERS_DIALOG_XPATH + "//button[@data-slot='dropdown-menu-trigger']";
	/** Footer button "Add (n)" */
	private static final Pattern ADD_BUTTON_NAME = Pattern.compile("^Add \\(\\d+\\)$");
	private static final String DELETE_SUCCESS_TOAST_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;
	private static final String DELETE_PERMISSION_ERROR_TOAST_XPATH = "//li[@data-type='error']";	
	
	private static final String USAGE_TAB_XPATH = "//button[text()='Usage']";
	private static final String SMSS_PROPERTIES_FIELDS_COMMON_XPATH = "//div[@class='view-line']//span[@class='mtk1'][starts-with(text(), '{fieldName}')]";
	private static final String SEARCH_BOX_DATATESTID = "settingsIndexPage-searchBar";
	private static final String DISCOVERABLE_MODELS_BUTTON_DATA_TESTID = "engineIndexPage-Models-discoverable-switch";
	private static final String PENDING_REQUESTS_EXPAND_BUTTON_DATATESTID = "pending-members-expand-collapse-btn";
	private static final String PENDING_REQUESTS_ACTION_BUTTON_DATATESTID = "{action}-pending-member-btn";
	/** Search box of the members table (shared by engine, app and settings pages) */
	public static final String SEARCH_MEMBER_XPATH = "//input[@data-slot='input-group-control']";
	private static final String USER_NAME_IN_MEMBER_LIST_XPATH = "//tr[.//span[text()='{username}']]";
	private static final String USER_ROLE_IN_MEMBER_LIST_XPATH = "//tr[.//span[text()='{username}']]//td//button//span[text()='{role}']";
	/** "No members found" row the members table shows when nothing matches the search */
	private static final String MEMBERS_EMPTY_ROW_XPATH = "//tbody//td[starts-with(normalize-space(.),'No ') and contains(normalize-space(.),' found')]";
	/** Search term of a members list request: engines send searchTerm, projects userId */
	private static final Pattern MEMBERS_SEARCH_TERM_PATTERN = Pattern.compile("[?&](?:searchTerm|userId)=([^&]*)");
	private static final double MEMBERS_LIST_SETTLE_TIMEOUT_MS = 5000;
	private static final double MEMBERS_SEARCH_RESPONSE_TIMEOUT_MS = 10000;
	private static final String REQUESTED_ACCESS_ROLE_RADIO_BUTTON_DATATESTID = "{role}-radio";
	private static final String PRIVATE_MODELS_BUTTON_DATA_TESTID = "settingsTiles-make-{catalogName}-public-private-switch";
	private static final String PUBLIC_PRIVATE_SWITCH_CSS = "[data-testid='" + PRIVATE_MODELS_BUTTON_DATA_TESTID
			+ "'][title='Make {catalogName} {action}']";

	public static void clickOnSettingsTab(Page page) {
		page.click(SETTINGS_TAB_XPATH);
	}

	public static boolean verifyPendingRequestsSectionIsVisible(Page page) {
		Locator pendingRequest = page.locator(PENDING_REQUESTS_SECTION_TITLE_XPATH);
		pendingRequest.scrollIntoViewIfNeeded();
		PlaywrightAssertions.assertThat(pendingRequest).isVisible();
		return true;
	}

	public static String verifyPendingRequestsSectionTextMessage(Page page) {
		Locator pendingRequestText = page.locator(PENDING_REQUESTS_SECTION_TEXT_MESSAGE_XPATH);
		pendingRequestText.scrollIntoViewIfNeeded();
		String actualTextMessage = pendingRequestText.textContent().trim();
		return actualTextMessage;
	}

	public static boolean verifyMembersSectionIsVisible(Page page) {
		PlaywrightAssertions.assertThat(page.locator(MEMBER_SECTION_TITLE_XPATH).first()).isVisible();
		return true;
	}

	public static boolean verifySearchMembersSearchBoxIsVisible(Page page) {
		PlaywrightAssertions.assertThat(page.getByPlaceholder(SEARCH_MEMBER_PLACEHOLDER_TEXT)).isVisible();
		return true;
	}

	public static boolean verifyAddMembersButtonIsVisible(Page page) {
		PlaywrightAssertions.assertThat(page.locator(ADD_MEMBERS_BUTTON_XPATH).first()).isVisible();
		return true;
	}

	public static boolean verifyRowsPerPageDropdownIsVisible(Page page) {
		Locator ROWS_PER_PAGE_DROPDOWN = page.locator(ROWS_PER_PAGE_DROPDOWN_XPATH).first();
		AICorePageUtils.waitFor(ROWS_PER_PAGE_DROPDOWN);
		ROWS_PER_PAGE_DROPDOWN.scrollIntoViewIfNeeded();
		return ROWS_PER_PAGE_DROPDOWN.isVisible();
	}

	public static List<String> verifyRowsPerPageDropdownOptions(Page page) {
		Locator ROWS_PER_PAGE_DROPDOWN = page.locator(ROWS_PER_PAGE_DROPDOWN_XPATH);
		ROWS_PER_PAGE_DROPDOWN.scrollIntoViewIfNeeded();
		ROWS_PER_PAGE_DROPDOWN.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		ROWS_PER_PAGE_DROPDOWN.click();
		AICorePageUtils.waitFor(page.locator(ROWS_PER_PAGE_DROPDOWN_OPTIONS_LIST_XPATH).first());
		List<String> actualOptions = page.locator(ROWS_PER_PAGE_DROPDOWN_OPTIONS_LIST_XPATH).allTextContents();
		return actualOptions;
	}

	public static void clickOnEditSMSSButton(Page page) {
		page.click(EDIT_SMSS_BUTTON_XPATH);
	}

	public static void clickOnUpdateSMSSButton(Page page) {
		page.click(UPDATE_SMSS_BUTTON_XPATH);
	}

	public static void editSMSSFieldValues(Page page, String fieldName, String newValue) {
		String locator = SMSS_PROPERTIES_FIELDS_COMMON_XPATH.replace("{fieldName}", fieldName);
		String fullText = page.textContent(locator);
		String fieldValue = CommonUtils.splitTrimValue(fullText, fieldName);

		if (fieldValue != null) {
			page.click(locator);
			page.press(locator, "End");
			// Platform-specific: Use Alt (Option on macOS) instead of Control for word
			// selection
			String os = System.getProperty("os.name").toLowerCase();
			if (os.contains("mac")) {
				page.locator(locator).press("Shift+Alt+ArrowLeft");
			} else {
				page.locator(locator).press("Shift+Control+ArrowLeft");
			}
			page.keyboard().press("Backspace");
			page.keyboard().type(newValue);
		}
	}

	public static void pageReload(Page page) {
		page.reload();
	}

	public static void clickOnOptionsGroupTab(Page page, String groupName) {
		page.locator(MODEL_GROUP_TAB_XPATH.replace("{groupTabName}", groupName)).isVisible();
		page.locator(MODEL_GROUP_TAB_XPATH.replace("{groupTabName}", groupName)).click();
	}

	public static boolean verifyModelOptionIsVisible(Page page, String modelOption) {
		PlaywrightAssertions.assertThat(page.locator(MODELS_OPTIONS_XPATH.replace("{modelOptionName}", modelOption)))
				.isVisible();
		return true;
	}

	public static void clickOnSearchBox(Page page, String string) {
		page.getByTestId(SEARCH_BOX_DATATESTID).isVisible();
		page.getByTestId(SEARCH_BOX_DATATESTID).click();
		page.getByTestId(SEARCH_BOX_DATATESTID).fill(string);
	}

	public static void clickOnAccessControl(Page page) {
		page.click(SETTINGS_TAB_XPATH);
	}

	public static void clickOnAddMembersButton(Page page) {
		logger.info("Starting: clickOnAddMembersButton ");
		Locator locator = page.locator(ADD_MEMBERS_BUTTON_XPATH).first();
		locator.waitFor();
		locator.scrollIntoViewIfNeeded();
		locator.click();
		logger.info("Completed: clickOnAddMembersButton ");
	}

	public static void addMember(Page page, String role) {
		page.locator(SEARCH_USER_XPATH).click();
		String username = ConfigUtils.getValue(role.toUpperCase() + "_USERNAME").split("@")[0];
		page.fill(ADD_MEMBER_XPATH, username);
		page.getByText(Pattern.compile("id:\\s*" + username)).first().click();
		Locator roleDropdown = page.locator(ROLE_SELECT_DROPDOWN_XPATH).first();
		AICorePageUtils.waitFor(roleDropdown);
		roleDropdown.click();
		Locator roleOption = page.getByRole(AriaRole.MENUITEMCHECKBOX,
				new Page.GetByRoleOptions().setName(memberRoleLabel(role)).setExact(true));
		AICorePageUtils.waitFor(roleOption);
		roleOption.click();
		Locator addButton = page.locator(ADD_MEMBERS_DIALOG_XPATH).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(ADD_BUTTON_NAME));
		AICorePageUtils.waitFor(addButton);
		addButton.click();
		addButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
	}

	/** What the members list and add dialog call a role (author/owner, editor, read/viewer) */
	private static String memberRoleLabel(String role) {
		switch (role.toLowerCase()) {
		case "author":
		case "owner":
			return "Author";
		case "editor":
			return "Editor";
		case "read":
		case "viewer":
			return "Read-Only";
		default:
			return role;
		}
	}

	public static boolean isDeleteSuccessful(Page page) {
		PlaywrightAssertions.assertThat(page.locator(DELETE_SUCCESS_TOAST_XPATH).first()).isVisible();
		return true;
	}

	public static boolean isPermissionErrorDisplayed(Page page) {
		return page.isVisible(DELETE_PERMISSION_ERROR_TOAST_XPATH);
	}

	public static boolean isAddMemberButtonVisible(Page page) {
		Locator addMembers = page.locator(ADD_MEMBERS_BUTTON_XPATH).first();
		try {
			AICorePageUtils.waitFor(addMembers);
		} catch (com.microsoft.playwright.TimeoutError e) {
			return false;
		}
		return addMembers.isVisible();
	}
	
	public static void deleteAddedMember(Page page, String role) {
	    logger.info("Starting: deleteAddedMember for role: {}", role);
	    String displayRole = memberRoleLabel(role);
	    Locator searchInput = page.locator("input[placeholder='Search']").first();
	    if (searchInput.isVisible() && !searchInput.inputValue().isEmpty()) {
	        // clearing the search re-reads the members list after a debounce: wait for that unfiltered request
	        try {
	            page.waitForResponse(response -> isMembersListResponse(response)
	                    && getMembersSearchTerm(response.url()) == null, new Page.WaitForResponseOptions()
	                    .setTimeout(MEMBERS_SEARCH_RESPONSE_TIMEOUT_MS), () -> searchInput.fill(""));
	        } catch (TimeoutError e) {
	            // not the members search box; the delete icon wait below still waits for the row
	        }
	    }
	    Locator row = page.locator("tr")
	            .filter(new Locator.FilterOptions().setHas(
	                    page.locator("button").filter(new Locator.FilterOptions().setHasText(displayRole))
	            ))
	            .filter(new Locator.FilterOptions().setHasNotText("Author"))
	            .first();
	    Locator deleteIcon = row.locator("button:has(svg[class*='lucide-trash'])").first();

	    deleteIcon.waitFor(new Locator.WaitForOptions()
	            .setState(WaitForSelectorState.VISIBLE)
	            .setTimeout(15000));
	    deleteIcon.scrollIntoViewIfNeeded();
	    deleteIcon.hover();
	    deleteIcon.click();
	    Locator confirmDelete = page.locator("div[role='dialog']")
	            .locator("button:has-text('Delete')")
	            .first();
	    confirmDelete.waitFor(new Locator.WaitForOptions()
	            .setState(WaitForSelectorState.VISIBLE)
	            .setTimeout(10000));
	    confirmDelete.click();
	    // the dialog closes once the member has been removed
	    confirmDelete.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
	    logger.info("Completed: deleteAddedMember for role: {}", role);
	}

	



	public static void clickOnUsageTab(Page page) {
		page.click(USAGE_TAB_XPATH);
	}

	public static String copyModelID(Page page) {
		ModelPageUtils.clickCopyModelId(page);
		String modelId = null;
		String clipboardText = AICorePageUtils.readStringFromClipboard(page);
		if (clipboardText != null) {
			modelId = clipboardText.trim();
		} else {
			// get current url of the page
			String currentUrl = page.url();
			// Extract the substring after the last slash this will also give us the model
			// id
			int lastSlashIndex = currentUrl.lastIndexOf('/');
			modelId = currentUrl.substring(lastSlashIndex + 1);
		}
		return modelId;
	}

	public static String getFullSectionCodeByHeading(Page page, String headingText) {
		return ViewUsagePageUtils.getSectionCode(page, headingText);
	}


	public static void clickOnDiscoverableModelsButton(Page page) {
		Locator discoverableTab = page.getByTestId(DISCOVERABLE_MODELS_BUTTON_DATA_TESTID);
		AICorePageUtils.waitFor(discoverableTab);
		discoverableTab.click();
		PlaywrightAssertions.assertThat(discoverableTab).hasAttribute("data-state", "active");
	}

	public static void clickOnMakeCatalogPublicButton(Page page, String catalogName) {
		// the switch is titled after what it does; wait until it has loaded the private state, since
		// clicking it before then would toggle the wrong way
		Locator makePublicSwitch = page.locator(PUBLIC_PRIVATE_SWITCH_CSS
				.replace("{catalogName}", catalogName).replace("{action}", "public"));
		AICorePageUtils.waitFor(makePublicSwitch);
		makePublicSwitch.click();
		AICorePageUtils.waitFor(page.locator(PUBLIC_PRIVATE_SWITCH_CSS
				.replace("{catalogName}", catalogName).replace("{action}", "private")));
	}

	public static String getPendingRequestCountText(Page page) {
		Locator pendingRequestText = page.getByTestId(PENDING_REQUESTS_COUNT_DATA_DATATESTID);
		AICorePageUtils.waitFor(pendingRequestText);
		// the count shows before the pending requests load; read it once it stops changing
		String previous = null;
		String current = pendingRequestText.textContent().trim();
		for (int attempt = 0; attempt < 10 && !current.equals(previous); attempt++) {
			// kept: poll interval of this stability check; no element marks the requests as loaded while the table is collapsed
			page.waitForTimeout(1000);
			previous = current;
			current = pendingRequestText.textContent().trim();
		}
		return current;
	}

	public static void clickOnPendingRequestsExpandButton(Page page) {
		page.getByTestId(PENDING_REQUESTS_EXPAND_BUTTON_DATATESTID).click();
	}

	public static void performActionOnPendingRequest(Page page, String action) {
		String actionNameForTestID = "";
		switch (action.toLowerCase()) {
		case "approve":
			actionNameForTestID = "approve";
			break;
		case "reject":
			actionNameForTestID = "deny";
			break;
		default:
			throw new IllegalArgumentException("Invalid action: " + action + ". Expected 'approve' or 'reject'.");
		}
		Locator actionButton = page
				.getByTestId(PENDING_REQUESTS_ACTION_BUTTON_DATATESTID.replace("{action}", actionNameForTestID));
		actionButton.scrollIntoViewIfNeeded();
		actionButton.click();
	}

	public static boolean isUserDisplayedInListAfterRequestAction(Page page, String role, String permissionGranted) {
		String username = ConfigUtils.getValue(role.toUpperCase() + "_USERNAME").split("@")[0];
		Locator searchBox = page.locator(SEARCH_MEMBER_XPATH);
		AICorePageUtils.waitFor(searchBox);
		if (!username.equals(searchBox.inputValue())) {
			// the list is filtered on the server after a debounce: wait for the members request with this search
			page.waitForResponse(response -> isMembersListResponse(response)
					&& username.equals(getMembersSearchTerm(response.url())), () -> searchBox.fill(username));
		}
		Locator userRow = page.locator(USER_NAME_IN_MEMBER_LIST_XPATH.replace("{username}", username));
		// the filtered list renders the user's row, or "No members found" when nothing matches; other
		// matching members only show neither, so the wait is bounded
		try {
			userRow.or(page.locator(MEMBERS_EMPTY_ROW_XPATH)).first().waitFor(new Locator.WaitForOptions()
					.setState(WaitForSelectorState.VISIBLE).setTimeout(MEMBERS_LIST_SETTLE_TIMEOUT_MS));
		} catch (TimeoutError e) {
			// other members only: the user is not listed
		}
		if (userRow.isVisible()) {
			permissionGranted = memberRoleLabel(permissionGranted);
			return page.locator(
					USER_ROLE_IN_MEMBER_LIST_XPATH.replace("{username}", username).replace("{role}", permissionGranted))
					.isVisible();
		} else {
			return false;
		}
	}

	/** Members table list request (getEngineUsers / getProjectUsers, admin or not) */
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

	public static void changeRequestedAccessRole(Page page, String newRole) {
		if (newRole.equalsIgnoreCase("read")) {
			newRole = "read-only";
		}
		Locator roleRadioButton = page
				.getByTestId(REQUESTED_ACCESS_ROLE_RADIO_BUTTON_DATATESTID.replace("{role}", newRole));
		AICorePageUtils.waitFor(roleRadioButton);
		roleRadioButton.scrollIntoViewIfNeeded();
		roleRadioButton.click();
	}

}
