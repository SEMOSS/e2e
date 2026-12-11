package aicore.utils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.base.CommonSelectors;

/**
 * Settings > Member Settings (components/settings/member-list.tsx, user-add-overlay.tsx,
 * member-profile-form.tsx) and Settings > Configuration (configurations-page.tsx).
 *
 * Member Settings is a searchable member list (left) and the selected member's Profile/Apps/Engines/Insights
 * panel (right). Members are added with the list's "Add" button (Add Member dialog), edited in the Profile
 * tab and deleted one at a time with the trash button on their row.
 */
public class UserManagementPageUtils {

	// member list
	private static final String ADD_MEMBER_BUTTON_NAME = "Add";
	private static final String SEARCH_USERS_PLACEHOLDER = "Search users";
	/** Trash button on every member row, labelled "Delete {name}" */
	private static final String MEMBER_DELETE_BUTTON_CSS = "button[aria-label^='Delete ']";
	/** Member row; replace {userName} with the member's name or id */
	private static final String MEMBER_ROW_XPATH = "//button[@type='button'][.//*[normalize-space(text())='{userName}']][.//button[starts-with(@aria-label,'Delete ')]]";
	private static final String DELETE_CONFIRM_BUTTON_NAME = "Delete";
	/** Badge next to "Members": "N members", or "X of N" while searching */
	private static final String MEMBER_COUNT_XPATH = "//span[text()='Members']/following-sibling::span[@data-slot='badge']";
	/** Member name in the list; replace {userName} */
	private static final String MEMBER_NAME_XPATH = "//button[.//button[starts-with(@aria-label,'Delete ')]]//*[normalize-space(text())='{userName}']";

	// add / edit member dialog (labels: Type, User Id *, Username, Password, Name *, Email, Phone Number, Extension)
	private static final String DIALOG_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH;
	/** "Type *" when adding a member (required), "Type" (disabled) when editing one */
	private static final String ADD_MEMBER_TYPE_XPATH = "//label[normalize-space()='Type *' or normalize-space()='Type']/parent::div//button";
	private static final String ADD_MEMBER_USERID_XPATH = "//label[normalize-space()='User Id *']/parent::div//input[@data-slot='input']";
	private static final String ADD_MEMBER_NAME_XPATH = "//label[text()='Name *']/parent::div//input";
	private static final String ADD_MEMBER_EMAIL_XPATH = "//label[text()='Email']/parent::div/input";
	private static final String ADD_MEMBER_PHONE_NUMBER_XPATH = "//label[text()='Phone Number']/parent::div/input";
	private static final String ADD_MEMBER_EXTENSION_XPATH = "//label[text()='Extension']/parent::div/input";
	private static final String ADD_MEMBER_PASSWORD_XPATH = "//input[@type='password']";
	private static final String SAVE_BUTTON_NAME = "Save";

	// usage limit editor (Add/Edit Member dialog and the member's Profile tab)
	private static final String USAGE_LIMIT_RULES_MODE_NAME = "Rules";
	private static final String RULE_AMOUNT_LABEL = "Amount of rule 1";
	private static final String RULE_METRIC_LABEL = "What rule 1 counts";
	private static final String RULE_WINDOW_LABEL = "How often rule 1 starts again";

	// configuration page
	private static final String CONFIGERATION_KEY_VALUE_XPATH = "//input[@value='access_keys_allowed']/../../div//label[text()='Value']/following-sibling::input";
	private static final String CONFIGURATION_SAVE_BUTTON_DATA_TESTID = "configurationPage-save-btn";
	private static final String CONFIGURATION_AUTH_BUTTON_DATA_TESTID = "configurationPage-auth-{auth}-btn";
	private static final String ADFS_TOAST_MESSAGE_XPATH = "//span[text()='{message}']";

	public static final String TOASTER_ALERT_MESSAGE_TEXT = "notification-success-alert";
	private static final String TOAST_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;

	private static Locator getButton(Page page, String name) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name).setExact(true));
	}

	private static Locator getDialog(Page page) {
		return page.locator(DIALOG_XPATH);
	}

	public static void checkAddMemberButton(Page page) {
		AICorePageUtils.waitFor(getButton(page, ADD_MEMBER_BUTTON_NAME));
	}

	public static void checkAddUserButton(Page page) {
		checkAddMemberButton(page);
	}

	public static void clickAddUserButton(Page page) {
		Locator addButton = getButton(page, ADD_MEMBER_BUTTON_NAME);
		AICorePageUtils.waitFor(addButton);
		addButton.click();
		AICorePageUtils.waitFor(getDialog(page));
	}

	public static void clickTypeDropdown(Page page) {
		Locator type = getDialog(page).locator(ADD_MEMBER_TYPE_XPATH);
		AICorePageUtils.waitFor(type);
		type.click();
	}

	public static void clickNativeDropdownValue(Page page) {
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("NATIVE"));
		AICorePageUtils.waitFor(option);
		option.click();
	}

	private static void fillDialogField(Page page, String xpath, String value) {
		Locator field = getDialog(page).locator(xpath);
		AICorePageUtils.waitFor(field);
		field.fill(value);
	}

	public static void fillUserId(Page page, String UserId) {
		fillDialogField(page, ADD_MEMBER_USERID_XPATH, UserId);
	}

	public static void fillName(Page page, String Name) {
		fillDialogField(page, ADD_MEMBER_NAME_XPATH, Name);
	}

	public static void fillEmail(Page page, String Email) {
		fillDialogField(page, ADD_MEMBER_EMAIL_XPATH, Email);
	}

	public static void fillPhoneNumber(Page page, String Number) {
		fillDialogField(page, ADD_MEMBER_PHONE_NUMBER_XPATH, Number);
	}

	public static void fillExtension(Page page, String Extension) {
		fillDialogField(page, ADD_MEMBER_EXTENSION_XPATH, Extension);
	}

	public static void fillPassword(Page page, String password) {
		fillDialogField(page, ADD_MEMBER_PASSWORD_XPATH, password);
	}

	/**
	 * Clicks "Save": the Add/Edit Member dialog's when it is open (and waits for it to close), otherwise the
	 * selected member's Profile tab Save.
	 */
	public static void clickSaveButton(Page page) {
		Locator dialog = getDialog(page);
		if (dialog.isVisible()) {
			Locator saveButton = dialog.getByRole(AriaRole.BUTTON,
					new Locator.GetByRoleOptions().setName(SAVE_BUTTON_NAME).setExact(true));
			assertThat(saveButton).isEnabled();
			saveButton.click();
			dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
		} else {
			Locator saveButton = getButton(page, SAVE_BUTTON_NAME);
			assertThat(saveButton).isEnabled();
			saveButton.click();
		}
	}

	public static String userCreationToastMessage(Page page) {
		Locator toasterMessage = page.locator(TOAST_XPATH).last();
		AICorePageUtils.waitFor(toasterMessage);
		return toasterMessage.textContent().trim();
	}

	public static void closeToastMessage(Page page) {
		page.keyboard().press("Escape");
	}

	/** Selects the member in the list, which opens their Profile tab on the right */
	public static void clickOnEditUser(Page page, String userName) {
		Locator row = page.locator(MEMBER_ROW_XPATH.replace("{userName}", userName));
		AICorePageUtils.waitFor(row);
		row.click();
	}

	/** Usage Limit: switches the limit to "Rules", which starts with one empty rule */
	public static void clickModelUserDropdown(Page page) {
		Locator rulesMode = page.getByRole(AriaRole.RADIO,
				new Page.GetByRoleOptions().setName(USAGE_LIMIT_RULES_MODE_NAME).setExact(true));
		AICorePageUtils.waitFor(rulesMode);
		rulesMode.click();
		AICorePageUtils.waitFor(page.getByRole(AriaRole.TEXTBOX,
				new Page.GetByRoleOptions().setName(RULE_AMOUNT_LABEL).setExact(true)));
	}

	private static void selectOption(Page page, String comboboxLabel, String optionName) {
		Locator combobox = page.getByRole(AriaRole.COMBOBOX,
				new Page.GetByRoleOptions().setName(comboboxLabel).setExact(true));
		AICorePageUtils.waitFor(combobox);
		combobox.click();
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionName));
		AICorePageUtils.waitFor(option);
		option.click();
	}

	/** What the first rule counts, e.g. "Tokens" */
	public static void selectTokenValueDropdown(Page page, String dropdownOption) {
		selectOption(page, RULE_METRIC_LABEL, dropdownOption);
	}

	/** Amount of the first rule */
	public static void fillMaxTokensValue(Page page, String value) {
		Locator amount = page.getByRole(AriaRole.TEXTBOX,
				new Page.GetByRoleOptions().setName(RULE_AMOUNT_LABEL).setExact(true));
		AICorePageUtils.waitFor(amount);
		amount.fill(value);
	}

	/** Opening the window dropdown is part of {@link #selectWeeklyValueDropdown} */
	public static void clickFrequencyDropdown(Page page) {
		AICorePageUtils.waitFor(page.getByRole(AriaRole.COMBOBOX,
				new Page.GetByRoleOptions().setName(RULE_WINDOW_LABEL).setExact(true)));
	}

	/** How often the first rule starts again, e.g. "Per Week" */
	public static void selectWeeklyValueDropdown(Page page, String dropdownValue) {
		selectOption(page, RULE_WINDOW_LABEL, dropdownValue);
	}

	/**
	 * Reloads the page, selects the member again and returns the saved amount of their first usage limit
	 * rule
	 */
	public static String getModelLimitValue(Page page, String userName, String searchText) {
		page.reload();
		checkSearchButton(page);
		searchUser(page, searchText);
		clickOnEditUser(page, userName);
		Locator amount = page.getByRole(AriaRole.TEXTBOX,
				new Page.GetByRoleOptions().setName(RULE_AMOUNT_LABEL).setExact(true));
		AICorePageUtils.waitFor(amount);
		return amount.inputValue();
	}

	public static void checkSearchButton(Page page) {
		Locator search = page.getByPlaceholder(SEARCH_USERS_PLACEHOLDER);
		AICorePageUtils.waitFor(search);
		search.click();
	}

	/** Filters the member list */
	public static void searchUser(Page page, String searchText) {
		Locator search = page.getByPlaceholder(SEARCH_USERS_PLACEHOLDER);
		AICorePageUtils.waitFor(search);
		if (searchText.equals(search.inputValue())) {
			// unchanged search text: the list is already filtered and no new request is sent
			return;
		}
		// the list is filtered on the server after a debounce: wait for the getAllUsers call with this filter
		page.waitForResponse(response -> response.url().contains("/user/getAllUsers")
				&& isFilterWord(response.url(), searchText), () -> search.fill(searchText));
	}

	/**
	 * Whether a getAllUsers request url filters on this text. The client currently puts the term in the url as is
	 * (the browser sends a space as %20 and leaves '+' alone); a form-encoded term would send a space as '+', so
	 * either reading counts
	 */
	private static boolean isFilterWord(String url, String searchText) {
		int start = url.indexOf("filterWord=");
		if (start < 0) {
			return false;
		}
		start += "filterWord=".length();
		int end = url.indexOf('&', start);
		String value = end < 0 ? url.substring(start) : url.substring(start, end);
		try {
			return searchText.equals(URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8))
					|| searchText.equals(URLDecoder.decode(value, StandardCharsets.UTF_8));
		} catch (IllegalArgumentException e) {
			// a raw '%' in the term is not valid url encoding
			return searchText.equals(value);
		}
	}

	/** Member count next to "Members" (the filtered count while searching) */
	public static int getMemberCount(Page page) {
		Locator count = page.locator(MEMBER_COUNT_XPATH);
		AICorePageUtils.waitFor(count);
		// let a pending refresh (after an add, delete or search) settle
		page.waitForLoadState(LoadState.NETWORKIDLE);
		return Integer.parseInt(count.textContent().trim().split(" ")[0]);
	}

	/** Name of a listed member */
	public static String getListedMemberName(Page page, String userName) {
		Locator name = page.locator(MEMBER_NAME_XPATH.replace("{userName}", userName));
		AICorePageUtils.waitFor(name);
		return name.textContent().trim();
	}

	/** Member rows currently listed (after search) */
	public static Locator getListedMemberDeleteButtons(Page page) {
		return page.locator(MEMBER_DELETE_BUTTON_CSS);
	}

	/** Deletes the first listed member with its trash button and confirms */
	public static void deleteFirstListedMember(Page page) {
		Locator deleteButtons = getListedMemberDeleteButtons(page);
		AICorePageUtils.waitFor(deleteButtons.first());
		int before = deleteButtons.count();
		deleteButtons.first().click();
		Locator confirm = getDialog(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(DELETE_CONFIRM_BUTTON_NAME).setExact(true));
		AICorePageUtils.waitFor(confirm);
		confirm.click();
		getDialog(page).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
		assertThat(deleteButtons).hasCount(before - 1);
	}

	public static void clickOnAccessKeyValue(Page page) {
		Locator value = page.locator(CONFIGERATION_KEY_VALUE_XPATH);
		AICorePageUtils.waitFor(value);
		value.click();
	}

	public static void updateAccessKeyValue(Page page, String newValue) {
		Locator valueInput = page.locator(CONFIGERATION_KEY_VALUE_XPATH);
		valueInput.fill("");
		valueInput.fill(newValue);
	}

	public static void clickSaveButtonOFAdfs(Page page) {
		clickConfigurationSaveButton(page);
	}

	public static void clickConfigurationSaveButton(Page page) {
		page.getByTestId(CONFIGURATION_SAVE_BUTTON_DATA_TESTID).click();
	}

	public static String getToastMessage(Page page, String expectedMessage) {
		Locator toast = page.locator(ADFS_TOAST_MESSAGE_XPATH.replace("{message}", expectedMessage));
		AICorePageUtils.waitFor(toast);
		return toast.textContent().trim();
	}

	public static void waitForToastMessageToDisappear(Page page, String expectedMessage) {
		page.getByRole(AriaRole.ALERT).filter(new Locator.FilterOptions().setHasText(expectedMessage))
				.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
	}

	public static void clickOnAuthenticationDropdown(Page page) {
		page.getByTestId("KeyboardArrowDownIcon").click();
	}

	/** Configuration page: opens an authentication provider's properties, e.g. "Native" */
	public static void searchAndSelectOption(Page page, String optionText) {
		Locator resultButton = page.getByTestId(CONFIGURATION_AUTH_BUTTON_DATA_TESTID.replace("{auth}",
				CommonSelectors.formatToDataTestId(optionText.toLowerCase())));
		AICorePageUtils.waitFor(resultButton);
		resultButton.click();
	}
}
