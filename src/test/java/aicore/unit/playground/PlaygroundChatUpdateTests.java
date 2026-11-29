package aicore.unit.playground;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.utils.PlaygroundChatTestUtils;
import aicore.utils.PlaygroundChatTestUtils.ChatKind;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.TestResources;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import io.qameta.allure.Step;

public class PlaygroundChatUpdateTests extends AbstractPlaygroundChatTests {

	private static final Logger logger = LogManager.getLogger(PlaygroundChatUpdateTests.class);
	private static final String ROUGH_PROMPT = "tell me abt cats";
	private static final String FOLLOW_UP = "Repeat your last answer in capital letters";

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@ResourceUploadLock(TestResources.PERPLEXITY_ZIP)
	void testUpdateModelChat(@PWPage Page page) {
		verifyChatCanBeUpdated(page, ChatKind.MODEL);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@ResourceUploadLock(TestResources.PERPLEXITY_ZIP)
	void testUpdateAgentChat(@PWPage Page page) {
		verifyChatCanBeUpdated(page, ChatKind.AGENT);
	}

	@Step("Verify chat can be updated")
	private void verifyChatCanBeUpdated(Page page, ChatKind kind) {
		String chatId = newChat();
		uploadExtraModel(page, TestResources.PERPLEXITY_NAME, TestResources.PERPLEXITY_ZIP);
		openNewChat(page, kind);

		logger.info("Sending the first prompt of chat '{}'", chatId);
		String firstAnswer = PlaygroundChatTestUtils.askFirstPrompt(page, chatId, kind);

		logger.info("Changing the model to '{}' and sending a follow-up that needs the history", TestResources.PERPLEXITY_NAME);
		PlaygroundPageUtils.selectChatModel(page, TestResources.PERPLEXITY_NAME);
		String followUpAnswer = PlaygroundChatTestUtils.ask(page, FOLLOW_UP);
		assertEquals(followUpAnswer.toUpperCase(), followUpAnswer, "The follow-up answer is not in capital letters");
		PlaygroundPageUtils.verifyAnswerCount(page, 2);
		assertEquals(firstAnswer, PlaygroundPageUtils.getAnswerText(page, 0), "The earlier answer changed");

		logger.info("Optimizing the rough prompt '{}'", ROUGH_PROMPT);
		PlaygroundPageUtils.enterPromptInTextarea(page, ROUGH_PROMPT);
		PlaygroundPageUtils.optimizePrompt(page, ROUGH_PROMPT);
		assertNotEquals(ROUGH_PROMPT, PlaygroundPageUtils.getPromptText(page), "The prompt was not rewritten");
		PlaygroundPageUtils.clearPrompt(page);
		PlaygroundPageUtils.verifyButtonIsDisabled(page, PlaygroundChatTestUtils.ASK_BUTTON);

		logger.info("Adding a file to the running chat");
		PlaygroundChatTestUtils.attachFile(page, TestResources.HELLO_TXT);
		String fileAnswer = PlaygroundChatTestUtils.ask(page, PlaygroundChatTestUtils.FILE_PROMPT);
		PlaygroundChatTestUtils.assertAnswerContains(fileAnswer, PlaygroundChatTestUtils.FILE_ANSWER);

		logger.info("Starting and stopping a recording");
		PlaygroundPageUtils.clickOnRecordButton(page);
		PlaygroundPageUtils.clickOnRecordButton(page);
		PlaygroundPageUtils.verifyPromptBoxUsable(page);

		logger.info("Opening a new chat to verify the history is not shared");
		PlaygroundPageUtils.clickOnNewChat(page);
		PlaygroundPageUtils.verifyAnswerCount(page, 0);

		logger.info("Reloading and reopening chat '{}' from All chats", chatId);
		page.reload();
		PlaygroundPageUtils.openAllChats(page);
		PlaygroundPageUtils.searchAllChats(page, chatId);
		PlaygroundPageUtils.openChatFromAllChats(page, chatId);
		PlaygroundPageUtils.verifyAnswerCount(page, 3);
		assertEquals(firstAnswer, PlaygroundPageUtils.getAnswerText(page, 0), "The first answer was not kept in order");
		assertEquals(followUpAnswer, PlaygroundPageUtils.getAnswerText(page, 1), "The follow-up answer was not kept in order");
		assertEquals(fileAnswer, PlaygroundPageUtils.getAnswerText(page, 2), "The file answer was not kept in order");
	}
}
