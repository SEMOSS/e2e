package aicore.unit.settings.vector;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import aicore.utils.TestTags;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.vector.AddVectorFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogPageUtils;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.utils.settings.ResourceGovernancePageUtils;
import aicore.utils.settings.SettingsPageUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Converted from src/test/resources/Features/settings/VectorSetting.feature
 *
 * Login: the first scenario of the feature is tagged @LoginWithAdmin and Cucumber
 * logs in once per feature, so both outlines ran as the Admin user.
 */
@Tag(TestTags.REGRESSION)
@Tag(TestTags.SMOKE)
public class VectorSettingTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(VectorSettingTests.class);

	private static final String VECTOR_TYPE = "Vector";

	private String timestamp;

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		timestamp = CommonUtils.getTimeStampName();
		loginAdmin(page);

		// Background: Create model tagged with embeddings
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, "Catalog" + timestamp);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		String toastMessage = "Successfully added LLM to catalog";
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, toastMessage);
		Assertions.assertEquals(actualMessage, toastMessage, "Model creation failed");
		EditMetadataPageUtils.clickEditIcon(page);
		addTags(page, "embeddings");
		EditMetadataPageUtils.clickOnSubmit(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		try {
			HomePageUtils.navigateToHomePage(page);
			// @DeleteTestCatalog
			deleteTestCatalogs(page);
		} finally {
			logout(page);
		}
	}

	@ParameterizedTest(name = "Create vector: {1}")
	@DisplayName("Create vector")
	@CsvSource({
			"FAISS, FAISS Vector DB01, Catalog, Token, 510, 17",
			"FAISS, FAISS Vector DB02, Catalog, Page by page, 512, 19",
			"FAISS, FAISS Vector DB03, Catalog, Markdown, 512, 15" })
	void createVector(String connection, String catalogName, String modelName, String chunkingStrategy,
			String contentLength, String contentOverlap, @PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		createVectorCatalog(page, connection, catalogName, modelName, chunkingStrategy, contentLength,
				contentOverlap);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		// Toast validation step is commented out in the feature file.
		VectorCatalogPageUtils.verifyVectorTitle(page, catalogName + timestamp);
	}

	@ParameterizedTest(name = "Validate Search Functionality: {1}")
	@DisplayName("Validate Search Functionality")
	@CsvSource({
			"FAISS, FAISS Vector DB01, Catalog, Token, 510, 17",
			"FAISS, FAISS Vector DB02, Catalog, Page by page, 512, 19",
			"FAISS, FAISS Vector DB03, Catalog, Markdown, 512, 15" })
	void validateSearchFunctionality(String connection, String catalogName, String modelName,
			String chunkingStrategy, String contentLength, String contentOverlap, @PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		createVectorCatalog(page, connection, catalogName, modelName, chunkingStrategy, contentLength,
				contentOverlap);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode(page);
		// the "Vector Settings" page was replaced by the Vector type of Resource Governance
		ResourceGovernancePageUtils.openResourceGovernance(page);
		ResourceGovernancePageUtils.selectType(page, VECTOR_TYPE);
		assertThat(ResourceGovernancePageUtils.getSearchBox(page, VECTOR_TYPE)).isVisible();
		ResourceGovernancePageUtils.searchResource(page, VECTOR_TYPE, catalogName + timestamp);
		Locator searchedVector = ResourceGovernancePageUtils.getResource(page, VECTOR_TYPE, catalogName + timestamp);
		assertThat(searchedVector).hasCount(1);
		assertThat(searchedVector).isVisible();

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName + timestamp);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, catalogName + timestamp);
	}

	private void createVectorCatalog(Page page, String connection, String catalogName, String modelName,
			String chunkingStrategy, String contentLength, String contentOverlap) {
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		AddVectorFormUtils.selectConnections(page, connection);
		AddVectorFormUtils.enterVectorCatalogName(page, catalogName + timestamp);
		selectModelFromEmbedderField(page, modelName);
		AddVectorFormUtils.selectStrategyfromChunkingStrategyDropdown(page, chunkingStrategy);
		AddVectorFormUtils.enterContentLength(page, contentLength);
		AddVectorFormUtils.enterContentOverlap(page, contentOverlap);
		AddVectorFormUtils.clickOnCreateVectorButton(page);
	}

	private void selectModelFromEmbedderField(Page page, String modelName) {
		switch (modelName) {
		case "TextEmbeddings BAAI-Large-En-V1.5":
		case "Llama3-70B-Instruct":
		case "Model":
			AddVectorFormUtils.selectModelfromEmbedderDropdown(page, modelName);
			break;
		default:
			AddVectorFormUtils.selectModelfromEmbedderDropdown(page, modelName + timestamp);
		}
	}

	private void addTags(Page page, String tags) {
		for (String tag : tags.split(", ")) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
	}

	private void enableAdminMode(Page page) {
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		} else {
			logger.info("Admin button is not visible");
		}
	}

	/** Deletes the catalogs created by this test */
	private void deleteTestCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (id != null && !id.isBlank()) {
					try {
						boolean deleted = CommonUtils.deleteCatalogForCleanup(page, id);
						if (deleted) {
							logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
						} else {
							logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
						}
					} catch (Exception | Error e) {
						logger.error("Error deleting catalog. Type: " + type + ", ID: " + id, e);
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
