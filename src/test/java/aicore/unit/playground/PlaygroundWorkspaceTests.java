package aicore.unit.playground;

import aicore.utils.TestTags;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.framework.SemossApi;
import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.annotations.PWPage;

/**
 * Converted from Features/playground/PlaygroundWorkspace.feature.
 *
 * One test on its own workspace (unique name), created through the UI; teardown deletes whatever the test created.
 */
@Tag(TestTags.REGRESSION)
public class PlaygroundWorkspaceTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundWorkspaceTests.class);

	private static final String PROMPT_PLACEHOLDER = "How can I help you today?";
	private static final String WORKSPACE_DESCRIPTION = "Workspace created by automation script";
	private static final String UPDATED_WORKSPACE_DESCRIPTION = "Workspace updated by automation script";
	private static final Pattern UUID = Pattern
			.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

	/** This test's workspace names (fresh instance per test) */
	private final String workspaceName = "PlaygroundWorkspace" + CommonUtils.getTimeStampName();
	private final String updatedWorkspaceName = workspaceName + " Updated";
	/** Workspaces this test created, deleted in teardown */
	private final List<String> createdWorkspaceIds = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		// The feature's Background also uploaded the Llama3 model, but no scenario chats or picks a model, so the
		// upload (and its global upload lock) is not needed for these workspace checks
		HomePageUtils.navigateToHomePage(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		for (String id : createdWorkspaceIds) {
			try {
				SemossApi.runPixel(page, "DeleteWorkspace(workspaceId=[\"" + id + "\"]);");
			} catch (RuntimeException e) {
				// already deleted by the test (delete workspace) or never fully created
				logger.debug("Workspace {} not deleted: {}", id, e.getMessage());
			}
		}
		// No catalog cleanup: the tests create no catalog. The feature's "@DeleteCreatedTestApp." tag (trailing
		// period) never matched the app-delete hook, and these scenarios create no app, so there is no app cleanup.
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	/**
	 * The workspace scenarios on one workspace after one login (replaces addWorkspace, switchWorkspace, editWorkspace,
	 * searchWorkspace and deleteWorkspace, which each created their own workspace). The workspace is added through
	 * the UI, then switched to, searched and edited, each from a freshly opened playground; the delete scenario
	 * deletes a second workspace created through the API. One check per scenario, in order; the first failure ends
	 * the test.
	 */
	@Test
	@DisplayName("Validate Playground workspace validations - add, switch, search, edit and delete workspace")
	void workspaceScenarios(@PWPage Page page) {
		addWorkspace(page);
		switchWorkspace(page);
		searchWorkspace(page);
		editWorkspace(page);
		deleteWorkspace(page);
	}

	/** Opens the playground from the home page (closing the welcome tour) and checks the prompt box */
	private void openPlayground(Page page) {
		HomePageUtils.navigateToHomePage(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PROMPT_PLACEHOLDER);
	}

	/** Validate Playground workspace validatinos - add workspace */
	private void addWorkspace(Page page) {
		HomePageUtils.navigateToHomePage(page);
		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PROMPT_PLACEHOLDER);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.clickOnCreateNewWorkspaceButton(page);
		PlaygroundPageUtils.enterWorkspaceName(page, workspaceName);
		PlaygroundPageUtils.enterWorkspaceDescription(page, WORKSPACE_DESCRIPTION);
		PlaygroundPageUtils.clickOnNewCreateWorkspaceButton(page);
		PlaygroundPageUtils.verifyWorkspaceCreatedWithDescription(page, workspaceName, WORKSPACE_DESCRIPTION);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.selectWorkspaceFromList(page, workspaceName);
		PlaygroundPageUtils.verifyWorkspaceSelectedInList(page, workspaceName);
		// the selected workspace's page url carries its id; keep it for cleanup
		Matcher id = UUID.matcher(page.url());
		if (id.find()) {
			createdWorkspaceIds.add(id.group());
		} else {
			logger.warn("Could not read the id of workspace {} from {}; it will not be cleaned up", workspaceName,
					page.url());
		}
	}

	/** Validate Playground workspace validatinos - switch workspace */
	private void switchWorkspace(Page page) {
		openPlayground(page);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.selectWorkspaceChatFromList(page, workspaceName);
		PlaygroundPageUtils.verifyWorkspaceSelectionInMenu(page, workspaceName, "Add to your chat");
	}

	/** Validate Playground workspace validatinos - search workspace */
	private void searchWorkspace(Page page) {
		openPlayground(page);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.searchWorkspace(page, workspaceName);
		PlaygroundPageUtils.verifyWorkspaceDisplayedInSearchResults(page, workspaceName);
	}

	/** Validate Playground workspace validatinos - edit workspace; the workspace has the updated name afterwards */
	private void editWorkspace(Page page) {
		openPlayground(page);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.selectWorkspaceFromList(page, workspaceName);
		PlaygroundPageUtils.clickOnEditWorkspaceButton(page);
		PlaygroundPageUtils.enterWorkspaceName(page, updatedWorkspaceName);
		PlaygroundPageUtils.enterWorkspaceDescription(page, UPDATED_WORKSPACE_DESCRIPTION);
		// "Save button to save workspace changes" maps to the same create/save button in PlaygroundPage
		PlaygroundPageUtils.clickOnNewCreateWorkspaceButton(page);
		PlaygroundPageUtils.verifyWorkspaceCreatedWithDescription(page, updatedWorkspaceName,
				UPDATED_WORKSPACE_DESCRIPTION);
		PlaygroundPageUtils.selectWorkspaceFromList(page, updatedWorkspaceName);
		PlaygroundPageUtils.verifyWorkspaceSelectedInList(page, updatedWorkspaceName);
	}

	/**
	 * Validate Playground workspace validatinos - delete workspace: on a workspace created through the API for it (as
	 * the former deleteWorkspace did; the edited workspace is not reliably listed by its new name right away)
	 */
	private void deleteWorkspace(Page page) {
		String toDelete = workspaceName + " Delete";
		createWorkspace(page, toDelete);
		openPlayground(page);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.selectWorkspaceFromList(page, toDelete);
		PlaygroundPageUtils.clickOnDeleteWorkspaceButton(page);
		PlaygroundPageUtils.verifyWorkspaceDeleted(page, toDelete);
	}

	/** Precondition for the tests that use an existing workspace: create it through the API */
	private void createWorkspace(Page page, String name) {
		String id = SemossApi.runPixel(page, "AddWorkspace(name=[\"" + name + "\"], description=[\""
				+ WORKSPACE_DESCRIPTION + "\"]);").getAsString();
		createdWorkspaceIds.add(id);
	}
}
