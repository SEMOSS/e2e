package aicore.unit.home;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.LoginPageUtils;
import aicore.utils.UserManagementPageUtils;
import aicore.utils.UserRegistrationPageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.SettingsPageUtils;

public class UserRegistrationTests extends AbstractPlaywrightTestBase {

	/** User id of the registered user, deleted again after the test */
	private String registeredUserId;

	@AfterEach
	void deleteRegisteredUser(@PWPage Page page) {
		if (registeredUserId == null) {
			return;
		}
		// the registered user was not logged in through the test extension
		page.context().clearCookies();
		loginNativeAdmin(page);
		try {
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenSettings(page);
			SettingsPageUtils.clickOnAdminButton(page);
			SettingsPageUtils.clickOnCard(page, "Member Settings");
			UserManagementPageUtils.searchUser(page, registeredUserId);
			// nothing to delete when the registration itself failed
			if (UserManagementPageUtils.getListedMemberDeleteButtons(page).count() == 1) {
				UserManagementPageUtils.deleteFirstListedMember(page);
			}
		} finally {
			registeredUserId = null;
			logout(page);
		}
	}

	@Test
	void testRegisterUser(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		UserRegistrationPageUtils.navigateToLoginPage(page);
		UserRegistrationPageUtils.clickOnRegisterNowButton(page);
		
		String firstNameFiled = "First Name";
		String firstNameValue = "John";
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, firstNameFiled, firstNameValue);
		
		String lastNameField = "Last Name";
		String lastNameValue = "Smith";
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, lastNameField, lastNameValue);
		
		String userNameField = "Username";
		String userNameValue = "user" + timestamp;
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, userNameField, userNameValue);
		
		String emailField = "Email";
		String emailValue = "user" + timestamp+"@gmail.com";
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, emailField, emailValue);
		
		String phoneNumberField = "Phone Number";
		// the form takes a 10 digit phone number
		String phoneNumValue = ("1234567890" + timestamp).substring(timestamp.length());
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, phoneNumberField, phoneNumValue);
		
		String phoneNumberExtField = "Phone Extention";
		String phoneNumExtValue = "123";
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, phoneNumberExtField, phoneNumExtValue);
		
		String countryCodeField = "Country Code";
		String countryCodeValue = "+91";
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, countryCodeField, countryCodeValue);
		
		String passwordField = "Password";
		String passwordValue = "Pass@"+timestamp;
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, passwordField, passwordValue);
		
		String confirmPasswordField = "Confirm Password";
		UserRegistrationPageUtils.fillUserRegistartionFormField(page, confirmPasswordField, passwordValue);
		
		UserRegistrationPageUtils.clickOnRegisterButton(page);
		registeredUserId = userNameValue;
		
		String expectedMessage = "Account registration successful. Log in below.";
		String actualMessage =  UserRegistrationPageUtils.verifyRegitrationSuccessMessage(page, expectedMessage);
		Assertions.assertEquals(expectedMessage, actualMessage, "Registration message is incorrect on login page");
		
		LoginPageUtils.enterUsernameAndPassword(page, userNameValue, passwordValue);
		LoginPageUtils.clickLoginButton(page);
		
		HomePageUtils.navigateToHomePage(page);
	}


	
}
