package aicore.unit.app.system;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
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

	@Test
	void testPixel(@PWPage Page page) {
		String language = "Pixel";
		TerminalPageUtils.runCommand(page, "Hello");
		String output = TerminalPageUtils.getActualPixelOutput(page, language);
		Assertions.assertEquals("Hello", output, "either Output is not correct or Command is not working as expected");

	}
	
	@Test
	void testPyton(@PWPage Page page) {
		String language = "Python";
		TerminalPageUtils.changeToLanguage(page, language);
		TerminalPageUtils.runCommand(page, "1+1");

		String output = TerminalPageUtils.getActualPixelOutput(page, language);
		Assertions.assertEquals("2", output, "either Output is not correct or Command is not working as expected");

	}
}
