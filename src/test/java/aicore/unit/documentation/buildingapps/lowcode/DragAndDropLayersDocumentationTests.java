package aicore.unit.documentation.buildingapps.lowcode;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppWorkbenchUtils;
import aicore.utils.page.app.LayersPageUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-LayersDocumentation.feature
 * (Feature: Documentation for Layers Panel)
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DragAndDropLayersDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String WELCOME_TEXT = "Welcome to the UI Builder! Drag and drop blocks to use in your app.";

	private String timestamp;
	/** Every app the test created, deleted afterwards */
	private final List<String> createdApps = new ArrayList<>();
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		createdApps.clear();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// leave any open dialog or editor so the sidebar is reachable for logout
		HomePageUtils.navigateToHomePage(page);
		// @DeleteCreatedTestApp
		for (String appName : createdApps) {
			if (appName != null && !appName.isBlank()) {
				CommonUtils.deleteAppForCleanup(page, appName);
			}
		}
		createdApps.clear();
		logout(page);
	}

	private void skipIfVersionMatch(Page page) {
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
	}

	/**
	 * A new Drag and Drop app, starting from the home page at the default viewport like the former tests did
	 */
	private void createDragAndDropApp(Page page, String name) {
		screenshots.resetViewport();
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		// a new timestamp per app, as each former test had its own: some apps share a name
		timestamp = CommonUtils.getTimeStampName();
		CreateAppPopupUtils.enterAppName(page, name + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		String appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
		createdApps.add(appName);
	}

	private void dragAndDropBlock(Page page, String blockName) {
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, blockName);
		DragAndDropBlocksPageUtils.blockDropPosition(page, blockName);
	}

	/** "User drags the X block and drops it {position} the Y block" (layers panel) */
	private void dragLayer(Page page, String blockName, String position, String containerName) {
		LayersPageUtils.reorderLayerPosition(page, blockName, position, containerName);
	}

	/** Block Settings option + "User clicks on Blocks if it is not selected by default" */
	private void openBlocksPanel(Page page) {
		DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
	}

	/**
	 * The Layers panel: App Landing, one and two containers, nesting, unnesting and reordering blocks, each in a new
	 * Drag and Drop app as before. Replaces the former tests appLandingLayers and oneContainer (one app: one container
	 * is the next steps after the landing screenshot), twoContainer, nestBlockLayersPanel, unnestInLayersPanel,
	 * reorderBlocksInLayersPanel and reorderBlock2InLayersPanel.
	 */
	@Test
	@DisplayName("DragAndDrop - Documentation for the Layers panel")
	void layersDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("appLandingLayers and oneContainer", () -> {
					screenshots.start("DragAndDrop");

					// former appLandingLayers
					createDragAndDropApp(page, "Accordion Settings Test App");
					screenshots.captureAndHighlight("testidelement",
							AppWorkbenchUtils.WORKBENCH_TAB_TEST_ID.replace("{panelId}", AppWorkbenchUtils.LAYERS_PANEL), "AppLanding");
					screenshots.completeAndCompare("App Landing");

					// former oneContainer: the same new app
					openBlocksPanel(page);
					dragAndDropBlock(page, "Markdown");
					LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					screenshots.captureScreenshot("OneContainer");
					screenshots.completeAndCompare("One Container");
				}),
				Steps.step("twoContainer", () -> {
					createDragAndDropApp(page, "Accordion Settings Test App");
					openBlocksPanel(page);
					dragAndDropBlock(page, "Container");
					dragAndDropBlock(page, "Markdown");
					dragAndDropBlock(page, "Markdown");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
					screenshots.captureScreenshot("TwoContainer");
					screenshots.completeAndCompare("Two Container");
				}),
				Steps.step("nestBlockLayersPanel", () -> {
					createDragAndDropApp(page, "Test App");
					openBlocksPanel(page);
					dragAndDropBlock(page, "Markdown");
					dragAndDropBlock(page, "Markdown");
					LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					screenshots.captureAndHighlight("section", "Layers", "NestBlock");
					screenshots.completeAndCompare("NestBlock");
				}),
				Steps.step("unnestInLayersPanel", () -> {
					createDragAndDropApp(page, "Unnest Layer Test App");
					openBlocksPanel(page);
					dragAndDropBlock(page, "Markdown");
					dragAndDropBlock(page, "Markdown");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
					dragLayer(page, "markdown--2", "outside", "container--1");
					screenshots.captureAndHighlight("layerblock", "container", "UnnestBlock");
					screenshots.completeAndCompare("DragAndDropApp");
				}),
				Steps.step("reorderBlocksInLayersPanel", () -> {
					createDragAndDropApp(page, "Reorder Layer Test App");
					openBlocksPanel(page);
					dragAndDropBlock(page, "Markdown");
					dragAndDropBlock(page, "Markdown");
					LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
					dragLayer(page, "markdown--1", "inside", "container--1");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					screenshots.captureScreenshot("ReOrderBlocks");
					screenshots.completeAndCompare("ReOrderBlocks");
				}),
				Steps.step("reorderBlock2InLayersPanel", () -> {
					createDragAndDropApp(page, "Reorder Layer Test App");
					openBlocksPanel(page);
					dragAndDropBlock(page, "Markdown");
					dragAndDropBlock(page, "Markdown");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
					screenshots.captureScreenshot("ReorderBlock2");
					screenshots.completeAndCompare("ReorderBlock2");
				}));
	}
}
