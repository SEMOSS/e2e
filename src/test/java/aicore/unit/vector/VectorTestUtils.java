package aicore.unit.vector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.vector.AddVectorFormUtils;
import aicore.utils.CatalogFilterPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Shared step sequences for the vector JUnit tests (converted from the
 * Cucumber step definitions in AddModelSteps / AddVectorDatabaseSteps /
 * CatalogFilterSteps).
 */
final class VectorTestUtils {

	private static final Logger logger = LogManager.getLogger(VectorTestUtils.class);

	static final String VECTOR_CREATED_TOAST_MESSAGE = "Successfully added vector database to catalog";
	static final String OPEN_AI_KEY = "Test@1234";

	private VectorTestUtils() {
	}

	/**
	 * Background: User opens Main Menu, clicks on Open Model, Add Model, selects
	 * 'OpenAI' type and 'GPT-4.1', enters Catalog Name, Open AI Key, clicks Create
	 * Model, copies the catalog ID, clicks Edit, adds tag 'embeddings' and
	 * submits.
	 *
	 * @return the catalog id of the created model
	 */
	static String createOpenAIModelWithEmbeddingsTag(Page page, String modelCatalogName) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, modelCatalogName);
		AddModelFormUtils.enterOpenAIKey(page, OPEN_AI_KEY);
		AddModelFormUtils.clickOnCreateModelButton(page);
		String modelId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		EditMetadataPageUtils.clickEditIcon(page);
		addTags(page, "embeddings");
		EditMetadataPageUtils.clickOnSubmit(page);
		return modelId;
	}

	/** User is on Home page, User opens Main Menu, User clicks on Open Vector */
	static void navigateHomeAndOpenVector(Page page) {
		HomePageUtils.navigateToHomePage(page);
		openVector(page);
	}

	/** User opens Main Menu, User clicks on Open Vector */
	static void openVector(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
	}

	/**
	 * User selects '<connection>' connection ... User clicks on Create Vector
	 * button. The catalog name and embedder name are passed in fully resolved
	 * (i.e. already including the timestamp where the step defs appended it).
	 */
	static void fillAndCreateVector(Page page, String connection, String vectorCatalogName, String embedderName,
			String chunkingStrategy, String contentLength, String contentOverlap) {
		AddVectorFormUtils.selectConnections(page, connection);
		AddVectorFormUtils.enterVectorCatalogName(page, vectorCatalogName);
		AddVectorFormUtils.selectModelfromEmbedderDropdown(page, embedderName);
		AddVectorFormUtils.selectStrategyfromChunkingStrategyDropdown(page, chunkingStrategy);
		AddVectorFormUtils.enterContentLength(page, contentLength);
		AddVectorFormUtils.enterContentOverlap(page, contentOverlap);
		AddVectorFormUtils.clickOnCreateVectorButton(page);
	}

	/** User can see vector database created success toast message as '...' */
	static void verifyVectorCreatedToastMessage(Page page, String expectedToastMessage) {
		boolean toasterMessage = VectorCatalogPageUtils.verifyToastMessage(page, expectedToastMessage);
		Assertions.assertTrue(toasterMessage,
				"Toaster Message is not visible or not matching expected message: " + expectedToastMessage);
	}

	/** User add Tags '...' and presses Enter */
	static void addTags(Page page, String tags) {
		for (String tag : tags.split(", ")) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
	}

	/** User enters the Domains as '...' */
	static void enterDomains(Page page, String domainNames) {
		for (String domainName : domainNames.split(", ")) {
			EditMetadataPageUtils.enterDomainName(page, domainName);
		}
	}

	/** User selects '...' from the Data Classification dropdown */
	static void selectDataClassifications(Page page, String options) {
		for (String option : options.split(", ")) {
			EditMetadataPageUtils.selectDataClassificationOption(page, option);
		}
	}

	/** User selects '...' from the Data Restrictions dropdown */
	static void selectDataRestrictions(Page page, String options) {
		for (String option : options.split(", ")) {
			EditMetadataPageUtils.selectDataRestrictionsOption(page, option);
		}
	}

	/**
	 * User applies each filter and validate '...' catalog is visible on the
	 * '...' catalog page (CatalogFilterSteps.validateCatalogFilters)
	 */
	static void validateCatalogFilters(Page page, String catalogName, List<Map<String, String>> rows) {
		for (Map<String, String> row : rows) {
			String[] filterValuesArray = row.get("FILTER_VALUE").split(", ");
			for (String filterValue : filterValuesArray) {
				CatalogFilterPageUtils.selectFilterValue(page, filterValue);
				CatalogFilterPageUtils.selectFilterValue(page, filterValue);
				boolean isCatalogVisible = CatalogFilterPageUtils.verifyCatalogIsVisibleOnCatalogPage(page,
						catalogName);
				Assertions.assertTrue(isCatalogVisible,
						"Catalog is not present for " + "'" + filterValue + "'" + " filter value");
				// To de-select selected filter we again call this method
				CatalogFilterPageUtils.selectFilterValue(page, filterValue);
			}
		}
	}

	/**
	 * User should see the following '...' options with icons on the Connect to
	 * Vector page (AbstractAddCatalogBase.validateOptionsWithIcon)
	 */
	static void validateOptionsWithIcon(String catalog, String expectedOptions, Page page) {
		for (String optionName : expectedOptions.split(", ")) {
			// Verify option is visible
			boolean isOptionVisible = AddCatalogPageBaseUtils.verifyOptionIsVisible(page, catalog, optionName);
			Assertions.assertTrue(isOptionVisible, optionName + " option not visible");
			// Verify icon is visible
			Locator icon = AddCatalogPageBaseUtils.getIconByLabel(page, catalog, optionName);
			icon.waitFor();
			boolean isIconVisible = AddCatalogPageBaseUtils.isIconVisible(page, catalog, optionName);
			Assertions.assertTrue(isIconVisible, optionName + " icon is not visible");
			// verify icon is not broken
			String iconUrl = icon.getAttribute("src");
			// for 'Local File System' storage & 'FAISS' vector options getting broken image
			if (isIconVisible && !optionName.matches(".*(Local File System||FAISS).*")) {
				boolean isIconValid = CommonUtils.isIconValid(iconUrl);
				Assertions.assertTrue(isIconValid, optionName + " icon src is broken: " + iconUrl);
			}
		}
	}

	/**
	 * Tracks catalogs created during a test so they can be deleted in
	 * {@code @AfterEach} (replaces the Cucumber {@code @DeleteTestCatalog} hook).
	 */
	static final class CreatedCatalogs {
		private final List<String[]> catalogs = new ArrayList<>();

		void add(String catalogType, String catalogId) {
			catalogs.add(new String[] { catalogType, catalogId });
		}

		boolean isEmpty() {
			return catalogs.isEmpty();
		}

		/**
		 * Deletes every tracked catalog, most recently created first (so vectors are
		 * removed before the embedder model they depend on). Failures are logged, as
		 * in the Cucumber hook.
		 */
		void deleteAll(Page page, String testName) {
			List<String[]> toDelete = new ArrayList<>(catalogs);
			Collections.reverse(toDelete);
			try {
				for (String[] catalog : toDelete) {
					String type = catalog[0];
					String id = catalog[1];
					if (id == null || id.isBlank()) {
						logger.warn("Test: " + testName + " : Catalog ID not available for Type: " + type);
						continue;
					}
					boolean deleted = CommonUtils.navigateAndDeleteCatalog(page, type, id);
					if (deleted) {
						logger.info("Test: " + testName + " : Catalog deleted successfully. Type: " + type
								+ ", ID: " + id);
					} else {
						logger.warn("Test: " + testName + " : Failed to Delete catalog: Type: " + type + ", ID = "
								+ id);
					}
				}
			} finally {
				catalogs.clear();
			}
		}
	}
}
