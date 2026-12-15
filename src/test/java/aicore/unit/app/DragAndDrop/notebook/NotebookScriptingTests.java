package aicore.unit.app.DragAndDrop.notebook;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class NotebookScriptingTests extends AbstractPlaywrightTestBase {
	private static final Logger logger = LogManager.getLogger(NotebookScriptingTests.class);
    SoftAssertions softAssert = new SoftAssertions();
	private String appName = "";
	private final List<String> extraAppNames = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		logger.info("BEFORE ALL: creating App");
		appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logger.info("AFTER ALL: Deleting App ");
		CommonUtils.deleteAppForCleanup(page, appName);
		for (String extraAppName : extraAppNames) {
			CommonUtils.deleteAppForCleanup(page, extraAppName);
		}
		logout(page);
	}

	private void navigateToAppAndOpenEditor(Page page, String appName) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnAppCard(page, appName, "");
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		
		
	    BlockSettingsUtils.closeBlockSettings(page);


		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyPage1IsVisible(page), "Page is not visible");
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page),
				"Welcome text box not visible");
		Assertions.assertEquals("Welcome to the UI Builder! Drag and drop blocks to use in your app.",
				DragAndDropBlocksPageUtils.verifyWelcomeText(page), "Mismatch between the expected and actual message");
	}
	

	/**
	 * Replaces three tests that each logged in and created an app: TC01 (Pixel output), TC02 (Python output) and
	 * NotebookOperationTests TC01 (notebook creation, duplication, search and deletion). Each check after the first
	 * gets an app of its own: hidden cells of another notebook stay in the page and NotebookPageUtils reads the first
	 * match. The checks run in order; the first failure ends the test.
	 */
	@Test
	@DisplayName("TC01_Pixel Output in Notebook, TC02_Python Output in Notebook, "
			+ "Verify creation, duplication, search and deletion of new Notebook")
	void testNotebookScriptingAndOperations(@PWPage Page page) {
		Steps.run(
				Steps.step("TC01 Pixel output", () -> pixelOutputInNotebook(page)),
				Steps.step("TC02 Python output", () -> {
					String pythonAppName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
					extraAppNames.add(pythonAppName);
					pythonOutputInNotebook(page, pythonAppName);
				}),
				Steps.step("Notebook creation, duplication, search and deletion", () -> {
					String operationsAppName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
					extraAppNames.add(operationsAppName);
					createDuplicateSearchAndDeleteNotebook(page, operationsAppName);
				}));
	}

	/** Was NotebookOperationTests#testSearchFunctionalityOfNewNotebook */
	private void createDuplicateSearchAndDeleteNotebook(Page page, String appName) {
		navigateToAppAndOpenEditor(page, appName);

		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test query");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.checkNotebookPresence(page, "Test query");

		NotebookPageUtils.duplicateNotebook(page, "Test query");
		NotebookPageUtils.checkNotebookPresence(page, "Test query copy");

		NotebookPageUtils.SearchForNotebook(page, "Test query copy");
		NotebookPageUtils.checkNotebookPresence(page, "Test query copy");

		// search back to the original notebook and delete it
		NotebookPageUtils.SearchForNotebook(page, "Test query");
		NotebookPageUtils.deleteNotebook(page, "Test query");
	}

	private void pixelOutputInNotebook(Page page) {
		navigateToAppAndOpenEditor(page, appName);

		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test query");
		NotebookPageUtils.clickOnQuerySubmitButton(page);

		NotebookPageUtils.checkPythonAsDefaultLanguage(page);

		NotebookPageUtils.changeToLanguage(page, "Pixel");
		
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.hoverAndClickOnCell(page);
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.enterCodeInQuery(page, "HelloWorld();");
		
		NotebookPageUtils.clickOnRunAllCellButton(page);

		NotebookPageUtils.getPixelOutput(page, "HelloWorld();");
	}

	private void pythonOutputInNotebook(Page page, String appName) {
		navigateToAppAndOpenEditor(page, appName);

		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test query");
		NotebookPageUtils.clickOnQuerySubmitButton(page);

		NotebookPageUtils.checkPythonAsDefaultLanguage(page);

		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.hoverAndClickOnCell(page);
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.enterCodeInQuery(page, "1+1");
		NotebookPageUtils.clickOnRunAllCellButton(page);

		NotebookPageUtils.getPythonOutput(page, "2");
	}
}
