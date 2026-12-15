package aicore.unit.playground;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.ModelTestUtils;
import aicore.utils.PlaygroundChatTestUtils;
import aicore.utils.PlaygroundChatTestUtils.ChatKind;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.TestResources;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import io.qameta.allure.Step;


public class PlaygroundChatNegativeTests extends AbstractPlaygroundChatTests {

	private static final Logger logger = LogManager.getLogger(PlaygroundChatNegativeTests.class);
	private static final String XSS_FLAG = "__pwXss";
	private static final String REVOKED_KEY = "Test@1234";
	private static final int OVER_LIMIT_PROMPT_LENGTH = 200_000;

	@ParameterizedTest(name = "Invalid input in a {0} chat is handled safely")
	@EnumSource(ChatKind.class)
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testInvalidInputIsHandledSafely(ChatKind kind, @PWPage Page page) {
		openNewChat(page, kind);
		verifyBlankPromptIsNotSent(page);
		verifyScriptContentIsNotExecuted(page, newChat());
		verifyOverLimitPromptIsHandled(page);
		verifyLoggedOutSessionIsSentToLogin(page);
	}

	@ParameterizedTest(name = "Denied microphone in a {0} chat shows a message")
	@EnumSource(ChatKind.class)
	@Tag(TestTags.REGRESSION)
	@Tag(TestTags.FE_BUG)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testDeniedMicrophoneShowsMessage(ChatKind kind, @PWPage Page page) {
		openNewChat(page, kind);
		verifyDeniedMicrophoneIsHandled(page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@Tag(TestTags.FE_BUG)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testInvalidAttachmentsAreRejected(@PWPage Page page) throws IOException {
		openNewChat(page, ChatKind.FILES);
		verifyInvalidAttachmentsAreRejected(page);
	}

	@ParameterizedTest(name = "Provider failure and cancelled delete in a {0} chat")
	@EnumSource(ChatKind.class)
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testProviderFailureAndCancelledDelete(ChatKind kind, @PWPage Page page) {
		String chatId = newChat();
		openNewChat(page, kind);
		logger.info("Creating the answered chat '{}' the checks work on", chatId);
		PlaygroundChatTestUtils.askFirstPrompt(page, chatId, kind);

		verifyCancelledDeleteKeepsTheChat(page, chatId);
		verifyUnavailableModelFailsSafely(page, kind);
	}

	@Step("Empty and whitespace-only prompts are not sent")
	private void verifyBlankPromptIsNotSent(Page page) {
		PlaygroundPageUtils.verifyButtonIsDisabled(page, PlaygroundChatTestUtils.ASK_BUTTON);
		PlaygroundPageUtils.enterPromptInTextarea(page, "   ");
		PlaygroundPageUtils.verifyPromptIsNotSent(page);
		PlaygroundPageUtils.verifyNoApplicationError(page);
		PlaygroundPageUtils.clearPrompt(page);
	}

	@Step("An unsupported file and an empty file are rejected")
	private void verifyInvalidAttachmentsAreRejected(Page page) throws IOException {
		Path unsupported = Files.createTempFile("auto", ".exe");
		Path empty = Files.createTempFile("empty", ".txt");
		try {
			Files.writeString(unsupported, "not a real executable");
			for (Path file : new Path[] { unsupported, empty }) {
				logger.info("Attaching the invalid file {}", file.getFileName());
				PlaygroundPageUtils.clickOnAddFilesButton(page);
				PlaygroundPageUtils.uploadFileInPlaygrounds(page, file);
				PlaygroundPageUtils.verifyAttachmentRejectedMessageShown(page);
			}
			// only the fixture file attached by the test stays attached
			PlaygroundPageUtils.verifyFileTileCount(page, "exe", 0);
			PlaygroundPageUtils.verifyFileTileCount(page, "txt", 1);
			PlaygroundPageUtils.verifyPromptBoxUsable(page);
		} finally {
			Files.deleteIfExists(unsupported);
			Files.deleteIfExists(empty);
		}
	}

	@Step("A denied microphone permission shows a message and typing still works")
	private void verifyDeniedMicrophoneIsHandled(Page page) {
		PlaygroundPageUtils.clickOnRecordButton(page);
		PlaygroundPageUtils.verifyMicrophoneMessageShown(page);
		PlaygroundPageUtils.verifyPromptBoxUsable(page);
	}

	@Step("HTML and script text is not executed")
	private void verifyScriptContentIsNotExecuted(Page page, String chatId) {
		String payload = PlaygroundChatTestUtils.prompt(chatId,
				"<img src=x onerror=\"window." + XSS_FLAG + "=1\"><script>window." + XSS_FLAG + "=1</script>");
		PlaygroundPageUtils.enterPromptInTextarea(page, payload);
		PlaygroundPageUtils.clickOnChatInterfaceButton(page, PlaygroundChatTestUtils.ASK_BUTTON);
		page.waitForURL(Pattern.compile(".*#/room/.*"));
		PlaygroundPageUtils.verifyScriptNotExecuted(page, XSS_FLAG);
		PlaygroundPageUtils.verifyNoApplicationError(page);
	}

	@Step("A prompt over the model limit shows a message and the chat stays usable")
	private void verifyOverLimitPromptIsHandled(Page page) {
		PlaygroundPageUtils.pastePrompt(page, "a".repeat(OVER_LIMIT_PROMPT_LENGTH));
		PlaygroundPageUtils.clickOnChatInterfaceButton(page, PlaygroundChatTestUtils.ASK_BUTTON);
		PlaygroundPageUtils.verifyErrorMessageShown(page);
		PlaygroundPageUtils.verifyNoApplicationError(page);
		PlaygroundPageUtils.verifyPromptBoxUsable(page);
	}

	@Step("A logged-out session is sent to login and shows no chat data")
	private void verifyLoggedOutSessionIsSentToLogin(Page page) {
		String playgroundUrl = page.url();
		HomePageUtils.navigateToHomePage(page);
		logout(page);
		page.navigate(playgroundUrl);
		PlaygroundPageUtils.verifyRedirectedToLogin(page);
	}

	@Step("Cancelling the delete confirmation keeps the chat")
	private void verifyCancelledDeleteKeepsTheChat(Page page, String chatId) {
		PlaygroundPageUtils.openAllChats(page);
		PlaygroundPageUtils.searchAllChats(page, chatId);
		PlaygroundPageUtils.clickOnDeleteChat(page, chatId);
		PlaygroundPageUtils.cancelChatDeletion(page);
		PlaygroundPageUtils.verifyChatListed(page, chatId);
	}

	@Step("A model with a revoked key fails safely and another model still works")
	private void verifyUnavailableModelFailsSafely(Page page, ChatKind kind) {
		String revokedModel = "RevokedModel" + CommonUtils.getTimeStampName();
		ModelTestUtils.addModel(page, TestResources.MODEL_OPEN_AI, TestResources.MDL_OPEN_AI_GPT_4_1, revokedModel,
				REVOKED_KEY);
		trackExtraModel(revokedModel);

		openNewChat(page, kind, revokedModel);
		PlaygroundPageUtils.enterPromptInTextarea(page, PlaygroundChatTestUtils.OK_PROMPT);
		PlaygroundPageUtils.clickOnChatInterfaceButton(page, PlaygroundChatTestUtils.ASK_BUTTON);
		PlaygroundPageUtils.verifyErrorMessageShown(page);
		PlaygroundPageUtils.verifySecretNotShown(page, REVOKED_KEY);

		PlaygroundPageUtils.selectChatModel(page, modelName);
		String answer = PlaygroundChatTestUtils.ask(page, PlaygroundChatTestUtils.OK_PROMPT);
		PlaygroundChatTestUtils.assertAnswerContains(answer, "OK");
	}
}
