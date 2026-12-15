package aicore.unit.app.system;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import com.microsoft.playwright.Page;
import aicore.utils.TerminalPageUtils;
import aicore.utils.page.app.AppPageUtils;

public class TerminalTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	public void createApp(@PWPage Page page) {
		loginNativeAdmin(page);
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.openSystemApp(page, "Terminal");
		TerminalPageUtils.verifyUserIsOnTerminalPage(page);
	}
	
	@AfterEach
	void tearDown(@PWPage Page page) {
		// the terminal is a separate app without the platform sidebar
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	/** Replaces two tests that each logged in and opened the Terminal: testPixel and testPyton */
	@Test
	@DisplayName("Terminal: run a Pixel command, then switch to Python and run a Python command")
	void testPixelAndPython(@PWPage Page page) {
		String language = "Pixel";
		TerminalPageUtils.runCommand(page, "Hello");
		String output = TerminalPageUtils.getActualPixelOutput(page, language);
		Assertions.assertEquals("Hello", output, "either Output is not correct or Command is not working as expected");

		language = "Python";
		TerminalPageUtils.changeToLanguage(page, language);
		int rowsBefore = TerminalPageUtils.getTranscriptRowCount(page);
		TerminalPageUtils.runCommand(page, "1+1");
		output = TerminalPageUtils.getOutputOfNextCommand(page, rowsBefore);
		Assertions.assertEquals("2", output, "either Output is not correct or Command is not working as expected");
	}
}
