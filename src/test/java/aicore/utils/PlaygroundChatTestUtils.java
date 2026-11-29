package aicore.utils;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Page;

import io.qameta.allure.Step;

public class PlaygroundChatTestUtils {

	public enum ChatKind {
		MODEL, AGENT, FILES
	}

	public static final String ASK_BUTTON = "Ask the AI";
	public static final String OK_PROMPT = "Reply with the word OK";
	public static final String FILE_PROMPT = "Which fruit is mentioned in Hello.txt?";
	public static final String FILE_ANSWER = "pineapple";

	public static String newChatId() {
		return CommonUtils.getTimeStampName();
	}

	public static String prompt(String chatId, String text) {
		return chatId + " " + text;
	}

	@Step("Open a new {kind} chat with model '{modelName}'")
	public static void openNewChat(Page page, ChatKind kind, String modelName, String agentName) {
		PlaygroundTestUtils.openPlayground(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		if (kind == ChatKind.AGENT) {
			PlaygroundPageUtils.clickOnWorkspaceButton(page);
			PlaygroundPageUtils.selectWorkspaceChatFromList(page, agentName);
			PlaygroundPageUtils.verifyWorkspaceSelectedInNewChat(page, agentName);
		}
		if (kind == ChatKind.FILES) {
			attachFile(page, TestResources.HELLO_TXT);
		}
		PlaygroundPageUtils.selectChatModel(page, modelName);
	}

	@Step("Attach file '{resource}' to the chat")
	public static void attachFile(Page page, String resource) {
		PlaygroundPageUtils.clickOnAddFilesButton(page);
		assertTrue(PlaygroundPageUtils.selectOption(page, "Add Documents"), "'Add Documents' is not in the menu");
		PlaygroundPageUtils.uploadFileInPlaygrounds(page, resource);
		String fileName = resource.substring(resource.lastIndexOf('/') + 1);
		String fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
		String shown = PlaygroundPageUtils.verifyUploadedFile(page, fileType);
		assertTrue(shown.toLowerCase().contains(fileName.toLowerCase()),
				"Expected the attachment '" + fileName + "' but the UI shows '" + shown + "'");
	}

	@Step("Send the prompt and read the answer")
	public static String ask(Page page, String prompt) {
		int answersBefore = PlaygroundPageUtils.getAnswerCount(page);
		PlaygroundPageUtils.enterPromptInTextarea(page, prompt);
		PlaygroundPageUtils.clickOnChatInterfaceButton(page, ASK_BUTTON);
		return PlaygroundPageUtils.waitForNewModelAnswer(page, answersBefore);
	}

	@Step("Ask first prompt '{chatId}'")
	public static String askFirstPrompt(Page page, String chatId, ChatKind kind) {
		return ask(page, prompt(chatId, kind == ChatKind.FILES ? FILE_PROMPT : OK_PROMPT));
	}

	public static String expectedAnswer(ChatKind kind) {
		return kind == ChatKind.FILES ? FILE_ANSWER : "OK";
	}

	@Step("Assert answer contains '{answer}' '{expected}'")
	public static void assertAnswerContains(String answer, String expected) {
		assertTrue(answer.toLowerCase().contains(expected.toLowerCase()),
				"Expected the answer to contain '" + expected + "' but it was: " + answer);
	}

	@Step("Delete chat '{chatId}' from All chats")
	public static void deleteChat(Page page, String chatId) {
		PlaygroundPageUtils.openAllChats(page);
		PlaygroundPageUtils.searchAllChats(page, chatId);
		PlaygroundPageUtils.clickOnDeleteChat(page, chatId);
		PlaygroundPageUtils.confirmChatDeletion(page);
	}

	@Step("Verify chat '{chatId}' is gone from All chats and from the sidebar search")
	public static void verifyChatDeleted(Page page, String chatId) {
		PlaygroundPageUtils.openAllChats(page);
		PlaygroundPageUtils.searchAllChats(page, chatId);
		PlaygroundPageUtils.verifyChatNotListed(page, chatId);
		PlaygroundPageUtils.searchSidebarChats(page, chatId);
		PlaygroundPageUtils.verifySidebarHasNoChats(page);
	}
}
