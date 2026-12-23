package aicore.utils;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

public class RequestAccessPopupUtils {
	private static final String AUTHOR_OPTION_XPATH = "//button[@value='OWNER' and @data-slot='radio-group-item']";
	private static final String EDITOR_OPTION_XPATH = "//button[@value='EDIT' and @data-slot='radio-group-item']";
	private static final String READONLY_OPTION_XPATH = "//button[@value='READ_ONLY' and @data-slot='radio-group-item']";
	private static final String COMMENT_BOX_XPATH = "//textarea[not(@aria-hidden) and not(@readonly)]";
	private static final String CANCEL_BUTTON_XPATH = "//button[text()= 'Cancel']";
	private static final String REQUEST_BUTTON_XPATH = "//button[text()= 'Request'] | //button[text()= 'Submit']";
	private static final String CHANGE_ACCESS_POPUP_XPATH = "//h2[text()='Change Access']";
	private static final String REQUEST_SUCCESS_TOAST_XPATH = "//*[contains(text(),'Successfully requested access to engine')]";


	public static boolean isPopupVisible(Page page) {
		PlaywrightAssertions.assertThat(page.locator(CHANGE_ACCESS_POPUP_XPATH)).isVisible();
		return true;
	}

	public static boolean isOptionVisible(Page page, String option) {
		String xpath = switch (option.toLowerCase()) {
		case "author" -> AUTHOR_OPTION_XPATH;
		case "editor" -> EDITOR_OPTION_XPATH;
		case "read-only" -> READONLY_OPTION_XPATH;
		case "comment box" -> COMMENT_BOX_XPATH;
		case "cancel button" -> CANCEL_BUTTON_XPATH;
		case "request button" -> REQUEST_BUTTON_XPATH;
		default -> null;
		};
		if (xpath == null) {
			return false;
		}
		PlaywrightAssertions.assertThat(page.locator(xpath)).isVisible();
		return true;
	}

	public static void selectAccessType(Page page, String accessType) {
		String xpath;
		switch (accessType.toLowerCase()) {
		case "author":
			xpath = AUTHOR_OPTION_XPATH;
			break;
		case "editor":
			xpath = EDITOR_OPTION_XPATH;
			break;
		case "read-only":
			xpath = READONLY_OPTION_XPATH;
			break;
		default:
			throw new IllegalArgumentException("Invalid access type: " + accessType);
		}
		page.locator(xpath).click();

	}

	public static void enterComment(Page page, String comment) {
		page.locator(COMMENT_BOX_XPATH).fill(comment);
	}

	public static void clickOnRequestButton(Page page) {
		Locator button = page.locator(REQUEST_BUTTON_XPATH);
		AICorePageUtils.waitFor(button);
		button.isEnabled();
		button.click();
	}

	public static String isRequestSuccessToastVisible(Page page) {
		Locator toastMessage = page.locator(REQUEST_SUCCESS_TOAST_XPATH).first();
		toastMessage.scrollIntoViewIfNeeded();
		AICorePageUtils.waitFor(toastMessage);
		return toastMessage.innerText().trim();
	}

	public static String verifyRequestSuccessToastVisible(Page page, String toastMessage) {
		Locator alert = page.locator(REQUEST_SUCCESS_TOAST_XPATH.replace("{toastMessage}", toastMessage)).first();
		alert.scrollIntoViewIfNeeded();
		AICorePageUtils.waitFor(alert);
		return AICorePageUtils.verifySuccessToastMessage(page, alert);
	}
}
