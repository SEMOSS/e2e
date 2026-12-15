package aicore.unit.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.ModelTestUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;

public class ModelPageFiltersTests extends AbstractPlaywrightTestBase {
    
    private String modelCatalogNameAsc = null;
    private String modelCatalogNameDesc = null;
    private String timestamp;

    @BeforeEach
    public void setup(@PWPage Page page) {
        // login with admin user before tests
		loginNativeAdmin(page);

        // setup models
        timestamp = CommonUtils.getTimeStampName();
		modelCatalogNameAsc = "Ascending Model" + timestamp;
        modelCatalogNameDesc = "Descending Model" + timestamp;
		String modelType = "OpenAI";
		String modelName = "GPT-5";
		String openAIKey = "Test@1234";

        // add model one
        ModelTestUtils.addModel(page, modelType, modelName, modelCatalogNameAsc, openAIKey);

        // add model two
        ModelTestUtils.addModel(page, modelType, modelName, modelCatalogNameDesc, openAIKey);

        // need to return back to main engine page
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
    }

    @AfterEach
    public void tearDown(@PWPage Page page) {
        loginNativeAdmin(page);
		// Clean up: delete the test model catalog
		CommonUtils.deleteCatalogForCleanup(page, modelCatalogNameAsc); // failures are logged; a test's result isn't replaced by its cleanup's
		CommonUtils.deleteCatalogForCleanup(page, modelCatalogNameDesc); // failures are logged; a test's result isn't replaced by its cleanup's
        logout(page);
    }

    /**
     * Both sort checks on the same two models (was testNameSort and testDateCreatedSort, each creating both models).
     * The date sort reloads the model catalog first, so it starts unsorted and unsearched.
     */
    @Test
    @DisplayName("Model catalog sorted by name and by date created, ascending and descending")
    public void testSort(@PWPage Page page) {
		Steps.run(
				Steps.step("Sort by name", () -> testNameSort(page)),
				Steps.step("Sort by date created", () -> {
					HomePageUtils.navigateToHomePage(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					testDateCreatedSort(page);
				}));
    }

    private void testNameSort(Page page) {
		CatalogPageUtils.clickSortOrder(page, "Ascending");
		Assertions.assertTrue(isSortedByName(CatalogPageUtils.getCatalogItemNames(page), true),
				"Models are not sorted in ascending order");

		CatalogPageUtils.clickSortOrder(page, "Descending");
		Assertions.assertTrue(isSortedByName(CatalogPageUtils.getCatalogItemNames(page), false),
				"Models are not sorted in descending order");
    }

    private void testDateCreatedSort(Page page) {
		// cards only show a relative date, so check the order of the two models created in setup
		// (the "Ascending" one first); search narrows the list to them
		EditModelPageUtils.searchModelCatalog(page, timestamp);
		CatalogPageUtils.selectSortBy(page, "Date Created");
		CatalogPageUtils.clickSortOrder(page, "Ascending");
		Assertions.assertEquals(List.of(modelCatalogNameAsc, modelCatalogNameDesc), CatalogPageUtils.getCatalogItemNames(page),
				"Models are not sorted by date created in ascending order");

		CatalogPageUtils.clickSortOrder(page, "Descending");
		Assertions.assertEquals(List.of(modelCatalogNameDesc, modelCatalogNameAsc), CatalogPageUtils.getCatalogItemNames(page),
				"Models are not sorted by date created in descending order");
	}

	private static boolean isSortedByName(List<String> names, boolean ascending) {
		for (int i = 1; i < names.size(); i++) {
			int compare = names.get(i - 1).compareToIgnoreCase(names.get(i));
			if (ascending ? compare > 0 : compare < 0) {
				return false;
			}
		}
		return true;
	}
}
