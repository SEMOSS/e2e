package aicore.unit.app.template;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import com.microsoft.playwright.Page;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.TestEnvironment;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.AppTemplatePageUtils;
import aicore.utils.page.app.AppVariablePageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.LayersPageUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class AskLLMTemplateTests extends AbstractPlaywrightTestBase {
	String timestamp = CommonUtils.getTimeStampName();
	String appName = "Test app " + timestamp;

	private static final String TITLE = "Ask LLM";
	private static final String TITLE_EDITED = "Ask LLM - Edited";
	private static final String NOTEBOOK_NAME = "Test query";
	private static final String VARIABLE_NAME = "llmQuestion";
	private static final String VARIABLE_VALUE = "question";
	private static final String DESCRIPTION = "Ask an LLM a question";
	private static final String DESCRIPTION_EDITED = DESCRIPTION + " - Edited";
	private static final String LAYER_NAME = "description";
	private static final String DUPLICATED_LAYER_NAME = "text--1";

	private boolean appDeleted;
	private String clonedAppName;
	/** False when the server has no Ask LLM template: the test is skipped and there is nothing to clean up */
	private boolean templateAvailable;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		templateAvailable = false;
		TestEnvironment.assumeTemplateAvailable(page, "Ask LLM");
		templateAvailable = true;
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		if (!templateAvailable) {
			logout(page);
			return;
		}
		if (!appDeleted) {
			CommonUtils.navigateAndDeleteApp(page, appName);
		}
		if (clonedAppName != null) {
			CommonUtils.navigateAndDeleteApp(page, clonedAppName);
		}
		logout(page);
	}

	private void openAppFromLibrary(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnAppCard(page, appName, "");
	}

	private void openAppLibrary(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
	}

	private void createAskLlmApp(Page page) {
		appName = TemplateCreationUtils.createAppFromTemplate(page, "Ask LLM");
		Assertions.assertEquals(appName, CreateAppPopupUtils.userFetchAppName(page),
				"Created app name does not match the entered name");
		AppTemplatePageUtils.verifyPageWithTitle(TITLE, page);
	}

	private void editTitle(Page page) {
		AppTemplatePageUtils.clickOnQuestionBlock(page, "title");
		AppTemplatePageUtils.changeAppPageTitle(TITLE, TITLE_EDITED, page);
	}

	private void createNotebook(Page page) {
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, NOTEBOOK_NAME);
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.checkNotebookPresence(page, NOTEBOOK_NAME);
	}

	private void assertLeftPanelTabOpens(Page page, String tabName) {
		DragAndDropBlocksPageUtils.clickOnLeftPanelTab(page, tabName);
		Assertions.assertTrue(DragAndDropBlocksPageUtils.isLeftPanelTabSelected(page, tabName),
				tabName + " tab did not open");
	}

	private void assertAppAbsentFromLibrary(Page page, String message) {
		openAppLibrary(page);
		int split = appName.lastIndexOf(" ");
		AppPageUtils.searchApp(page, appName, "");
		// the card check below is instant, so first wait for the search to finish
		assertThat(page.getByText("No apps found matching your search.")).isVisible();
		Assertions.assertTrue(
				AppPageUtils.isAppNotDisplayedOnPage(page, appName.substring(0, split), appName.substring(split + 1)),
				message);
	}

	private void assertSectionVisible(Page page, String sectionName) {
		Assertions.assertTrue(CatalogAccessPageUtility.userCanSeeSectionUnderSetting(page, sectionName),
				sectionName + " section is not visible");
	}

	@Test
	@Tag(TestTags.SMOKE)
	@DisplayName("SMK-APP-TPL-02_[Smoke] Create, edit and delete Ask LLM App - CRUD smoke")
	public void askLLMtemplateCrud_smoke(@PWPage Page page) {

		appName = TemplateCreationUtils.createAppFromTemplate(page, "Ask LLM");
		Assertions.assertEquals(appName, CreateAppPopupUtils.userFetchAppName(page),
				"Created app name does not match the entered name");
		AppTemplatePageUtils.verifyPageWithTitle(TITLE, page);

		AppTemplatePageUtils.clickOnQuestionBlock(page, "title");
		AppTemplatePageUtils.changeAppPageTitle(TITLE, TITLE_EDITED, page);
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, NOTEBOOK_NAME);
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.checkNotebookPresence(page, NOTEBOOK_NAME);
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		openAppFromLibrary(page);
		AppTemplatePageUtils.verifyPageWithTitle(TITLE_EDITED, page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		NotebookPageUtils.openNotebooksPanelIfClosed(page);
		NotebookPageUtils.checkNotebookPresence(page, NOTEBOOK_NAME);

		
	}
	
	@Test
	public void askLLMtemplate_test(@PWPage Page page) {
		createAskLlmApp(page);
		AppTemplatePageUtils.verifyDescription(DESCRIPTION, page);
		AppTemplatePageUtils.verifyInputFieldWithLabel("question", page);
		AppTemplatePageUtils.verifySubmitButton(page);
		AppTemplatePageUtils.clickPreviewButton(page);
		AppTemplatePageUtils.verifyPageWithTitleInPreview(TITLE, page);
		AppTemplatePageUtils.verifyDescriptionInPreview(DESCRIPTION, page);
		AppTemplatePageUtils.verifyInputFieldWithLabelInPreview("Question", page);
		AppTemplatePageUtils.verifySubmitButtonInPreview(page);
		AppTemplatePageUtils.clickClosePreviewButton(page);
		openAppFromLibrary(page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("NEG-APP-TPL-02_Reject invalid Ask LLM App creation")
	public void askLLMtemplateInvalidCreation_negative(@PWPage Page page) {
		appDeleted = true;

		TemplateCreationUtils.openCreateAppDialogFromTemplate(page, "Ask LLM");
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		Assertions.assertFalse(CreateAppPopupUtils.isCreateButtonEnabled(page),
				"Create must be disabled when the app name is missing");

		CreateAppPopupUtils.enterAppName(page, appName);
		CreateAppPopupUtils.enterAppName(page, "");
		Assertions.assertFalse(CreateAppPopupUtils.isCreateButtonEnabled(page),
				"Create must be disabled after the app name is cleared");

		CreateAppPopupUtils.enterAppName(page, appName);
		CreateAppPopupUtils.clickOnCancelButton(page);

		assertAppAbsentFromLibrary(page, "App must not be created when the dialog is cancelled");
	}

	@Test
	@DisplayName("E2E-APP-TPL-02_Ask LLM: build the App, edit it, preview it, then delete it")
	public void askLLMtemplateEndToEnd_e2e(@PWPage Page page) {
		createAskLlmApp(page);
		editTitle(page);
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		AppTemplatePageUtils.clickPreviewButton(page);
		AppTemplatePageUtils.verifyPageWithTitleInPreview(TITLE_EDITED, page);
		AppTemplatePageUtils.verifySubmitButtonInPreview(page);
		AppTemplatePageUtils.clickClosePreviewButton(page);

		openAppFromLibrary(page);
		AppTemplatePageUtils.verifyPageWithTitle(TITLE_EDITED, page);

		Assertions.assertTrue(CommonUtils.navigateAndDeleteApp(page, appName), "App was not deleted");
		appDeleted = true;
	}

	private void saveAndReopenInEditMode(Page page) {
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);
		openAppFromLibrary(page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
	}

	private void createVariable(Page page, String name, String value) {
		AppVariablePageUtils.clickOnVariableOption(page);
		AppVariablePageUtils.clickOnAddVariableButton(page);
		AppVariablePageUtils.enterVariableName(page, name);
		AppVariablePageUtils.selectVariableType(page, "block");
		AppVariablePageUtils.enterVariableValue(page, value);
		AppVariablePageUtils.clickOnCreateVariableButton(page);
		AppVariablePageUtils.validateSuccessToastMessage(page, name);
		Assertions.assertTrue(AppVariablePageUtils.isVariablePresentInList(page, name),
				"Variable " + name + " is not listed after creation");
	}

	// ---------------------------------------------------------------- Blocks

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-BLK-01_[Blocks] Edit the title block and keep it after save and reopen")
	public void askLLMtemplateEditBlocksTitle_regression(@PWPage Page page) {
		createAskLlmApp(page);
		assertLeftPanelTabOpens(page, "Blocks");
		editTitle(page);
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		openAppFromLibrary(page);
		AppTemplatePageUtils.verifyPageWithTitle(TITLE_EDITED, page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-BLK-02_[Blocks] Edit the description block and keep it after save and reopen")
	public void askLLMtemplateEditBlocksDescription_regression(@PWPage Page page) {
		createAskLlmApp(page);
		AppTemplatePageUtils.verifyDescription(DESCRIPTION, page);
		AppTemplatePageUtils.clickOnQuestionBlock(page, "description");
		AppTemplatePageUtils.changeAppPageTitle(DESCRIPTION, DESCRIPTION_EDITED, page);
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		openAppFromLibrary(page);
		AppTemplatePageUtils.verifyDescription(DESCRIPTION_EDITED, page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-BLK-03_[Blocks] Edit the question block and see all blocks in preview")
	public void askLLMtemplateEditBlocksQuestionPreview_regression(@PWPage Page page) {
		createAskLlmApp(page);
		editTitle(page);
		AppTemplatePageUtils.clickOnQuestionBlock(page, "question");
		AppTemplatePageUtils.addDescription("What is the capital of France?", page);
		AppTemplatePageUtils.verifySubmitButton(page);
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		AppTemplatePageUtils.clickPreviewButton(page);
		AppTemplatePageUtils.verifyPageWithTitleInPreview(TITLE_EDITED, page);
		AppTemplatePageUtils.verifySubmitButtonInPreview(page);
		AppTemplatePageUtils.clickClosePreviewButton(page);
	}

	// ---------------------------------------------------------------- Layers

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-LYR-01_[Layers] Add a page and keep it after save and reopen")
	public void askLLMtemplateEditLayersAddPage_regression(@PWPage Page page) {
		createAskLlmApp(page);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		LayersPageUtils.clickOnAddNewPageIcon(page);
		Assertions.assertTrue(LayersPageUtils.isPagePresent(page, "/page-2"), "New page was not added in Layers");

		saveAndReopenInEditMode(page);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		Assertions.assertTrue(LayersPageUtils.isPagePresent(page, "/page-2"), "Added page was not saved");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-LYR-02_[Layers] Add several pages and switch back to the first page")
	public void askLLMtemplateEditLayersSwitchPage_regression(@PWPage Page page) {
		createAskLlmApp(page);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		LayersPageUtils.clickOnAddNewPageIcon(page);
		LayersPageUtils.clickOnAddNewPageIcon(page);
		Assertions.assertTrue(LayersPageUtils.isPagePresent(page, "/page-2"), "Page 2 was not added");
		Assertions.assertTrue(LayersPageUtils.isPagePresent(page, "/page-3"), "Page 3 was not added");

		LayersPageUtils.clickOnPageInLeftPane(page, "page-1");
		Assertions.assertTrue(LayersPageUtils.isUserOnPage(page, "page-1"), "User is not on page-1");
		AppTemplatePageUtils.verifyPageWithTitle(TITLE, page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-LYR-03_[Layers] Duplicate a layer")
	public void askLLMtemplateEditLayersDuplicate_regression(@PWPage Page page) {
		createAskLlmApp(page);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		int layersBefore = LayersPageUtils.layerItems(page).count();
		LayersPageUtils.duplicateLayer(page, LAYER_NAME);
		assertThat(LayersPageUtils.layerItems(page)).hasCount(layersBefore + 1);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-LYR-04_[Layers] Delete a duplicated layer and keep the original")
	public void askLLMtemplateEditLayersDelete_regression(@PWPage Page page) {
		createAskLlmApp(page);
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		int layersBefore = LayersPageUtils.layerItems(page).count();
		LayersPageUtils.duplicateLayer(page, LAYER_NAME);
		assertThat(LayersPageUtils.layerItems(page)).hasCount(layersBefore + 1);

		LayersPageUtils.deleteLayer(page, DUPLICATED_LAYER_NAME);
		assertThat(LayersPageUtils.layerItems(page)).hasCount(layersBefore);
	}

	// ------------------------------------------------------------- Variables

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-VAR-01_[Variables] Create a variable and keep it after save and reopen")
	public void askLLMtemplateEditVariablesCreate_regression(@PWPage Page page) {
		createAskLlmApp(page);
		createVariable(page, VARIABLE_NAME, VARIABLE_VALUE);

		saveAndReopenInEditMode(page);
		AppVariablePageUtils.clickOnVariableOption(page);
		Assertions.assertTrue(AppVariablePageUtils.isVariablePresentInList(page, VARIABLE_NAME),
				"Variable was not saved");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-VAR-02_[Variables] Edit a variable and save it")
	public void askLLMtemplateEditVariablesUpdate_regression(@PWPage Page page) {
		createAskLlmApp(page);
		createVariable(page, VARIABLE_NAME, VARIABLE_VALUE);

		AppVariablePageUtils.clickOnEditVariableOption(page, VARIABLE_NAME);
		AppVariablePageUtils.enterVariableValue(page, VARIABLE_VALUE);
		AppVariablePageUtils.clickOnSaveVariableButton(page);
		Assertions.assertTrue(AppVariablePageUtils.isVariablePresentInList(page, VARIABLE_NAME),
				"Variable is missing after it was edited");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-VAR-03_[Variables] Delete a variable")
	public void askLLMtemplateEditVariablesDelete_regression(@PWPage Page page) {
		createAskLlmApp(page);
		createVariable(page, VARIABLE_NAME, VARIABLE_VALUE);

		AppVariablePageUtils.clickOnDeleteVariableOption(page, VARIABLE_NAME);
		Assertions.assertTrue(AppVariablePageUtils.isVariableAbsentFromList(page, VARIABLE_NAME),
				"Variable is still listed after delete");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-VAR-04_[Variables][Negative] Reject a variable without a name")
	public void askLLMtemplateEditVariablesEmptyName_negative(@PWPage Page page) {
		createAskLlmApp(page);
		AppVariablePageUtils.clickOnVariableOption(page);
		AppVariablePageUtils.clickOnAddVariableButton(page);
		AppVariablePageUtils.enterVariableName(page, "");
		AppVariablePageUtils.selectVariableType(page, "block");
		Assertions.assertFalse(AppVariablePageUtils.isCreateVariableButtonEnabled(page),
				"A variable without a name must not be accepted");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-VAR-05_[Variables][Negative] Do not create a second variable with the same name")
	public void askLLMtemplateEditVariablesDuplicateName_negative(@PWPage Page page) {
		createAskLlmApp(page);
		createVariable(page, VARIABLE_NAME, VARIABLE_VALUE);

		AppVariablePageUtils.clickOnAddVariableButton(page);
		AppVariablePageUtils.enterVariableName(page, VARIABLE_NAME);
		AppVariablePageUtils.selectVariableType(page, "block");
		AppVariablePageUtils.enterVariableValue(page, VARIABLE_VALUE);
		if (AppVariablePageUtils.isCreateVariableButtonEnabled(page)) {
			AppVariablePageUtils.clickOnCreateVariableButton(page);
		}
		Assertions.assertEquals(1, AppVariablePageUtils.countVariablesInList(page, VARIABLE_NAME),
				"A duplicate variable name must not be added");
	}

	// ------------------------------------------------------------- Notebooks

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-NBK-01_[Notebooks] Create a notebook and keep it after save and reopen")
	public void askLLMtemplateEditNotebooksCreate_regression(@PWPage Page page) {
		createAskLlmApp(page);
		createNotebook(page);

		saveAndReopenInEditMode(page);
		NotebookPageUtils.openNotebooksPanelIfClosed(page);
		NotebookPageUtils.checkNotebookPresence(page, NOTEBOOK_NAME);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-NBK-02_[Notebooks] Find a notebook with the search box")
	public void askLLMtemplateEditNotebooksSearch_regression(@PWPage Page page) {
		createAskLlmApp(page);
		createNotebook(page);

		NotebookPageUtils.openNotebooksPanelIfClosed(page);
		NotebookPageUtils.SearchForNotebook(page, NOTEBOOK_NAME);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-NBK-03_[Notebooks] Duplicate a notebook")
	public void askLLMtemplateEditNotebooksDuplicate_regression(@PWPage Page page) {
		createAskLlmApp(page);
		createNotebook(page);

		NotebookPageUtils.openNotebooksPanelIfClosed(page);
		NotebookPageUtils.duplicateNotebook(page, NOTEBOOK_NAME);
		Assertions.assertTrue(NotebookPageUtils.countNotebooksContaining(page, NOTEBOOK_NAME) >= 2,
				"Duplicated notebook is not listed");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-NBK-04_[Notebooks] Delete a notebook")
	public void askLLMtemplateEditNotebooksDelete_regression(@PWPage Page page) {
		createAskLlmApp(page);
		createNotebook(page);

		NotebookPageUtils.openNotebooksPanelIfClosed(page);
		NotebookPageUtils.deleteNotebook(page, NOTEBOOK_NAME);
		Assertions.assertTrue(NotebookPageUtils.isNotebookAbsentFromList(page, NOTEBOOK_NAME),
				"Notebook is still listed after delete");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-NBK-05_[Notebooks][Negative] Reject a notebook without a name")
	public void askLLMtemplateEditNotebooksEmptyName_negative(@PWPage Page page) {
		createAskLlmApp(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		Assertions.assertFalse(NotebookPageUtils.isQuerySubmitButtonEnabled(page),
				"A notebook without a name must not be accepted");
	}

	// --------------------------------------------- Files, Settings, Reset, Terminal

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-FIL-01_[Files] Open the Files panel")
	public void askLLMtemplateEditFilesPanel_regression(@PWPage Page page) {
		createAskLlmApp(page);
		assertLeftPanelTabOpens(page, "Files");
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-EDIT-SET-01_[Settings] Open the Settings panel")
	public void askLLMtemplateEditSettingsPanel_regression(@PWPage Page page) {
		createAskLlmApp(page);
		DragAndDropBlocksPageUtils.clickOnLeftPanelTab(page, "Settings");
		assertThat(page.getByText("AppSettings").first()).isVisible();
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("REG-APP-TPL-02-MANAGE_[Positive] Manage Ask LLM App - settings page, access, search, filter, clone, delete")
	public void askLLMtemplateManage_regression(@PWPage Page page) {
		createAskLlmApp(page);

		CatalogAccessPageUtility.clickOnSettings(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		assertSectionVisible(page, "Access Settings");
		assertSectionVisible(page, "Pending Requests");
		CatalogAccessPageUtility.clickOnTab(page, "Settings");
		assertSectionVisible(page, "Portals");
		assertSectionVisible(page, "Reactors");
		CatalogAccessPageUtility.clickOnTab(page, "MCP Usage");
		assertSectionVisible(page, "Available Tools");

		openAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		Assertions.assertTrue(AppPageUtils.isAppDisplayedOnPage(page, appName, ""),
				"App is not found by search");

		AppPageUtils.searchFilterValueOnAppPage(page, "Test1");
		AppPageUtils.selectFilterValueOnAppPage(page, "Tag", "Test1");
		Assertions.assertTrue(AppPageUtils.isAppDisplayedOnPage(page, appName, ""),
				"App is not found when filtering by tag Test1");
		AppPageUtils.selectFilterValueOnAppPage(page, "Tag", "Test1");

		clonedAppName = "Clone app " + timestamp;
		AppPageUtils.clickOnMoreVertIcon(page, appName, "");
		AppPageUtils.clickOnOption(page, "Clone App");
		AppPageUtils.enterCloneAppName(page, "Clone app", timestamp);
		AppPageUtils.enterCloneAppDescription(page, "cloned app");
		AppPageUtils.clickOnButton(page, "Next");
		AppPageUtils.clickOnButton(page, "Clone");
		openAppLibrary(page);
		AppPageUtils.searchApp(page, clonedAppName, "");
		Assertions.assertTrue(AppPageUtils.isAppDisplayedOnPage(page, clonedAppName, ""),
				"Cloned app is not listed");

		openAppFromLibrary(page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);

		Assertions.assertTrue(CommonUtils.navigateAndDeleteApp(page, appName), "App was not deleted");
		appDeleted = true;
	}

	@Test
	@Tag(TestTags.REGRESSION)
	@DisplayName("NEG-APP-TPL-02-EDIT_[Negative] Invalid or cancelled edit, unauthorised change and cancelled delete of Ask LLM App")
	public void askLLMtemplateInvalidEdit_negative(@PWPage Page page) {
		createAskLlmApp(page);

		editTitle(page);
		openAppFromLibrary(page);
		AppTemplatePageUtils.verifyPageWithTitle(TITLE, page);

		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		AppVariablePageUtils.clickOnVariableOption(page);
		AppVariablePageUtils.clickOnAddVariableButton(page);
		AppVariablePageUtils.enterVariableName(page, "");
		AppVariablePageUtils.selectVariableType(page, "block");
		Assertions.assertFalse(AppVariablePageUtils.isCreateVariableButtonEnabled(page),
				"A variable without a name must not be accepted");

		openAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnMoreVertIcon(page, appName, "");
		AppPageUtils.clickOnOption(page, "Delete App");
		AppPageUtils.clickOnButton(page, "Cancel");
		Assertions.assertTrue(AppPageUtils.isAppDisplayedOnPage(page, appName, ""),
				"App must still exist after the delete is cancelled");

		logout(page);
		try {
			loginReadOnly(page);
			openAppLibrary(page);
			assertAppAbsentFromLibrary(page, "A read-only user must not see a private app");
		} finally {
			logout(page);
			loginNativeAdmin(page);
		}
	}

}


