package aicore.pages.home;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.framework.UrlUtils;
import aicore.pages.base.AbstractBasePage;
import io.qameta.allure.Step;

public class MainMenuUtils extends AbstractBasePage {
	private static final Logger logger = LogManager.getLogger(MainMenuUtils.class);

	// menu
	private static final String SEMOSS_OPEN_MENU_LABEL = "Open sidebar";
	private static final String SIDEBAR_OPEN_CSS = "[data-slot='sheet-content'][data-state='open']";
	private static final String SIDEBAR_PINNED_CSS = "[data-testid='sidebar-pin-btn'][aria-label='Unpin Sidebar']";

	// account
	private static final String ACCOUNT_BUTTON_DATA_TEST_ID = "sidebar-login-btn";
	private static final String LOGOUT_BUTTON_NAME = "Logout";
	private static final double LOGOUT_TIMEOUT_MS = 30000;
	private static final double LOGOUT_CLICK_TIMEOUT_MS = 5000;
	private static final int LOGOUT_ATTEMPTS = 3;
	private static final String OPEN_OVERLAY_CSS = "[data-slot='sheet-overlay'][data-state='open'], [data-slot='dialog-overlay'][data-state='open']";

	// home option
	private static final String HOME_MENU_BUTTON_DATA_TESTID = "//span[text()='Home']";

	// catalog options
	private static final String APP_MENU_BUTTON_DATA_TEST_ID = "sidebar-Apps-btn";
	private static final String DATABASE_MENU_BUTTON_DATA_TEST_ID = "sidebar-Database-btn";
	private static final String FUNCTION_MENU_BUTTON_DATA_TEST_ID = "sidebar-Function-btn";
	private static final String MODEL_MENU_BUTTON_DATA_TEST_ID = "sidebar-Model-btn";
	private static final String STORAGE_MENU_BUTTON_DATA_TEST_ID = "sidebar-Storage-btn";
	private static final String VECTOR_MENU_BUTTON_DATA_TEST_ID = "sidebar-Vector-btn";
	private static final String GUARDRAIL_MENU_BUTTON_DATA_TEST_ID = "sidebar-Guardrail-btn";
	private static final String AUTOMATION_MENU_BUTTON_DATA_TEST_ID = "sidebar-Automations-btn";

	// settings
	private static final String SETTINGS_MENU_BUTTON_DATA_TEST_ID = "sidebar-settings-btn";

	@Step("Open Main Menu")
	public static void openMainMenu(Page page) {
		logger.info(Thread.currentThread().getName() + " Open Main Menu");
		// If sidebar is already open (or pinned open), skip clicking
		Locator sidebarOpen = page.locator(SIDEBAR_OPEN_CSS);
		if (sidebarOpen.isVisible() || page.locator(SIDEBAR_PINNED_CSS).isVisible()) {
			logger.info("Sidebar already open, skipping click");
			return;
		}
		// The button opens the sidebar on mouse over, and the sidebar's overlay then intercepts
		// a click, so hover first and only click if hovering did not open it
		Locator mainMenuButtonLocator = page.getByLabel(SEMOSS_OPEN_MENU_LABEL);
		// force skips the hit-target check, which the overlay opened by the hover itself would fail
		mainMenuButtonLocator.hover(new Locator.HoverOptions().setForce(true));
		try {
			sidebarOpen.waitFor(new Locator.WaitForOptions().setTimeout(2000));
		} catch (TimeoutError e) {
			waitAndClick(mainMenuButtonLocator);
			sidebarOpen.waitFor();
		}
	}

	@Step("Close Main Menu")
	public static void closeMainMenu(Page page) {
		logger.info("Close Main Menu");
		Locator pinned = page.locator(SIDEBAR_PINNED_CSS);
		if (pinned.isVisible()) {
			pinned.click();
		}
		Locator sidebarOpen = page.locator(SIDEBAR_OPEN_CSS);
		if (!sidebarOpen.isVisible()) {
			return;
		}
		// the sidebar closes when the mouse leaves it; move the pointer just to its right
		BoundingBox box = sidebarOpen.boundingBox();
		if (box != null) {
			page.mouse().move(box.x + box.width + 100, box.y + box.height / 2);
		}
		// Escape only dismisses the top layer (e.g. a tooltip), so retry a few times as a fallback
		for (int attempt = 0; attempt < 3 && !isHidden(sidebarOpen, 1000); attempt++) {
			page.keyboard().press("Escape");
		}
		sidebarOpen.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
	}

	private static boolean isHidden(Locator locator, double timeoutMs) {
		try {
			locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(timeoutMs));
			return true;
		} catch (TimeoutError e) {
			return false;
		}
	}

	@Step("Click on Home")
	public static void clickOnHome(Page page) {
		logger.info("Click on Home");
		Locator locator = page.locator(HOME_MENU_BUTTON_DATA_TESTID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open Function Library")
	public static void clickOnOpenFunction(Page page) {
		logger.info("Opening Function Page");
		Locator locator = page.getByTestId(FUNCTION_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open Vector Library")
	public static void clickOnOpenVector(Page page) {
		logger.info("Opening Vector Page");
		Locator locator = page.getByTestId(VECTOR_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open Guardrail Library")
	public static void clickOnGuardrail(Page page) {
		logger.info("Opening Guardrail Page");
		Locator locator = page.getByTestId(GUARDRAIL_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open App Library")
	public static void clickOnOpenAppLibrary(Page page) {
		logger.info("Opening App Page");
		Locator locator = page.getByTestId(APP_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open Automation Catalog")
	public static void clickOnOpenAutomation(Page page) {
		logger.info("Opening Automation Page");
		Locator locator = page.getByTestId(AUTOMATION_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open App Library")
	public static void clickOnOpenModel(Page page) {
		logger.info("Opening Model Page");
		Locator locator = page.getByTestId(MODEL_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open Storage Library")
	public static void clickOnOpenStorage(Page page) {
		logger.info("Opening Storage Page");
		Locator locator = page.getByTestId(STORAGE_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open Settings")
	public static void clickOnOpenSettings(Page page) {
		logger.info("Opening Settings Page");
		Locator locator = page.getByTestId(SETTINGS_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	@Step("Click on Open Database Library")
	public static void clickOnOpenDatabase(Page page) {
		logger.info("Click on Open Database");
		Locator locator = page.getByTestId(DATABASE_MENU_BUTTON_DATA_TEST_ID);
		clickOnLocatorAndCLoseMainMenu(page, locator);
	}

	/** Opens the account popover in the sidebar footer (opens the sidebar if needed) */
	@Step("Click on User Account button")
	public static void clickOnUserAccountButton(Page page) {
		logger.info("Opening User Account Button");
		if (getLogoutButton(page).isVisible()) {
			return;
		}
		openMainMenu(page);
		waitAndClick(page.getByTestId(ACCOUNT_BUTTON_DATA_TEST_ID));
	}

	public static void clickOnLocatorAndCLoseMainMenu(Page page, Locator locator) {
		waitAndClick(locator);
		closeMainMenu(page);
	}

	@Step("Logging out")
	public static void logout(Page page) {
		logger.info("Logging out...");
		// the account popover closes when the page re-renders (e.g. right after a navigation),
		// detaching the Logout button, so reopen it and retry
		for (int attempt = 1;; attempt++) {
			try {
				dismissOpenOverlay(page);
				clickOnUserAccountButton(page);
				getLogoutButton(page).click(new Locator.ClickOptions().setTimeout(LOGOUT_CLICK_TIMEOUT_MS));
				break;
			} catch (TimeoutError e) {
				if (attempt == LOGOUT_ATTEMPTS) {
					throw e;
				}
				logger.warn("Could not reach the Logout button, retrying");
			}
		}
		// the app redirects to the login route once the logout call returns, possibly with params
		page.waitForURL(url -> url.startsWith(UrlUtils.getUrl("#/login")),
				new Page.WaitForURLOptions().setTimeout(LOGOUT_TIMEOUT_MS));
	}

	/**
	 * Closes a sheet or dialog left open by the test (its overlay covers the sidebar); reloads the page when
	 * Escape does not remove it
	 */
	private static void dismissOpenOverlay(Page page) {
		Locator overlay = page.locator(OPEN_OVERLAY_CSS).first();
		if (!overlay.isVisible()) {
			return;
		}
		page.keyboard().press("Escape");
		if (!isHidden(overlay, 2000)) {
			logger.warn("An open overlay covers the page, reloading it");
			page.reload();
		}
	}

	private static Locator getLogoutButton(Page page) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(LOGOUT_BUTTON_NAME).setExact(true));
	}
}
