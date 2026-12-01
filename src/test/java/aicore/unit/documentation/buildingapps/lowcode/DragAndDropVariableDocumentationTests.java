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
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.AppVariablePageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-VariableDocumentation.feature
 * (Feature: Create App and validate Variables and take screenshot for documentation)
 */
@Tag(TestTags.DOCUMENTATION)
public class DragAndDropVariableDocumentationTests extends AbstractPlaywrightTestBase {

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

		// Background: User create the drag and drop app
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Test app" + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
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

	/** "User can see 'page-1' with the text '...'" */
	private void verifyPageWithWelcomeText(Page page, String expectedWelcomeTextMessage) {
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyPage1IsVisible(page), "Page is not visible");
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page), "Welcome text box not visible");
		Assertions.assertEquals(expectedWelcomeTextMessage, DragAndDropBlocksPageUtils.verifyWelcomeText(page),
				"Mismatch between the expected and actual message");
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

	private void createBlockVariable(Page page, String variableName, String variableValue) {
		AppVariablePageUtils.clickOnAddVariableButton(page);
		AppVariablePageUtils.enterVariableName(page, variableName);
		AppVariablePageUtils.selectVariableType(page, "block");
		AppVariablePageUtils.enterVariableValue(page, variableValue);
		AppVariablePageUtils.clickOnCreateVariableButton(page);
	}

	@Test
	@DisplayName("Validate Block Variables in Drag and Drop App with screenshot for documentation")
	void blockVariablesScreenshot(@PWPage Page page) throws Exception {
		verifyPageWithWelcomeText(page, WELCOME_TEXT);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		dragAndDropBlock(page, "Input");
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);
		AppVariablePageUtils.clickOnVariableOption(page);
		createBlockVariable(page, "prompt", "input--1");
		AppVariablePageUtils.validateSuccessToastMessage(page, "prompt");
		AppVariablePageUtils.clickOnAddVariableButton(page);
		AppVariablePageUtils.enterVariableName(page, "demo variable");
		AppVariablePageUtils.clickVariableType(page);
		screenshots.captureAppScreensScreenshot("VAR1");
		screenshots.completeAndCompare("App variable");
	}

	@Test
	@DisplayName("Validate  Variables in Drag and Drop App with screenshot for documentation")
	void queryVariablesScreenshot(@PWPage Page page) throws Exception {
		verifyPageWithWelcomeText(page, WELCOME_TEXT);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		dragAndDropBlock(page, "Input");
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		createNotebook(page, "adding nums");
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.hoverAndClickOnCell(page);
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.enterCodeInQuery(page, "x={{num one}}+{{num two}}+{{num three}}");
		AppVariablePageUtils.clickOnVariableOption(page);
		createBlockVariable(page, "num one", "input--1");
		createBlockVariable(page, "num three", "input--1");
		createBlockVariable(page, "num two", "input--1");
		AppVariablePageUtils.clickOnVariablesTab(page, "Block");
		AppVariablePageUtils.clickOnVariablesTab(page, "Query");
		screenshots.captureScreenshot("VAR2");
		screenshots.completeAndCompare("App variable");
	}

	@Test
	@DisplayName("Validate  Variables in Drag and Drop App with screenshot for documentation")
	void textBlockVariableScreenshot(@PWPage Page page) throws Exception {
		verifyPageWithWelcomeText(page, WELCOME_TEXT);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		dragAndDropBlock(page, "Text");
		dragAndDropBlock(page, "Input");
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Text");
		DragAndDropBlocksPageUtils.enterTextInTextField(page, "{{text-generation}}");
		screenshots.captureScreenshot("VAR3");
		screenshots.completeAndCompare("App variable");
	}

	@Test
	@DisplayName("Validate Variables in Drag and Drop App with screenshot for documentation")
	void buttonOnClickQueryActionScreenshot(@PWPage Page page) throws Exception {
		NotebookPageUtils.clickOnNotebooksOption(page);
		createNotebook(page, "text generation");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		dragAndDropBlock(page, "Button");
		DragAndDropBlocksPageUtils.clickOnNewActionButton(page, "On Click");
		DragAndDropBlocksPageUtils.selectActionOptionFromDropdown(page, "Query");
		screenshots.captureAndHighlight("blocksettingelement,button", "On Click,New Action", "VAR4");
		screenshots.completeAndCompare("App variable");
	}

	@Test
	@DisplayName("Validate Variables in Drag and Drop App with screenshot for documentation")
	void pageLoadQueryActionScreenshot(@PWPage Page page) throws Exception {
		NotebookPageUtils.clickOnNotebooksOption(page);
		createNotebook(page, "text generation");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		DragAndDropBlocksPageUtils.clickOnNewActionButton(page, "on Page Load");
		DragAndDropBlocksPageUtils.selectActionOptionFromDropdown(page, "Query");
		screenshots.captureAndHighlight("button", "New Action", "VAR5");
		screenshots.completeAndCompare("App variable");
	}

	@Test
	@DisplayName("Validate Access Control in Drag and Drop App with screenshot for documentation")
	void accessControlScreenshot(@PWPage Page page) throws Exception {
		verifyPageWithWelcomeText(page, WELCOME_TEXT);
		CatalogAccessPageUtility.clickOnSettings(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		screenshots.captureAppScreensScreenshot("VAR6");
		screenshots.completeAndCompare("App variable");
	}
}
