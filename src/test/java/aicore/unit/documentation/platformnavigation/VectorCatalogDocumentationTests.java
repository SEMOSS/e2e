package aicore.unit.documentation.platformnavigation;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.vector.AddVectorFormUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;
import aicore.pages.EmbedDocumentPageUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/VectorCatalogDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation (+ @DeleteTestCatalog on "Create a Vector";
 * the second scenario creates nothing, so the shared tearDown cleanup is a no-op for it).
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class VectorCatalogDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(VectorCatalogDocumentationTests.class);

	private static final String EMBEDDING_MODEL = "TextEmbeddings BAAI-Large-En-V1.5";
	private static final String VECTOR_NAME = "FAISS Vector DB01";

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		deleteTestCatalogs(page);
		logout(page);
	}

	/**
	 * The Add Vector button, then creating, sharing and embedding into a vector. Replaces the former tests
	 * takeTheScreenshotForAddVectorButton and createAVector.
	 */
	@Test
	@DisplayName("Add Vector button and Create a Vector")
	void createAVector(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("takeTheScreenshotForAddVectorButton", () -> {
					screenshots.start("RAG");
					HomePageUtils.navigateToHomePage(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenVector(page);
					screenshots.captureAndHighlight("button", "Add Vector", "AddVectorDB.png");
					screenshots.completeAndCompare("Add Vector Button");
				}),
				Steps.step("createAVector", () -> {
					screenshots.start("PlatformNavigation/Vector Catalog");
					HomePageUtils.navigateToHomePage(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenModel(page);
					ModelPageUtils.clickAddModelButton(page);
					CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
					uploadFile(page, "VectorDatabase/Text_Embedding_model.zip");
					CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
					String modelUploadedToast = "Model uploaded successfully!";
					Assertions.assertEquals(modelUploadedToast, ModelPageUtils.modelCreationToastMessage(page, modelUploadedToast),
							"Model creation failed");
					Assertions.assertTrue(AddDatabasePageUtils.verifyDatabaseTitle(page, EMBEDDING_MODEL), "Database title is not visible");
					CatalogAccessPageUtility.getCatalogAndCopyId(page);
					MainMenuUtils.openMainMenu(page);
					screenshots.captureAndHighlight("button", "Vector");
					MainMenuUtils.clickOnOpenVector(page);
					screenshots.captureAndHighlight("button", "Add Vector");
					CatalogPageUtils.clickAddCatalogButton(page, "Vector");
					screenshots.captureAndHighlight("List Item", "FAISS");
					AddVectorFormUtils.selectConnections(page, "FAISS");
					AddVectorFormUtils.enterVectorCatalogName(page, VECTOR_NAME + timestamp);
					AddVectorFormUtils.selectModelfromEmbedderDropdown(page, EMBEDDING_MODEL);
					AddVectorFormUtils.selectStrategyfromChunkingStrategyDropdown(page, "Token");
					AddVectorFormUtils.enterContentLength(page, "510");
					AddVectorFormUtils.enterContentOverlap(page, "17");
					screenshots.captureAndHighlight("buttontype", "submit", "Create vector");
					AddVectorFormUtils.clickOnCreateVectorButton(page);
					String vectorCreatedToast = "Successfully added vector database to catalog";
					Assertions.assertTrue(VectorCatalogPageUtils.verifyToastMessage(page, vectorCreatedToast),
							"Toaster Message is not visible or not matching expected message: " + vectorCreatedToast);
					CatalogAccessPageUtility.getCatalogAndCopyId(page);
					// Export is in the header's Actions menu; details are edited in the Settings tab
					screenshots.captureAndHighlight("button", "Actions", "Export");
					screenshots.captureAndHighlight("tab", "Settings", "Edit");
					AICorePageUtils.clickOnTabButton(page, "Usage");
					screenshots.captureAndHighlight("tab", "Usage");
					EditMetadataPageUtils.clickEditIcon(page);
					screenshots.captureFormScreenshot("Edit Options");
					EditMetadataPageUtils.clickOnClose(page);
					AddFunctionPageUtils.clickOnAccessControl(page);
					screenshots.captureAndHighlight("button", "Access Control");
					screenshots.captureAndHighlight("text", "Pending Requests");
					FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Vector");
					logout(page);
					loginEditor(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenVector(page);
					VectorCatalogPageUtils.clickOnDiscoverableVectorsButton(page);
					SearchAndSelectCatalogPageUtils.searchCatalog(page, VECTOR_NAME + timestamp);
					SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, VECTOR_NAME + timestamp);
					screenshots.captureAndHighlight("button", "Request Access");
					EmbedDocumentPageUtils.clickOnRequestAccessButton(page);
					RequestAccessPopupUtils.selectAccessType(page, "author");
					screenshots.captureScreenshot("Access Request");
					RequestAccessPopupUtils.clickOnRequestButton(page);
					logout(page);
					loginAdmin(page);
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenVector(page);
					SearchAndSelectCatalogPageUtils.searchCatalog(page, VECTOR_NAME + timestamp);
					SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, VECTOR_NAME + timestamp);
					// documents are embedded from the vector's Workbench (was the Documents tab)
					EmbedDocumentPageUtils.clickOnDocumentsTab(page);
					EmbedDocumentPageUtils.clickOnAddEmbedDocument(page);
					screenshots.captureScreenshot("Embed New Document");
					EmbedDocumentPageUtils.uploadDocument(page, "VectorDatabase/Vector_Embed_file.pdf");
					EmbedDocumentPageUtils.clickOnEmbedDocument(page);
					Assertions.assertEquals("Successfully embedded 1 document(s)", EmbedDocumentPageUtils.verifyToastMessage(page),
							"Embedding of document is not done successfully");
					screenshots.captureScreenshot("File List");
					// the Q&A tab was removed (questions go through the Workbench assistant, see VectorQandATabTests)
					screenshots.completeAndCompare("Vector Catalog");
				}));
	}

	/** "User uploads the file '...'" */
	private void uploadFile(Page page, String fileName) {
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		String expectedFileName = fileName.substring(fileName.lastIndexOf('/') + 1);
		Assertions.assertEquals(expectedFileName, uploadedFileName, "file is not uploaded successfully");
	}

	/** Same cleanup as the @DeleteTestCatalog hook */
	private void deleteTestCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String id = entry.getValue();
				if (id != null && !id.isBlank()
						&& !CommonUtils.deleteCatalogForCleanup(page, id)) {
					logger.warn("Failed to Delete catalog: Type: " + entry.getKey() + ", ID = " + id);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
