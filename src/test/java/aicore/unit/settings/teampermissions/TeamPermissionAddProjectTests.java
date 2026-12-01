package aicore.unit.settings.teampermissions;

import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.settings.TeamPermissionsSettingsUtils;

/**
 * Converted from src/test/resources/Features/settings/TeamPermissions/TeamPermissionAddProject.feature
 *
 * Login: the Cucumber hook uses the first source tag of the first scenario, which is
 * the feature-level '@DeleteCreatedTestTeam' tag, so the feature actually ran as the
 * native user (the scenario-level @LoginWithAdmin tag was never used for login).
 */
@Tag(TestTags.REGRESSION)
public class TeamPermissionAddProjectTests extends AbstractTeamPermissionsTest {

	private static final String TEAM_NAME = "Test Team";
	private static final String APP_NAME = "Test for add project";

	@BeforeEach
	void setup(@PWPage Page page) {
		initPages(page);
		loginNativeAdmin(page);

		// Background: Team Permissions - Add team
		addCustomTeam(page, TEAM_NAME, "Test Description");
		fetchTeamName();
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		try {
			HomePageUtils.navigateToHomePage(page);
			// @DeleteCreatedTestApp
			deleteCreatedApp(page);
			// @DeleteCreatedTestTeam
			deleteCreatedTeam(page);
		} finally {
			logout(page);
		}
	}

	@ParameterizedTest(name = "Add Project for different Users role: {0}")
	@DisplayName("Add Project for different Users role")
	@ValueSource(strings = { "Author", "Editor", "Read-Only" })
	void addProjectForDifferentUsersRole(String role, @PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		HomePageUtils.enterAppNameToCreateApp(page, APP_NAME);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.enterTags(page, "Test1, Test2");
		CreateAppPopupUtils.clickOnCreateButton(page);
		String fetchedAppName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchedAppName.isEmpty(), "Fetched App Name is Empty");
		// the app editor's url holds the new app's id (#/app/{id}/...); other apps may have the same name
		String appId = page.url().replaceAll(".*#/app/([^/?]+).*", "$1");

		openSettingsCardInAdminMode(page, "Team Permissions");
		verifyTeamNameInList(TEAM_NAME);
		clickOnTeamNameInList(TEAM_NAME);
		TeamPermissionsSettingsUtils.userClickOnAddEngineButton(page, "Add Apps");
		TeamPermissionsSettingsUtils.userSelectAppFromList(page, APP_NAME, appId, "Select App");
		TeamPermissionsSettingsUtils.userSelectEngineAccessRole(page, role);
		TeamPermissionsSettingsUtils.clickOnAddSelectedResourcesButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, accessAddedToast(TEAM_NAME, role, "project"));
		boolean isAppPresent = TeamPermissionsSettingsUtils.userSeeAddedAppInTheList(page, APP_NAME, role);
		Assertions.assertTrue(isAppPresent, "App with the specified access is not present in the list.");
	}
}
