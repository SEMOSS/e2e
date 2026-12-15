package aicore.utils.settings;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Locale;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.framework.UrlUtils;
import aicore.pages.base.CommonSelectors;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AICorePageUtils;

/*
 * The members table of a catalog item (engine or app): its page's Access Control tab, shown to its
 * editors and owners (admins administer every item from Settings > Resource Governance instead; the
 * per-type "<catalog> Settings" pages are gone). The table is the shared members table: each row
 * shows the member's permission (Author / Editor / Read-Only) on a dropdown button, the permission
 * date, and "Edit <name>" / "Delete <name>" buttons.
 */
public class SettingsPermissionsPageUtils {
	/** Tabs of a catalog item's page: engines use engineLayout-{tab}-tab, apps appDetail-{tab}-tab */
	private static final String ENGINE_TAB_TEST_ID = "engineLayout-{tab}-tab";
	private static final String APP_TAB_TEST_ID = "appDetail-{tab}-tab";
	private static final String ACCESS_CONTROL_TAB = "Access Control";
	/** A tab every member (read-only included) gets, shown once the user's permission has loaded */
	private static final String ACTIVITY_LOG_TAB = "Activity Log";
	private static final String APP_CATALOG_TYPE = "App";
	private static final double SEARCH_SETTLE_TIMEOUT_MS = 5000;
	private static final int SEARCH_ATTEMPTS = 3;
	/**
	 * The members table, told apart by its Login Type column from the other tables of the Access Control tab (e.g.
	 * the Teams table, whose empty state is a row too)
	 */
	private static final String MEMBERS_TABLE_XPATH = "//table[thead//th[normalize-space()='Login Type']]";
	private static final String MEMBER_ROWS_XPATH = MEMBERS_TABLE_XPATH + "/tbody/tr[@data-slot='table-row']";
	/** Members table row whose permission is {role} (Author, Editor, Read-Only) */
	private static final String MEMBER_ROW_XPATH = MEMBER_ROWS_XPATH + "[./td//*[self::button or self::span][normalize-space()='{role}']]";
	private static final String MEMBER_EDIT_BUTTON_XPATH = MEMBER_ROW_XPATH + "//button[starts-with(@aria-label,'Edit ')]";
	private static final String MEMBER_DELETE_BUTTON_XPATH = MEMBER_ROW_XPATH + "//button[starts-with(@aria-label,'Delete ')]";
	private static final String MEMBER_PERMISSION_DATE_XPATH = MEMBER_ROW_XPATH
			+ "/td[count(ancestor::table[1]/thead//th[normalize-space()='Permission Date']/preceding-sibling::th) + 1]";
	private static final String EDIT_MEMBER_DIALOG_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH + "[.//*[normalize-space()='Edit Member']]";
	private static final String DELETE_MEMBER_DIALOG_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH + "[.//*[starts-with(normalize-space(),'Delete ')]]";

	/**
	 * Opens a catalog item's page, e.g. #/model/{id} or #/app/{id}, and waits until its tabs reflect the
	 * logged-in user's permission
	 *
	 * @param catalogType "App" or an engine type: Model, Database, Function, Storage, Vector, Guardrail
	 */
	public static void openCatalogPage(Page page, String catalogType, String catalogId) {
		String url = UrlUtils.getUrl("#/" + catalogType.toLowerCase(Locale.ROOT) + "/" + catalogId);
		boolean alreadyInApp = page.url().contains("#/");
		page.navigate(url);
		if (alreadyInApp) {
			// only the hash changed, and the page can keep showing what it showed before: load it fresh
			page.reload();
		}
		AICorePageUtils.waitFor(catalogTab(page, catalogType, ACTIVITY_LOG_TAB));
	}

	/** Opens the Access Control tab of the catalog item's page (editors and owners) and waits for its members */
	public static void openAccessControlTab(Page page, String catalogType) {
		Locator tab = catalogTab(page, catalogType, ACCESS_CONTROL_TAB);
		AICorePageUtils.waitFor(tab);
		tab.click();
		AICorePageUtils.waitFor(page.locator(SettingsModelPageUtils.SEARCH_MEMBER_XPATH).first());
	}

	/** Opens a catalog item's members: its page's Access Control tab */
	public static void openCatalogMembers(Page page, String catalogType, String catalogId) {
		openCatalogPage(page, catalogType, catalogId);
		openAccessControlTab(page, catalogType);
	}

	/**
	 * Whether the catalog item's page (open, see {@link #openCatalogPage}) offers the Access Control tab, which
	 * read-only members do not get
	 */
	public static boolean isAccessControlTabVisible(Page page, String catalogType) {
		return catalogTab(page, catalogType, ACCESS_CONTROL_TAB).isVisible();
	}

	private static Locator catalogTab(Page page, String catalogType, String tabName) {
		String testId = APP_CATALOG_TYPE.equalsIgnoreCase(catalogType) ? APP_TAB_TEST_ID : ENGINE_TAB_TEST_ID;
		return page.getByTestId(testId.replace("{tab}", tabName));
	}

	public static String getUserNameFromConfig(Page page, String userType) {
		String userName = "";
		switch (userType.toLowerCase()) {
		case "author":
			userName = ConfigUtils.getValue(AICoreTestConstants.AUTHOR_USERNAME);
			break;
		case "editor":
			userName = ConfigUtils.getValue(AICoreTestConstants.EDITOR_USERNAME);
			break;
		case "read":
		case "read-only":
			userName = ConfigUtils.getValue(AICoreTestConstants.READ_USERNAME);
			break;
		default:
			throw new IllegalArgumentException("Unknown user type: " + userType);
		}
		return userName;
	}

	/** Whether the (searched) member list shows a member with the given permission */
	public static boolean validateUserPermissions(Page page, String expectedRole) {
		Locator row = memberRow(page, expectedRole);
		assertThat(row).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(timeout()));
		return true;
	}

	/** Filters the members table to the test user of the given type (author, editor, read) */
	public static void searchUserInUserSearchbar(Page page, String userType) {
		String userName = getUserNameFromConfig(page, userType).split("@")[0];
		Locator searchBox = page.locator(SettingsModelPageUtils.SEARCH_MEMBER_XPATH);
		AICorePageUtils.waitFor(searchBox);
		// the table clears the search box when its members finish loading, so wait for them first
		AICorePageUtils.waitFor(page.locator(MEMBER_ROWS_XPATH).first());
		Locator otherMember = page.locator(MEMBER_ROWS_XPATH).filter(new Locator.FilterOptions().setHasNotText(userName)).first();
		for (int attempt = 1;; attempt++) {
			if (!userName.equals(searchBox.inputValue())) {
				searchBox.fill(userName);
			}
			// the search is debounced: wait until every other member is filtered out
			try {
				otherMember.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED)
						.setTimeout(SEARCH_SETTLE_TIMEOUT_MS));
				break;
			} catch (TimeoutError e) {
				if (attempt == SEARCH_ATTEMPTS) {
					throw e;
				}
			}
		}
		AICorePageUtils.waitFor(page.locator(MEMBER_ROWS_XPATH).filter(new Locator.FilterOptions().setHasText(userName)).first());
	}

	/** Changes the permission of the member that has currentRole, in the Edit Member dialog */
	public static void changeUserRole(Page page, String currentRole, String newRole) {
		Locator editButton = page.locator(MEMBER_EDIT_BUTTON_XPATH.replace("{role}", currentRole)).first();
		AICorePageUtils.waitFor(editButton);
		editButton.click();
		Locator dialog = page.locator(EDIT_MEMBER_DIALOG_XPATH);
		AICorePageUtils.waitFor(dialog);
		dialog.getByRole(AriaRole.COMBOBOX).click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(newRole).setExact(true)).click();
		dialog.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Save").setExact(true)).click();
		dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
	}

	public static void deleteUserFromMembersList(Page page, String role) {
		Locator deleteButton = page.locator(MEMBER_DELETE_BUTTON_XPATH.replace("{role}", role)).first();
		AICorePageUtils.waitFor(deleteButton);
		deleteButton.click();
		Locator dialog = page.locator(DELETE_MEMBER_DIALOG_XPATH);
		AICorePageUtils.waitFor(dialog);
		dialog.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete").setExact(true)).click();
		dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
	}

	/** Whether the (searched) member list still shows a member with the given permission */
	public static boolean verifyUserIsExists(Page page, String role) {
		Locator row = memberRow(page, role);
		try {
			row.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
					.setTimeout(timeout()));
		} catch (TimeoutError e) {
			// still listed
		}
		return row.isVisible();
	}

	public static boolean isIconDisabled(Page page, String role, String iconType) {
		Locator iconLocator;
		if (iconType.equalsIgnoreCase("delete")) {
			iconLocator = page.locator(MEMBER_DELETE_BUTTON_XPATH.replace("{role}", role));
		} else if (iconType.equalsIgnoreCase("edit")) {
			iconLocator = page.locator(MEMBER_EDIT_BUTTON_XPATH.replace("{role}", role));
		} else {
			throw new IllegalArgumentException("Unknown icon type: " + iconType);
		}
		AICorePageUtils.waitFor(iconLocator.first());
		assertThat(iconLocator.first()).isDisabled();
		return true;
	}

	public static String getUserPermissionDate(Page page, String role) {
		Locator date = page.locator(MEMBER_PERMISSION_DATE_XPATH.replace("{role}", role)).first();
		AICorePageUtils.waitFor(date);
		return date.innerText().trim();
	}

	/**
	 * Whether the current user (currentRole) cannot use the Edit/Delete option on the member with
	 * the given role
	 */
	public static boolean isOptionDisabled(Page page, String currentRole, String option, String role) {
		if (option.equalsIgnoreCase("Edit") || option.equalsIgnoreCase("Delete")) {
			return isIconDisabled(page, role, option);
		}
		throw new IllegalArgumentException("Unknown option type: " + option);
	}

	private static double timeout() {
		return Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT));
	}

	private static Locator memberRow(Page page, String role) {
		return page.locator(MEMBER_ROW_XPATH.replace("{role}", role)).first();
	}
}
