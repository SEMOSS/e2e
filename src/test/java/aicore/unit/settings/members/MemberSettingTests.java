package aicore.unit.settings.members;

import aicore.utils.TestTags;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.SettingsPageUtils;
import aicore.utils.UserManagementPageUtils;

/**
 * Converted from src/test/resources/Features/settings/MemberSetting.feature
 *
 * Login: the Cucumber hook picks the login user from the first source tag of the
 * first scenario of the feature. For this feature that is the feature-level
 * '@Regression' tag, so the scenarios actually ran as the native user.
 */
@Tag(TestTags.REGRESSION)
public class MemberSettingTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(MemberSettingTests.class);

	private static final String TOAST_MESSAGE = "Successfully added user";

	/** The page the tests run on (set in setup) */
	private Page page;
	/** Unique prefix of the user ids / names created by the test, so it only touches its own users */
	private String userIdPrefix;
	private String namePrefix;

	@BeforeEach
	void setup(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		userIdPrefix = "UserId" + timestamp + "_";
		namePrefix = "Name" + timestamp + "_";
		loginNativeAdmin(page);
		this.page = page;

		// Background: View Member Settings
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode();
		clickOnCard("Member Settings");
		UserManagementPageUtils.checkAddUserButton(page);
		SettingsPageUtils.checkAdminOnButton(page);
		verifyAtLeastOneUserOnMemberSettingPage();
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@DisplayName("Validate Pagination in member setting page")
	void validatePaginationInMemberSettingPage() throws InterruptedException {
		verifyAtLeastOneUserOnMemberSettingPage();
		addMembers(10, TOAST_MESSAGE);
		// The rows-per-page / pagination arrow steps are commented out in the feature
		// ("THIS SECTION DOES NOT WORK") and are therefore not converted.
		UserManagementPageUtils.checkSearchButton(page);
		UserManagementPageUtils.searchUser(page, userIdPrefix);
		clickOnDeleteSelectedButton(10);
	}

	@Test
	@DisplayName("Validate Search Functionality")
	void validateSearchFunctionality() throws InterruptedException {
		verifyAtLeastOneUserOnMemberSettingPage();
		addMembers(1, TOAST_MESSAGE);
		UserManagementPageUtils.checkSearchButton(page);
		UserManagementPageUtils.searchUser(page, namePrefix + "1");
		verifyUsernameInSearchedList(namePrefix + "1");
		verifyCountOfUsersInSearchResult("1");
		clickOnDeleteSelectedButton(1);
	}

	@Test
	@DisplayName("Add Native User")
	void addNativeUser() throws InterruptedException {
		int initialCount = UserManagementPageUtils.getMemberCount(page);
		addMembers(1, TOAST_MESSAGE);
		int updatedCount = UserManagementPageUtils.getMemberCount(page);
		Assertions.assertTrue(updatedCount - initialCount == 1);
		UserManagementPageUtils.checkSearchButton(page);
		UserManagementPageUtils.searchUser(page, namePrefix + "1");
		verifyUsernameInSearchedList(namePrefix + "1");
		verifyCountOfUsersInSearchResult("1");
		clickOnDeleteSelectedButton(1);
	}

	private void enableAdminMode() {
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		} else {
			logger.info("Admin button is not visible");
		}
	}

	private void clickOnCard(String cardName) {
		SettingsPageUtils.checkCardVisible(page, cardName);
		SettingsPageUtils.clickOnCard(page, cardName);
	}

	private void verifyAtLeastOneUserOnMemberSettingPage() {
		int countOfUser = UserManagementPageUtils.getMemberCount(page);
		Assertions.assertTrue(countOfUser > 0);
	}

	private void verifyUsernameInSearchedList(String username) {
		String actualUserName = UserManagementPageUtils.getListedMemberName(page, username);
		Assertions.assertEquals(actualUserName, username);
	}

	private void verifyCountOfUsersInSearchResult(String count) {
		int countOfUser = UserManagementPageUtils.getMemberCount(page);
		int expectedCount = Integer.parseInt(count);
		Assertions.assertTrue(countOfUser == expectedCount, "The number should be 1, but was " + countOfUser);
	}

	/**
	 * Mirrors "User adds {int} members and can see toast message as {string} for all
	 * added members". The toast assertion is commented out in the step definition, so
	 * the toast message is not validated here either.
	 */
	private void addMembers(int userCount, String toastMessage) throws InterruptedException {
		for (int i = 1; i <= userCount; i++) {
			UserManagementPageUtils.clickAddUserButton(page);
			UserManagementPageUtils.clickTypeDropdown(page);
			UserManagementPageUtils.clickNativeDropdownValue(page);
			UserManagementPageUtils.fillUserId(page, userIdPrefix + i);
			UserManagementPageUtils.fillName(page, namePrefix + i);
			UserManagementPageUtils.fillEmail(page, userIdPrefix + i + "@testautomation.com");
			if (i <= 9) {
				UserManagementPageUtils.fillPhoneNumber(page, "100000000" + i);
			} else if (i < 100) {
				UserManagementPageUtils.fillPhoneNumber(page, "10000000" + i);
			} else {
				UserManagementPageUtils.fillPhoneNumber(page, "1000000" + i);
			}
			UserManagementPageUtils.clickSaveButton(page);
		}
	}

	/**
	 * "User clicks on Delete Selected button": the member list has no bulk delete any more, so the listed
	 * (searched) members are deleted one at a time.
	 */
	private void clickOnDeleteSelectedButton(int userCount) {
		Assertions.assertEquals(userCount, UserManagementPageUtils.getListedMemberDeleteButtons(page).count(),
				"Unexpected number of members listed for deletion");
		for (int i = 0; i < userCount; i++) {
			UserManagementPageUtils.deleteFirstListedMember(page);
		}
	}
}
