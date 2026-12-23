package aicore.unit.database;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.CatalogValidationUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;

public class AllDatabasePageTests extends AbstractPlaywrightTestBase {
	private String dbName = null;
	private String dbID = null;

	@BeforeEach
	public void setupAddDB(@PWPage Page page) throws IOException {
		loginNativeAdmin(page);
		
		// add zip db
		String fileName = TestResources.TEST_DATABASE_ZIP;
		dbName = "TestDatabase";
//		acquireTestDatabaseZipLock(() -> 
		dbID = DatabaseTestUtils.uploadDatabaseZip(page, dbName, fileName);

		// edit db metadata for filter tests
		EditMetadataPageUtils.clickEditIcon(page);
		// tags
		EditMetadataPageUtils.enterTagName(page, "embeddings");
		EditMetadataPageUtils.enterTagName(page, "Test1");
		// domains
		EditMetadataPageUtils.enterDomainName(page, "SAP");
		EditMetadataPageUtils.enterDomainName(page, "AI");
		EditMetadataPageUtils.selectDataClassificationOption(page, "IP");
		EditMetadataPageUtils.selectDataClassificationOption(page, "PHI");
		EditMetadataPageUtils.selectDataRestrictionsOption(page, "IP Allowed");
		EditMetadataPageUtils.selectDataRestrictionsOption(page, "PII Allowed");
		EditMetadataPageUtils.clickOnSubmit(page);
	}
	
	@AfterEach
	void tearDown(@PWPage Page page) {
		loginNativeAdmin(page);
//		releaseTestDatabaseZipLock(()->
		CommonUtils.deleteCatalogForCleanup(page, dbID); // failures are logged; a test's result isn't replaced by its cleanup's
		logout(page);
	}

	/**
	 * One upload + metadata edit for the catalog card and every filter value set in setup (was one test per filter,
	 * each re-uploading the zip). Domain "AI" alone is covered by the "SAP, AI" row, which applies each value on its own.
	 */
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	void testCatalogCardAndFilters(@PWPage Page page) {
		openCatalogAndValidateSearch(page);

		// test id on card
		boolean isIdVisible = EditModelPageUtils.validateIDisDisplayedOnCatalogCard(page, dbID);
		Assertions.assertTrue(isIdVisible, "Catalog ID is not visible on the catalog card");

		// validate tags on card
		String[] tagArray = "embeddings, Test1".split(", ");
		List<String> actualTagList = EditModelPageUtils.verifyTagNamesDisplayedOnCard(page, "Database");
		List<String> expectedTagList = Arrays.asList(tagArray);
		Assertions.assertEquals(expectedTagList, actualTagList, "Tags on the catalog card");

		assertTrue(EditModelPageUtils.isCreatedDateVisibleOnCard(page), "Created date is not visible on the catalog card");

		//TODO make tests to test the behavior of clicking on these icons
		List<String> icons = List.of("lock", "bookmark", "delete");
		for (String icon : icons) {
			boolean isIconVisible = EditModelPageUtils.isIconVisibleOnCatalogCard(page, icon);
			Assertions.assertTrue(isIconVisible, "Icon '" + icon + "' is not visible on the catalog card");
		}

		// filters: each value is applied alone and de-selected again before the next
		CatalogValidationUtils.validateEachCatalogFilter(dbName, "FILTER_CATEGORY", "FILTER_VALUE", filterRows(), page);
	}

	private void openCatalogAndValidateSearch(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);

		AddDatabasePageUtils.searchDatabaseCatalog(page, dbName);
		String databaseNameInCatalog = AddDatabasePageUtils.verifyDatabaseNameInCatalog(page, dbName);
		Assertions.assertTrue(databaseNameInCatalog.contains(dbName),
				"Database name is not visible in the database catalog");
	}

	/** The values set in setup */
	private static List<Map<String, String>> filterRows() {
		return List.of(filterRow("Tag", "embeddings, Test1"),
				filterRow("Domain", "SAP, AI"),
				filterRow("Data Classification", "IP, PHI"),
				filterRow("Data Restrictions", "IP Allowed, PII Allowed"));
	}

	private static Map<String, String> filterRow(String filterCategory, String filterValues) {
		return Map.of("FILTER_CATEGORY", filterCategory, "FILTER_VALUE", filterValues);
	}

}
