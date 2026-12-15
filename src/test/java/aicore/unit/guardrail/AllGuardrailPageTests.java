package aicore.unit.guardrail;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.CatalogValidationUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.GuardrailTestUtils;
import aicore.utils.annotations.PWPage;

/**
 * The guardrail is created through the form with a unique name (no zip upload), so these tests need no
 * ResourceUploadLock.
 */
public class AllGuardrailPageTests extends AbstractPlaywrightTestBase {
	private static final String DETAILS = "Gliner guardrail";
	private static final String DESCRIPTION = "Test Gliner guardrail catalog";
	private static final List<String> TAGS = List.of("embeddings", "Test1", "Test2");
	private static final List<String> DOMAINS = List.of("SAP", "AI", "Finance");
	private static final List<String> DATA_CLASSIFICATIONS = List.of("IP", "PHI", "PII", "Public");
	private static final List<String> DATA_RESTRICTIONS = List.of("IP Allowed", "PHI Allowed", "FOUO Allowed");

	private String GUARDRAIL_ID = null;
	private String GUARDRAIL_NAME = null;
	/** the toast shown after saving the metadata in setup */
	private String metadataSavedToast = null;


	@BeforeEach
	public void setupAddGuardrail(@PWPage Page page) throws IOException {
		loginNativeAdmin(page);

		// add guardrail
		String timestamp = CommonUtils.getTimeStampName();
		GUARDRAIL_NAME = "guardrail" + timestamp;
		GUARDRAIL_ID = GuardrailTestUtils.createGlinerGuardrail(page, GUARDRAIL_NAME);

		// edit metadata for the overview, card and filter checks
		EditMetadataPageUtils.clickEditIcon(page);
		EditMetadataPageUtils.enterDetails(page, DETAILS);
		EditMetadataPageUtils.enterDescription(page, DESCRIPTION);
		for (String tag : TAGS) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		for (String domain : DOMAINS) {
			EditMetadataPageUtils.enterDomainName(page, domain);
		}
		for (String option : DATA_CLASSIFICATIONS) {
			EditMetadataPageUtils.selectDataClassificationOption(page, option);
		}
		for (String option : DATA_RESTRICTIONS) {
			EditMetadataPageUtils.selectDataRestrictionsOption(page, option);
		}

		EditMetadataPageUtils.clickOnSubmit(page);
		// read now: the toast goes away; asserted by the test that is about the edit
		metadataSavedToast = AddCatalogPageBaseUtils.verifyEditSuccessfullToastMessage(page);
	}

	/**
	 * One guardrail + metadata edit for the edit result on the overview (was ValidateGuardrailCatalogTests), the
	 * catalog card, every filter (was one test per filter category), and the access status before and after making it
	 * public (was testGuardRailStatus)
	 */
	@Test
	@DisplayName("Guardrail catalog: edited metadata on the overview, catalog card, filters, and private to global access status")
	void testEditedMetadataCatalogCardFiltersAndStatus(@PWPage Page page) {
		// overview after the edit in setup
		Assertions.assertEquals(EditMetadataPageUtils.METADATA_SAVED_TOAST, metadataSavedToast,
				"Metadata saved toast");
		Assertions.assertEquals(DESCRIPTION, EditModelPageUtils.verifyDescriptionText(page), "Description");
		Assertions.assertEquals(TAGS, EditModelPageUtils.verifyTagNames(page), "Tags");
		Assertions.assertEquals(DETAILS, EditModelPageUtils.verifyDetailsTextUnderOverview(page), "Details under Overview");
		Assertions.assertEquals(TAGS, EditModelPageUtils.verifyTagNamesUnderOverview(page), "Tags under Overview");
		Assertions.assertEquals(DOMAINS, EditModelPageUtils.verifyDomainValuesUnderOverview(page),
				"Domains under Overview");
		Assertions.assertEquals(DATA_CLASSIFICATIONS, EditModelPageUtils.verifyDataClassificationOptionsUnderOverview(page),
				"Data classifications under Overview");
		Assertions.assertEquals(DATA_RESTRICTIONS, EditModelPageUtils.verifyDataRestrictionOptionsUnderOverview(page),
				"Data restrictions under Overview");

		// catalog card
		openGuardrailsAndValidateSearch(page);

		// test id on card
		boolean isIdVisible = EditModelPageUtils.validateIDisDisplayedOnCatalogCard(page, GUARDRAIL_ID);
		Assertions.assertTrue(isIdVisible, "Catalog ID is not visible on the catalog card");

		// validate tags on card
		List<String> actualTagList = EditModelPageUtils.verifyTagNamesDisplayedOnCard(page, "GUARDRAIL");
		Assertions.assertEquals(TAGS, actualTagList, "Tags on the catalog card");

		assertTrue(EditModelPageUtils.isCreatedDateVisibleOnCard(page), "Created date is not visible on the catalog card");

		//TODO make tests to test the behavior of clicking on these icons
		//Checks if contents of catalog card is correct
		// the "View Logs Dashboard" card icon was removed from the UI
		List<String> icons = List.of("lock", "bookmark", "delete");
		for (String icon : icons) {
			boolean isIconVisible = EditModelPageUtils.isIconVisibleOnCatalogCard(page, icon);
			Assertions.assertTrue(isIconVisible, "Icon '" + icon + "' is not visible on the catalog card");
		}

		// filters: each value is applied alone and de-selected again before the next
		CatalogValidationUtils.validateEachCatalogFilter(GUARDRAIL_NAME, "FILTER_CATEGORY", "FILTER_VALUE", filterRows(),
				page);

		// access status, last as it makes the guardrail public (was testGuardRailStatus, which created its own)
		openGuardrailsAndValidateSearch(page);
		EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);
		String actualStatus = EditModelPageUtils.getEngineAccessStatusTooltipText(page, "Private");
		Assertions.assertEquals("Private", actualStatus, "Incorrect status");
		GuardrailPageUtils.selectTheGuardrailCatalog(page, GUARDRAIL_NAME);
		AddFunctionPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnMakeCatalogPublicButton(page,"Guardrail");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.searchGuardrailCatalog(page, GUARDRAIL_NAME);

		EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);
		actualStatus = EditModelPageUtils.getEngineAccessStatusTooltipText(page,"Global");
		Assertions.assertEquals("Global", actualStatus, "Incorrect status");
	}

	@AfterEach
	void cleanUp(@PWPage Page page) {
		loginNativeAdmin(page);
		boolean deleteDb = CommonUtils.deleteCatalogForCleanup(page, GUARDRAIL_ID);
		assertTrue(deleteDb);
		logout(page);
	}

	private void openGuardrailsAndValidateSearch(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.searchGuardrailCatalog(page, GUARDRAIL_NAME);

		String databaseNameInCatalog = AddDatabasePageUtils.verifyDatabaseNameInCatalog(page, GUARDRAIL_NAME);
		Assertions.assertTrue(databaseNameInCatalog.contains(GUARDRAIL_NAME),
				"Database name is not visible in the database catalog");
	}

	private static List<Map<String, String>> filterRows() {
		return List.of(filterRow("Tag", "embeddings, Test1"),
				filterRow("Domain", "SAP, AI"),
				filterRow("Data Classification", String.join(", ", DATA_CLASSIFICATIONS)),
				filterRow("Data Restrictions", String.join(", ", DATA_RESTRICTIONS)));
	}

	private static Map<String, String> filterRow(String filterCategory, String filterValues) {
		return Map.of("FILTER_CATEGORY", filterCategory, "FILTER_VALUE", filterValues);
	}

}
