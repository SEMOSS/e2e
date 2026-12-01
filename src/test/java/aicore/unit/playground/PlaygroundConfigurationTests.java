package aicore.unit.playground;

import aicore.utils.TestTags;
import java.util.ArrayList;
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

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

/**
 * Converted from Features/playground/PlaygroundConfiguration.feature.
 */
@Tag(TestTags.REGRESSION)
public class PlaygroundConfigurationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundConfigurationTests.class);

	private String timestamp;
	/** every model created in setup: the tracker only keeps the last one */
	private final List<String> modelIds = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		timestamp = CommonUtils.getTimeStampName();
		modelIds.clear();

		loginAdmin(page);
		// Background: Playground Configuration tab for Model - add model
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		addModels(page, 2, "OpenAI", "GPT-4.1", "Model", "Test@1234", "text-generation");
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the tracker only keeps the last model (Model2): delete the other models here
		String trackedModelId = TestResourceTrackerHelper.getInstance()
				.getCatalogId(TestResourceTrackerHelper.CATALOG_TYPE_MODEL);
		for (String modelId : modelIds) {
			if (!modelId.equals(trackedModelId)
					&& !CommonUtils.deleteCatalogForCleanup(page, modelId)) {
				logger.warn("Failed to delete Model: {}", modelId);
			}
		}
		// @DeleteTestCatalog
		deleteTrackedCatalogs(page);
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@DisplayName("Validate Playground Configuration tab for Model - add/search Model")
	void addAndSearchModelInConfigurationTab(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// the welcome tour opens on the first visit
		PlaygroundPageUtils.closeTourButton(page);
		PlaygroundPageUtils.openSettingsPanel(page);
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
