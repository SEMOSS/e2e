package aicore.pages.vector;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.model.EditModelPageUtils;
import aicore.utils.AICorePageUtils;

/*
 * Vector catalog page: vector overview (title, id, tags, access), the vector catalog list and the Q&A tab.
 */
public class VectorCatalogPageUtils {

	private static final String ACCESS_CONTROL_XPATH = "//button[text()='Access Control']";
	private static final String VECTOR_CARD_XPATH = "//p[text()='{catalogName}']";
	private static final String COPY_VECTOR_ID = "engineHeader-copy-Vector-id-btn";
	private static final String VECTOR_ID_DATATESTID = "engineHeader-Vector-id";
	private static final String CHANGE_ACCESS_BUTTON_NAME = "Change Access";
	private static final String COPIED_TOAST_DATA_XPATH = "//div[text()='ID copied to clipboard']";
	private static final String DISCOVERABLE_VECTORS_XPATH = "//button[normalize-space()='Discoverable Vectors']";
	private static final String TOASTER_MESSAGE_XPATH = "//div[text()='{toasterMessage}']";
	private static final String Q_A_TAB_XPATH = "//button[text()='Q&A']";
	private static final String ADJUST_CONFIGURATIONS_PANEL_XPATH = "//span[text()='{panelName}']/parent::div[contains(@class,'flex items-center')]";

	private static final String CLICK_ON_QA_TAB_DATATESTID = "engineLayout-Q&A-tab";

	private static final String SLIDER_BAR_XPATH = "//p[text()='{sliderName}']/following::span[@role='slider']";

	public static void verifyVectorTitle(Page page, String vectorTitle) {
		Locator vector = page.getByTestId("Title");
		vector.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		if (!vector.isVisible()) {
			throw new AssertionError("Vector title '" + vectorTitle + "' is not visible on the page.");
		}
	}

	public static void clickOnAccessControl(Page page) {
		page.locator(ACCESS_CONTROL_XPATH).isVisible();
		page.locator(ACCESS_CONTROL_XPATH).click();
	}

	public static void addedVectorCard(Page page, String catalogName) {
		page.locator(VECTOR_CARD_XPATH.replace("{catalogName}", catalogName)).isVisible();
		page.locator(VECTOR_CARD_XPATH.replace("{catalogName}", catalogName)).click();
	}

	public static boolean verifyToastMessage(Page page, String expectedToastMessage) {
		PlaywrightAssertions.assertThat(
				page.locator(TOASTER_MESSAGE_XPATH.replace("{toasterMessage}", expectedToastMessage)).first())
				.hasText(expectedToastMessage);
		return true;
	}

	public static void copyVectorId(Page page) {
		page.getByTestId(COPY_VECTOR_ID).isVisible();
		page.getByTestId(COPY_VECTOR_ID).click();
	}

	public static String copiedSuccessToastMessage(Page page) {
		String toastMessage = page.locator(COPIED_TOAST_DATA_XPATH).first().textContent();
		return toastMessage;
	}

	public static void verifyChangeAccessButton(Page page) {
		Locator changeAccess = page.getByRole(AriaRole.BUTTON,
				new Page.GetByRoleOptions().setName(CHANGE_ACCESS_BUTTON_NAME).setExact(true));
		AICorePageUtils.waitFor(changeAccess);
		if (!changeAccess.isVisible()) {
			throw new AssertionError("Change Access button is not visible on the Vector page.");
		}
	}

	public static void verifyCurrentUrlContainsVectorId(Page page) {
		Locator vectorId = page.getByTestId(VECTOR_ID_DATATESTID);
		AICorePageUtils.waitFor(vectorId);
		String vectorIdText = vectorId.textContent().trim();
		String currentUrl = page.url();
		if (!currentUrl.contains(vectorIdText)) {
			throw new AssertionError("Vector ID is not present or wrong in Vector catalog: " + vectorIdText);
		}
	}

	public static void verifyVectorTags(Page page, String tagName) {
		if (!EditModelPageUtils.verifyTagNames(page).contains(tagName)) {
			throw new AssertionError("Tag " + tagName + " is not visible on the Vector page.");
		}
	}

	public static void clickOnDiscoverableVectorsButton(Page page) {
		page.locator(DISCOVERABLE_VECTORS_XPATH).click();
	}

	public static boolean verifyQandATabIsDisplayed(Page page) {
		PlaywrightAssertions.assertThat(page.locator(Q_A_TAB_XPATH)).isVisible();
		return true;
	}

	public static boolean verifyPanelIsVisible(Page page, String panelName) {
		PlaywrightAssertions
				.assertThat(page.locator(ADJUST_CONFIGURATIONS_PANEL_XPATH.replace("{panelName}", panelName)))
				.isVisible();
		return true;
	}

	public static void clickOnQandATab(Page page) {
		page.getByTestId(CLICK_ON_QA_TAB_DATATESTID).click();
	}

	public static void selectModelFromDropdown(Page page, String modelName) {
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(modelName)).click();
	}

	public static void adjustSlider(Page page, String sliderName, String target) {
		double targetValue = Double.parseDouble(target);
		Locator slider = page.locator(SLIDER_BAR_XPATH.replace("{sliderName}", sliderName)).first();
		slider.focus();
		double current = Double.parseDouble(slider.getAttribute("aria-valuenow"));
		while (current != targetValue) {
			if (current < targetValue) {
				slider.press("ArrowRight");
			} else {
				slider.press("ArrowLeft");
			}
			current = Double.parseDouble(slider.getAttribute("aria-valuenow"));
		}
	}

	public static String getCurrentSliderValue(Page page, String value, String sliderName) {
		Locator slidervalue = page.locator(SLIDER_BAR_XPATH.replace("{sliderName}", sliderName)).first();
		AICorePageUtils.waitFor(slidervalue);
		return slidervalue.getAttribute("aria-valuenow");
	}
}
