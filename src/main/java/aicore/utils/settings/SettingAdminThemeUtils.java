package aicore.utils.settings;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;

/**
 * Settings > Admin Theme page. The Name field, the JSON/Client/Playground/BI editor tabs and the
 * Save/Create button only show while a theme is selected or a new one is being created ("New Theme").
 */
public class SettingAdminThemeUtils {
	private static final String PAGE_TILE_XPATH = "//h1[text()='{pageTitle}']";
	private static final String BREADCRUMB_XPATH = "//nav[@aria-label='breadcrumb']//*[normalize-space(text())='{breadcrumbName}']";
	private static final String SUBTITLE_XPATH = "//p[text()='{subtitle}']";
	private static final String DROPDOWN_XPATH = "//button[@data-slot='select-trigger']";
	private static final String NAME_INPUT_FIELD_PLACEHOLDERTEXT = "Enter name";
	private static final String JSON_EDITOR_XPATH = "//div[@data-mode-id='json']";
	private static final String TOASTER_MESSAGE_XPATH = CommonSelectors.TOAST_MESSAGE_XPATH;

	private static Locator getButton(Page page, String buttonName) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(buttonName).setExact(true));
	}

	private static boolean waitAndCheckVisible(Locator locator) {
		AICorePageUtils.waitFor(locator);
		return locator.isVisible();
	}

	public static boolean verifyPageTitleIsDisplay(Page page, String pageTitle) {
		return waitAndCheckVisible(page.locator(PAGE_TILE_XPATH.replace("{pageTitle}", pageTitle)));
	}

	public static boolean verifyBreadcrumbIsDisplay(Page page, String breadcrumbName) {
		return waitAndCheckVisible(page.locator(BREADCRUMB_XPATH.replace("{breadcrumbName}", breadcrumbName)));
	}

	public static boolean verifySubtitleIsDisplay(Page page, String subtitle) {
		return waitAndCheckVisible(page.locator(SUBTITLE_XPATH.replace("{subtitle}", subtitle)));
	}

	public static boolean verifyDropdownIsDisplay(Page page) {
		return waitAndCheckVisible(page.locator(DROPDOWN_XPATH));
	}

	public static boolean verifyInputFieldIsDisplay(Page page, String inputFieldName) {
		return waitAndCheckVisible(page.getByPlaceholder(NAME_INPUT_FIELD_PLACEHOLDERTEXT));
	}

	/** The editor tab (JSON, Client, Playground, BI) is shown; for JSON also the JSON editor itself */
	public static boolean verifyJsonEditorSectionIsDisplay(Page page, String editorSectionName) {
		Locator tab = page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName(editorSectionName).setExact(true));
		boolean isVisible = waitAndCheckVisible(tab);
		if ("JSON".equals(editorSectionName)) {
			isVisible = isVisible && waitAndCheckVisible(page.locator(JSON_EDITOR_XPATH).first());
		}
		return isVisible;
	}

	public static boolean verifyButtonIsDisplay(Page page, String buttonName) {
		return waitAndCheckVisible(getButton(page, buttonName));
	}


	public static boolean verifyAdminOptionIsDisplay(Page page, String optionName) {
		return waitAndCheckVisible(SettingsPageUtils.getAdminButton(page, optionName));
	}

	public static void enterThemeName(Page page, String themeName) {
		Locator name = page.getByPlaceholder(NAME_INPUT_FIELD_PLACEHOLDERTEXT);
		AICorePageUtils.waitFor(name);
		name.fill(themeName);
	}

	/** Buttons on the page, e.g. "New Theme", "Create", "Save", "Activate", "Delete", "Cancel" */
	public static void clickOnButton(Page page, String buttonName) {
		Locator button = getButton(page, buttonName);
		AICorePageUtils.waitFor(button);
		button.click();
	}

	public static void clickCreateButton(Page page, String buttonName) {
		clickOnButton(page, buttonName);
	}

	public static boolean verifyToastMessage(Page page, String expectedMessage) {
		return waitAndCheckVisible(page.locator(TOASTER_MESSAGE_XPATH.replace("{toastMessage}", expectedMessage)).first());
	}
}
