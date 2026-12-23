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

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.CatalogPageUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Converted from src/test/resources/Features/vector/VectorOverview.feature
 * (scenario tags @LoginWithAdmin @DeleteTestCatalog @Regression).
 */
@Tag(TestTags.REGRESSION)
public class VectorOverviewTests extends AbstractPlaywrightTestBase {

	private String timestamp;
	private String vectorCatalogName;
	private final VectorTestUtils.CreatedCatalogs createdCatalogs = new VectorTestUtils.CreatedCatalogs();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		timestamp = CommonUtils.getTimeStampName();
		String modelCatalogName = "Catalog" + timestamp;
		vectorCatalogName = "FAISS Vector DB00" + timestamp;

		// Background: Validate usage of storage
		HomePageUtils.navigateToHomePage(page);
		String modelId = VectorTestUtils.createOpenAIModelWithEmbeddingsTag(page, modelCatalogName);
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelId);
		VectorTestUtils.openVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VectorTestUtils.fillAndCreateVector(page, "FAISS", vectorCatalogName, modelCatalogName, "Token", "510", "17");
		VectorTestUtils.verifyVectorCreatedToastMessage(page, VectorTestUtils.VECTOR_CREATED_TOAST_MESSAGE);
		VectorCatalogPageUtils.verifyVectorTitle(page, vectorCatalogName);
		// Not a feature step: the Background never clicks "Copy Catalog ID" for the
		// vector, so the Cucumber @DeleteTestCatalog hook leaked it. Read the id
		// (read-only) so @AfterEach can delete the vector before its model.
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));
	}

	@AfterEach
	void tearDown(@PWPage Page page, TestInfo testInfo) {
		HomePageUtils.navigateToHomePage(page);
		createdCatalogs.deleteAll(page, testInfo.getDisplayName());
		logout(page);
	}

	@Test
	@DisplayName("Validate vector overview page")
	void validateVectorOverviewPage(@PWPage Page page) {

		VectorCatalogPageUtils.verifyVectorTitle(page, vectorCatalogName);
		EditMetadataPageUtils.clickEditIcon(page);
		VectorTestUtils.addTags(page, "TestTag");
		EditMetadataPageUtils.clickOnSubmit(page);
		// 'Admin' user clicks on Settings
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Editor");
		logout(page);

		loginEditor(page);
		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		VectorCatalogPageUtils.addedVectorCard(page, vectorCatalogName);
		VectorCatalogPageUtils.verifyVectorTitle(page, vectorCatalogName);
		// User sees and copies the vector id
		VectorCatalogPageUtils.verifyCurrentUrlContainsVectorId(page);
		VectorCatalogPageUtils.copyVectorId(page);
		String expectedToastMessage = "ID copied to clipboard";
		Assertions.assertEquals(expectedToastMessage, VectorCatalogPageUtils.copiedSuccessToastMessage(page),
				"Vector Id is not copied successfully");
		// "User sees a description for this Vector" is commented out in the feature
		// (description is not visible in the UI)
		VectorCatalogPageUtils.verifyVectorTags(page, "TestTag");
		VectorCatalogPageUtils.verifyChangeAccessButton(page);
		// "User sees Updated By as 'Admin' and Updated At as current date" is
		// commented out in the feature (not visible in the UI)
		logout(page);

		loginAdmin(page);
	}
}
