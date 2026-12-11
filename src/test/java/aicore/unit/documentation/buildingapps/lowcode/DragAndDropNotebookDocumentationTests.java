package aicore.unit.documentation.buildingapps.lowcode;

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
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-NotebookDocumentation.feature
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DragAndDropNotebookDocumentationTests extends AbstractPlaywrightTestBase {

	/*
	 * Code text exactly as passed by the Cucumber {string} parameter: escaped quotes become quotes, while
	 * "\n" stays a literal backslash-n (NotebookPageUtils.enterCodeInQuery converts it to a newline).
	 */
	private static final String PROMPT_OUTPUT_CODE = "from ai_server import ModelEngine\\nmodel = ModelEngine(engine_id =\\n"
			+ "\"4acbe913-df40-4ac0-b23a-da5ad91b172\")\\n\\n# Generation\\n5 question = \"{prompt}\"\\n"
			+ "6 output = model.ask(question = question, param_dict=";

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

	private void createNotebook(Page page, String queryName) {
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, queryName);
		NotebookPageUtils.clickOnQuerySubmitButton(page);
	}

	@Test
	@DisplayName("Capture a screenshot of the notebook query entry for documentation")
	void notebookQueryEntryScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("Navigating/Create New App");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, "Test App" + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
		BlockSettingsUtils.closeBlockSettings(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.deleteNotebook(page, "mcp_driver");
		createNotebook(page, "prompt output");
		createNotebook(page, "adding nums");
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		DragAndDropBlocksPageUtils.highlightThePage(page, "page-1");
		// notebooks open in their own designer tab (they used to be listed with the pages)
		NotebookPageUtils.clickOnNotebook(page, "prompt output");
		NotebookPageUtils.enterCodeInQuery(page, PROMPT_OUTPUT_CODE);
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		NotebookPageUtils.clickOnNotebook(page, "prompt output");
		screenshots.captureAppScreensScreenshot("NB1");
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		screenshots.captureAppScreensScreenshot("NB2");
		screenshots.completeAndCompare("Notebook");
	}
}
