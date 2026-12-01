package aicore.unit.vector;

import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.CatalogPageUtils;

/**
 * Converted from src/test/resources/Features/vector/ViewAddVectorOptions.feature
 * (scenario tags @LoginWithAdmin @Regression).
 */
@Tag(TestTags.REGRESSION)
public class ViewAddVectorOptionsTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	@Test
	@DisplayName("Verify the available options on add vector page")
	void verifyAvailableOptionsOnAddVectorPage(@PWPage Page page) {

		VectorTestUtils.navigateHomeAndOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		Assertions.assertTrue(AddCatalogPageBaseUtils.isSearchBarPresent(page), "Search bar not visible");

		// | VECTOR_OPTIONS |
		String vectorOptions = "Azure AI Search, Chroma, Elastic Search, FAISS, Milvus, Open Search, PGVector, Pinecone, Weaviate";
		VectorTestUtils.validateOptionsWithIcon("vector", vectorOptions, page);
	}
}
