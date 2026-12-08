package aicore.unit.playground;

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

public class PlaygroundChatSmokeTests extends AbstractPlaygroundChatTests {

	private static final Logger logger = LogManager.getLogger(PlaygroundChatSmokeTests.class);

	@Test
	@Tag(TestTags.SMOKE)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testModelChatLifecycle(@PWPage Page page) {
		verifyChatLifecycle(page, ChatKind.MODEL);
	}

	@Test
	@Tag(TestTags.SMOKE)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testAgentChatLifecycle(@PWPage Page page) {
		verifyChatLifecycle(page, ChatKind.AGENT);
	}

	@Test
	@Tag(TestTags.SMOKE)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testChatWithFilesLifecycle(@PWPage Page page) {
		verifyChatLifecycle(page, ChatKind.FILES);
	}

	@Step("Verify chat lifecycle")
	private void verifyChatLifecycle(Page page, ChatKind kind) {
		String chatId = newChat();
		logger.info("Starting a {} chat '{}'", kind, chatId);
		openNewChat(page, kind);

		logger.info("Sending the first prompt and waiting for the answer");
		String answer = PlaygroundChatTestUtils.askFirstPrompt(page, chatId, kind);
		PlaygroundChatTestUtils.assertAnswerContains(answer, PlaygroundChatTestUtils.expectedAnswer(kind));

		logger.info("Verifying chat '{}' is listed in All chats", chatId);
		PlaygroundPageUtils.openAllChats(page);
		PlaygroundPageUtils.searchAllChats(page, chatId);
		PlaygroundPageUtils.verifyChatListed(page, chatId);

		logger.info("Deleting chat '{}'", chatId);
		PlaygroundChatTestUtils.deleteChat(page, chatId);
		forgetChat(chatId);
		PlaygroundChatTestUtils.verifyChatDeleted(page, chatId);
	}
}
