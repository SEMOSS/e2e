package aicore.unit.playground;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.PlaygroundTestUtils;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;

public class PlaygroundHomeTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundHomeTests.class);
	private static final String WELCOME_TITLE = "Welcome";
	private static final String ATTACH_BUTTON = "Add files, agents, and more";
	private static final String RECORD_BUTTON = "Record the Model";
	private static final String ASK_BUTTON = "Ask the AI";

	@BeforeEach
	void setup(@PWPage Page page) {
		logger.info("BEFORE EACH: logging in as native admin");
		loginNativeAdmin(page);
	}

	@AfterEach
	void teardown(@PWPage Page page) {
		logger.info("AFTER EACH: logging out");
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	void testPlaygroundHomeTitlesAndButtons(@PWPage Page page) {
		logger.info("Opening Playground");
		PlaygroundTestUtils.openPlayground(page);
		logger.info("Verifying the '{}' title", WELCOME_TITLE);
		PlaygroundPageUtils.verifyTitleIsVisible(page, WELCOME_TITLE);
		logger.info("Verifying the '{}' and '{}' buttons", ATTACH_BUTTON, RECORD_BUTTON);
		PlaygroundPageUtils.verifyButtonIsVisible(page, ATTACH_BUTTON);
		PlaygroundPageUtils.verifyButtonIsVisible(page, RECORD_BUTTON);
		logger.info("Verifying the prompt placeholder");
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		logger.info("Verifying '{}' is disabled while the prompt is empty", ASK_BUTTON);
		PlaygroundPageUtils.verifyButtonIsDisabled(page, ASK_BUTTON);
		logger.info("Entering a prompt and verifying '{}' is enabled", ASK_BUTTON);
		PlaygroundPageUtils.enterPromptInTextarea(page, "What is SEMOSS?");
		PlaygroundPageUtils.verifyButtonIsEnabled(page, ASK_BUTTON);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	void testConfigurationMenuOpensFromHome(@PWPage Page page) {
		logger.info("Opening Playground");
		PlaygroundTestUtils.openPlayground(page);
		//bug in setting 
		logger.info("Opening the configuration menu via '{}'", PlaygroundTestUtils.OPEN_SETTINGS_BUTTON);
		PlaygroundPageUtils.clickOnOpenConfigurationMenuButton(page, PlaygroundTestUtils.OPEN_SETTINGS_BUTTON);
		logger.info("Verifying the configuration menu is opened");
		PlaygroundPageUtils.verifyConfigurationMenuIsOpened(page);
	}
}
