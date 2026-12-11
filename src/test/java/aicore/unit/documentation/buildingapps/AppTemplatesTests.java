package aicore.unit.documentation.buildingapps;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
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

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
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
@ExtendWith(DocumentationVersionCondition.class)
public class AppTemplatesTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(AppTemplatesTests.class);

	private String timestamp;
	/** Every app the test created, deleted afterwards */
	private final List<String> createdApps = new ArrayList<>();
	private String modelCatalogId;
	private String copiedCatalogName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		createdApps.clear();
		modelCatalogId = null;
		copiedCatalogName = null;
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// @DeleteCreatedTestApp
		for (String appName : createdApps) {
			if (appName != null && !appName.isBlank()) {
				CommonUtils.deleteAppForCleanup(page, appName);
			}
		}
		createdApps.clear();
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

	/** Back to the state a former test started in: the home page at the default viewport */
	private void startSection(Page page) {
		screenshots.resetViewport();
		HomePageUtils.navigateToHomePage(page);
		screenshots.start("Building Apps/App Templates");
		// a new timestamp per section, as each former test had its own: the apps share a name
		timestamp = CommonUtils.getTimeStampName();
	}

	/** Fetches the new app's name and tracks the app for deletion */
	private void fetchAppName(Page page) {
		String fetchName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchName.isEmpty(), "Fetched App Name is Empty");
		createdApps.add(fetchName);
	}

	private void createAppFromTemplate(Page page, String templateName, String name) {
		AppTemplatePageUtils.selectTemplateFromList(templateName, page);
		CreateAppPopupUtils.enterAppName(page, name + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		fetchAppName(page);
	}

	/**
	 * Whether the server has the template; the former tests skipped through an assumption, which would now skip the
	 * remaining sections too
	 */
	private boolean templateAvailable(Page page, String templateName) {
		if (TestEnvironment.isTemplateAvailable(page, templateName)) {
			return true;
		}
		logger.warn("Skipping the '{}' screenshots: the app template is not in this server's Template Catalog",
				templateName);
		return false;
	}

	private void uploadFile(Page page, String fileName) {
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		String expectedFileName = fileName.contains("/") ? fileName.substring(fileName.lastIndexOf('/') + 1)
				: fileName;
		Assertions.assertEquals(expectedFileName, uploadedFileName, "file is not uploaded successfully");
	}

	/**
	 * The Create New App template tiles, then apps from the Visualize CSV, Landing Page, Ask CSV and Ask LLM templates.
	 * Replaces the former tests variableGuideTemplateCreation, landingPageTemplate, visualizeCsvTemplate (their first
	 * screenshots are of the same Create New App page), askCsvTemplate and askCsvTemplateOnClickAction (one app: the
	 * on click action is the next steps after the Ask CSV screenshot), askLlmTemplateModelScreenshot and
	 * askLlmTemplate. Ask CSV and Ask LLM are still only captured when the server has those templates.
	 */
	@Test
	@DisplayName("Documentation for the Visualize CSV, Landing Page, Variables Guide, Ask CSV and Ask LLM templates")
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	void appTemplatesDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("variableGuideTemplateCreation and visualizeCsvTemplate", () -> {
					// former variableGuideTemplateCreation, and the first screenshots of landingPageTemplate and
					// visualizeCsvTemplate: all of the Create New App page
					startSection(page);
					openCreateNewApp(page);
					screenshots.captureAndHighlight("appTypeTile , useTemplateButton", "Variables Guide , Variables Guide",
							"varGuideCreation");
					screenshots.completeAndCompare("Variables Guide Template Creation");
					screenshots.captureAndHighlight("appTypeTile , useTemplateButton", "Landing Page , Landing Page",
							"landingpagecreation");
					screenshots.captureAndHighlight("button", "Visualize CSV", "AskCSV1");

					// rest of former visualizeCsvTemplate
					AppTemplatePageUtils.selectTemplateFromList("Visualize CSV", page);
					CreateAppPopupUtils.enterAppName(page, "Test app" + " " + timestamp);
					screenshots.captureAndHighlight("buttonType", "submit", "AskCSV2");
					CreateAppPopupUtils.clickOnCreateButton(page);
					fetchAppName(page);
					screenshots.captureAndHighlight("Block", "upload", "AskCSV3");
					screenshots.completeAndCompare("Visualize CSV Overview");
				}),
				Steps.step("landingPageTemplate", () -> {
					// rest of former landingPageTemplate
					startSection(page);
					openCreateNewApp(page);
					AppTemplatePageUtils.selectTemplateFromList("Landing Page", page);
					CreateAppPopupUtils.enterAppName(page, "Demo landing page" + " " + timestamp);
					screenshots.captureAndHighlight("buttontype", "submit", "landingone");
					CreateAppPopupUtils.clickOnCreateButton(page);
					fetchAppName(page);
					screenshots.completeAndCompare("Landing Page Template");
				}),
				Steps.step("askCsvTemplate and askCsvTemplateOnClickAction", () -> {
					// former askCsvTemplate, then askCsvTemplateOnClickAction (the same steps and more)
					startSection(page);
					openCreateNewApp(page);
					if (templateAvailable(page, "Ask CSV")) {
						createAppFromTemplate(page, "Ask CSV", "Test app");
						AppTemplatePageUtils.clickOnQuestionBlock(page, "Question");
						BlockSettingsUtils.clickOnBlockSettingsOption(page);
						AppTemplatePageUtils.addDescription("Give me list of people over the age of 50", page);
						screenshots.captureAndHighlight("promptcontext", "Value", "AskCSV4");
						screenshots.completeAndCompare("Visualize CSV Overview");
						AppTemplatePageUtils.clickOSubmitBlock(page);
						DragAndDropBlocksPageUtils.clickOnNewActionButton(page, "On Click");
						DragAndDropBlocksPageUtils.selectActionOptionFromDropdown(page, "Query");
						DragAndDropBlocksPageUtils.selectOptionFromActionList(page, "ask-model");
						DragAndDropBlocksPageUtils.clickOnSaveQueryButton(page);
						screenshots.captureAndHighlight("blocksettingelement", "Run Query", "AskCSV5");
						screenshots.completeAndCompare("Visualize CSV Overview");
				}
				}),
				Steps.step("askLlmTemplateModelScreenshot", () -> {
					startSection(page);
					openCreateNewApp(page);
					if (templateAvailable(page, "Ask LLM")) {
						createAppFromTemplate(page, "Ask LLM", "Test app");
						AppVariablePageUtils.clickOnVariableOption(page);
						screenshots.captureAndHighlight("testidelement , blocksettingelement", "workspace-Variables , model",
								"modelchange");
						screenshots.completeAndCompare("Variables Guide Template Creation");
				}
				}),
				Steps.step("askLlmTemplate", () -> {
					startSection(page);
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
					fetchAppName(page);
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
				}));
	}
}
