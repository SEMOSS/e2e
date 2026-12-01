package aicore.unit.playground;

import aicore.utils.TestTags;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.CatalogSetupUtils;

/**
 * Converted from Features/playground/PlaygroundWorkspace.feature.
 *
 * Each test works on its own workspace (unique name): the add test creates it through the UI, the others create it
 * through the API first, and teardown deletes whatever the test created, so the tests run in any order or alone.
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
		TestResourceTrackerHelper.getInstance().clearCatalogResources();

		loginAdmin(page);
		// Background: Validate Playground workspace - creation/deletion/editing/searching/switching workspace
		// the model, through the API (setup, not under test)
		CatalogSetupUtils.uploadCatalogZip(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL,
				TestResources.LLAMA3_70B_INSTRUCT_NAME, TestResources.LLAMA3_70B_INSTRUCT_ZIP);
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
		// @DeleteTestCatalog. The feature's "@DeleteCreatedTestApp." tag (trailing period) never matched the
		// app-delete hook, and these scenarios create no app, so there is no app cleanup.
		deleteTrackedCatalogs(page);
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@DisplayName("Validate Playground workspace validatinos - add workspace")
	void addWorkspace(@PWPage Page page) {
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

	@Test
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@DisplayName("Validate Playground workspace validatinos - switch workspace")
	void switchWorkspace(@PWPage Page page) {
		createWorkspace(page);
		HomePageUtils.navigateToHomePage(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PROMPT_PLACEHOLDER);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.selectWorkspaceChatFromList(page, workspaceName);
		PlaygroundPageUtils.verifyWorkspaceSelectionInMenu(page, workspaceName, "Add to your chat");
	}

	@Test
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@DisplayName("Validate Playground workspace validatinos - edit workspace")
	void editWorkspace(@PWPage Page page) {
		createWorkspace(page);
		HomePageUtils.navigateToHomePage(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PROMPT_PLACEHOLDER);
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

	@Test
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@DisplayName("Validate Playground workspace validatinos - search workspace")
	void searchWorkspace(@PWPage Page page) {
		createWorkspace(page);
		HomePageUtils.navigateToHomePage(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PROMPT_PLACEHOLDER);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.searchWorkspace(page, workspaceName);
		PlaygroundPageUtils.verifyWorkspaceDisplayedInSearchResults(page, workspaceName);
	}

	@Test
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@DisplayName("Validate Playground workspace validatinos - delete workspace")
	void deleteWorkspace(@PWPage Page page) {
		createWorkspace(page);
		HomePageUtils.navigateToHomePage(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.verifyTextareaPlaceholder(page, PROMPT_PLACEHOLDER);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.selectWorkspaceFromList(page, workspaceName);
		PlaygroundPageUtils.clickOnDeleteWorkspaceButton(page);
		PlaygroundPageUtils.verifyWorkspaceDeleted(page, workspaceName);
	}


	/** Precondition for the tests that use an existing workspace: create it through the API */
	private void createWorkspace(Page page) {
		String id = SemossApi.runPixel(page, "AddWorkspace(name=[\"" + workspaceName + "\"], description=[\""
				+ WORKSPACE_DESCRIPTION + "\"]);").getAsString();
		createdWorkspaceIds.add(id);
	}

	/** Deletes the catalogs created by this test */
	private void deleteTrackedCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (id != null && !id.isBlank()) {
					boolean deleted = CommonUtils.deleteCatalogForCleanup(page, id);
					if (deleted) {
						logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
					} else {
						logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
					}
				} else {
					logger.warn("Catalog ID not available for Type: {}", type);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
