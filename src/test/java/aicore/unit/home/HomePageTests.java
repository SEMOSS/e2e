package aicore.unit.home;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.framework.UrlUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;

public class HomePageTests extends AbstractPlaywrightTestBase {

	/** Section titles of the build page ("BI" and "Terminal" are checked as system app cards below) */
	private static final List<String> PAGE_TITLES = List.of("Experiment with AI in the Playground",
			"Get started with our tool", "Drag and drop blocks", "Develop in code", "Construct an agent",
			"Try these fan favorites");
	private static final List<String> GET_STARTED_SECTIONS = List.of("Drag and drop blocks", "Develop in code",
			"Construct an agent");
	private static final List<String> SYSTEM_APPS = List.of("BI", "Terminal");

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	/**
	 * The build page and the main menu after one login (replaces testBuildPage and MainMenuTests#testMainMenuEntries).
	 * The sections run in order; the first failure ends the test.
	 */
	@Test
	@DisplayName("Build page titles, Get Started buttons, system apps and templates; each main menu entry opens its page")
	void testBuildPageAndMainMenu(@PWPage Page page) {
		buildPage(page);
		mainMenuEntries(page);
	}

	/** Titles, Get Started buttons and system apps of the build page */
	private void buildPage(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnHome(page);
		HomePageUtils.clickOnBuildButton(page);
		List<Steps.Step> checks = new ArrayList<>();
		for (String titleName : PAGE_TITLES) {
			checks.add(Steps.step("Title " + titleName, () -> HomePageUtils.verifyTitleIsVisible(page, titleName)));
		}
		for (String sectionName : GET_STARTED_SECTIONS) {
			checks.add(Steps.step("Get Started button of " + sectionName, () -> assertTrue(HomePageUtils.verifyBuildPageButtons(page, sectionName, "Get Started"),
					"Get Started button not visible for section: " + sectionName)));
		}
		for (String appName : SYSTEM_APPS) {
			checks.add(Steps.step("System app " + appName, () -> assertTrue(HomePageUtils.isSystemAppDisplayed(page, appName),
					"System app is not displayed in the System Apps section: " + appName)));
		}
		// last: it opens the templates page and goes back
		checks.add(Steps.step("Browse Templates button",
				() -> HomePageUtils.verifyBuildPageButton(page, "Browse Templates")));
		Steps.run(checks);
	}

	/**
	 * The former MainMenuTests#testMainMenuEntries: each main menu entry opens its page; one check per entry, in
	 * order; the first failure ends the test
	 */
	private void mainMenuEntries(Page page) {
		Steps.run(
				menuEntry(page, "App Library", MainMenuUtils::clickOnOpenAppLibrary, "#/app"),
				menuEntry(page, "Model", MainMenuUtils::clickOnOpenModel, "#/model"),
				menuEntry(page, "Database", MainMenuUtils::clickOnOpenDatabase, "#/database"),
				menuEntry(page, "Vector", MainMenuUtils::clickOnOpenVector, "#/vector"),
				menuEntry(page, "Function", MainMenuUtils::clickOnOpenFunction, "#/function"),
				menuEntry(page, "Storage", MainMenuUtils::clickOnOpenStorage, "#/storage"),
				menuEntry(page, "Guardrail", MainMenuUtils::clickOnGuardrail, "#/guardrail"),
				menuEntry(page, "Settings", MainMenuUtils::clickOnOpenSettings, "#/settings"));
	}

	/** Opens the main menu, clicks the entry and checks the page it opened (waits for the URL) */
	private Steps.Step menuEntry(Page page, String entry, Consumer<Page> clickEntry, String expectedPath) {
		return Steps.step("Main menu entry " + entry + " opens " + expectedPath, () -> {
			MainMenuUtils.openMainMenu(page);
			clickEntry.accept(page);
			assertThat(page).hasURL(UrlUtils.getUrl(expectedPath));
		});
	}
}
