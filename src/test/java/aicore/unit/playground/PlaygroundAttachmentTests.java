package aicore.unit.playground;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;

public class PlaygroundAttachmentTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundAttachmentTests.class);
	private static final String SUMMARY_PROMPT = "Give me a summary of what is in this file";
	private static final String ASK_BUTTON = "Ask the AI";

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("Logged in as native admin, verifying Playground banner on Home");
		assertThat(page.getByRole(AriaRole.HEADING,
				new Page.GetByRoleOptions().setName("Experiment with AI in the Playground").setExact(true))).isVisible();
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logger.info("Tearing down: returning Home and logging out");
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@ParameterizedTest(name = "Playground upload attachments: {0}")
	@DisplayName("TC01_Playground upload attachments")
	@ValueSource(strings = { TestResources.EMPLOYEE_XLSX, TestResources.IMAGE_PNG, TestResources.MCP_ZIP,
			TestResources.TEST_TXT, TestResources.CUCUMBERREPORT_HTML, TestResources.DUMMY_PDF })
	void testUploadAttachments(String fileName, @PWPage Page page) {
		logger.info("Launching Playground to upload: {}", fileName);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.clickOnAddFilesButton(page);
		String optionName = "Add Documents";
		boolean isOptionDisplay = PlaygroundPageUtils.selectOption(page, optionName);
		Assertions.assertTrue(isOptionDisplay, "Option '" + optionName + "' is not visible in the Option settings.");

		PlaygroundPageUtils.uploadFileInPlaygrounds(page, fileName);
		logger.info("Uploaded file, verifying it is listed in the chat");
		String fileType = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
		String actualFileName = PlaygroundPageUtils.verifyUploadedFile(page, fileType);
		
		String expectedFileName = fileName;
		if (fileName.contains("/")) {
			expectedFileName = fileName.substring(fileName.lastIndexOf("/") + 1);
		} 
		
		Assertions.assertTrue(actualFileName != null && actualFileName.toLowerCase().contains(expectedFileName.toLowerCase()),
				"File upload verification failed. Expected File: " + expectedFileName + " Actual File from UI: "
						+ actualFileName);
		logger.info("Verified uploaded file: {}", actualFileName);

		PlaygroundPageUtils.enterPromptInTextarea(page, SUMMARY_PROMPT);
		PlaygroundPageUtils.clickOnChatInterfaceButton(page, ASK_BUTTON);
		logger.info("Prompt submitted, waiting for the model answer");
		String answer = PlaygroundPageUtils.waitForModelAnswer(page);
		logger.info("Model answer received ({} characters)", answer.length());
		Assertions.assertFalse(answer.isEmpty(), "No answer was returned for the prompt: " + SUMMARY_PROMPT);
	}
}
