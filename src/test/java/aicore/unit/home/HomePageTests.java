package aicore.unit.home;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;

public class HomePageTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnHome(page);
		HomePageUtils.clickOnBuildButton(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	///////////// Loading tests

	Stream<String> pageTitles() {
		return Stream.of(
				"Experiment with AI in the Playground", 
				"Get started with our tool", 
				"Drag and drop blocks",
				"Develop in code", 
				"Construct an agent", 
				"Try these fan favorites", 
				"BI", 
				"Terminal");
	}

	@ParameterizedTest(name = "Verify title is visible: {0}")
	@MethodSource("pageTitles")
	void testPageComponents(String titleName, @PWPage Page page) {
		HomePageUtils.verifyTitleIsVisible(page, titleName);
	}

	@ParameterizedTest(name = "Verify Get Started button for section: {0}")
	@ValueSource(strings = { "Drag and drop blocks", "Develop in code", "Construct an agent" })
	void testGetStartedButtons(String sectionName, @PWPage Page page) {
		assertTrue(HomePageUtils.verifyBuildPageButtons(page, sectionName, "Get Started"));
	}
	
	@Test
	void testBrowseTemplatesBtn(@PWPage Page page) {
		HomePageUtils.verifyBuildPageButton(page, "Browse Templates");
		// TODO validate
	}
	
	@ParameterizedTest(name = "Verify System App: {0}")
	@ValueSource(strings = { "BI", "Terminal" })
	void testSystemApps(String appName, @PWPage Page page) {
		boolean isAppDisplayed = HomePageUtils.isSystemAppDisplayed(page, appName);
		Assertions.assertTrue(isAppDisplayed, "Created Application is not displayed in System Apps section"); // TODO
	}

	/////////// BUTTONS

//	@Test
	public void testClickLaunchPlayground(@PWPage Page page) {
		// TODO write test to click on "Launch Playground button"
	}
	


}
