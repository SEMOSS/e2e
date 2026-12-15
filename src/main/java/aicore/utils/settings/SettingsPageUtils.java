package aicore.utils.settings;

import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;

public class SettingsPageUtils {

	///// SETTING PAGE
	/** Admin mode toggle in the settings header, shows "Admin Off" or "Admin On" (admins only) */
	public static final String ADMIN_OFF_BUTTON_NAME = "Admin Off";
	public static final String ADMIN_ON_BUTTON_NAME = "Admin On";
	private static final Pattern ADMIN_TOGGLE_BUTTON_NAME = Pattern.compile("^Admin (On|Off)$");
	private static final String CARD_DATA_TESTID = "settingsIndexPage-{cardName}-card";
	private static final String TAB_XPATH = "//button[contains(normalize-space(),'{tabName}')]";
	private static final String SECTION_DATA_TESTID = "engineLayout-{sectionName}-tab";

	private static Locator getAdminToggle(Page page) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(ADMIN_TOGGLE_BUTTON_NAME));
	}

	/** @param buttonName {@link #ADMIN_ON_BUTTON_NAME} or {@link #ADMIN_OFF_BUTTON_NAME} */
	public static Locator getAdminButton(Page page, String buttonName) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(buttonName).setExact(true));
	}

	/** True when the admin toggle is shown and admin mode is off */
	public static boolean checkAdminButton(Page page) {
		Locator toggle = getAdminToggle(page);
		AICorePageUtils.waitFor(toggle);
		return toggle.innerText().trim().equals(ADMIN_OFF_BUTTON_NAME);
	}

	/** Turns admin mode on (no-op when it is already on) */
	public static void clickOnAdminButton(Page page) {
		Locator toggle = getAdminToggle(page);
		AICorePageUtils.waitFor(toggle);
		if (toggle.innerText().trim().equals(ADMIN_OFF_BUTTON_NAME)) {
			toggle.click();
		}
		AICorePageUtils.waitFor(getAdminButton(page, ADMIN_ON_BUTTON_NAME));
	}

	/** A card on the Settings index page, by its title, e.g. "Team Permissions" */
	public static Locator getCard(Page page, String cardName) {
		return page.getByTestId(CARD_DATA_TESTID.replace("{cardName}", CommonSelectors.formatToDataTestId(cardName)));
	}

	public static boolean checkCardVisible(Page page, String cardName) {
		Locator locator = getCard(page, cardName);
		AICorePageUtils.waitFor(locator);
		return locator.isVisible();
	}

	public static void clickOnCard(Page page, String cardName) {
		Locator locator = getCard(page, cardName);
		AICorePageUtils.waitFor(locator);
		locator.click();
	}

	public static void checkAdminOnButton(Page page) {
		AICorePageUtils.waitFor(getAdminButton(page, ADMIN_ON_BUTTON_NAME));
	}

	public static void clickOnTab(Page page, String tabName) {
		page.locator(TAB_XPATH.replace("{tabName}", tabName)).click();
	}

	public static void clickOnSection(Page page, String sectionName) {
		page.getByTestId(SECTION_DATA_TESTID.replace("{sectionName}", sectionName)).click();
	}
}
