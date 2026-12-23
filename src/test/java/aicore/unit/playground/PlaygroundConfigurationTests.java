package aicore.unit.playground;

import aicore.utils.TestTags;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.framework.SemossApi;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.vector.AddVectorFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.Steps;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.model.ModelPageUtils;

/**
 * Converted from Features/playground/PlaygroundConfiguration.feature, PlaygroundConfigurationMenu.feature and
 * PlaygroundConfigurationMCP.feature (the former PlaygroundConfigurationMenuTests and PlaygroundConfigurationMCPTests).
 */
@Tag(TestTags.REGRESSION)
public class PlaygroundConfigurationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundConfigurationTests.class);

	private static final String MODEL_CATALOG_NAME = "ModelCatalog";
	private static final String VECTOR_CATALOG_NAME = "FAISSVector";
	private static final String APP_TYPE = "Drag and Drop";
	private static final String APP_NAME = "PlaygroundMCP app";

	private String timestamp;
	/** created by the vector loop as "FAISSVector" + i + 1 + timestamp for i = 1 */
	private String knowledgeName;
	/** every model the test created: the tracker only keeps the last one */
	private final List<String> modelIds = new ArrayList<>();
	/** every vector the test created */
	private final List<String> vectorIds = new ArrayList<>();
	/** every app the test created (by name) */
	private final List<String> appNames = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		TestResourceTrackerHelper.getInstance().setAppName(null);
		timestamp = CommonUtils.getTimeStampName();
		knowledgeName = VECTOR_CATALOG_NAME + 1 + 1 + timestamp;
		modelIds.clear();
		vectorIds.clear();
		appNames.clear();

		loginAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		List<String> deleted = new ArrayList<>();
		// vectors before their embedder model
		for (String id : vectorIds) {
			deleteCatalog(page, id, "Vector");
			deleted.add(id);
		}
		for (String id : modelIds) {
			deleteCatalog(page, id, "Model");
			deleted.add(id);
		}
		// @DeleteTestCatalog: anything else the tracker holds
		try {
			for (Map.Entry<String, String> entry : TestResourceTrackerHelper.getInstance().getCatalogType()
					.entrySet()) {
				String id = entry.getValue();
				if (id != null && !id.isBlank() && !deleted.contains(id)) {
					deleteCatalog(page, id, entry.getKey());
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
		// @DeleteCreatedTestApp
		for (String appName : appNames) {
			try {
				if (!CommonUtils.deleteAppForCleanup(page, appName)) {
					logger.warn("Failed to delete App: {}", appName);
				}
			} catch (RuntimeException e) {
				logger.warn("Failed to delete App: {}", appName, e);
			}
		}
		TestResourceTrackerHelper.getInstance().setAppName(null);
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	/**
	 * The three configuration scenarios after one login (replaces addAndSearchModelInConfigurationTab,
	 * PlaygroundConfigurationMenuTests#knowledgeMaxTokenTemperatureAndInstructionsSections and
	 * PlaygroundConfigurationMCPTests#addAndSearchMcpAppInConfigurationTab). Each section creates what its scenario's
	 * Background created, then checks the playground's settings panel; in order, and the first failure ends the
	 * test.
	 */
	@Test
	@DisplayName("Validate Playground Configuration tab - add/search Model; add/search/delete knowledge and "
			+ "Instructions section; add/search MCP App")
	void playgroundConfigurationTab(@PWPage Page page) {
		Steps.run(Steps.step("Add/search Model", () -> {
			HomePageUtils.navigateToHomePage(page);
			addAndSearchModelInConfigurationTab(page);
		}), Steps.step("Knowledge and Instructions sections", () -> {
			HomePageUtils.navigateToHomePage(page);
			knowledgeAndInstructionsSections(page);
		}), Steps.step("Add/search MCP App", () -> {
			HomePageUtils.navigateToHomePage(page);
			addAndSearchMcpAppInConfigurationTab(page);
		}));
	}

	/** Opens the playground from the build page and its settings panel */
	private void openPlaygroundSettings(Page page) {
		HomePageUtils.navigateToHomePage(page);
		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.openSettingsPanel(page);
	}

	/** Validate Playground Configuration tab for Model - add/search Model */
	private void addAndSearchModelInConfigurationTab(Page page) {
		// Background: Playground Configuration tab for Model - add model
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		addModels(page, 2, "OpenAI", "GPT-4.1", "Model", "Test@1234", "text-generation");

		openPlaygroundSettings(page);
		PlaygroundPageUtils.verifyModelCatalogDropdownPresent(page, "Model");
		PlaygroundPageUtils.clickOnModelCatalogDropdown(page);
		PlaygroundPageUtils.verifyModelIsChecked(page, "default");
		// full name: earlier runs can leave other "Model2..." models behind
		String model2 = "Model2" + timestamp;
		PlaygroundPageUtils.searchModelInSearchbox(page, model2);
		PlaygroundPageUtils.verifyModelVisibleInDropdown(page, model2);
		PlaygroundPageUtils.selectModelFromDropdown(page, model2);
		PlaygroundPageUtils.verifyModelIsChecked(page, model2);
	}

	/**
	 * Validate Playground Configuration tab for knowledge - add/search/delete knowledge , Max token, Temperature and
	 * Instructions section
	 */
	private void knowledgeAndInstructionsSections(Page page) {
		// Background: Create and edit Vector
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		Map<String, String> modelDetails = new LinkedHashMap<>();
		modelDetails.put("Catalog Name", MODEL_CATALOG_NAME);
		modelDetails.put("Open AI Key", "Test@1234");
		for (Map.Entry<String, String> row : modelDetails.entrySet()) {
			// "Catalog Name" gets the timestamp appended inside fillCatalogCreationForm
			AddModelFormUtils.fillCatalogCreationForm(page, row.getKey(), row.getValue(), timestamp);
		}
		AddModelFormUtils.clickOnCreateModelButton(page);
		modelIds.add(CatalogAccessPageUtility.getCatalogAndCopyId(page));
		EditMetadataPageUtils.clickEditIcon(page);
		for (String tag : "embeddings".split(", ")) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		EditMetadataPageUtils.clickOnSubmit(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		addVectors(page, 2, "FAISS", VECTOR_CATALOG_NAME, "MCP", MODEL_CATALOG_NAME);

		openPlaygroundSettings(page);
		PlaygroundPageUtils.verifyInstructionsSectionIsDisplayed(page);
		// Max Token was removed from the chat settings. Temperature is only shown when the enableTemperature
		// feature flag is on (off by default), see PlaygroundPageUtils.verifyTemperatureSectionIsDisplayed.
		PlaygroundPageUtils.clickOnKnowledgeDropdown(page);
		PlaygroundPageUtils.clickVerifyKnowledgeVisibleInAvailableTools(page, knowledgeName);
		PlaygroundPageUtils.verifyKnowledgeIsChecked(page, knowledgeName);
		PlaygroundPageUtils.saveAddedKnowledgeList(page);
		PlaygroundPageUtils.verifyAddedKnowledgeModelKnowledgeSection(page, knowledgeName);
		PlaygroundPageUtils.deleteAddedKnowledgeModelKnowledgeSection(page, knowledgeName);
		PlaygroundPageUtils.verifyKnowledgeRemovedKnowledgeSection(page, knowledgeName);
		PlaygroundPageUtils.clickOnKnowledgeDropdown(page);
		PlaygroundPageUtils.searchKnowledgeInSearchbox(page, knowledgeName);
	}

	/** Validate Playground Configuration tab for App - add/search MCP APP */
	private void addAndSearchMcpAppInConfigurationTab(Page page) {
		// Background: two MCP apps
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, APP_TYPE);
		addApps(page, 2, APP_TYPE, APP_NAME, "Created for Playground", "MCP");
		String fetchName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchName.isEmpty(), "Fetched App Name is Empty");

		openPlaygroundSettings(page);
		// full names: earlier runs can leave other "PlaygroundMCP app0 ..." apps behind
		String app0 = APP_NAME + "0 " + timestamp;
		String app1 = APP_NAME + "1 " + timestamp;
		PlaygroundPageUtils.clickOnToolboxDropdown(page);
		PlaygroundPageUtils.clickOverifyMCPAppVisibleInAvailableTools(page, app1);
		PlaygroundPageUtils.verifyAddedMCPAppSelectedList(page, app1);
		PlaygroundPageUtils.saveAddedMCPList(page);
		PlaygroundPageUtils.verifyAddedMCPModelMCPSection(page, app1);
		PlaygroundPageUtils.deleteAddedMCPModelMCPSection(page, app1);
		PlaygroundPageUtils.verifyMCPRemovedToolboxSection(page, app1);
		PlaygroundPageUtils.clickOnToolboxDropdown(page);
		PlaygroundPageUtils.searchAndSelectMCPModel(page, app0);
		PlaygroundPageUtils.verifyAddedMCPAppSelectedList(page, app0);
		PlaygroundPageUtils.saveAddedMCPList(page);
		PlaygroundPageUtils.verifyAddedMCPModelMCPSection(page, app0);
	}

	/**
	 * Mirrors AddModelSteps "User add {string} models with details ..." - catalog names are
	 * catalogName + (i + 1) + timestamp. Every created model's id is kept in modelIds for cleanup.
	 */
	private void addModels(Page page, int modelCount, String modelType, String modelName, String catalogName,
			String apiKey, String tags) {
		for (int i = 0; i < modelCount; i++) {
			AddModelFormUtils.selectModelType(page, modelType);
			AddModelFormUtils.selectModel(page, modelName);
			AddModelFormUtils.enterCatalogName(page, catalogName + (i + 1) + timestamp);
			AddModelFormUtils.enterOpenAIKey(page, apiKey);
			AddModelFormUtils.clickOnCreateModelButton(page);
			EditMetadataPageUtils.clickEditIcon(page);
			for (String tag : tags.split(", ")) {
				EditMetadataPageUtils.enterTagName(page, tag);
			}
			EditMetadataPageUtils.clickOnSubmit(page);
			modelIds.add(CatalogAccessPageUtility.getCatalogAndCopyId(page));
			if (i < modelCount - 1) {
				MainMenuUtils.openMainMenu(page);
				MainMenuUtils.clickOnOpenModel(page);
				ModelPageUtils.clickAddModelButton(page);
			}
		}
	}

	/**
	 * Mirrors AddVectorDatabaseSteps "User add {string} vectors with details ..." - vector names are
	 * catalogName + i + 1 + timestamp (string concatenation, i.e. FAISSVector01..., FAISSVector11...; the
	 * timestamp keeps them unique across runs) and the embedder model is modelName + timestamp (the switch's
	 * default branch). Every created vector's id is kept in vectorIds for cleanup.
	 */
	private void addVectors(Page page, int vectorCount, String connectionName, String catalogName, String tag,
			String modelName) {
		for (int i = 0; i < vectorCount; i++) {
			AddVectorFormUtils.selectConnections(page, connectionName);
			AddVectorFormUtils.enterVectorCatalogName(page, catalogName + i + 1 + timestamp);
			AddVectorFormUtils.enterVectorTag(page, tag);
			switch (modelName) {
			case "TextEmbeddings BAAI-Large-En-V1.5":
			case "Model":
				AddVectorFormUtils.selectModelfromEmbedderDropdown(page, modelName);
				break;
			default:
				AddVectorFormUtils.selectModelfromEmbedderDropdown(page, modelName + timestamp);
			}
			AddVectorFormUtils.clickOnCreateVectorButton(page);
			String vectorId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
			vectorIds.add(vectorId);
			// the knowledge picker lists only vectors tagged MCP, and the add vector form does not save the tags
			// it was given (it sets them by catalog name, which the server rejects): set them on the new vector
			SemossApi.setEngineTags(page, vectorId, List.of(tag));
			if (i < vectorCount - 1) {
				MainMenuUtils.openMainMenu(page);
				MainMenuUtils.clickOnOpenVector(page);
				CatalogPageUtils.clickAddCatalogButton(page, "Vector");
			}
		}
	}

	/**
	 * Mirrors CreateAppUsingDragAndDropSteps "User add {string} app with details ..." - app names are
	 * appName + i + " " + timestamp (the timestamp is appended before CreateAppPopupUtils.enterAppName). Every app's
	 * name is kept in appNames for cleanup.
	 */
	private void addApps(Page page, int appCount, String appType, String appName, String appDescription,
			String tag) {
		for (int i = 0; i < appCount; i++) {
			String name = appName + i + " " + timestamp;
			appNames.add(name);
			CreateAppPopupUtils.enterAppName(page, name);
			CreateAppPopupUtils.enterAppDescription(page, appDescription);
			CreateAppPopupUtils.enterTags(page, tag);
			CreateAppPopupUtils.clickOnCreateButton(page);
			if (i < appCount - 1) {
				MainMenuUtils.openMainMenu(page);
				MainMenuUtils.clickOnOpenAppLibrary(page);
				AppPageUtils.clickOnCreateNewAppButton(page);
				CreateAppPopupUtils.clickOnGetStartedButton(page, appType);
			}
		}
	}

	private void deleteCatalog(Page page, String id, String type) {
		try {
			if (CommonUtils.deleteCatalogForCleanup(page, id)) {
				logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
			} else {
				logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
			}
		} catch (RuntimeException e) {
			logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id, e);
		}
	}
}
