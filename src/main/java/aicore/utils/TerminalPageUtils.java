package aicore.utils;

import java.util.regex.Pattern;

import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.WaitForSelectorState;

import io.qameta.allure.Step;

/**
 * Terminal system app (packages/terminal): a Monaco REPL editor, a context switcher (Pixel, R,
 * Python, Shell) with a Run button, and a transcript of executed commands below.
 */
public class TerminalPageUtils {

	private static final Logger logger = LogManager.getLogger(TerminalPageUtils.class);

	private static final String TERMINAL_URL_PART = "/terminal/";
	private static final String REPL_EDITOR_XPATH = "//div[contains(@class,'terminal-repl-editor')]//div[contains(@class,'monaco-editor')]";
	private static final String RUN_BUTTON_XPATH = "//span[@role='tooltip' and normalize-space()='Run (Enter)']/preceding-sibling::button";
	/** Context switcher button; replace {language} (Pixel, R, Python, Shell) */
	private static final String CONTEXT_BUTTON_XPATH = "//span[@role='tooltip' and normalize-space()='Switch to {language}']/preceding-sibling::button";
	private static final String TRANSCRIPT_ROWS_XPATH = "//div[@data-section='transcript']/div";
	private static final String LAST_TRANSCRIPT_ROW_XPATH = "(//div[@data-section='transcript']/div)[last()]";
	/** Body of the "Result" panel of the last executed command */
	private static final String LAST_RESULT_XPATH = LAST_TRANSCRIPT_ROW_XPATH
			+ "//button[@aria-label='Result']/parent::div/following-sibling::div";

	@Step("Run terminal command {pixelCommand}")
	public static void runCommand(Page page, String pixelCommand) {
		if (pixelCommand.contains("{VECTOR_ID}")) {
			String copiedId = (String) page.evaluate("()=>navigator.clipboard.readText()");
			pixelCommand = pixelCommand.replace("{VECTOR_ID}", copiedId);
		}
		Locator editor = page.locator(REPL_EDITOR_XPATH).first();
		editor.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		editor.click();
		page.keyboard().insertText(pixelCommand);
		page.keyboard().press("Escape"); // close the autocomplete popup, if any
		page.locator(RUN_BUTTON_XPATH).first().click();
		logger.info("Ran terminal command: {}", pixelCommand);
	}

	public static void verifyUserIsOnTerminalPage(Page page) {
		String currentUrl = page.url();
		if (!currentUrl.contains(TERMINAL_URL_PART)) {
			throw new IllegalStateException("Not on the Terminal page. Current URL: " + currentUrl);
		}
	}

	/** Number of commands in the transcript so far */
	public static int getTranscriptRowCount(Page page) {
		return page.locator(TRANSCRIPT_ROWS_XPATH).count();
	}

	/**
	 * Output (Result panel) of the command run after the transcript held {@code previousRowCount} rows, without
	 * surrounding quotes: waits for that command's row first, so an earlier command's result isn't read instead.
	 */
	public static String getOutputOfNextCommand(Page page, int previousRowCount) {
		PlaywrightAssertions.assertThat(page.locator(TRANSCRIPT_ROWS_XPATH).nth(previousRowCount)).isAttached();
		return getActualPixelOutput(page, null);
	}

	/** Output (Result panel) of the last executed command, without surrounding quotes. */
	public static String getActualPixelOutput(Page page, String language) {
		Locator result = page.locator(LAST_RESULT_XPATH);
		result.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return result.innerText().trim().replace("\"", "");
	}

	@Step("Switch terminal to {language}")
	public static void changeToLanguage(Page page, String language) {
		Locator languageButton = page.locator(CONTEXT_BUTTON_XPATH.replace("{language}", language)).first();
		AICorePageUtils.waitFor(languageButton);
		languageButton.click();
		// the selected context's button is highlighted with the text-primary class
		PlaywrightAssertions.assertThat(languageButton).hasClass(Pattern.compile("(^|\\s)text-primary(\\s|$)"));
	}
}
