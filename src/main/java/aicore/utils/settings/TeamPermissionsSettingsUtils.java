package aicore.utils.settings;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.utils.PageScoped;
import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;
import aicore.utils.TestResourceTrackerHelper;

/**
 * Settings > Team Permissions (admin-teams-page.tsx / features/team-*):
 * <ul>
 * <li>team list: search, "New Team" (team form dialog), row link to the team, row "Actions for {team}" menu
 * (Edit, Delete)</li>
 * <li>team page: Managers and Members cards (shared members table, "Add Members" dialog), and Projects and
 * Engines cards ("Add Projects"/"Add Engines" dialog with an Access Level)</li>
 * <li>a catalog item's Access Control page lists the teams with access in its Teams table</li>
 * </ul>
 */
public class TeamPermissionsSettingsUtils {

	private static final Logger logger = LogManager.getLogger(TeamPermissionsSettingsUtils.class);

	// team list
	private static final String NEW_TEAM_BUTTON_NAME = "New Team";
	private static final String SEARCH_TEAMS_PLACEHOLDER = "Search teams by name";
	private static final String TEAM_LINK_XPATH = "//table//a[normalize-space(text())='{teamName}']";
	private static final String TEAM_DESCRIPTION_XPATH = "//table//a/following-sibling::p[normalize-space(text())='{description}']";
	private static final String TEAM_ACTIONS_BUTTON_NAME = "Actions for {teamName}";
	private static final String DELETE_TEAM_MENU_ITEM_NAME = "Delete";
	private static final String DELETE_TEAM_CONFIRM_BUTTON_NAME = "Delete Team";

	// team form dialog
	private static final String DIALOG_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH;
	private static final String TEAM_TYPE_LABEL = "Members Come From";
	private static final String TEAM_NAME_LABEL = "Name";
	private static final String TEAM_DESCRIPTION_LABEL = "Description";
	private static final String CREATE_TEAM_BUTTON_NAME = "Create Team";
	/** Name of the team on its own page (last breadcrumb) */
	private static final String TEAM_PAGE_NAME_XPATH = "//*[@data-slot='breadcrumb-page']";

	// team members (shared members table)
	private static final String ADD_MEMBERS_BUTTON_NAME = "Add Members";
	private static final String MEMBERS_CARD_XPATH = "//div[@data-slot='card'][.//div[@data-slot='card-title' and normalize-space(text())='Members']]";
	private static final String ADD_MEMBERS_SEARCH_PLACEHOLDER = "Search by name or email...";
	private static final String ADD_MEMBERS_PERSON_XPATH = "//button[.//*[normalize-space(text())='{userName}']]";
	private static final String ADD_MEMBERS_SELECTED_ID_TEXT = "id: {id}";
	private static final String ADD_MEMBERS_SUBMIT_BUTTON_NAME = "^Add( \\(\\d+\\))?$";
	private static final String MEMBERS_SEARCH_LABEL = "Search";
	private static final String MEMBER_ROW_XPATH = "//tbody/tr[.//*[normalize-space(text())='{member}']]";
	private static final String DELETE_MEMBER_BUTTON_NAME = "Delete {member}";
	private static final String SELECT_ALL_MEMBERS_LABEL = "Select all";
	private static final String DELETE_SELECTED_BUTTON_NAME = "Delete Selected";
	private static final String DELETE_CONFIRM_BUTTON_NAME = "Delete";

	// team projects / engines
	private static final String ADD_RESOURCE_BUTTON_NAME = "Add {resources}";
	private static final String SEARCH_RESOURCES_LABEL = "Search {resources} by name";
	private static final String RESOURCE_OPTION_XPATH = "//label[.//span[normalize-space(.)='id: {id}']]";
	private static final String RESOURCE_OPTION_BY_NAME_XPATH = "//label[.//span[normalize-space(text())='{name}']]";
	private static final String ACCESS_LEVEL_LABEL = "Access Level";
	private static final String ACCESS_LEVEL_FOR_LABEL = "Access level for {name}";
	private static final String REMOVE_ACCESS_BUTTON_NAME = "Remove access to {name}";
	private static final String REMOVE_ACCESS_CONFIRM_BUTTON_NAME = "Remove";
	/** Body of the team's Projects/Engines tables; aria-busy while they load */
	private static final String RESOURCE_TABLE_BODY_LOADED_CSS = "tbody[aria-busy='false']";
	private static final String RESOURCE_TABLE_BODY_BUSY_CSS = "tbody[aria-busy='true']";

	// catalog Access Control > Teams table
	private static final String CATALOG_TEAM_ROW_XPATH = "//h4[normalize-space(text())='Teams']/ancestor::div[contains(@class,'rounded-xl')][1]//tbody/tr[td[normalize-space(text())='{teamName}']]";
	private static final DateTimeFormatter PERMISSION_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private static final String TOAST_MESSAGE_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;

	/** When the test gave the team access to an engine, compared with the catalog's permission date */
	/** When clickOnAddSelectedResourcesButton added the engine, per test page */
	private static final PageScoped<LocalDateTime> ENGINE_ADDED_AT = new PageScoped<>();

	private static double timeout() {
		return Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT));
	}

	private static Locator getDialog(Page page) {
		return page.locator(DIALOG_XPATH);
	}

	private static Locator getButton(Page page, String name) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name).setExact(true));
	}

	private static Locator getDialogButton(Page page, String name) {
		return getDialog(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(name).setExact(true));
	}

	private static void waitForDialogToClose(Page page) {
		getDialog(page).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
	}

	/** "Projects" for apps, "Engines" for engines */
	private static String toResources(String addCatalogName) {
		String name = addCatalogName.toLowerCase();
		return name.contains("app") || name.contains("project") ? "Projects" : "Engines";
	}

	// ------------------------------------------------------------ team list and team form

	public static void clickOnNewTeamButton(Page page) {
		Locator newTeam = getButton(page, NEW_TEAM_BUTTON_NAME);
		AICorePageUtils.waitFor(newTeam);
		newTeam.click();
		AICorePageUtils.waitFor(getDialog(page));
	}

	/** "Members Come From": "Custom" (defined in this platform) or a login provider */
	public static void selectTypeFromDropdown(Page page, String type) {
		Locator typeDropdown = getDialog(page).getByRole(AriaRole.COMBOBOX,
				new Locator.GetByRoleOptions().setName(TEAM_TYPE_LABEL));
		AICorePageUtils.waitFor(typeDropdown);
		typeDropdown.click();
		// the option's text starts with the type, e.g. "Custom (defined in this platform)"
		Locator option = page.getByRole(AriaRole.OPTION).filter(new Locator.FilterOptions().setHasText(type));
		AICorePageUtils.waitFor(option);
		option.click();
	}

	public static void fillTeamName(Page page, String value) {
		Locator name = getDialog(page).getByLabel(TEAM_NAME_LABEL, new Locator.GetByLabelOptions().setExact(true));
		AICorePageUtils.waitFor(name);
		name.fill(value);
	}

	public static void enterDescription(Page page, String description) {
		Locator descriptionField = getDialog(page).getByLabel(TEAM_DESCRIPTION_LABEL,
				new Locator.GetByLabelOptions().setExact(true));
		AICorePageUtils.waitFor(descriptionField);
		descriptionField.fill(description);
	}

	/** "Create Team": creates the team and opens its page */
	public static void clickOnCreateTeamButton(Page page) {
		Locator create = getDialogButton(page, CREATE_TEAM_BUTTON_NAME);
		AICorePageUtils.waitFor(create);
		create.click();
		waitForDialogToClose(page);
	}

	/** Filters the team list by name */
	public static void searchTeam(Page page, String teamName) {
		Locator search = page.getByPlaceholder(SEARCH_TEAMS_PLACEHOLDER);
		AICorePageUtils.waitFor(search);
		search.fill(teamName);
	}

	/** Name of the team in the (searched) team list */
	public static String verifyName(Page page, String name) {
		searchTeam(page, name);
		Locator actualName = page.locator(TEAM_LINK_XPATH.replace("{teamName}", name));
		AICorePageUtils.waitFor(actualName);
		return actualName.textContent().trim();
	}

	/** Description shown under the team's name in the team list */
	public static String validateDescription(Page page, String description) {
		Locator actualDescription = page.locator(TEAM_DESCRIPTION_XPATH.replace("{description}", description));
		AICorePageUtils.waitFor(actualDescription);
		return actualDescription.textContent().trim();
	}

	/** Opens the team's page from the team list */
	public static void userClickOnCreatedTeamName(Page page, String teamName, String timestamp) {
		String fullName = teamName + " " + timestamp;
		searchTeam(page, fullName);
		Locator teamNameLocator = page.locator(TEAM_LINK_XPATH.replace("{teamName}", fullName));
		AICorePageUtils.waitFor(teamNameLocator);
		teamNameLocator.click();
	}

	/** Name of the team whose page is open; remembered for the clean up */
	public static String fetchTeamName(Page page) {
		Locator teamName = page.locator(TEAM_PAGE_NAME_XPATH);
		AICorePageUtils.waitFor(teamName);
		String actualTeamName = teamName.textContent().trim();
		TestResourceTrackerHelper.getInstance().setTeamName(actualTeamName);
		return actualTeamName;
	}

	/** Deletes the team from the team list ("Actions for {team}" > Delete > Delete Team) */
	public static void deleteTeam(Page page, String teamName) {
		searchTeam(page, teamName);
		Locator actions = getButton(page, TEAM_ACTIONS_BUTTON_NAME.replace("{teamName}", teamName));
		AICorePageUtils.waitFor(actions);
		actions.click();
		Locator delete = page.getByRole(AriaRole.MENUITEM,
				new Page.GetByRoleOptions().setName(DELETE_TEAM_MENU_ITEM_NAME).setExact(true));
		AICorePageUtils.waitFor(delete);
		delete.click();
		Locator confirm = getDialogButton(page, DELETE_TEAM_CONFIRM_BUTTON_NAME);
		AICorePageUtils.waitFor(confirm);
		confirm.click();
		waitForDialogToClose(page);
		validateToastMessage(page, "Deleted " + teamName);
	}

	public static void validateToastMessage(Page page, String expectedMessage) {
		Locator toastMessage = page.locator(TOAST_MESSAGE_XPATH)
				.filter(new Locator.FilterOptions().setHasText(expectedMessage)).first();
		AICorePageUtils.waitFor(toastMessage);
		String actualMessage = toastMessage.textContent().trim();
		if (!actualMessage.equals(expectedMessage)) {
			throw new AssertionError("Expected toast message: " + expectedMessage + ", but got: " + actualMessage);
		}
	}

	// ------------------------------------------------------------ team members

	private static Locator getMembersCard(Page page) {
		return page.locator(MEMBERS_CARD_XPATH);
	}

	/** "Add Members" on the team's Members card; opens the Add Members dialog */
	public static void clickOnAddMembersButton(Page page) {
		Locator addMembers = getMembersCard(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(ADD_MEMBERS_BUTTON_NAME).setExact(true));
		AICorePageUtils.waitFor(addMembers);
		addMembers.click();
		AICorePageUtils.waitFor(getDialog(page));
	}

	/** Add Members dialog: searches the person and selects them */
	public static void selectMemberFromList(Page page, String userName) {
		Locator search = getDialog(page).getByPlaceholder(ADD_MEMBERS_SEARCH_PLACEHOLDER);
		AICorePageUtils.waitFor(search);
		search.fill(userName);
		Locator person = getDialog(page).locator(ADD_MEMBERS_PERSON_XPATH.replace("{userName}", userName)).first();
		AICorePageUtils.waitFor(person);
		person.click();
	}

	/** Add Members dialog: the selected person shows their id */
	public static void checkMemberCard(Page page, String userId) {
		Locator selected = getDialog(page).getByText(ADD_MEMBERS_SELECTED_ID_TEXT.replace("{id}", userId),
				new Locator.GetByTextOptions().setExact(true)).last();
		AICorePageUtils.waitFor(selected);
	}

	/** Add Members dialog: "Add (n)" */
	public static void clickOnAddSelectedMembersButton(Page page) {
		Locator add = getDialog(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(Pattern.compile(ADD_MEMBERS_SUBMIT_BUTTON_NAME)));
		assertThat(add).isEnabled();
		add.click();
		waitForDialogToClose(page);
	}

	private static Locator getMemberRow(Page page, String member) {
		return getMembersCard(page).locator(MEMBER_ROW_XPATH.replace("{member}", member));
	}

	/** True when the member (name or id) is listed in the team's Members card */
	public static boolean checkMemberInList(Page page, String member) {
		assertThat(getMemberRow(page, member)).isVisible();
		return true;
	}

	/** True once the member (name or id) is no longer listed in the team's Members card */
	public static boolean checkMemberNotInList(Page page, String member) {
		try {
			getMemberRow(page, member).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
					.setTimeout(timeout()));
		} catch (TimeoutError e) {
			// still listed
		}
		return !getMemberRow(page, member).isVisible();
	}

	/** Filters the team's Members card */
	public static void userSearchMemberName(Page page, String member) {
		Locator search = getMembersCard(page).getByRole(AriaRole.TEXTBOX,
				new Locator.GetByRoleOptions().setName(MEMBERS_SEARCH_LABEL).setExact(true));
		AICorePageUtils.waitFor(search);
		search.fill(member);
	}

	/** Trash button of a member (by name) in the team's Members card */
	public static void userClickOnDeleteIcon(Page page, String memberName) {
		Locator delete = getMembersCard(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(DELETE_MEMBER_BUTTON_NAME.replace("{member}", memberName))
						.setExact(true));
		AICorePageUtils.waitFor(delete);
		delete.click();
	}

	/** "Delete" in the delete member(s) dialog */
	public static void userClickOnDeleteConfirmButton(Page page) {
		Locator confirm = getDialogButton(page, DELETE_CONFIRM_BUTTON_NAME);
		AICorePageUtils.waitFor(confirm);
		confirm.click();
		waitForDialogToClose(page);
	}

	public static void userSelectAllMember(Page page) {
		Locator selectAll = getMembersCard(page).getByRole(AriaRole.CHECKBOX,
				new Locator.GetByRoleOptions().setName(SELECT_ALL_MEMBERS_LABEL).setExact(true));
		AICorePageUtils.waitFor(selectAll);
		selectAll.check();
	}

	public static void userClickOnDeleteSelected(Page page) {
		Locator deleteSelected = getMembersCard(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(DELETE_SELECTED_BUTTON_NAME).setExact(true));
		AICorePageUtils.waitFor(deleteSelected);
		deleteSelected.click();
	}

	// ------------------------------------------------------------ team projects / engines

	/** "Add Engines" or "Add Projects" on the team's page; opens the add dialog */
	public static void userClickOnAddEngineButton(Page page, String addCatalogName) {
		Locator add = getButton(page, ADD_RESOURCE_BUTTON_NAME.replace("{resources}", toResources(addCatalogName)))
				.first();
		AICorePageUtils.waitFor(add);
		add.click();
		AICorePageUtils.waitFor(getDialog(page));
	}

	private static void selectResource(Page page, String resources, String searchText, Locator option) {
		Locator search = getDialog(page).getByRole(AriaRole.TEXTBOX, new Locator.GetByRoleOptions()
				.setName(SEARCH_RESOURCES_LABEL.replace("{resources}", resources.toLowerCase())).setExact(true));
		AICorePageUtils.waitFor(search);
		search.fill(searchText);
		AICorePageUtils.waitFor(option);
		option.click();
	}

	/** Add Engines dialog: searches the engine by name and selects the one created by the test (by its id) */
	public static void userSelectEngineFromList(Page page, String catalogName, String timestamp, String selectCatalog,
			String catalogType) {
		String catalogId = TestResourceTrackerHelper.getInstance().getCatalogId(catalogType);
		Locator option = getDialog(page).locator(RESOURCE_OPTION_XPATH.replace("{id}", catalogId));
		selectResource(page, "Engines", catalogName, option);
	}

	/** Add Projects dialog: searches the app by name and selects it */
	public static void userSelectAppFromList(Page page, String catalogName, String selectCatalog) {
		Locator option = getDialog(page).locator(RESOURCE_OPTION_BY_NAME_XPATH.replace("{name}", catalogName));
		selectResource(page, "Projects", catalogName, option);
	}

	/** Add Projects dialog: searches the app by name and selects the one with the given id */
	public static void userSelectAppFromList(Page page, String catalogName, String appId, String selectCatalog) {
		Locator option = getDialog(page).locator(RESOURCE_OPTION_XPATH.replace("{id}", appId));
		selectResource(page, "Projects", catalogName, option);
	}

	/** Add Engines/Projects dialog: Access Level (Read-Only, Editor, Author) */
	public static void userSelectEngineAccessRole(Page page, String role) {
		Locator level = getDialog(page).getByRole(AriaRole.COMBOBOX,
				new Locator.GetByRoleOptions().setName(ACCESS_LEVEL_LABEL).setExact(true));
		AICorePageUtils.waitFor(level);
		level.click();
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(role).setExact(true));
		AICorePageUtils.waitFor(option);
		option.click();
	}

	/** Add Engines/Projects dialog: "Add (n)" */
	public static void clickOnAddSelectedResourcesButton(Page page) {
		Locator add = getDialog(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(Pattern.compile("^Add( \\d+)?$")));
		assertThat(add).isEnabled();
		// take the time from the server's clock (the response Date header), not this machine's, so clock skew
		// between the two can't fail isEngineAndCatalogTimeMatching
		Response response = page.waitForResponse(
				r -> "POST".equals(r.request().method()) && r.url().contains("/api/"), add::click);
		waitForDialogToClose(page);
		// the server reports permission dates in UTC
		ENGINE_ADDED_AT.set(page, serverTimeUtc(response));
	}

	/** The response's Date header (server clock) in UTC, or this machine's clock when there is none */
	private static LocalDateTime serverTimeUtc(Response response) {
		String date = response.headerValue("date");
		if (date != null) {
			try {
				return ZonedDateTime.parse(date, DateTimeFormatter.RFC_1123_DATE_TIME)
						.withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
			} catch (DateTimeParseException e) {
				logger.warn("Unparseable Date header '{}', using the local clock", date);
			}
		}
		return LocalDateTime.now(ZoneOffset.UTC);
	}

	/** True when the team's Projects/Engines card lists the item with the given access level */
	public static boolean userSeeAddedEngineInTheList(Page page, String catalogName, String role) {
		// the Projects/Engines tables are aria-busy while they (re)load: wait until they have loaded
		AICorePageUtils.waitFor(page.locator(RESOURCE_TABLE_BODY_LOADED_CSS).first());
		assertThat(page.locator(RESOURCE_TABLE_BODY_BUSY_CSS)).hasCount(0);
		Locator level = getButtonOrCombobox(page, ACCESS_LEVEL_FOR_LABEL.replace("{name}", catalogName));
		if (level.count() == 0) {
			return false;
		}
		return level.first().textContent().trim().equals(role);
	}

	private static Locator getButtonOrCombobox(Page page, String name) {
		Locator level = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName(name).setExact(true));
		try {
			level.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));
		} catch (Exception e) {
			// not listed
		}
		return level;
	}

	public static boolean userSeeAddedAppInTheList(Page page, String catalogName, String access) {
		Locator level = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions()
				.setName(ACCESS_LEVEL_FOR_LABEL.replace("{name}", catalogName)).setExact(true)).first();
		assertThat(level).hasText(access);
		return true;
	}

	/** Removes the team's access to the item ("Remove access to {name}" > Remove) */
	public static void deleteAddedRole(Page page, String catalogName, String role) {
		Locator remove = getButton(page, REMOVE_ACCESS_BUTTON_NAME.replace("{name}", catalogName));
		AICorePageUtils.waitFor(remove);
		remove.click();
		Locator confirm = getDialogButton(page, REMOVE_ACCESS_CONFIRM_BUTTON_NAME);
		AICorePageUtils.waitFor(confirm);
		confirm.click();
		waitForDialogToClose(page);
		assertThat(remove).hasCount(0);
	}

	/** Adds every listed person whose name starts with the prefix (Add Members dialog) */
	public static void addmultipleMembers(Page page, String namePrefix) {
		Locator search = getDialog(page).getByPlaceholder(ADD_MEMBERS_SEARCH_PLACEHOLDER);
		AICorePageUtils.waitFor(search);
		search.fill(namePrefix);
		AICorePageUtils.waitFor(getDialog(page).getByText(namePrefix).first());
		// read the names first and click each by name: clicking can reorder or shrink the list, so walking it by
		// position would skip people
		List<String> names = getDialog(page)
				.locator("//button//*[starts-with(normalize-space(text()),'" + namePrefix + "')]").allTextContents()
				.stream().map(String::trim).distinct().toList();
		for (String name : names) {
			getDialog(page).locator("//button[.//*[normalize-space(text())='" + name + "']]").first().click();
		}
	}

	/**
	 * Walks the Projects/Engines table pagination ("1-50 of 120", Next page / Previous page) forward and
	 * back; true when every page was visited both ways
	 */
	public static boolean verifyPagination(Page page) {
		Locator range = page.getByText(Pattern.compile("^\\d+-\\d+ of \\d+$")).first();
		AICorePageUtils.waitFor(range);
		Locator next = getButton(page, "Next page").first();
		Locator previous = getButton(page, "Previous page").first();
		int forward = 0;
		while (next.isEnabled()) {
			String before = range.textContent();
			next.click();
			assertThat(range).not().hasText(before);
			forward++;
		}
		int backward = 0;
		while (previous.isEnabled()) {
			String before = range.textContent();
			previous.click();
			assertThat(range).not().hasText(before);
			backward++;
		}
		return forward > 0 && forward == backward;
	}

	// ------------------------------------------------------------ catalog Access Control > Teams

	private static Locator getCatalogTeamRow(Page page, String teamName) {
		return page.locator(CATALOG_TEAM_ROW_XPATH.replace("{teamName}", teamName));
	}

	/** True when the catalog's Teams table lists the team with the access level */
	public static boolean checkTeamWithAccess(Page page, String teamName, String access) {
		Locator row = getCatalogTeamRow(page, teamName);
		AICorePageUtils.waitFor(row);
		Locator level = row.getByRole(AriaRole.COMBOBOX,
				new Locator.GetByRoleOptions().setName(ACCESS_LEVEL_FOR_LABEL.replace("{name}", teamName)));
		assertThat(level.count() > 0 ? level : row.locator("td").nth(2)).hasText(access);
		return true;
	}


	/**
	 * True when the team's Permission Date in the catalog's Teams table is within a minute of when the test
	 * gave the team access (the team's engine list no longer shows the date it was added)
	 */
	public static boolean isEngineAndCatalogTimeMatching(Page page, String teamName) {
		Locator row = getCatalogTeamRow(page, teamName);
		AICorePageUtils.waitFor(row);
		String catalogDateTime = row.locator("td").last().textContent().trim();
		Locator dateCell = row.locator("td").filter(
				new Locator.FilterOptions().setHasText(Pattern.compile("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")));
		if (dateCell.count() > 0) {
			catalogDateTime = dateCell.first().textContent().trim();
		}
		LocalDateTime catalogTime = LocalDateTime.parse(catalogDateTime.substring(0, 19), PERMISSION_DATE_FORMAT);
		LocalDateTime engineAddedDateTime = ENGINE_ADDED_AT.get(page);
		if (engineAddedDateTime == null) {
			throw new IllegalStateException(
					"No access time recorded on this page: give the access with clickOnAddSelectedResourcesButton first");
		}
		long diffInSeconds = Math.abs(Duration.between(engineAddedDateTime, catalogTime).getSeconds());
		logger.info("Team {} permission date: '{}', engine added at: {}", teamName, catalogDateTime, engineAddedDateTime);
		return diffInSeconds <= 60;
	}
}
