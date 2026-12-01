package aicore.utils.settings;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;

public class MyProfilePageUtils {

	///// SETTING MY PROFILE PAGE
	private static final String MY_PROFILE_CARD_TITLE = "My Profile";
	private static final String MY_PROFILE_SECTION_TITLE_XPATH = "//*[text()='{sectionText}']";
	private static final String CANCEL_BUTTON_XPATH = "//button[contains(@class, 'MuiButtonBase-root') and .//span[normalize-space()='Close']]";


	//TODO check if this or the other works
//	private static final String EDIT_PROFILE_INFORMATION_STATE_XPATH = "//label[text()='{fieldName}']/following::input | //span[text()='{fieldName}']/parent::button";
	/** Default AI models card: model pickers (comboboxes) labelled by their field label */
	private static final String TEXT_GENERATION_MODEL_LABEL = "Text Generation Model";
	private static final String CODE_GENERATION_MODEL_LABEL = "Code Generation Model";
	private static final String TOAST_MESSAGE_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;
	// account details (read only) and edit profile information form
	private static final String ACCOUNT_DETAIL_VALUE_XPATH = "//label[normalize-space()='{label}']/following-sibling::span";
	private static final String PROFILE_INPUT_XPATH = "//label[normalize-space()='{label}']/following-sibling::input";

	public static void clickOnMyProfileCard(Page page) {
		SettingsPageUtils.clickOnCard(page, MY_PROFILE_CARD_TITLE);
	}

	public static boolean isSectionVisible(Page page, String sectionText) {
		page.waitForSelector(MY_PROFILE_SECTION_TITLE_XPATH.replace("{sectionText}", sectionText));
		return page.isVisible(MY_PROFILE_SECTION_TITLE_XPATH.replace("{sectionText}", sectionText));
	}



	public static void clickOnCancelButton(Page page) {
		page.click(CANCEL_BUTTON_XPATH);
	}










	// Model Dropdown Methods

	private static void selectModelFromDropdown(Page page, String dropdownLabel, String modelName) {
		Locator dropdown = page.getByRole(AriaRole.COMBOBOX,
				new Page.GetByRoleOptions().setName(dropdownLabel).setExact(true));
		// the picker is disabled while the models load
		assertThat(dropdown).isEnabled();
		dropdown.click();
		assertThat(dropdown).hasAttribute("aria-expanded", "true");
		// the list of this picker (the other picker's list can still be shown while it closes)
		Locator list = page.locator("[id='" + dropdown.getAttribute("aria-controls") + "']");
		// it lists every model the user can use (no paging); options show the model name and its id
		Locator modelOption = list.getByRole(AriaRole.OPTION).filter(new Locator.FilterOptions().setHas(
				page.getByText(modelName, new Page.GetByTextOptions().setExact(true))));
		AICorePageUtils.waitFor(modelOption);
		// the newest toast is listed first; wait for the one this selection raises
		Locator toasts = page.locator(TOAST_MESSAGE_XPATH);
		String previousToast = toasts.count() > 0 ? toasts.first().textContent() : null;
		modelOption.click();
		page.waitForCondition(() -> toasts.count() > 0 && !toasts.first().textContent().equals(previousToast));
	}

	public static void selectModelFromTextGenerationModelDropdown(Page page, String modelName) {
		selectModelFromDropdown(page, TEXT_GENERATION_MODEL_LABEL, modelName);
	}

	public static void selectModelFromCodeGenerationModelDropdown(Page page, String modelName) {
		selectModelFromDropdown(page, CODE_GENERATION_MODEL_LABEL, modelName);
	}

	public static String getToastMessage(Page page) {
		Locator toastLocator = page.locator(TOAST_MESSAGE_XPATH).first();
		AICorePageUtils.waitFor(toastLocator);
		return toastLocator.textContent().trim();
	}

	/** User Id under Account Details */
	public static String getProfileUserId(Page page) {
		Locator userId = page.locator(ACCOUNT_DETAIL_VALUE_XPATH.replace("{label}", "User Id"));
		AICorePageUtils.waitFor(userId);
		return userId.textContent().trim();
	}

	/** Name in the Edit profile information form */
	public static String getProfileName(Page page) {
		Locator name = page.locator(PROFILE_INPUT_XPATH.replace("{label}", "Name"));
		AICorePageUtils.waitFor(name);
		return name.inputValue();
	}

	/** Email in the Edit profile information form */
	public static String getProfileEmail(Page page) {
		Locator email = page.locator(PROFILE_INPUT_XPATH.replace("{label}", "Email"));
		AICorePageUtils.waitFor(email);
		return email.inputValue();
	}
}
