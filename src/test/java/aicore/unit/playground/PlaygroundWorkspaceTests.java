package aicore.unit.playground;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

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
import io.qameta.allure.Step;

public class PlaygroundWorkspaceTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundWorkspaceTests.class);
	private static final String WORKSPACE_DESCRIPTION = "Workspace created by automation script";

	private final String modelName = TestResources.LLAMA3_70B_INSTRUCT_NAME;
	private String workspaceName;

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
		if (workspaceName != null) {
			logger.info("AFTER EACH: deleting workspace '{}'", workspaceName);
			try {
				PlaygroundTestUtils.deleteWorkspace(page, workspaceName);
			} catch (Exception e) {
				logger.warn("Failed to delete workspace '{}'", workspaceName, e);
			}
			workspaceName = null;
		}
		logger.info("AFTER EACH: deleting model {}", modelName);
		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelName));
		logger.info("AFTER EACH: logging out");
		logout(page);
	}

	private static String uniqueName(String base) {
		return base + CommonUtils.getTimeStampName();
	}

	@Step("Create workspace '{name}'")
	private void createWorkspace(Page page, String name) {
		logger.info("Creating workspace '{}'", name);
		PlaygroundTestUtils.createWorkspace(page, name, WORKSPACE_DESCRIPTION);
		workspaceName = name;
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testAddWorkspace(@PWPage Page page) {
		String name = uniqueName("PlaygroundWorkspaceAdd");
		createWorkspace(page, name);
		logger.info("Verifying workspace '{}' is created with its description", name);
		PlaygroundPageUtils.verifyWorkspaceCreatedWithDescription(page, name, WORKSPACE_DESCRIPTION);

		logger.info("Opening Playground");
		PlaygroundTestUtils.openPlayground(page);
		logger.info("Verifying the prompt placeholder");
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		logger.info("Clicking the workspace button");
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		logger.info("Selecting workspace '{}' from the list", name);
		PlaygroundPageUtils.selectWorkspaceFromList(page, name);
		logger.info("Verifying workspace '{}' is selected in the list", name);
		PlaygroundPageUtils.verifyWorkspaceSelectedInList(page, name);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testSwitchWorkspace(@PWPage Page page) {
		String name = uniqueName("PlaygroundWorkspaceSwitch");
		createWorkspace(page, name);

		logger.info("Opening Playground");
		PlaygroundTestUtils.openPlayground(page);
		logger.info("Verifying the prompt placeholder");
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		logger.info("Clicking the workspace button");
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		logger.info("Selecting the chat of workspace '{}'", name);
		PlaygroundPageUtils.selectWorkspaceChatFromList(page, name);
		logger.info("Verifying a new chat opens with workspace '{}' selected", name);
		PlaygroundPageUtils.verifyWorkspaceSelectedInNewChat(page, name);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testEditWorkspace(@PWPage Page page) {
		String updatedName = uniqueName("PlaygroundWorkspaceUpdated");
		String updatedDescription = "Workspace updated by automation script";
		createWorkspace(page, uniqueName("PlaygroundWorkspaceEdit"));

		logger.info("Opening Playground");
		PlaygroundTestUtils.openPlayground(page);
		logger.info("Verifying the prompt placeholder");
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		logger.info("Clicking the workspace button");
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		logger.info("Selecting workspace '{}' from the list", workspaceName);
		PlaygroundPageUtils.selectWorkspaceFromList(page, workspaceName);
		logger.info("Clicking the edit workspace button");
		PlaygroundPageUtils.clickOnEditWorkspaceButton(page);
		logger.info("Entering the updated name '{}'", updatedName);
		PlaygroundPageUtils.enterWorkspaceName(page, updatedName);
		logger.info("Entering the updated description");
		PlaygroundPageUtils.enterWorkspaceDescription(page, updatedDescription);
		logger.info("Saving the updated workspace");
		PlaygroundPageUtils.clickOnNewCreateWorkspaceButton(page);
		logger.info("Verifying workspace '{}' shows the updated description", updatedName);
		PlaygroundPageUtils.verifyWorkspaceCreatedWithDescription(page, updatedName, updatedDescription);

		logger.info("Reopening the Agents list to verify the changes were saved");
		PlaygroundTestUtils.openPlayground(page);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		// the list still shows the original name after a rename, so the agent is opened by it
		logger.info("Selecting workspace '{}' from the list", workspaceName);
		PlaygroundPageUtils.selectWorkspaceFromList(page, workspaceName);
		logger.info("Verifying workspace '{}' kept the updated description", updatedName);
		PlaygroundPageUtils.verifyWorkspaceCreatedWithDescription(page, updatedName, updatedDescription);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testSearchWorkspace(@PWPage Page page) {
		String name = uniqueName("PlaygroundWorkspaceSearch");
		createWorkspace(page, name);

		logger.info("Opening Playground");
		PlaygroundTestUtils.openPlayground(page);
		logger.info("Verifying the prompt placeholder");
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		logger.info("Clicking the workspace button");
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		logger.info("Searching for workspace '{}'", name);
		PlaygroundPageUtils.searchWorkspace(page, name);
		logger.info("Verifying workspace '{}' is displayed in the search results", name);
		PlaygroundPageUtils.verifyWorkspaceDisplayedInSearchResults(page, name);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void testDeleteWorkspace(@PWPage Page page) {
		String name = uniqueName("PlaygroundWorkspaceDelete");
		createWorkspace(page, name);

		logger.info("Opening Playground");
		PlaygroundTestUtils.openPlayground(page);
		logger.info("Verifying the prompt placeholder");
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PlaygroundTestUtils.PROMPT_PLACEHOLDER);
		logger.info("Clicking the workspace button");
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		logger.info("Selecting workspace '{}' from the list", name);
		PlaygroundPageUtils.selectWorkspaceFromList(page, name);
		logger.info("Clicking the delete workspace button");
		PlaygroundPageUtils.clickOnDeleteWorkspaceButton(page);
		workspaceName = null;
		logger.info("Verifying workspace '{}' is deleted", name);
		PlaygroundPageUtils.verifyWorkspaceDeleted(page, name);
	}
}
