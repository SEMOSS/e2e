package aicore.pages.model;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.utils.AICorePageUtils;

public class UploadModelUtils {
	public static void clickOnUploadButton(Page page, String buttonName) {
		Locator uploadButton = page.locator("//button[text()='Upload']");// page.getByTestId(UPLOAD_BUTTON_DATA_TESTID.replace("{option}",
																			// buttonName));
		uploadButton.isEnabled();
		uploadButton.scrollIntoViewIfNeeded();
		AICorePageUtils.waitFor(uploadButton);
		uploadButton.click(new Locator.ClickOptions().setForce(true));
		Locator loadingSpinner = page.locator("//span[@role='progressbar']").first();
		if (loadingSpinner.isVisible()) {
			AICorePageUtils.waitFor(loadingSpinner, WaitForSelectorState.HIDDEN, 120000);
		}
	}
}
