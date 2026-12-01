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
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-BlocksDocumentation.feature
 * (Feature: Documentation for Accordion Block Settings)
 */
@Tag(TestTags.DOCUMENTATION)
public class DragAndDropBlocksDocumentationTests extends AbstractPlaywrightTestBase {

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

	/** Common steps for the Accordion Appearance tab scenarios */
	private void openAccordionAppearanceTab(Page page) {
		createDragAndDropApp(page, "Accordion Settings Test App");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		dragAndDropBlock(page, "Accordion");
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Accordion");
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		BlockSettingsUtils.userSelectsTheAppearanceTab(page);
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion Dimensions")
	void accordionDimensions(@PWPage Page page) throws Exception {
		screenshots.start("BuildingApps/DragAndDrop");
		openAccordionAppearanceTab(page);
		screenshots.captureAndHighlight("blocksettingelement", "Dimensions", "AccordionDimensions");
		screenshots.completeAndCompare("Accordion Block Settings");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion Color")
	void accordionColor(@PWPage Page page) throws Exception {
		screenshots.start("BuildingApps/DragAndDrop");
		openAccordionAppearanceTab(page);
		screenshots.captureAndHighlight("blocksettingelement", "Color", "AccordionColor");
		screenshots.completeAndCompare("Accordion Block Settings");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion block")
	void accordionBlock(@PWPage Page page) throws Exception {
		screenshots.start("BuildingApps/DragAndDrop");
		createDragAndDropApp(page, "Accordion Test App");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.searchBlock(page, "Accordion");
		screenshots.captureScreenshot("Accordion");
		screenshots.completeAndCompare("Accordion Block");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion block Settings")
	void accordionBlockSettings(@PWPage Page page) throws Exception {
		screenshots.start("BuildingApps/DragAndDrop");
		createDragAndDropApp(page, "Accordion Settings Test App");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.searchBlock(page, "Accordion");
		dragAndDropBlock(page, "Accordion");
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Accordion");
		screenshots.captureScreenshot("AccordionBlockSettings");
		screenshots.completeAndCompare("Accordion Block Settings");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion Content")
	void accordionContent(@PWPage Page page) throws Exception {
		screenshots.start("BuildingApps/DragAndDrop");
		createDragAndDropApp(page, "Accordion Settings Test App");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.searchBlock(page, "Accordion");
		dragAndDropBlock(page, "Accordion");
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Accordion");
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		screenshots.captureScreenshot("AccordionContent");
		screenshots.completeAndCompare("Accordion Content");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion Spacing")
	void accordionSpacing(@PWPage Page page) throws Exception {
		screenshots.start("BuildingApps/DragAndDrop");
		openAccordionAppearanceTab(page);
		screenshots.captureAndHighlight("blocksettingelement", "Spacing", "AccordionSpacing");
		screenshots.completeAndCompare("Accordion Block Settings");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Accordion Border")
	void accordionBorder(@PWPage Page page) throws Exception {
		screenshots.start("BuildingApps/DragAndDrop");
		openAccordionAppearanceTab(page);
		screenshots.captureAndHighlight("blocksettingelement", "Border", "AccordionBorder");
		screenshots.completeAndCompare("Accordion Block Settings");
	}

	@Test
	@DisplayName("DragAndDrop - Documentation for Divider Block")
	void dividerBlock(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		createDragAndDropApp(page, "Divider Block Test App");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.searchBlock(page, "Divider");
		screenshots.captureAndHighlight("blocksection", "Divider", "DNDdivider");
		screenshots.completeAndCompare("Divider Block");
	}

	@Test
	@DisplayName("Documentation - Input block for Drag and Drop App")
	void inputBlock(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		createDragAndDropApp(page, "Input Block Test App");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.searchBlockFromBlocksSection(page, "Input");
		dragAndDropBlock(page, "Input");
		screenshots.captureScreenshot("DNDinput");
		screenshots.completeAndCompare("Input Block Overview");
	}

	@Test
	@DisplayName("Documentation - DND layout screenshot for Drag and Drop App")
	void dndLayoutScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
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
	}

	@Test
	@DisplayName("Documentation - DND Theme screenshot")
	void dndThemeScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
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
	}

	@Test
	@DisplayName("Documentation - DND Layer screenshot")
	void dndLayerScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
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
	}

	@Test
	@DisplayName("Documentation - DND Text screenshot")
	void dndTextScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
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
	}
}
