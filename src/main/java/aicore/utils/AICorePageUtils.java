package aicore.utils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import io.qameta.allure.Allure;

/**
 * Main AI Core Home page utils
 */
public class AICorePageUtils {
	private static final Logger logger = LogManager.getLogger(AICorePageUtils.class);

	public static final String TOAST_CLOSE_XPATH = "//div[@data-testid='notification-success-alert']//button[@aria-label='Close']";

	public static String verifySuccessToastMessage(Page page, Locator locator) {
		AICorePageUtils.waitFor(locator, 20000);
		String toastMessage = locator.textContent().trim();
		return toastMessage;
	}

	public static void closeToastMessage(Page page) {
		Locator closeToaster = page.locator(TOAST_CLOSE_XPATH);
		closeToaster.click();
		AICorePageUtils.waitFor(closeToaster.first(), WaitForSelectorState.DETACHED);
	}

	public static String readStringFromClipboard(Page page) {
		String clipboardText = null;
		Boolean isClipboardSupported = (Boolean) page.evaluate("typeof navigator.clipboard !== 'undefined'");
		if (isClipboardSupported) {
			clipboardText = (String) page.evaluate("navigator.clipboard.readText()");
			System.out.println("Clipboard contains: " + clipboardText);
		} else {
			System.out.println("Clipboard API is not supported in this context.");
		}
		return clipboardText;
	}

	public static void clickOnButton(Page page, String buttonLabel) {
		Locator buttonLocator = page.getByRole(AriaRole.BUTTON,
				new Page.GetByRoleOptions().setName(buttonLabel).setExact(true));
		buttonLocator.scrollIntoViewIfNeeded();
		AICorePageUtils.waitFor(buttonLocator);
		buttonLocator.click();
	}

	public static void clickOnTabButton(Page page, String buttonLabel) {
		Locator buttonLocator = page.getByRole(AriaRole.TAB,
				new Page.GetByRoleOptions().setName(buttonLabel).setExact(true));
		buttonLocator.scrollIntoViewIfNeeded();
		AICorePageUtils.waitFor(buttonLocator);
		buttonLocator.click();
	}

	public static void waitFor(Locator locator) {
		waitFor(locator, Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT)));
	}

	public static void waitFor(Locator locator, double timeoutMs) {
		waitFor(locator, WaitForSelectorState.VISIBLE, timeoutMs);
	}

	public static void waitFor(Locator locator, WaitForSelectorState state) {
		waitFor(locator, state, Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT)));
	}

	public static void waitFor(Locator locator, WaitForSelectorState state, double timeoutMs) {
		locator.waitFor(new Locator.WaitForOptions().setState(state).setTimeout(timeoutMs));
	}

	public static void refreshPage(Page page) {
		page.reload(new Page.ReloadOptions().setWaitUntil(WaitUntilState.NETWORKIDLE));
	}
	
	public static void saveScreenshotAtStep(Page page, String stepName, Path dir, String fileName) {
		Allure.step(stepName, () -> {
			try {
				Path baseDir = Paths.get("test-output", "screenshots");
				Files.createDirectories(baseDir);

				Path imageFolder = baseDir.resolve(dir);
				Files.createDirectories(imageFolder);
				Path file = imageFolder.resolve(fileName+".png");
				page.screenshot(new Page.ScreenshotOptions().setPath(file).setFullPage(true));

				try (InputStream is = Files.newInputStream(file)) {
					Allure.addAttachment("Saved screenshot", "image/png", is, ".png");
				}

			} catch (IOException e) {
				throw new RuntimeException("Failed to save screenshot", e);
			}
		});
	}

	public static void attachScreenshot(Page page, String name) {
		if (page == null || page.isClosed()) {
			return;
		}
		try {
			Allure.addAttachment(name, "image/png", new ByteArrayInputStream(page.screenshot()), ".png");
		} catch (RuntimeException e) {
			logger.warn("Could not attach screenshot '{}': {}", name, e.getMessage());
		}
	}

	/** Runs the assertion and attaches a PASSED or FAILED screenshot to the current Allure step. */
	public static void assertWithScreenshot(Page page, String name, Runnable assertion) {
		try {
			assertion.run();
		} catch (AssertionError | RuntimeException e) {
			attachScreenshot(page, "FAILED - " + name);
			throw e;
		}
		attachScreenshot(page, "PASSED - " + name);
	}

	public static String getPageUrl(Page page) {
		return  page.url();
	}
}
