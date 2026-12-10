package aicore.unit.documentation.buildingapps.lowcode;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import java.util.ArrayList;
import java.util.List;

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
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-SystemComponentsDocumentation.feature
 * Feature tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation @DeleteCreatedTestApp.
 * The three Icon scenarios create a second app on top of the Background app; both apps are deleted
 * afterwards (the Cucumber hook only deleted the most recently fetched app).
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DragAndDropSystemComponentsDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String WELCOME_TEXT = "Welcome to the UI Builder! Drag and drop blocks to use in your app.";

	private String timestamp;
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

	private void createDragAndDropApp(Page page, String name) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		// a new timestamp per app, as each former test had its own: some apps share a name
		timestamp = CommonUtils.getTimeStampName();
		CreateAppPopupUtils.enterAppName(page, name + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		String fetchName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchName.isEmpty(), "Fetched App Name is Empty");
		createdApps.add(fetchName);
	}

	private void dragAndDropBlock(Page page, String blockName) {
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, blockName);
		DragAndDropBlocksPageUtils.blockDropPosition(page, blockName);
	}

	private void createNotebook(Page page, String queryName) {
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, queryName);
		NotebookPageUtils.clickOnQuerySubmitButton(page);
	}

	/**
	 * Background of the former tests: a new Drag and Drop app with the Blocks panel open, starting from the home page
	 * at the default viewport
	 */
	private void createAppWithBlocksPanel(Page page) {
		screenshots.resetViewport();
		HomePageUtils.navigateToHomePage(page);
		screenshots.start("Systemcomponents");
		createDragAndDropApp(page, "DND Text Test App");
		// "User clicks on Blocks if it is not selected by default"
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
	}

	/** A new "Icon Test App"; the Icon scenarios created it after the background app, which they did not use */
	private void createIconApp(Page page) {
		screenshots.resetViewport();
		HomePageUtils.navigateToHomePage(page);
		screenshots.start("Systemcomponents");
		createDragAndDropApp(page, "Icon Test App");
	}

	/**
	 * The Chip, Iframe, Image, Progress and Icon blocks, each in a new Drag and Drop app as before. Replaces the former
	 * tests chip2Block and chipBlockType (one app: Chip1 is the next step after Chip2), chip3BlockPreProcessQuery,
	 * iframeBlock, imageBlock, progressBlock, icon1Screenshot, and icon2Screenshot and icon3Screenshot (one app: Icon3
	 * is the next steps after Icon2). The Icon scenarios no longer create the unused background app.
	 */
	@Test
	@DisplayName("Documentation - DND Chip, Iframe, Image, Progress and Icon blocks")
	void systemComponentsDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("chip2Block and chipBlockType", () -> {
					// former chip2Block, then chipBlockType (the same steps and one more)
					createAppWithBlocksPanel(page);
					dragAndDropBlock(page, "HTML");
					dragAndDropBlock(page, "Text (h1)");
					dragAndDropBlock(page, "Chip");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Chip");
					screenshots.captureScreenshot("Chip2");
					screenshots.completeAndCompare("Drag and Drop Chip Block Overview");
					BlockSettingsUtils.clickOnOption(page, "Type");
					screenshots.captureScreenshot("Chip1");
					screenshots.completeAndCompare("Drag and Drop Chip Block Overview");
				}),
				Steps.step("chip3BlockPreProcessQuery", () -> {
					createAppWithBlocksPanel(page);
					NotebookPageUtils.clickOnNotebooksOption(page);
					createNotebook(page, "default");
					createNotebook(page, "notebook 2");
					createNotebook(page, "options");
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.selectPage(page, "page-1");
					dragAndDropBlock(page, "HTML");
					dragAndDropBlock(page, "Text (h1)");
					dragAndDropBlock(page, "Chip");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Chip");
					DragAndDropBlocksPageUtils.clickOnNewActionButton(page, "Pre Process");
					DragAndDropBlocksPageUtils.selectActionOptionFromDropdown(page, "Query");
					screenshots.captureScreenshot("Chip3");
					screenshots.completeAndCompare("Drag and Drop Chip Block Overview");
				}),
				Steps.step("iframeBlock", () -> {
					createAppWithBlocksPanel(page);
					dragAndDropBlock(page, "Iframe");
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Iframe");
					screenshots.captureScreenshot("Iframe");
					screenshots.completeAndCompare("Drag and Drop Iframe Block Overview");
				}),
				Steps.step("imageBlock", () -> {
					createAppWithBlocksPanel(page);
					dragAndDropBlock(page, "Image");
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Image");
					screenshots.captureScreenshot("Image");
					screenshots.completeAndCompare("Drag and Drop Image Block Overview");
				}),
				Steps.step("progressBlock", () -> {
					createAppWithBlocksPanel(page);
					dragAndDropBlock(page, "Progress");
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Progress");
					screenshots.captureScreenshot("Progress");
					screenshots.completeAndCompare("Drag and Drop Progress Block Overview");
				}),
				Steps.step("icon1Screenshot", () -> {
					createIconApp(page);
					DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, "Add Content");
					DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, "Icon");
					DragAndDropBlocksPageUtils.dragBlock(page, "Icon");
					screenshots.captureScreenshot("Icon1");
					screenshots.completeAndCompare("Drag and Drop Icon");
				}),
				Steps.step("icon2Screenshot and icon3Screenshot", () -> {
					// former icon2Screenshot, then icon3Screenshot (the same steps and more)
					createIconApp(page);
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					dragAndDropBlock(page, "HTML");
					dragAndDropBlock(page, "Icon");
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, WELCOME_TEXT);
					DragAndDropBlocksPageUtils.deleteBlockOnPage(page, "Add Content");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Icon");
					DragAndDropBlocksPageUtils.clickOnIconOptionFromGeneralSetting(page, "Icon");
					screenshots.captureScreenshot("Icon2");
					screenshots.completeAndCompare("Drag and Drop Icon");
					DragAndDropBlocksPageUtils.selectValueForsettingOption(page, "Face", "Icon");
					BlockSettingsUtils.userSelectsTheAppearanceTab(page);
					BlockSettingsUtils.selectTextColor(page, "#7c2222");
					screenshots.captureScreenshot("Icon3");
					screenshots.completeAndCompare("Drag and Drop Icon");
				}));
	}
}
