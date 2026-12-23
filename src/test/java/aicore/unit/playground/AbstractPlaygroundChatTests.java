package aicore.unit.playground;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.ModelTestUtils;
import aicore.utils.PlaygroundChatTestUtils;
import aicore.utils.PlaygroundChatTestUtils.ChatKind;
import aicore.utils.PlaygroundTestUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import io.qameta.allure.Step;


// every subclass chats with the Llama model; @Tag is inherited, so excluding needsLlm skips them all
@Tag(TestTags.NEEDS_LLM)
public abstract class AbstractPlaygroundChatTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(AbstractPlaygroundChatTests.class);
	private static final String AGENT_DESCRIPTION = "Agent created by automation script";

	protected final String modelName = TestResources.LLAMA3_70B_INSTRUCT_NAME;
	private final List<String> chatIds = new ArrayList<>();
	private final List<String> extraModelNames = new ArrayList<>();
	private String agentName;

	@BeforeEach
	void setup(@PWPage Page page) {
		logger.info("BEFORE EACH: logging in as native admin");
		loginNativeAdmin(page);
		logger.info("BEFORE EACH: uploading model {}", modelName);
		ModelTestUtils.uploadModelZip(page, modelName, TestResources.LLAMA3_70B_INSTRUCT_ZIP);
		logger.info("BEFORE EACH: model {} uploaded", modelName);
	}

	@AfterEach
	void teardown(@PWPage Page page) {
		logger.info("AFTER EACH: logging in as native admin");
		loginNativeAdmin(page);
		chatIds.forEach(chatId -> quietly("delete chat " + chatId, () -> {
			HomePageUtils.navigateToHomePage(page);
			PlaygroundTestUtils.openPlayground(page);
			PlaygroundChatTestUtils.deleteChat(page, chatId);
		}));
		chatIds.clear();
		if (agentName != null) {
			quietly("delete agent " + agentName, () -> PlaygroundTestUtils.deleteWorkspace(page, agentName));
			agentName = null;
		}
		extraModelNames.forEach(name -> assertTrue(
				CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL, name)));
		extraModelNames.clear();
		logger.info("AFTER EACH: deleting model {}", modelName);
		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelName));
		logger.info("AFTER EACH: logging out");
		logout(page);
	}

	private static void quietly(String what, Runnable action) {
		try {
			action.run();
		} catch (Exception e) {
			logger.warn("Clean-up failed to {}", what, e);
		}
	}

	protected String newChat() {
		String chatId = PlaygroundChatTestUtils.newChatId();
		chatIds.add(chatId);
		return chatId;
	}

	protected void forgetChat(String chatId) {
		chatIds.remove(chatId);
	}

	@Step("Create agent")
	protected void createAgent(Page page) {
		agentName = "PlaygroundChatAgent" + CommonUtils.getTimeStampName();
		logger.info("Creating agent '{}'", agentName);
		PlaygroundTestUtils.createWorkspace(page, agentName, AGENT_DESCRIPTION);
	}

	@Step("Upload extra model '{name}' '{zip}'")
	protected void uploadExtraModel(Page page, String name, String zip) {
		logger.info("Uploading extra model {}", name);
		ModelTestUtils.uploadModelZip(page, name, zip);
		extraModelNames.add(name);
	}

	protected void trackExtraModel(String name) {
		extraModelNames.add(name);
	}

	@Step("Open new chat")
	protected void openNewChat(Page page, ChatKind kind) {
		openNewChat(page, kind, modelName);
	}

	@Step("Open new chat '{chatModelName}'")
	protected void openNewChat(Page page, ChatKind kind, String chatModelName) {
		if (kind == ChatKind.AGENT && agentName == null) {
			createAgent(page);
		}
		PlaygroundChatTestUtils.openNewChat(page, kind, chatModelName, agentName);
	}

	@Step("Switch user")
	protected void switchUser(Page page, Consumer<Page> login) {
		HomePageUtils.navigateToHomePage(page);
		logout(page);
		login.accept(page);
	}

	@Step("Sign in as author")
	protected void signInAsAuthor(Page page) {
		switchUser(page, this::loginAuthor);
	}

	@Step("Sign in as native admin")
	protected void signInAsNativeAdmin(Page page) {
		switchUser(page, this::loginNativeAdmin);
	}
}
