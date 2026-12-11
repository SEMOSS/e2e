package aicore.unit.vector;

import aicore.utils.TestTags;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.vector.VectorSMSSPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.CatalogPageUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.utils.ViewUsagePageUtils;
import aicore.utils.Steps;
import aicore.pages.EmbedDocumentPageUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Converted from src/test/resources/Features/vector/AddVectorDatabase.feature
 * (feature tag @LoginWithAuthor; every scenario tagged @DeleteTestCatalog
 * @Regression).
 */
@Tag(TestTags.REGRESSION)
public class AddVectorDatabaseTests extends AbstractPlaywrightTestBase {

	private String timestamp;
	private String modelCatalogName;
	private final VectorTestUtils.CreatedCatalogs createdCatalogs = new VectorTestUtils.CreatedCatalogs();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAuthor(page);
		timestamp = CommonUtils.getTimeStampName();
		modelCatalogName = "Catalog" + timestamp;

		// Background: Login to the application and Create model tagged with embeddings
		HomePageUtils.navigateToHomePage(page);
		String modelId = VectorTestUtils.createOpenAIModelWithEmbeddingsTag(page, modelCatalogName);
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelId);
	}

	@AfterEach
	void tearDown(@PWPage Page page, TestInfo testInfo) {
		loginAuthor(page); // a failed section can leave another user logged in
		HomePageUtils.navigateToHomePage(page);
		createdCatalogs.deleteAll(page, testInfo.getDisplayName());
		logout(page);
	}

	/**
	 * One embedder model for every vector scenario (was 5 tests: 3 FAISS chunking strategies, usage, and the Change
	 * Access pop-up, each creating the model). The sections run in order; the first failing section ends
	 * the test.
	 */
	@Test
	@DisplayName("Add and validate FAISS Vector databases (Token, Page by page, Markdown), usage of vector, and the Change access popup and request")
	void addAndValidateVectorDatabases(@PWPage Page page) {
		Steps.run(
				// connection | catalog_name | model_name | chunking_strategy | content_length | content_overlap
				// Note: For 'Page by page' and 'Markdown' chunking strategies, the Content
				// Length defaults to '512' as the field is not present
				Steps.step("Add and validate FAISS Vector database 'Token'", () -> addAndValidateFaissVectorDatabase(
						"FAISS", "FAISS Vector DB01", "Catalog", "Token", "510", "17", page)),
				Steps.step("Add and validate FAISS Vector database 'Page by page'",
						() -> addAndValidateFaissVectorDatabase("FAISS", "FAISS Vector DB02", "Catalog", "Page by page",
								"512", "19", page)),
				Steps.step("Add and validate FAISS Vector database 'Markdown'",
						() -> addAndValidateFaissVectorDatabase("FAISS", "FAISS Vector DB03", "Catalog", "Markdown",
								"512", "15", page)),
				Steps.step("Validate usage of vector", () -> validateUsageOfVector(page)),
				Steps.step("Validate Change access popup and request",
						() -> validateChangeAccessPopupAndRequest("FAISS", "FAISS Vector DB04", "Catalog", "Token", "510",
								"17", page)));
	}

	private void addAndValidateFaissVectorDatabase(String connection, String catalogName, String modelName,
			String chunkingStrategy, String contentLength, String contentOverlap, Page page) {
		String vectorCatalogName = catalogName + timestamp;
		String embedderName = modelName + timestamp;

		VectorTestUtils.navigateHomeAndOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VectorTestUtils.fillAndCreateVector(page, connection, vectorCatalogName, embedderName, chunkingStrategy,
				contentLength, contentOverlap);
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));
		VectorTestUtils.verifyVectorCreatedToastMessage(page, VectorTestUtils.VECTOR_CREATED_TOAST_MESSAGE);
		VectorCatalogPageUtils.verifyVectorTitle(page, vectorCatalogName);

		// User clicks on SMSS
		ModelPageUtils.clickOnSMSSTab(page);

		String actualName = CommonUtils.splitTrimValue(VectorSMSSPageUtils.verifyNameFiledInSMSS(page), "ENGINE_DISPLAY_NAME");
		assertEquals(vectorCatalogName, actualName, "Name is not matching");

		String actualEmbedderEngineName = CommonUtils
				.splitTrimValue(VectorSMSSPageUtils.verifyEmbedderEngineNameInSMSS(page), "EMBEDDER_ENGINE_NAME");
		assertEquals(embedderName, actualEmbedderEngineName, "Embedder Engine Name is not matching");

		String actualContentLength = CommonUtils
				.splitTrimValue(VectorSMSSPageUtils.verifyContentLengthInSMSS(page), "CONTENT_LENGTH");
		assertEquals(contentLength, actualContentLength, "Content length is not matching");

		String actualContentOverlap = CommonUtils
				.splitTrimValue(VectorSMSSPageUtils.verifyContentOverlapInSMSS(page), "CONTENT_OVERLAP");
		assertEquals(contentOverlap, actualContentOverlap, "Content overlap value is not matching");

		String actualChunkingStrategy = CommonUtils
				.splitTrimValue(VectorSMSSPageUtils.verifyChunkingStrategyInSMSS(page), "CHUNKING_STRATEGY");
		assertEquals(expectedSmssChunkingStrategy(chunkingStrategy), actualChunkingStrategy,
				"Chunking strategy is not matching");
	}

	private void validateUsageOfVector(Page page) {
		String vectorCatalogName = "FAISS Vector DB00" + timestamp;

		VectorTestUtils.navigateHomeAndOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VectorTestUtils.fillAndCreateVector(page, "FAISS", vectorCatalogName, modelCatalogName, "Token", "510", "17");
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));
		VectorTestUtils.verifyVectorCreatedToastMessage(page, VectorTestUtils.VECTOR_CREATED_TOAST_MESSAGE);
		VectorCatalogPageUtils.verifyVectorTitle(page, vectorCatalogName);

		ViewUsagePageUtils.clickOnUsageTab(page);
		// TODO: the Cucumber step "User sees an example of {string} with example code
		// kept as-is to stay faithful. Consider wrapping these in assertTrue.
		ViewUsagePageUtils.verifyExample(page, "How to use in Javascript");
		ViewUsagePageUtils.verifyExample(page, "How to use in Python");
		ViewUsagePageUtils.verifyExample(page, "How to use with Langchain API");
		ViewUsagePageUtils.verifyExample(page, "How to use in Java");
	}

	/** The Change Access pop-up's contents and Cancel, then a request through it (they share the vector + editor setup) */
	private void validateChangeAccessPopupAndRequest(String connection, String catalogName, String modelName,
			String chunkingStrategy, String contentLength, String contentOverlap, Page page) {
		String vectorCatalogName = catalogName + timestamp;

		createVectorAndAddEditorMember(page, connection, vectorCatalogName, modelName + timestamp,
				chunkingStrategy, contentLength, contentOverlap);
		logout(page);

		loginEditor(page);
		VectorTestUtils.openVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, vectorCatalogName);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, vectorCatalogName);
		EmbedDocumentPageUtils.clickOnAccessControlButton(page);

		Assertions.assertTrue(RequestAccessPopupUtils.isPopupVisible(page), "Change Access popup is not visible");
		List<String> options = List.of("Author", "Editor", "Read-Only", "Comment Box", "Cancel Button",
				"Request Button");
		for (String option : options) {
			Assertions.assertTrue(RequestAccessPopupUtils.isOptionVisible(page, option),
					option + " is not visible in Change Access popup");
		}
		// User click on cancel button
		StoragePageUtils.clickOnCancelButton(page);

		// request access
		EmbedDocumentPageUtils.clickOnAccessControlButton(page);
		RequestAccessPopupUtils.selectAccessType(page, "author");
		RequestAccessPopupUtils.enterComment(page, "Access Request");
		RequestAccessPopupUtils.clickOnRequestButton(page);

		String expectedMessage = "Successfully requested access to engine";
		String toastText = RequestAccessPopupUtils.isRequestSuccessToastVisible(page);
		Assertions.assertTrue(toastText != null && toastText.contains(expectedMessage),
				"Expected toast message to contain: '" + expectedMessage + "' but got: '" + toastText + "'");
		logout(page);

		loginAuthor(page);
	}

	/**
	 * Steps of the change-access scenario: open vector catalog, add a vector, verify toast, copy catalog id, open
	 * Settings, add one user as 'Editor'.
	 */
	private void createVectorAndAddEditorMember(Page page, String connection,
			String vectorCatalogName, String embedderName, String chunkingStrategy, String contentLength,
			String contentOverlap) {
		VectorTestUtils.navigateHomeAndOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VectorTestUtils.fillAndCreateVector(page, connection, vectorCatalogName, embedderName, chunkingStrategy,
				contentLength, contentOverlap);
		VectorTestUtils.verifyVectorCreatedToastMessage(page, VectorTestUtils.VECTOR_CREATED_TOAST_MESSAGE);
		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));
		// '<role>' user clicks on Settings
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Editor");
	}

	/** SMSS stores 'Token' as 'ALL'; other strategies are upper-snake-cased. */
	private static String expectedSmssChunkingStrategy(String chunkingStrategy) {
		if ("Token".equals(chunkingStrategy)) {
			return "ALL";
		}
		return chunkingStrategy.trim().toUpperCase().replace(" ", "_");
	}
}
