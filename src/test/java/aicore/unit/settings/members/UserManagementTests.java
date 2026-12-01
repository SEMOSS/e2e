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
import aicore.utils.LastCreatedUser;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.MyProfilePageUtils;
import aicore.utils.LoginPageUtils;
import aicore.utils.settings.SettingsPageUtils;
import aicore.utils.UserManagementPageUtils;

/**
 * Converted from src/test/resources/Features/settings/UserManagement.feature
 */
@Tag(TestTags.REGRESSION)
public class UserManagementTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(UserManagementTests.class);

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
		loginAdmin(page);
		this.page = page;
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@DisplayName("Add New Native User")
	void addNewNativeUser(@PWPage Page page) throws InterruptedException {
		openSettingsInAdminMode(page);
		clickOnCard("Member Settings");
		UserManagementPageUtils.checkAddUserButton(page);
		addMembers(11, TOAST_MESSAGE);
		UserManagementPageUtils.checkSearchButton(page);
		UserManagementPageUtils.searchUser(page, userIdPrefix);
		clickOnDeleteSelectedButton(11);
	}

	@Test
	@DisplayName("Edit Native User - Change Model Limit Restriction")
	void editNativeUserChangeModelLimitRestriction(@PWPage Page page) throws InterruptedException {
		openSettingsInAdminMode(page);
		clickOnCard("Member Settings");
		UserManagementPageUtils.checkAddUserButton(page);
		addMembers(1, TOAST_MESSAGE);
		UserManagementPageUtils.checkSearchButton(page);
		UserManagementPageUtils.searchUser(page, userIdPrefix);
		// the model limit is edited in the selected member's Profile tab (Usage Limit rules)
		UserManagementPageUtils.clickOnEditUser(page, namePrefix + "1");
		UserManagementPageUtils.clickModelUserDropdown(page);
		UserManagementPageUtils.selectTokenValueDropdown(page, "Tokens");
		UserManagementPageUtils.fillMaxTokensValue(page, "2");
		UserManagementPageUtils.clickFrequencyDropdown(page);
		UserManagementPageUtils.selectWeeklyValueDropdown(page, "Per Week");
		UserManagementPageUtils.clickSaveButton(page);
		String actualLimitValue = UserManagementPageUtils.getModelLimitValue(page, namePrefix + "1", userIdPrefix);
		Assertions.assertTrue(actualLimitValue.contains("2"));
		UserManagementPageUtils.checkSearchButton(page);
		UserManagementPageUtils.searchUser(page, userIdPrefix);
		clickOnDeleteSelectedButton(1);
	}

	@Test
	@DisplayName("Update Configuration Settings - access_keys_allowed - true - Adfs")
	void updateConfigurationAccessKeysAllowedAdfs(@PWPage Page page) {
		openSettingsInAdminMode(page);
		clickOnCard("Configuration");
		UserManagementPageUtils.clickOnAccessKeyValue(page);
		UserManagementPageUtils.updateAccessKeyValue(page, "true");
		UserManagementPageUtils.clickSaveButton(page);
		// Toast validation step is commented out in the feature file.
	}

	@Test
	@DisplayName("Update Configuration Settings - access_keys_allowed - true - native")
	void updateConfigurationAccessKeysAllowedNative(@PWPage Page page) {
		openSettingsInAdminMode(page);
		clickOnCard("Configuration");
		UserManagementPageUtils.searchAndSelectOption(page, "Native");
		UserManagementPageUtils.clickOnAccessKeyValue(page);
		UserManagementPageUtils.updateAccessKeyValue(page, "true");
		UserManagementPageUtils.clickSaveButton(page);
		// Authentication dropdown and toast validation steps are commented out in the feature file.
	}

	@Test
	@DisplayName("Add New Native User with Unique Incremental Details - Validate profile info")
	void addNewNativeUserValidateProfileInfo(@PWPage Page page) throws InterruptedException {
		openSettingsInAdminMode(page);
		clickOnCard("Member Settings");
		UserManagementPageUtils.checkAddUserButton(page);
		addMembersWithDetails(1, namePrefix, userIdPrefix, "Test@123", "testautomation.com", TOAST_MESSAGE);

		// log out and log in with the generated user
		logout(page);
		LoginPageUtils.loginWithNativeUser(page, LastCreatedUser.getUserId(), LastCreatedUser.getPassword());
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		MyProfilePageUtils.clickOnMyProfileCard(page);
		boolean isVisible = MyProfilePageUtils.isSectionVisible(page, "Edit profile information");
		Assertions.assertTrue(isVisible, "Expected section not found: Edit profile information");

		String actualUserId = MyProfilePageUtils.getProfileUserId(page);
		Assertions.assertEquals(LastCreatedUser.getUserId(), actualUserId, "Displayed User ID does not match");
		String actualName = MyProfilePageUtils.getProfileName(page);
		Assertions.assertEquals(LastCreatedUser.getName(), actualName, "Displayed User name does not match");
		String actualEmail = MyProfilePageUtils.getProfileEmail(page);
		Assertions.assertEquals(LastCreatedUser.getEmail().toLowerCase(), actualEmail.toLowerCase(),
				"Displayed User Email does not match");

		// The generated user was not logged in through the test extension, so use the
		// same raw logout the "User logs out from the application" step uses.
		MainMenuUtils.logout(page);
		loginAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode();
		clickOnCard("Member Settings");
		UserManagementPageUtils.checkSearchButton(page);
		UserManagementPageUtils.searchUser(page, userIdPrefix);
		clickOnDeleteSelectedButton(1);
	}

	private void openSettingsInAdminMode(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode();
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

	/**
	 * Mirrors "User adds {int} members and can see toast message as {string} for all
	 * added members". The toast assertion is commented out in the step definition.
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
	 * Mirrors "User adds {int} members with name {string}, userId {string}, password
	 * {string}, and email domain {string} and can see toast message as {string} for
	 * all added members". The toast is not validated by the step definition.
	 */
	private void addMembersWithDetails(int userCount, String baseName, String baseUserId, String password,
			String emailDomain, String toastMessage) throws InterruptedException {
		for (int i = 1; i <= userCount; i++) {
			String name = baseName + i;
			String userId = baseUserId + i;
			String email = baseUserId + i + "@" + emailDomain;
			UserManagementPageUtils.clickAddUserButton(page);
			UserManagementPageUtils.clickTypeDropdown(page);
			UserManagementPageUtils.clickNativeDropdownValue(page);
			UserManagementPageUtils.fillUserId(page, userId);
			UserManagementPageUtils.fillName(page, name);
			UserManagementPageUtils.fillEmail(page, email);
			if (i <= 9) {
				UserManagementPageUtils.fillPhoneNumber(page, "100000000" + i);
			} else if (i <= 99) {
				UserManagementPageUtils.fillPhoneNumber(page, "10000000" + i);
			} else {
				UserManagementPageUtils.fillPhoneNumber(page, "1000000" + i);
			}
			UserManagementPageUtils.fillPassword(page, password);
			// clickSaveButton waits for the dialog's Save button to be enabled
			UserManagementPageUtils.clickSaveButton(page);
			LastCreatedUser.setUserId(userId);
			LastCreatedUser.setPassword(password);
			LastCreatedUser.setName(name);
			LastCreatedUser.setEmail(email);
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
