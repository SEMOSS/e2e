package aicore.unit.vector;

import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.CatalogPageUtils;

/**
 * Converted from src/test/resources/Features/vector/VectorPageFilter.feature
 * (scenario tags @LoginWithAdmin @DeleteTestCatalog @Regression).
 */
@Tag(TestTags.REGRESSION)
public class VectorPageFilterTests extends AbstractPlaywrightTestBase {

	private final VectorTestUtils.CreatedCatalogs createdCatalogs = new VectorTestUtils.CreatedCatalogs();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page, TestInfo testInfo) {
		HomePageUtils.navigateToHomePage(page);
		createdCatalogs.deleteAll(page, testInfo.getDisplayName());
		logout(page);
	}

	@Test
	@DisplayName("Validate the Vector filter on app")
	void validateVectorFilterOnApp(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		String modelCatalogName = "Ascending Model" + timestamp;

		HomePageUtils.navigateToHomePage(page);
		String modelId = VectorTestUtils.createOpenAIModelWithEmbeddingsTag(page, modelCatalogName);
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelId);

		VectorTestUtils.openVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VectorTestUtils.fillAndCreateVector(page, "FAISS", "Ascending FAISS Vector DB00" + timestamp,
				modelCatalogName, "Token", "510", "17");
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));

		VectorTestUtils.openVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VectorTestUtils.fillAndCreateVector(page, "FAISS", "Descending FAISS Vector DB00" + timestamp,
				modelCatalogName, "Token", "510", "17");
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));

		VectorTestUtils.openVector(page);
		AppPageUtils.clickOnFilterButton(page, "Ascending");
		Assertions.assertTrue(AppPageUtils.verifySortedInAscendingOrder(page),
				"Vector are not sorted in ascending order");
		AppPageUtils.clickOnFilterButton(page, "Descending");
		Assertions.assertTrue(AppPageUtils.verifySortedInDescendingOrder(page),
				"Vector are not sorted in descending order");

		VectorTestUtils.openVector(page);
		AppPageUtils.selectSortByOption(page, "Date Created");
		AppPageUtils.clickOnFilterButton(page, "Ascending");
		Assertions.assertTrue(AppPageUtils.verifySortedByDateCreated(page, true),
				"Vector are not sorted by date created in ascending order");
		AppPageUtils.clickOnFilterButton(page, "Descending");
		Assertions.assertTrue(AppPageUtils.verifySortedByDateCreated(page, false),
				"Vector are not sorted by date created in descending order");
	}
}
