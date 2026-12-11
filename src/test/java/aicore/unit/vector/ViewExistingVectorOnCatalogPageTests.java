package aicore.unit.vector;

import aicore.pages.base.CommonSelectors;
import aicore.utils.TestTags;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogFilterPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogValidationUtils;
import aicore.utils.CommonUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.CatalogPageUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Converted from
 * src/test/resources/Features/vector/ViewExistingVectorOnCatalogPage.feature
 * (all scenarios @LoginWithAdmin @DeleteTestCatalog @Regression).
 */
@Tag(TestTags.REGRESSION)
public class ViewExistingVectorOnCatalogPageTests extends AbstractPlaywrightTestBase {

	private static final String DELETE_TOAST_MESSAGE_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;

	private String timestamp;
	private String vectorCatalogName;
	private final VectorTestUtils.CreatedCatalogs createdCatalogs = new VectorTestUtils.CreatedCatalogs();

	@BeforeEach
	void setup(@PWPage Page page) {
		// Note: the "Discoverable Vectors" scenario lists @DeleteTestCatalog first,
		// but the Cucumber session was the admin one from the first scenario and the
		// scenario itself ends with "User login as 'Admin'", so admin is used for all.
		loginAdmin(page);
		timestamp = CommonUtils.getTimeStampName();
		String modelCatalogName = "ModelCatalog" + timestamp;
		vectorCatalogName = "FAISS Vector" + timestamp;

		// Background: Create and edit Vector
		String modelId = VectorTestUtils.createOpenAIModelWithEmbeddingsTag(page, modelCatalogName);
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelId);
		VectorTestUtils.openVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VectorTestUtils.fillAndCreateVector(page, "FAISS", vectorCatalogName, modelCatalogName, "Token", "510", "17");
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));
		EditMetadataPageUtils.clickEditIcon(page);
		VectorTestUtils.addTags(page, "embeddings, Test1");
		VectorTestUtils.enterDomains(page, "SAP, AI");
		VectorTestUtils.selectDataClassifications(page, "IP, PHI");
		VectorTestUtils.selectDataRestrictions(page, "IP Allowed, PHI Allowed");
		EditMetadataPageUtils.clickOnSubmit(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page, TestInfo testInfo) {
		HomePageUtils.navigateToHomePage(page);
		createdCatalogs.deleteAll(page, testInfo.getDisplayName());
		logout(page);
	}

	/**
	 * One vector (and embedder model) for the card checks: card content, "My Vectors" filters and bookmark, the access
	 * status before and after making it public (was validateAccessStatusOfCreatedVectorCatalog), then the delete
	 * pop-up, which deletes the vector and so comes last
	 */
	@Test
	@DisplayName("Validate card content, filters and bookmark (My Vectors), access status of created Vector catalog, then delete from the catalog via the confirmation pop-up")
	void validateCardFiltersBookmarkAndDelete(@PWPage Page page) {
		String id = EditModelPageUtils.getCatalogID(page);
		Assertions.assertNotNull(id, "Catalog ID should not be null");

		// card content
		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		Assertions.assertTrue(EditModelPageUtils.validateIDisDisplayedOnCatalogCard(page),
				"Catalog ID is not visible on the catalog card");

		List<String> expectedTagList = Arrays.asList("embeddings, Test1".split(", "));
		List<String> actualTagList = EditModelPageUtils.verifyTagNamesDisplayedOnCard(page, "Vector");
		Assertions.assertEquals(expectedTagList, actualTagList, "Tags on the catalog card");

		Assertions.assertTrue(EditModelPageUtils.isCreatedDateVisibleOnCard(page),
				"Catalog created date is not visible on the catalog card");

		// the "View Logs Dashboard" card icon was removed from the UI
		List<String> icons = List.of("lock", "bookmark", "delete");
		for (String icon : icons) {
			Assertions.assertTrue(EditModelPageUtils.isIconVisibleOnCatalogCard(page, icon),
					"Icon '" + icon + "' is not visible on the catalog card");
		}

		// filters (My Vectors): each value is applied alone and de-selected again
		List<Map<String, String>> rows = List.of(
				Map.of("FILTER_CATEGORY", "Tag", "FILTER_VALUE", "embeddings, Test1"),
				Map.of("FILTER_CATEGORY", "Domain", "FILTER_VALUE", "SAP, AI"),
				Map.of("FILTER_CATEGORY", "Data Classification", "FILTER_VALUE", "IP"),
				Map.of("FILTER_CATEGORY", "Data Restrictions", "FILTER_VALUE", "IP Allowed"));
		CatalogValidationUtils.validateEachCatalogFilter(vectorCatalogName, "FILTER_CATEGORY", "FILTER_VALUE", rows,
				page);

		// bookmark
		CatalogFilterPageUtils.clickOnBookmark(page, vectorCatalogName);
		boolean isCatalogDisplayedUnderBookmarkedSection = CatalogFilterPageUtils
				.verifyCatalogDisplayedUnderBookmarkedSection(page, vectorCatalogName);
		Assertions.assertTrue(isCatalogDisplayedUnderBookmarkedSection,
				vectorCatalogName + " " + "not dispaled under bookmarked section");
		CatalogFilterPageUtils.clickOnUnbookmark(page, vectorCatalogName);

		// access status: Private, then Global after making it public (was a test of its own, each creating the
		// catalog)
		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		verifyEngineAccessStatusOnTooltip(page, "Private");
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, vectorCatalogName);
		AddFunctionPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnMakeCatalogPublicButton(page, "Vector");
		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		verifyEngineAccessStatusOnTooltip(page, "Global");

		// delete pop-up (last: it deletes the vector)
		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		EditModelPageUtils.clickOnCatalogCardOption(page, "Delete");

		Assertions.assertEquals("Are you sure you want to delete this vector? This action cannot be undone.",
				EditModelPageUtils.getDeleteConfirmationMessage(page), "Incorrect confirmation message");
		Assertions.assertEquals(vectorCatalogName, EditModelPageUtils.getDeleteConfirmationEngineName(page),
				"Incorrect engine name");
		Assertions.assertTrue(EditModelPageUtils.isEngineIdVisibleOnDeleteConfirmation(page),
				"Engine ID is not visible on the delete confirmation pop-up");
		for (String button : new String[] { "Cancel", "Delete" }) {
			Assertions.assertTrue(EditModelPageUtils.isButtonVisibleOnDeleteConfirmation(page, button),
					"Button '" + button + "' is not visible on the delete confirmation pop-up");
		}

		StoragePageUtils.clickOnButton(page, "Delete");
		String actualMessage = page.locator(DELETE_TOAST_MESSAGE_XPATH).first().textContent().trim();
		Assertions.assertEquals("Successfully deleted " + vectorCatalogName, actualMessage,
				"Delete message doesn't match");
		// the vector is gone now; @AfterEach will only log a warning for it and still
		// delete the embedder model
	}

	@Test
	@DisplayName("view and validate filter functionality - Discoverable Vectors")
	void viewAndValidateFilterFunctionalityDiscoverableVectors(@PWPage Page page) {

		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, vectorCatalogName);
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Vector");
		logout(page);

		loginEditor(page);
		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		VectorCatalogPageUtils.clickOnDiscoverableVectorsButton(page);
		List<Map<String, String>> rows = List.of(
				Map.of("FILTER_CATEGORY", "Data Classification", "FILTER_VALUE", "IP"),
				Map.of("FILTER_CATEGORY", "Data Restrictions", "FILTER_VALUE", "IP Allowed"));
		VectorTestUtils.validateCatalogFilters(page, vectorCatalogName, rows);
		logout(page);

		loginAdmin(page);
	}

	private static void verifyEngineAccessStatusOnTooltip(Page page, String expectedStatus) {
		EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);
		String actualStatus = EditModelPageUtils.getEngineAccessStatusTooltipText(page, expectedStatus);
		Assertions.assertEquals(expectedStatus, actualStatus, "Incorrect status");
	}
}
