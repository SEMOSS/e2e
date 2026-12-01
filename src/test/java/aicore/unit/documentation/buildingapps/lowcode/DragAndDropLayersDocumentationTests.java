package aicore.unit.documentation.buildingapps.lowcode;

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
public class DragAndDropLayersDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String WELCOME_TEXT = "Welcome to the UI Builder! Drag and drop blocks to use in your app.";

	private String timestamp;
	private String appName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		appName = null;
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// leave any open dialog or editor so the sidebar is reachable for logout
		HomePageUtils.navigateToHomePage(page);
		// @DeleteCreatedTestApp
		if (appName != null && !appName.isBlank()) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		logout(page);
	}

	private void skipIfVersionMatch(Page page) {
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
	}

	private void createDragAndDropApp(Page page, String name) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, name + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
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

	@Test
	@DisplayName("DragAndDrop - Documentation for App Landing - Layers")
	void appLandingLayers(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Accordion Settings Test App");
		screenshots.captureAndHighlight("testidelement",
				AppWorkbenchUtils.WORKBENCH_TAB_TEST_ID.replace("{panelId}", AppWorkbenchUtils.LAYERS_PANEL), "AppLanding");
		screenshots.completeAndCompare("App Landing");
	}

	@Test
	@DisplayName("DragAndDrop - One Conatainer Documentation for App Landing")
	void oneContainer(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Accordion Settings Test App");
		openBlocksPanel(page);
		dragAndDropBlock(page, "Markdown");
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
		screenshots.captureScreenshot("OneContainer");
		screenshots.completeAndCompare("One Container");
	}

	@Test
	@DisplayName("DragAndDrop - Two Conatainer Documentation for App Landing")
	void twoContainer(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Accordion Settings Test App");
		openBlocksPanel(page);
		dragAndDropBlock(page, "Container");
		dragAndDropBlock(page, "Markdown");
		dragAndDropBlock(page, "Markdown");
		DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		screenshots.captureScreenshot("TwoContainer");
		screenshots.completeAndCompare("Two Container");
	}

	@Test
	@DisplayName("Drag and drop two Markdown blocks and highlight layers panel for documentation")
	void nestBlockLayersPanel(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Test App");
		openBlocksPanel(page);
		dragAndDropBlock(page, "Markdown");
		dragAndDropBlock(page, "Markdown");
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
		screenshots.captureAndHighlight("section", "Layers", "NestBlock");
		screenshots.completeAndCompare("NestBlock");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Unnest in Layers Panel")
	void unnestInLayersPanel(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Unnest Layer Test App");
		openBlocksPanel(page);
		dragAndDropBlock(page, "Markdown");
		dragAndDropBlock(page, "Markdown");
		DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		dragLayer(page, "markdown--2", "outside", "container--1");
		screenshots.captureAndHighlight("layerblock", "container", "UnnestBlock");
		screenshots.completeAndCompare("DragAndDropApp");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Reorder Blocks in Layers Panel")
	void reorderBlocksInLayersPanel(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Reorder Layer Test App");
		openBlocksPanel(page);
		dragAndDropBlock(page, "Markdown");
		dragAndDropBlock(page, "Markdown");
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		dragLayer(page, "markdown--1", "inside", "container--1");
		DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
		screenshots.captureScreenshot("ReOrderBlocks");
		screenshots.completeAndCompare("ReOrderBlocks");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for ReorderBlock2 in Layers Panel")
	void reorderBlock2InLayersPanel(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Reorder Layer Test App");
		openBlocksPanel(page);
		dragAndDropBlock(page, "Markdown");
		dragAndDropBlock(page, "Markdown");
		DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		screenshots.captureScreenshot("ReorderBlock2");
		screenshots.completeAndCompare("ReorderBlock2");
	}
}
