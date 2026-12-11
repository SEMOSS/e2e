package aicore.unit.documentation.platformnavigation;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.app.AppSettingsPageUtils;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.settings.SettingsPageUtils;
import aicore.pages.EmbedDocumentPageUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/ModelCatalogDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation (+ @DeleteTestCatalog on "Create a Model" and
 * "NB3"). The two "Create Simple One or More Model" scenarios do not copy a catalog id, so nothing is tracked and the
 * shared tearDown cleanup is a no-op for them (their models are not deleted, same as the feature).
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class ModelCatalogDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(ModelCatalogDocumentationTests.class);

	private static final String MODEL_ADDED_TOAST = "Successfully added LLM to catalog";

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		deleteTestCatalogs(page);
		// models made by createModels (no-op when the test already deleted them); screenshots is null when the test was skipped
		if (screenshots != null) {
			ModelPageUtils.deleteCreatedModels(page);
		}
		logout(page);
	}

	/**
	 * The model catalog with new models, creating and sharing a model, and a model's Usage tab for an approved editor.
	 * Replaces the former tests createSimpleOneOrMoreModelAndCaptureScreenshot and
	 * createSimpleOneOrMoreModelAndCaptureModelCatalogScreenshot (both created the same four models and captured the
	 * same catalog page), createAModel and modelCatalogCreateNewAppNB3Screenshot. createAModel runs after the catalog
	 * screenshots so that its Usage screenshot is the one kept, as before.
	 */
	@Test
	@DisplayName("Model catalog, Create a Model and Model Usage (NB3) screenshots")
	void modelCatalogDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("createSimpleOneOrMoreModelAndCaptureScreenshot and createSimpleOneOrMoreModelAndCaptureModelCatalogScreenshot", () -> {
					screenshots.start("PlatformNavigation/Model Catalog");
					createModels(page, "2", "OpenAI", "GPT-4.1", "Model 1", "Test123");
					createModels(page, "2", "OpenAI", "GPT-5", "Model 2", "Test123");
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					screenshots.captureScreenshot("Model Catalog");
					screenshots.start("SimpleModelInteraction");
					screenshots.captureScreenshot("ModelCatalog");
					screenshots.completeAndCompare("Model Catalog");
					screenshots.start("PlatformNavigation/Model Catalog");
					ModelPageUtils.userClickOnCreatedModel(page);
					SettingsPageUtils.clickOnSection(page, "Usage");
					screenshots.captureAndHighlight("tab", "Usage");
					screenshots.captureAndHighlight("copyid", "Copy Model ID", "copy Model ID");
					ModelPageUtils.deleteCreatedModels(page);
					screenshots.completeAndCompare("Model Catalog");
				}),
				Steps.step("createAModel", () -> {
					startSection(page);
					screenshots.start("PlatformNavigation/Model Catalog");
					MainMenuUtils.openMainMenu(page);
					screenshots.captureAndHighlight("button", "Model");
					MainMenuUtils.clickOnOpenModel(page);
					screenshots.captureAndHighlight("button", "Add Model");
					ModelPageUtils.clickAddModelButton(page);
					screenshots.captureScreenshot("Model Options");
					AddModelFormUtils.selectModelType(page, "OpenAI");
					AddModelFormUtils.selectModel(page, "GPT-4.1");
					AddModelFormUtils.enterCatalogName(page, "Model" + timestamp);
					AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
					AddModelFormUtils.clickOnCreateModelButton(page);
					verifyToastMessage(page, MODEL_ADDED_TOAST);
					verifyModelTitle(page, "Model");
					CatalogAccessPageUtility.getCatalogAndCopyId(page);
					// Export is in the header's Actions menu; details are edited in the Settings tab
					screenshots.captureAndHighlight("button", "Actions", "Export");
					screenshots.captureAndHighlight("tab", "Settings", "Edit");
					screenshots.captureAndHighlight("button", "Access Control");
					AppSettingsPageUtils.clickOnAccessControlButton(page);
					screenshots.captureAndHighlight("text", "Pending Requests");
					AICorePageUtils.clickOnTabButton(page, "Usage");
					screenshots.captureAndHighlight("tab", "Usage");
					AICorePageUtils.clickOnTabButton(page, "Usage");
					screenshots.captureAndHighlight("tab", "Usage");
					EditMetadataPageUtils.clickEditIcon(page);
					screenshots.captureFormScreenshot("Edit Model Options");
					EditMetadataPageUtils.clickOnClose(page);
					AddFunctionPageUtils.clickOnAccessControl(page);
					FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Model");
					logout(page);
					loginEditor(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					SettingsModelPageUtils.clickOnDiscoverableModelsButton(page);
					screenshots.captureAndHighlight("button", "Discoverable Models");
					EditModelPageUtils.searchModelCatalog(page, "Model" + timestamp);
					EditModelPageUtils.selectModelFromSearchOptions(page, "Model" + timestamp);
					verifyModelTitle(page, "Model");
					screenshots.captureAndHighlight("button", "Request Access");
					EmbedDocumentPageUtils.clickOnRequestAccessButton(page);
					RequestAccessPopupUtils.selectAccessType(page, "author");
					screenshots.captureScreenshot("Access Request");
					RequestAccessPopupUtils.clickOnRequestButton(page);
					logout(page);
					loginAdmin(page);
					screenshots.completeAndCompare("Model Catalog");
				}),
				Steps.step("modelCatalogCreateNewAppNB3Screenshot", () -> {
					startSection(page);
					screenshots.start("CreateNewApp");
					HomePageUtils.navigateToHomePage(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					ModelPageUtils.clickAddModelButton(page);
					AddModelFormUtils.selectModel(page, "GPT-4.1");
					AddModelFormUtils.enterCatalogName(page, "ModelGPT4o" + timestamp);
					AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
					AddModelFormUtils.clickOnCreateModelButton(page);
					verifyToastMessage(page, MODEL_ADDED_TOAST);
					verifyModelTitle(page, "ModelGPT4o");
					CatalogAccessPageUtility.getCatalogAndCopyId(page);
					VectorCatalogPageUtils.clickOnAccessControl(page);
					// User make the 'Model' as 'Discoverable'
					CatalogAccessPageUtility.setToggleStateForNonDiscovrable(page);
					verifyToastMessage(page, "Successfully made Model discoverable");
					logout(page);
					loginEditor(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					SettingsPageUtils.clickOnTab(page, "Discoverable");
					EditModelPageUtils.searchModelCatalog(page, "ModelGPT4o" + timestamp);
					EditModelPageUtils.selectModelFromSearchOptions(page, "ModelGPT4o" + timestamp);
					verifyModelTitle(page, "ModelGPT4o");
					EmbedDocumentPageUtils.clickOnRequestAccessButton(page);
					RequestAccessPopupUtils.selectAccessType(page, "read-only");
					RequestAccessPopupUtils.clickOnRequestButton(page);
					logout(page);
					loginAdmin(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					EditModelPageUtils.searchModelCatalog(page, "ModelGPT4o" + timestamp);
					EditModelPageUtils.selectModelFromSearchOptions(page, "ModelGPT4o" + timestamp);
					VectorCatalogPageUtils.clickOnAccessControl(page);
					SettingsModelPageUtils.clickOnPendingRequestsExpandButton(page);
					SettingsModelPageUtils.performActionOnPendingRequest(page, "Approve");
					logout(page);
					loginEditor(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					EditModelPageUtils.searchModelCatalog(page, "ModelGPT4o" + timestamp);
					EditModelPageUtils.selectModelFromSearchOptions(page, "ModelGPT4o" + timestamp);
					AICorePageUtils.clickOnTabButton(page, "Usage");
					screenshots.captureScreenshot("NB3");
					logout(page);
					loginAdmin(page);
					screenshots.completeAndCompare("MODELGPT4USAGE");
				}));
	}

	/**
	 * Back to the state a former test started in: the admin on the home page at the default viewport. Deletes what
	 * the previous section created first, as the former tests' teardown did (one id per catalog type is tracked).
	 */
	private void startSection(Page page) {
		screenshots.resetViewport();
		HomePageUtils.navigateToHomePage(page);
		deleteTestCatalogs(page);
		// a new timestamp per section, as each former test had its own
		timestamp = CommonUtils.getTimeStampName();
	}

	/** "User created 'N' models with the 'T' model 'M', catalog name 'C', OpenAI key 'K'" */
	private void createModels(Page page, String modelCount, String modelType, String modelName, String catalogName,
			String openAIKey) {
		for (int i = 1; i <= Integer.parseInt(modelCount); i++) {
			String catalogNameWithTimestamp = catalogName + System.currentTimeMillis();
			ModelPageUtils.createModel(page, modelType, modelName, catalogNameWithTimestamp, openAIKey);
		}
	}

	/** "User can see a toast message as '...'" */
	private void verifyToastMessage(Page page, String toastMessage) {
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, toastMessage);
		Assertions.assertEquals(toastMessage, actualMessage, "Model creation failed");
	}

	/** "User can see the Model title as '...'" */
	private void verifyModelTitle(Page page, String modelTitle) {
		String actualModelTitle = ModelPageUtils.verifyModelTitle(page, modelTitle + timestamp);
		String expectedModelTitle = ModelPageUtils.getExpectedCatalogTitle(modelTitle + timestamp);
		Assertions.assertEquals(expectedModelTitle, actualModelTitle);
	}

	/** Same cleanup as the @DeleteTestCatalog hook */
	private void deleteTestCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String id = entry.getValue();
				if (id != null && !id.isBlank()
						&& !CommonUtils.deleteCatalogForCleanup(page, id)) {
					logger.warn("Failed to Delete catalog: Type: " + entry.getKey() + ", ID = " + id);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
