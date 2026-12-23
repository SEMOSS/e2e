package aicore.unit.vector;

import java.util.ArrayList;
import java.util.LinkedHashMap;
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

import aicore.pages.home.HomePageUtils;
import aicore.pages.vector.VerifyVectorDatabasePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CatalogPageUtils;
import aicore.utils.Steps;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;

/**
 * Converted from src/test/resources/Features/vector/VerifyAllVectorDatabase.feature and ViewAddVectorOptions.feature
 * (all scenarios @LoginWithAdmin @Regression @Smoke).
 */
@Tag(TestTags.REGRESSION)
@Tag(TestTags.SMOKE)
public class VerifyAllVectorDatabaseTests extends AbstractPlaywrightTestBase {

	private final VectorTestUtils.CreatedCatalogs createdCatalogs = new VectorTestUtils.CreatedCatalogs();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page, TestInfo testInfo) {
		HomePageUtils.navigateToHomePage(page);
		// only the zip upload creates a catalog
		createdCatalogs.deleteAll(page, testInfo.getDisplayName());
		logout(page);
	}

	/**
	 * One login for the add vector page: its options, the form of every vector database type, then a vector created
	 * from the zip. Replaced ViewAddVectorOptionsTests, the parameterized verifyExistingVectorDatabases (7 types) and
	 * verifyVectorDatabase (2 types), and createVectorDatabaseUsingZipFile. The first failing section or type ends
	 * the test.
	 */
	@Test
	@DisplayName("Add vector page options, the form of every vector database type, and create a vector database using a ZIP file")
	@ResourceUploadLock(TestResources.TEST_VECTOR_ZIP)
	void verifyAddVectorOptionsFormsAndZipUpload(@PWPage Page page) {
		Steps.run(
				Steps.step("Verify the available options on add vector page",
						() -> verifyAvailableOptionsOnAddVectorPage(page)),
				Steps.step("Verify existing Vector Databases in the application",
						() -> Steps.forEachCase(vectorForms(), VectorForm::vectorDatabase,
								form -> openVectorFormAndVerify(page, form))),
				Steps.step("Create Vector Database using ZIP file", () -> createVectorDatabaseUsingZipFile(page)));
	}

	/** Was ViewAddVectorOptionsTests */
	private void verifyAvailableOptionsOnAddVectorPage(Page page) {
		VectorTestUtils.navigateHomeAndOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		Assertions.assertTrue(AddCatalogPageBaseUtils.isSearchBarPresent(page), "Search bar not visible");

		String vectorOptions = "Azure AI Search, Chroma, Elastic Search, FAISS, Milvus, Open Search, PGVector, Pinecone, Weaviate";
		VectorTestUtils.validateOptionsWithIcon("vector", vectorOptions, page);
	}

	private void createVectorDatabaseUsingZipFile(Page page) {
		VectorTestUtils.navigateHomeAndOpenVector(page);
		// User checks if 'Vetcor' catalog created and Deletes the 'TestVector'
		// ('Vetcor' spelling kept from the feature file)
		AddFunctionPageUtils.deleteCatalog(page, "Vetcor", TestResources.TEST_VECTOR_NAME);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, TestResources.TEST_VECTOR_ZIP);
		Assertions.assertEquals("TestVector.zip", uploadedFileName, "file is not uploaded successfully");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");

		String expectedToast = "Successfully Created Vector Database";
		String actualToast = AddFunctionPageUtils.verifySuccessToastMessage(page, expectedToast);
		Assertions.assertEquals(expectedToast, actualToast, "Toaster is not matching with expected");
		AddFunctionPageUtils.closeToastMessage(page);

		createdCatalogs.add(TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				CatalogAccessPageUtility.getCatalogAndCopyId(page));
		Assertions.assertTrue(AddDatabasePageUtils.verifyDatabaseTitle(page, TestResources.TEST_VECTOR_NAME),
				"Database title is not visible");
	}

	/** A vector database type's form: section name to its comma-separated fields, and the mandatory fields */
	private record VectorForm(String vectorDatabase, Map<String, String> sectionFields, String mandatoryFields) {
	}

	/**
	 * Rows: VECTORDATABASE | S1_NAME | S1_FIELDS | ... | MANDATORY_FIELDS, with four sections, or three for the types
	 * without a Credentials or Advanced Settings section
	 */
	private static List<VectorForm> vectorForms() {
		List<String> rows = List.of(
				// VECTORDATABASE | S1_NAME | S1_FIELDS | S2_NAME | S2_FIELDS | S3_NAME | S3_FIELDS | S4_NAME | S4_FIELDS | MANDATORY_FIELDS
				"Azure AI Search | General | Catalog Name, Embedder | Settings | Chunking Strategy, Content Length, Content Overlap, Index Name, Embedding Dimension Size | Credentials | Host Name, API Key, API Version | ADVANCED SETTINGS | Method Name, Space Type, Index Engine, EF Construction, M Value, Record Questions and Responses, Distance Method, Retain Extracted Text | Catalog Name, Host Name, Method Name, Space Type, Index Engine, EF Construction, M Value, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Index Name, Embedding Dimension Size, API Key, API Version",
				"Chroma | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | Credentials | Host Name, API Key, Collection Name | ADVANCED SETTINGS | Distance Method | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Collection Name",
				"Elastic Search | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses, Index Name | Credentials | Host Name, API Key, API Key ID, Username, Password | ADVANCED SETTINGS | Distance Method, Method Name, Space Type, Index Engine, EF Construction, M Value, Embedding Dimension Size | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Method Name, Space Type, Index Engine, EF Construction, M Value, Embedding Dimension Size",
				"Milvus | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Embedding Dimension Size | Credentials | Host Name, API Key, Collection, Database | ADVANCED SETTINGS | Distance Method, Index Type, EF Construction, M Value, Record Questions and Responses | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Collection, Database, API Key",
				"Open Search | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Embedding Dimension Size, Record Questions and Responses | Credentials | Host Name, Index Name, Username, Password | ADVANCED SETTINGS | Distance Method, Index Engine, EF Construction, M Value, Method Name | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Username, Password, Index Name, Index Engine, EF Construction, M Value, Method Name",
				"PGVector | General | Catalog Name, Description, Tags | Settings | Embedder, Host Name, Port, Database, PGVector Table Name, Schema, Chunking Strategy, Content Length, Content Overlap, Additional Parameters, Record Questions and Responses | Credentials | JDBC Url, Username, Password | ADVANCED SETTINGS | Distance Method, Fetch Size, Connection Timeout, Pool Min Size, Pool Max Size | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Database, PGVector Table Name",
				"Weaviate | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | Credentials | Host Name, API Key, Weaviate Classname, Autocut default | ADVANCED SETTINGS | Distance Method | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, API Key, Weaviate Classname, Autocut default",
				// VECTORDATABASE | S1_NAME | S1_FIELDS | S2_NAME | S2_FIELDS | S3_NAME | S3_FIELDS | MANDATORY_FIELDS
				"FAISS | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | ADVANCED SETTINGS | Distance Method | Catalog Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap",
				"Pinecone | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | Credentials | Host Name, API Key, Namespace | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Namespace, API Key");
		List<VectorForm> forms = new ArrayList<>();
		for (String row : rows) {
			String[] parts = row.split("\\|");
			for (int i = 0; i < parts.length; i++) {
				parts[i] = parts[i].trim();
			}
			Map<String, String> sections = new LinkedHashMap<>();
			for (int i = 1; i < parts.length - 1; i += 2) {
				sections.put(parts[i], parts[i + 1]);
			}
			forms.add(new VectorForm(parts[0], sections, parts[parts.length - 1]));
		}
		return forms;
	}

	private void openVectorFormAndVerify(Page page, VectorForm form) {

		VectorTestUtils.navigateHomeAndOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VerifyVectorDatabasePageUtils.selectVectorDatabaseFromConnectionTypes(page, form.vectorDatabase());

		// User can see vector Database form sections with fields:
		for (Map.Entry<String, String> section : form.sectionFields().entrySet()) {
			String sectionName = section.getKey();
			for (String field : section.getValue().split(", ")) {
				boolean isFieldVisible = VerifyVectorDatabasePageUtils.verifyFieldUnderSection(page, sectionName, field);
				Assertions.assertTrue(isFieldVisible, field + " is not visible under " + sectionName + " section");
			}
		}

		// User can see vector database mandatory fields
		for (String field : form.mandatoryFields().split(", ")) {
			boolean isFieldMandatory = VerifyVectorDatabasePageUtils.isVectorDatabaseFieldMandatory(page, field);
			Assertions.assertTrue(isFieldMandatory, field + " is not mandatory field");
		}
	}
}
