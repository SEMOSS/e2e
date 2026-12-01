package aicore.unit.playground;

import aicore.utils.TestTags;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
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
import aicore.utils.CommonUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.CatalogPageUtils;

/**
 * Converted from Features/playground/PlaygroundConfigurationMenu.feature.
 */
@Tag(TestTags.REGRESSION)
public class PlaygroundConfigurationMenuTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundConfigurationMenuTests.class);

	private static final String MODEL_CATALOG_NAME = "ModelCatalog";
	private static final String VECTOR_CATALOG_NAME = "FAISSVector";

	private String timestamp;
	/** created by the vector loop as "FAISSVector" + i + 1 + timestamp for i = 1 */
	private String knowledgeName;
	/** every vector created in setup: the tracker only keeps the last one */
	private final List<String> vectorIds = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		timestamp = CommonUtils.getTimeStampName();
		knowledgeName = VECTOR_CATALOG_NAME + 1 + 1 + timestamp;
		vectorIds.clear();

		loginAdmin(page);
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
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		EditMetadataPageUtils.clickEditIcon(page);
		for (String tag : "embeddings".split(", ")) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		EditMetadataPageUtils.clickOnSubmit(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		addVectors(page, 2, "FAISS", VECTOR_CATALOG_NAME, "MCP", MODEL_CATALOG_NAME);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the tracker only keeps the last vector: delete the other vectors here, before their embedder model
		String trackedVectorId = TestResourceTrackerHelper.getInstance()
				.getCatalogId(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR);
		for (String vectorId : vectorIds) {
			if (!vectorId.equals(trackedVectorId)
					&& !CommonUtils.deleteCatalogForCleanup(page, vectorId)) {
				logger.warn("Failed to delete Vector: {}", vectorId);
			}
		}
		// @DeleteTestCatalog
		deleteTrackedCatalogs(page);
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@DisplayName("Validate Playground Configuration tab for knowledge - add/search/delete knowledge , Max token, Temperature and Instructions section")
	void knowledgeMaxTokenTemperatureAndInstructionsSections(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.openSettingsPanel(page);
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

	/** Deletes the catalogs created by this test */
	private void deleteTrackedCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (id != null && !id.isBlank()) {
					boolean deleted = CommonUtils.deleteCatalogForCleanup(page, id);
					if (deleted) {
						logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
					} else {
						logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
					}
				} else {
					logger.warn("Catalog ID not available for Type: {}", type);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
