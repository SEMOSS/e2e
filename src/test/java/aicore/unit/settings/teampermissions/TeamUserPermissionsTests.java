package aicore.unit.settings.teampermissions;

import aicore.utils.LastCreatedUser;
import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.TeamPermissionsSettingsUtils;
import aicore.utils.UserManagementPageUtils;

/**
 * Converted from src/test/resources/Features/settings/TeamPermissions/TeamUserPermissions.feature
 * (feature tags: @LoginWithAdmin @Regression @DeleteCreatedTestTeam)
 */
@Tag(TestTags.REGRESSION)
public class TeamUserPermissionsTests extends AbstractTeamPermissionsTest {

	private static final String TEAM_NAME = "Test Team";
	private static final String ADD_USER_TOAST = "Successfully added user";
	private static final String MEMBERS_ADDED_TOAST = "Members added";
	private static final String MEMBERS_REMOVED_TOAST = "Selected members have been deleted successfully.";

	@BeforeEach
	void setup(@PWPage Page page) throws InterruptedException {
		initPages(page);
		loginAdmin(page);

		// Background: Team Permissions - Add team
		openSettingsCardInAdminMode(page, "Member Settings");
		UserManagementPageUtils.checkAddUserButton(page);
		addMembersWithDetails(1, "userId", "userId123", "Test@123", "testautomation.com", ADD_USER_TOAST);
		addCustomTeam(page, TEAM_NAME, "Test Description");
		fetchTeamName();
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		try {
			HomePageUtils.navigateToHomePage(page);
			// @DeleteCreatedTestTeam
			deleteCreatedTeam(page);
			deleteLeftoverMembers(page);
		} finally {
			logout(page);
		}
	}

	@Test
	@DisplayName("Delete a single member from the team")
	void deleteSingleMemberFromTeam(@PWPage Page page) {
		String memberName = LastCreatedUser.getName();
		String memberId = LastCreatedUser.getUserId();
		addMemberToTeam(memberName, memberId);
		TeamPermissionsSettingsUtils.userClickOnDeleteIcon(page, memberName);
		TeamPermissionsSettingsUtils.userClickOnDeleteConfirmButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, MEMBERS_REMOVED_TOAST);
		boolean isMemberRemoved = TeamPermissionsSettingsUtils.checkMemberNotInList(page, memberId);
		Assertions.assertTrue(isMemberRemoved, "Member is still present in the team member list.");
		deleteCreatedMembersFromMemberSettings(page);
	}

	@Test
	@DisplayName("User add different user to the team")
	void addDifferentUserToTeam(@PWPage Page page) {
		addMemberToTeam(LastCreatedUser.getName(), LastCreatedUser.getUserId());
		deleteCreatedMembersFromMemberSettings(page);
	}

	@Test
	@DisplayName("Delete multiple members from the Add team member")
	void deleteMultipleMembersFromAddTeamMember(@PWPage Page page) throws InterruptedException {
		String firstMemberName = LastCreatedUser.getName();
		openSettingsCardInAdminMode(page, "Member Settings");
		UserManagementPageUtils.checkAddUserButton(page);
		addMembersWithDetails(1, "SeconduserId4", "SeconduserId2", "Test@12345", "testautomation.com",
				ADD_USER_TOAST);
		String secondMemberName = LastCreatedUser.getName();
		openSettingsCardInAdminMode(page, "Team Permissions");
		verifyTeamNameInList(TEAM_NAME);
		clickOnTeamNameInList(TEAM_NAME);
		TeamPermissionsSettingsUtils.clickOnAddMembersButton(page);
		TeamPermissionsSettingsUtils.selectMemberFromList(page, firstMemberName);
		TeamPermissionsSettingsUtils.selectMemberFromList(page, secondMemberName);
		TeamPermissionsSettingsUtils.clickOnAddSelectedMembersButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, MEMBERS_ADDED_TOAST);
		TeamPermissionsSettingsUtils.userSelectAllMember(page);
		TeamPermissionsSettingsUtils.userClickOnDeleteSelected(page);
		TeamPermissionsSettingsUtils.userClickOnDeleteConfirmButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, MEMBERS_REMOVED_TOAST);
		deleteCreatedMembersFromMemberSettings(page);
	}

	@Test
	@DisplayName("Search for a member by name and delete selected user from add member")
	void searchMemberByNameAndDeleteSelected(@PWPage Page page) throws InterruptedException {
		String firstMemberName = LastCreatedUser.getName();
		openSettingsCardInAdminMode(page, "Member Settings");
		UserManagementPageUtils.checkAddUserButton(page);
		addMembersWithDetails(1, "SecondId6", "secondId6", "Test@123465", "testautomation.com", ADD_USER_TOAST);
		String secondMemberName = LastCreatedUser.getName();
		openSettingsCardInAdminMode(page, "Team Permissions");
		verifyTeamNameInList(TEAM_NAME);
		clickOnTeamNameInList(TEAM_NAME);
		TeamPermissionsSettingsUtils.clickOnAddMembersButton(page);
		TeamPermissionsSettingsUtils.selectMemberFromList(page, firstMemberName);
		TeamPermissionsSettingsUtils.selectMemberFromList(page, secondMemberName);
		TeamPermissionsSettingsUtils.clickOnAddSelectedMembersButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, MEMBERS_ADDED_TOAST);
		TeamPermissionsSettingsUtils.userSearchMemberName(page, "Id");
		TeamPermissionsSettingsUtils.userSelectAllMember(page);
		TeamPermissionsSettingsUtils.userClickOnDeleteSelected(page);
		TeamPermissionsSettingsUtils.userClickOnDeleteConfirmButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, MEMBERS_REMOVED_TOAST);
		deleteCreatedMembersFromMemberSettings(page);
	}

	/**
	 * Shared opening of the first two scenarios: add the created member to the team (on the team's page)
	 * and verify it was added.
	 */
	private void addMemberToTeam(String memberName, String memberId) {
		TeamPermissionsSettingsUtils.clickOnAddMembersButton(page);
		TeamPermissionsSettingsUtils.selectMemberFromList(page, memberName);
		TeamPermissionsSettingsUtils.checkMemberCard(page, memberId);
		TeamPermissionsSettingsUtils.clickOnAddSelectedMembersButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, MEMBERS_ADDED_TOAST);
		boolean isMemberPresent = TeamPermissionsSettingsUtils.checkMemberInList(page, memberName);
		Assertions.assertTrue(isMemberPresent, "Member is not present in the team member list.");
	}
}
