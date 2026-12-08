package aicore.unit.playground;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.ModelTestUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.PlaygroundTestUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;

public class PlaygroundChatTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundChatTests.class);
	private static final String ASK_BUTTON = "Ask the AI";
	private final String modelName = TestResources.LLAMA3_70B_INSTRUCT_NAME;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("BEFORE EACH: uploading model {}", modelName);
		ModelTestUtils.uploadModelZip(page, modelName, TestResources.LLAMA3_70B_INSTRUCT_ZIP);
		logger.info("BEFORE EACH: model {} uploaded", modelName);
	}

	@AfterEach
	void teardown(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("AFTER EACH: deleting model {}", modelName);
		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelName));
		logout(page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testChatPromptValidations(@PWPage Page page) {
		logger.info("Opening Playground");
		HomePageUtils.navigateToHomePage(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		PlaygroundPageUtils.closeTourButton(page);
		logger.info("Playground opened, verifying prompt box");
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		PlaygroundPageUtils.verifyButtonIsDisabled(page, ASK_BUTTON);
		logger.info("Entering prompt and verifying '{}' is enabled", ASK_BUTTON);
		PlaygroundPageUtils.enterPromptInTextarea(page, "tell me a joke");
		PlaygroundPageUtils.verifyButtonIsEnabled(page, ASK_BUTTON);

		logger.info("Submitting prompt, waiting for the model response");
		PlaygroundPageUtils.clickOnChatInterfaceButton(page, ASK_BUTTON);
		PlaygroundPageUtils.waitForModelResponse(page);
		PlaygroundPageUtils.verifyModelResponseDisplayed(page);
		logger.info("Model response displayed");
		PlaygroundPageUtils.clickOnSidebarToggleButton(page);
	}
}
