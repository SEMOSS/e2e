package aicore.unit.documentation.buildingapps;

import aicore.utils.TestEnvironment;
import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.AppTemplatePageUtils;
import aicore.utils.page.app.AppVariablePageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.model.ModelPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/AppTemplates.feature
 */
@Tag(TestTags.DOCUMENTATION)
public class AppTemplatesTests extends AbstractPlaywrightTestBase {

	private String timestamp;
	private String appName;
	private String modelCatalogId;
	private String copiedCatalogName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		appName = null;
		modelCatalogId = null;
		copiedCatalogName = null;
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// @DeleteCreatedTestApp
		if (appName != null && !appName.isBlank()) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		// @DeleteTestCatalog
		if (modelCatalogId != null && !modelCatalogId.isBlank()) {
			CommonUtils.deleteCatalogForCleanup(page, modelCatalogId);
		}
		logout(page);
	}

	private void skipIfVersionMatch(Page page) {
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
	}

	private void openCreateNewApp(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
	}

	private String fetchAppName(Page page) {
		String fetchName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchName.isEmpty(), "Fetched App Name is Empty");
		return fetchName;
	}

	private void createAppFromTemplate(Page page, String templateName, String name) {
		AppTemplatePageUtils.selectTemplateFromList(templateName, page);
		CreateAppPopupUtils.enterAppName(page, name + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = fetchAppName(page);
	}

	private void uploadFile(Page page, String fileName) {
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		String expectedFileName = fileName.contains("/") ? fileName.substring(fileName.lastIndexOf('/') + 1)
				: fileName;
		Assertions.assertEquals(expectedFileName, uploadedFileName, "file is not uploaded successfully");
	}

	@Test
	@DisplayName("Documentation for Visualize CSV template")
	void visualizeCsvTemplate(@PWPage Page page) throws Exception {
		screenshots.start("Building Apps/App Templates");
		openCreateNewApp(page);
		screenshots.captureAndHighlight("button", "Visualize CSV", "AskCSV1");
		AppTemplatePageUtils.selectTemplateFromList("Visualize CSV", page);
		CreateAppPopupUtils.enterAppName(page, "Test app" + " " + timestamp);
		screenshots.captureAndHighlight("buttonType", "submit", "AskCSV2");
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = fetchAppName(page);
		screenshots.captureAndHighlight("Block", "upload", "AskCSV3");
		screenshots.completeAndCompare("Visualize CSV Overview");
	}

	@Test
	@DisplayName("Documentation for Ask CSV template")
	void askCsvTemplate(@PWPage Page page) throws Exception {
		screenshots.start("Building Apps/App Templates");
		openCreateNewApp(page);
		TestEnvironment.assumeTemplateAvailable(page, "Ask CSV");
		createAppFromTemplate(page, "Ask CSV", "Test app");
		AppTemplatePageUtils.clickOnQuestionBlock(page, "Question");
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		AppTemplatePageUtils.addDescription("Give me list of people over the age of 50", page);
		screenshots.captureAndHighlight("promptcontext", "Value", "AskCSV4");
		screenshots.completeAndCompare("Visualize CSV Overview");
	}

	@Test
	@DisplayName("Documentation for Ask CSV template -onclick action")
	void askCsvTemplateOnClickAction(@PWPage Page page) throws Exception {
		screenshots.start("Building Apps/App Templates");
		openCreateNewApp(page);
		TestEnvironment.assumeTemplateAvailable(page, "Ask CSV");
		createAppFromTemplate(page, "Ask CSV", "Test app");
		AppTemplatePageUtils.clickOnQuestionBlock(page, "Question");
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		AppTemplatePageUtils.addDescription("Give me list of people over the age of 50", page);
		AppTemplatePageUtils.clickOSubmitBlock(page);
		DragAndDropBlocksPageUtils.clickOnNewActionButton(page, "On Click");
		DragAndDropBlocksPageUtils.selectActionOptionFromDropdown(page, "Query");
		DragAndDropBlocksPageUtils.selectOptionFromActionList(page, "ask-model");
		DragAndDropBlocksPageUtils.clickOnSaveQueryButton(page);
		screenshots.captureAndHighlight("blocksettingelement", "Run Query", "AskCSV5");
		screenshots.completeAndCompare("Visualize CSV Overview");
	}

	@Test
	@DisplayName("Documentation for ASK LLM Template - model screenshot")
	void askLlmTemplateModelScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("Building Apps/App Templates");
		openCreateNewApp(page);
		TestEnvironment.assumeTemplateAvailable(page, "Ask LLM");
		createAppFromTemplate(page, "Ask LLM", "Test app");
		AppVariablePageUtils.clickOnVariableOption(page);
		screenshots.captureAndHighlight("testidelement , blocksettingelement", "workspace-Variables , model",
				"modelchange");
		screenshots.completeAndCompare("Variables Guide Template Creation");
	}

	@Test
	@DisplayName("Documentation for Ask LLM template")
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void askLlmTemplate(@PWPage Page page) throws Exception {
		screenshots.start("Building Apps/App Templates");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		AddFunctionPageUtils.deleteCatalog(page, "Model", TestResources.LLAMA3_70B_INSTRUCT_NAME);
		ModelPageUtils.clickAddModelButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, TestResources.LLAMA3_70B_INSTRUCT_ZIP);
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		copiedCatalogName = AppVariablePageUtils.getCatalogNameForVariable(page);
		modelCatalogId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		screenshots.captureAndHighlight("button", "Create New App", "LandingPage1");
		AppPageUtils.clickOnCreateNewAppButton(page);
		screenshots.captureAndHighlight("appTypeTile , useTemplateButton", "Ask LLM , Ask LLM", "askLLMclick");
		AppTemplatePageUtils.selectTemplateFromList("Ask LLM", page);
		screenshots.captureScreenshot("AskLLMcreation");
		CreateAppPopupUtils.enterAppName(page, "Test app" + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = fetchAppName(page);
		AppTemplatePageUtils.clickOnQuestionBlock(page, "Question");
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		AppTemplatePageUtils.addDescription("When did covid start", page);
		screenshots.captureScreenshot("llmone");
		AppTemplatePageUtils.clickOSubmitBlock(page);
		screenshots.captureScreenshot("llmtwo");
		AppVariablePageUtils.clickOnVariableOption(page);
		AppVariablePageUtils.clickOnVariableOpenMenu(page, "Model");
		AppVariablePageUtils.clickOnEditVariableOption(page, "model");
		AppVariablePageUtils.setVariableValue(page, copiedCatalogName);
		AppVariablePageUtils.clickOnSaveVariableButton(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnQueryName(page, "ask-llm");
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnRunAllCellButton(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		AppTemplatePageUtils.clickOnResponseBlock(page);
		screenshots.captureScreenshot("llmthree");
		screenshots.completeAndCompare("Ask LLM");
	}

	@Test
	@DisplayName("Documentation for Landing Page template")
	void landingPageTemplate(@PWPage Page page) throws Exception {
		screenshots.start("Building Apps/App Templates");
		openCreateNewApp(page);
		screenshots.captureAndHighlight("appTypeTile , useTemplateButton", "Landing Page , Landing Page",
				"landingpagecreation");
		AppTemplatePageUtils.selectTemplateFromList("Landing Page", page);
		CreateAppPopupUtils.enterAppName(page, "Demo landing page" + " " + timestamp);
		screenshots.captureAndHighlight("buttontype", "submit", "landingone");
		CreateAppPopupUtils.clickOnCreateButton(page);
		// scenario is not tagged @DeleteCreatedTestApp, so the created app is not deleted afterwards
		fetchAppName(page);
		screenshots.completeAndCompare("Landing Page Template");
	}

	@Test
	@DisplayName("Documentation for Variable Guide Template Creation")
	void variableGuideTemplateCreation(@PWPage Page page) throws Exception {
		screenshots.start("Building Apps/App Templates");
		openCreateNewApp(page);
		screenshots.captureAndHighlight("appTypeTile , useTemplateButton", "Variables Guide , Variables Guide",
				"varGuideCreation");
		screenshots.completeAndCompare("Variables Guide Template Creation");
	}
}
