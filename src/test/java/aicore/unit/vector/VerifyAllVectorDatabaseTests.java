package aicore.unit.vector;

import aicore.utils.TestTags;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.CatalogPageUtils;
import aicore.pages.vector.VerifyVectorDatabasePageUtils;

/**
 * Converted from
 * src/test/resources/Features/vector/VerifyAllVectorDatabase.feature (all
 * scenarios @LoginWithAdmin @Regression @Smoke).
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
		// only the zip scenario was tagged @DeleteTestCatalog; the others create nothing
		createdCatalogs.deleteAll(page, testInfo.getDisplayName());
		logout(page);
	}

	@Test
	@DisplayName("Create Vector Database using ZIP file")
	@ResourceUploadLock(TestResources.TEST_VECTOR_ZIP)
	void createVectorDatabaseUsingZipFile(@PWPage Page page) {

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

	@ParameterizedTest(name = "Verify existing Vector Databases in the application [{0}]")
	@DisplayName("Verify existing Vector Databases in the application")
	@CsvSource(delimiter = '|', value = {
			// VECTORDATABASE | S1_NAME | S1_FIELDS | S2_NAME | S2_FIELDS | S3_NAME | S3_FIELDS | S4_NAME | S4_FIELDS | MANDATORY_FIELDS
			"Azure AI Search | General | Catalog Name, Embedder | Settings | Chunking Strategy, Content Length, Content Overlap, Index Name, Embedding Dimension Size | Credentials | Host Name, API Key, API Version | ADVANCED SETTINGS | Method Name, Space Type, Index Engine, EF Construction, M Value, Record Questions and Responses, Distance Method, Retain Extracted Text | Catalog Name, Host Name, Method Name, Space Type, Index Engine, EF Construction, M Value, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Index Name, Embedding Dimension Size, API Key, API Version",
			"Chroma | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | Credentials | Host Name, API Key, Collection Name | ADVANCED SETTINGS | Distance Method | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Collection Name",
			"Elastic Search | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses, Index Name | Credentials | Host Name, API Key, API Key ID, Username, Password | ADVANCED SETTINGS | Distance Method, Method Name, Space Type, Index Engine, EF Construction, M Value, Embedding Dimension Size | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Method Name, Space Type, Index Engine, EF Construction, M Value, Embedding Dimension Size",
			"Chroma | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | Credentials | Host Name, API Key, Collection Name | ADVANCED SETTINGS | Distance Method | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Collection Name",
			"Milvus | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Embedding Dimension Size | Credentials | Host Name, API Key, Collection, Database | ADVANCED SETTINGS | Distance Method, Index Type, EF Construction, M Value, Record Questions and Responses | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Collection, Database, API Key",
			"Open Search | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Embedding Dimension Size, Record Questions and Responses | Credentials | Host Name, Index Name, Username, Password | ADVANCED SETTINGS | Distance Method, Index Engine, EF Construction, M Value, Method Name | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Username, Password, Index Name, Index Engine, EF Construction, M Value, Method Name",
			"PGVector | General | Catalog Name, Description, Tags | Settings | Embedder, Host Name, Port, Database, PGVector Table Name, Schema, Chunking Strategy, Content Length, Content Overlap, Additional Parameters, Record Questions and Responses | Credentials | JDBC Url, Username, Password | ADVANCED SETTINGS | Distance Method, Fetch Size, Connection Timeout, Pool Min Size, Pool Max Size | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Database, PGVector Table Name",
			"Weaviate | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | Credentials | Host Name, API Key, Weaviate Classname, Autocut default | ADVANCED SETTINGS | Distance Method | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, API Key, Weaviate Classname, Autocut default" })
	void verifyExistingVectorDatabases(String vectorDatabase, String s1Name, String s1Fields, String s2Name,
			String s2Fields, String s3Name, String s3Fields, String s4Name, String s4Fields, String mandatoryFields,
			@PWPage Page page) {
		Map<String, String> sections = new LinkedHashMap<>();
		sections.put(s1Name, s1Fields);
		sections.put(s2Name, s2Fields);
		sections.put(s3Name, s3Fields);
		sections.put(s4Name, s4Fields);
		openVectorFormAndVerify(page, vectorDatabase, sections, mandatoryFields);
	}

	@ParameterizedTest(name = "Verify ''{0}'' Vector Databases in the application")
	@DisplayName("Verify '<VECTORDATABASE>' Vector Databases in the application")
	@CsvSource(delimiter = '|', value = {
			// VECTORDATABASE | S1_NAME | S1_FIELDS | S2_NAME | S2_FIELDS | S3_NAME | S3_FIELDS | MANDATORY_FIELDS
			"FAISS | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | ADVANCED SETTINGS | Distance Method | Catalog Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap",
			"Pinecone | General | Catalog Name, Description, Tags | Settings | Embedder, Chunking Strategy, Content Length, Content Overlap, Record Questions and Responses | Credentials | Host Name, API Key, Namespace | Catalog Name, Host Name, Record Questions and Responses, Embedder, Chunking Strategy, Content Length, Content Overlap, Namespace, API Key" })
	void verifyVectorDatabase(String vectorDatabase, String s1Name, String s1Fields, String s2Name, String s2Fields,
			String s3Name, String s3Fields, String mandatoryFields, @PWPage Page page) {
		Map<String, String> sections = new LinkedHashMap<>();
		sections.put(s1Name, s1Fields);
		sections.put(s2Name, s2Fields);
		sections.put(s3Name, s3Fields);
		openVectorFormAndVerify(page, vectorDatabase, sections, mandatoryFields);
	}

	private void openVectorFormAndVerify(Page page, String vectorDatabase, Map<String, String> sectionFields,
			String mandatoryFields) {

		VectorTestUtils.navigateHomeAndOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		VerifyVectorDatabasePageUtils.selectVectorDatabaseFromConnectionTypes(page, vectorDatabase);

		// User can see vector Database form sections with fields:
		for (Map.Entry<String, String> section : sectionFields.entrySet()) {
			String sectionName = section.getKey();
			for (String field : section.getValue().split(", ")) {
				boolean isFieldVisible = VerifyVectorDatabasePageUtils.verifyFieldUnderSection(page, sectionName, field);
				Assertions.assertTrue(isFieldVisible, field + " is not visible under " + sectionName + " section");
			}
		}

		// User can see vector database mandatory fields
		for (String field : mandatoryFields.split(", ")) {
			boolean isFieldMandatory = VerifyVectorDatabasePageUtils.isVectorDatabaseFieldMandatory(page, field);
			Assertions.assertTrue(isFieldMandatory, field + " is not mandatory field");
		}
	}
}
