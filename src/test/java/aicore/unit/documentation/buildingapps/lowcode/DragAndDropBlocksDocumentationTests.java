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
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-BlocksDocumentation.feature
 * (Feature: Documentation for Accordion Block Settings)
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DragAndDropBlocksDocumentationTests extends AbstractPlaywrightTestBase {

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

	/** Back to the state a former test started in: the home page at the default viewport */
	private void startSection(Page page, String subFolder) {
		screenshots.resetViewport();
		HomePageUtils.navigateToHomePage(page);
		screenshots.start(subFolder);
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
		String appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
		createdApps.add(appName);
	}

	private void dragAndDropBlock(Page page, String blockName) {
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, blockName);
		DragAndDropBlocksPageUtils.blockDropPosition(page, blockName);
	}

	/**
	 * The Accordion block (search, settings, content and appearance), then the Divider, Input, Container/HTML layout,
	 * Theme, Layers and Text blocks, each in its own new Drag and Drop app as before. Replaces the former tests
	 * accordionDimensions, accordionColor, accordionSpacing, accordionBorder (one app: the same Appearance tab),
	 * accordionBlock, accordionBlockSettings and accordionContent (one app: content is the next step after the
	 * settings), dividerBlock, inputBlock, dndLayoutScreenshot, dndThemeScreenshot, dndLayerScreenshot and
	 * dndTextScreenshot.
	 */
	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion, Divider, Input, Layout, Theme, Layer and Text blocks")
	void blocksDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("accordionDimensions, accordionColor, accordionSpacing and accordionBorder", () -> {
					// former accordionDimensions, accordionColor, accordionSpacing and accordionBorder: the same Appearance tab
					startSection(page, "BuildingApps/DragAndDrop");
					createDragAndDropApp(page, "Accordion Settings Test App");
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					dragAndDropBlock(page, "Accordion");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Accordion");
					BlockSettingsUtils.clickOnBlockSettingsOption(page);
					BlockSettingsUtils.userSelectsTheAppearanceTab(page);
					screenshots.captureAndHighlight("blocksettingelement", "Dimensions", "AccordionDimensions");
					screenshots.completeAndCompare("Accordion Block Settings");
					screenshots.captureAndHighlight("blocksettingelement", "Color", "AccordionColor");
					screenshots.completeAndCompare("Accordion Block Settings");
					screenshots.captureAndHighlight("blocksettingelement", "Spacing", "AccordionSpacing");
					screenshots.completeAndCompare("Accordion Block Settings");
					screenshots.captureAndHighlight("blocksettingelement", "Border", "AccordionBorder");
					screenshots.completeAndCompare("Accordion Block Settings");
				}),
				Steps.step("accordionBlock", () -> {
					startSection(page, "BuildingApps/DragAndDrop");
					createDragAndDropApp(page, "Accordion Test App");
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.searchBlock(page, "Accordion");
					screenshots.captureScreenshot("Accordion");
					screenshots.completeAndCompare("Accordion Block");
				}),
				Steps.step("accordionBlockSettings and accordionContent", () -> {
					// former accordionBlockSettings
					startSection(page, "BuildingApps/DragAndDrop");
					createDragAndDropApp(page, "Accordion Settings Test App");
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.searchBlock(page, "Accordion");
					dragAndDropBlock(page, "Accordion");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Accordion");
					screenshots.captureScreenshot("AccordionBlockSettings");
					screenshots.completeAndCompare("Accordion Block Settings");

					// former accordionContent: the next step on the same app
					BlockSettingsUtils.clickOnBlockSettingsOption(page);
					screenshots.captureScreenshot("AccordionContent");
					screenshots.completeAndCompare("Accordion Content");
				}),
				Steps.step("dividerBlock", () -> {
					startSection(page, "Navigating/Create New App");
					createDragAndDropApp(page, "Divider Block Test App");
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.searchBlock(page, "Divider");
					screenshots.captureAndHighlight("blocksection", "Divider", "DNDdivider");
					screenshots.completeAndCompare("Divider Block");
				}),
				Steps.step("inputBlock", () -> {
					startSection(page, "Navigating/Create New App");
					createDragAndDropApp(page, "Input Block Test App");
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Input");
					dragAndDropBlock(page, "Input");
					screenshots.captureScreenshot("DNDinput");
					screenshots.completeAndCompare("Input Block Overview");
				}),
				Steps.step("dndLayoutScreenshot", () -> {
					startSection(page, "Navigating/Create New App");
					createDragAndDropApp(page, "DND Layout Test App");
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Container");
					dragAndDropBlock(page, "Container");
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Input");
					dragAndDropBlock(page, "Input");
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "HTML");
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.clickOnBlockOnPage(page, "Add Content");
					screenshots.captureScreenshot("DNDlayout");
					screenshots.completeAndCompare("Drag and Drop Layout Overview");
				}),
				Steps.step("dndThemeScreenshot", () -> {
					startSection(page, "Navigating/Create New App");
					createDragAndDropApp(page, "DND Theme Test App");
					DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Theme Block");
					dragAndDropBlock(page, "Theme Block");
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Input");
					dragAndDropBlock(page, "Input");
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "HTML");
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.clickOnBlockOnPage(page, "Add Content");
					screenshots.captureScreenshot("DNDtheme");
					screenshots.completeAndCompare("Drag and Drop Theme Overview");
				}),
				Steps.step("dndLayerScreenshot", () -> {
					startSection(page, "Navigating/Create New App");
					createDragAndDropApp(page, "DND Layer Test App");
					DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Text");
					dragAndDropBlock(page, "Text");
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Container");
					dragAndDropBlock(page, "Container");
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Input");
					dragAndDropBlock(page, "Input");
					DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "HTML");
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.highlightThePage(page, "page-1");
					screenshots.captureScreenshot("DNDlayers");
					screenshots.completeAndCompare("Drag and Drop Layer Overview");
				}),
				Steps.step("dndTextScreenshot", () -> {
					startSection(page, "Navigating/Create New App");
					createDragAndDropApp(page, "DND Text Test App");
					// "User clicks on Blocks if it is not selected by default"
					DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
					BlockSettingsUtils.closeBlockSettings(page);
					dragAndDropBlock(page, "Markdown");
					dragAndDropBlock(page, "Input");
					dragAndDropBlock(page, "HTML");
					DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Markdown");
					BlockSettingsUtils.clickOnBlockSettingsOption(page);
					screenshots.captureScreenshot("DNDtext");
					screenshots.completeAndCompare("Drag and Drop Text Overview");
				}));
	}
}
