package aicore.utils;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import aicore.framework.SemossApi;
import aicore.framework.UrlUtils;
import aicore.pages.home.HomePageUtils;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;

public class LoginPageUtils {
	private static final Logger logger = LogManager.getLogger(LoginPageUtils.class);

	private static final String USERNAME_DATA_TEST_ID = "loginPage-textField-username";
	private static final String PASSWORD_DATA_TEST_ID = "loginPage-textField-password";
	private static final String LOGIN_BUTTON_DATA_TEST_ID = "loginPage-button-login";

	
	public static void navigateToLoginPage(Page page) throws IOException {
		page.navigate(UrlUtils.getUrl("#/login"));
	}



	/**
	 * Logs in through the native login form and lands on the home page
	 */
	public static void loginWithNativeUser(Page page, String user, String password) {
		page.navigate(UrlUtils.getUrl("#/login"));
		acceptCookieBanner(page);
		// reload because after adding a new user in app and logging in with that user, the page needs to be refreshed
		page.reload();
		page.waitForLoadState(LoadState.NETWORKIDLE);
		enterUsernameAndPassword(page, user, password);
		Response response = page.waitForResponse(
				resp -> resp.url().contains("/api/auth/login") && resp.request().method().equals("POST"),
				() -> clickLoginButton(page));
		if (response.status() != 200) {
			throw new IllegalStateException("Login as " + user + " failed with HTTP " + response.status());
		}
		page.waitForLoadState(LoadState.NETWORKIDLE);
		HomePageUtils.navigateToHomePage(page);
	}

	/**
	 * Logs in through the API (much faster than the form) and opens the home page; for tests that need a logged-in
	 * user rather than the login page itself
	 */
	public static void loginThroughApi(Page page, String user, String password) {
		boolean appLoaded = !page.url().equals("about:blank");
		SemossApi.login(page, user, password);
		HomePageUtils.navigateToHomePage(page);
		if (appLoaded) {
			// the app was already open (e.g. as the previous user): a hash navigation doesn't reload it, so it
			// would keep the old session's state
			page.reload();
		}
		acceptCookieBanner(page);
	}

	/** Accepts the theme's cookie banner if it is shown (only when the theme configures one) */
	private static void acceptCookieBanner(Page page) {
		Locator acceptBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Accept"));
		if (acceptBtn.isVisible()) {
			try {
				acceptBtn.click();
			} catch (Error | Exception e) {
				logger.info("Failed to click Accept button: " + e.getMessage());
			}
		}
	}

	public static void clickLoginButton(Page page) {
		page.getByTestId(LOGIN_BUTTON_DATA_TEST_ID).click();
	}

	public static void enterUsernameAndPassword(Page page, String username, String Password) {
		page.getByTestId(USERNAME_DATA_TEST_ID).fill(username);
		page.getByTestId(PASSWORD_DATA_TEST_ID).fill(Password);
	}
}
