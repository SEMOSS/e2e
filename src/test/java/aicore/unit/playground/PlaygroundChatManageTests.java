package aicore.unit.playground;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.utils.PlaygroundChatTestUtils;
import aicore.utils.PlaygroundChatTestUtils.ChatKind;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.PlaygroundTestUtils;
import aicore.utils.TestResources;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import io.qameta.allure.Step;

public class PlaygroundChatManageTests extends AbstractPlaygroundChatTests {

	private static final Logger logger = LogManager.getLogger(PlaygroundChatManageTests.class);
	private static final String UNKNOWN_SEARCH_TERM = "zzz_none";

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testManageAgentChats(@PWPage Page page) {
		verifyChatsCanBeManaged(page, ChatKind.AGENT);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testManageChatWithFilesChats(@PWPage Page page) {
		verifyChatsCanBeManaged(page, ChatKind.FILES);
	}

	@Step("Verify chats can be managed")
	private void verifyChatsCanBeManaged(Page page, ChatKind kind) {
		String olderChatId = newChat();
		String newerChatId = newChat();

		logger.info("Creating two {} chats '{}' and '{}'", kind, olderChatId, newerChatId);
		openNewChat(page, kind);
		String olderAnswer = PlaygroundChatTestUtils.askFirstPrompt(page, olderChatId, kind);
		openNewChat(page, kind);
		PlaygroundChatTestUtils.askFirstPrompt(page, newerChatId, kind);

		logger.info("Verifying All chats lists both chats, newest first");
		PlaygroundPageUtils.openAllChats(page);
		PlaygroundPageUtils.verifyChatListed(page, olderChatId);
		PlaygroundPageUtils.verifyChatListed(page, newerChatId);
		PlaygroundPageUtils.verifyChatOrder(page, newerChatId, olderChatId);

		logger.info("Searching All chats by a chat name and by an unknown term");
		PlaygroundPageUtils.searchAllChats(page, olderChatId);
		PlaygroundPageUtils.verifyChatListed(page, olderChatId);
		PlaygroundPageUtils.verifyChatNotListed(page, newerChatId);
		PlaygroundPageUtils.searchAllChats(page, UNKNOWN_SEARCH_TERM);
		PlaygroundPageUtils.verifyNoChatsFound(page);

		logger.info("Reopening the older chat '{}'", olderChatId);
		PlaygroundPageUtils.searchAllChats(page, olderChatId);
		PlaygroundPageUtils.openChatFromAllChats(page, olderChatId);
		PlaygroundPageUtils.verifyAnswerCount(page, 1);
		assertEquals(olderAnswer, PlaygroundPageUtils.getAnswerText(page, 0), "The reopened chat shows a different history");

		logger.info("Collapsing and expanding the sidebar, then going Home");
		PlaygroundPageUtils.openSideBar(page);
		PlaygroundPageUtils.verifySidebarExpanded(page, true);
		PlaygroundPageUtils.toggleSidebar(page);
		PlaygroundPageUtils.verifySidebarExpanded(page, false);
		PlaygroundPageUtils.toggleSidebar(page);
		PlaygroundPageUtils.verifySidebarExpanded(page, true);
		PlaygroundPageUtils.clickOnGoHome(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);

		logger.info("Taking the tour and closing it");
		PlaygroundPageUtils.launchTour(page);
		PlaygroundPageUtils.verifyTourHasSteps(page);
		PlaygroundPageUtils.skipTourButton(page);

		logger.info("Opening the user menu");
		PlaygroundPageUtils.verifyUserMenu(page);

		logger.info("Signing in as a second user to verify the chats are not visible");
		signInAsAuthor(page);
		PlaygroundTestUtils.openPlayground(page);
		PlaygroundPageUtils.openAllChats(page);
		PlaygroundPageUtils.verifyChatNotListed(page, olderChatId);
		PlaygroundPageUtils.verifyChatNotListed(page, newerChatId);
		signInAsNativeAdmin(page);

		logger.info("Deleting both chats");
		PlaygroundTestUtils.openPlayground(page);
		deleteAndVerify(page, olderChatId);
		deleteAndVerify(page, newerChatId);
	}

	@Step("Delete and verify '{chatId}'")
	private void deleteAndVerify(Page page, String chatId) {
		PlaygroundChatTestUtils.deleteChat(page, chatId);
		forgetChat(chatId);
		PlaygroundChatTestUtils.verifyChatDeleted(page, chatId);
	}
}
