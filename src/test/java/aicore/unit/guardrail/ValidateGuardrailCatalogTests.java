package aicore.unit.guardrail;

import aicore.utils.TestTags;
import java.util.Arrays;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.guardrail.AddGuardrailFormUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.AddCatalogPageBaseUtils;

/**
 * Converted from
 * src/test/resources/Features/guardrail/ValidateGuardrailCatalog.feature
 * (feature tags @LoginWithAdmin @Regression @DeleteTestCatalog).
 */
@Tag(TestTags.REGRESSION)
public class ValidateGuardrailCatalogTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(ValidateGuardrailCatalogTests.class);

	private String guardrailCatalogName;
	private String guardrailId;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		guardrailCatalogName = "Gliner guardrail" + CommonUtils.getTimeStampName();

		// Background: Create Guardrail catalog
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.clickOnAddGuardrailButton(page);
		AddModelFormUtils.selectModel(page, "Gliner");
		AddGuardrailFormUtils.enterCatalogName(page, guardrailCatalogName);
		AddGuardrailFormUtils.enterNerLabels(page, "label");
		AddGuardrailFormUtils.enterDefaultThreshold(page, "1");
		// User clicks on 'Connect' button
		StoragePageUtils.clickOnButton(page, "Connect");
		guardrailId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		String expectedToast = "Successfully added new guardrail to catalog";
		Assertions.assertEquals(expectedToast, ModelPageUtils.modelCreationToastMessage(page, expectedToast),
				"Model creation failed");
		verifyGuardrailTitle(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		if (guardrailId != null && !guardrailId.isBlank()) {
			boolean deleted = CommonUtils.deleteCatalogForCleanup(page, guardrailId);
			if (!deleted) {
				logger.warn("Failed to delete Guardrail catalog: " + guardrailId);
			}
		}
		guardrailId = null;
		logout(page);
	}

	@ParameterizedTest(name = "Edit guardrail catalog [{2}]")
	@DisplayName("Edit guardrail catalog")
	@CsvSource(delimiter = '|', value = {
			// DETAILS | DESCRIPTION | TAGS | DOMAINS | DATA_CLASSIFICATION | DATA_RESTRICTIONS
			"Gliner guardrail | Test Gliner guardrail catalog | embeddings, Test1, Test2, Test3 | SAP, AI, Finance | IP, PHI, PII, Public | IP Allowed, PHI Allowed, FOUO Allowed" })
	void editGuardrailCatalog(String details, String description, String tags, String domains,
			String dataClassification, String dataRestrictions, @PWPage Page page) {

		verifyGuardrailTitle(page);
		EditMetadataPageUtils.clickEditIcon(page);
		EditMetadataPageUtils.enterDetails(page, details);
		EditMetadataPageUtils.enterDescription(page, description);
		for (String tag : tags.split(", ")) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		for (String domain : domains.split(", ")) {
			EditMetadataPageUtils.enterDomainName(page, domain);
		}
		for (String option : dataClassification.split(", ")) {
			EditMetadataPageUtils.selectDataClassificationOption(page, option);
		}
		for (String option : dataRestrictions.split(", ")) {
			EditMetadataPageUtils.selectDataRestrictionsOption(page, option);
		}
		EditMetadataPageUtils.clickOnSubmit(page);

		Assertions.assertEquals(EditMetadataPageUtils.METADATA_SAVED_TOAST,
				AddCatalogPageBaseUtils.verifyEditSuccessfullToastMessage(page));
		Assertions.assertEquals(description, EditModelPageUtils.verifyDescriptionText(page));
		Assertions.assertEquals(toList(tags), EditModelPageUtils.verifyTagNames(page));
		Assertions.assertEquals(details, EditModelPageUtils.verifyDetailsTextUnderOverview(page));
		Assertions.assertEquals(toList(tags), EditModelPageUtils.verifyTagNamesUnderOverview(page));
		Assertions.assertEquals(toList(domains), EditModelPageUtils.verifyDomainValuesUnderOverview(page));
		Assertions.assertEquals(toList(dataClassification),
				EditModelPageUtils.verifyDataClassificationOptionsUnderOverview(page));
		Assertions.assertEquals(toList(dataRestrictions),
				EditModelPageUtils.verifyDataRestrictionOptionsUnderOverview(page));
	}

	/** User can see the Guardrail Catalog title as 'Gliner guardrail' */
	private void verifyGuardrailTitle(Page page) {
		String actualGuardrailTitle = GuardrailPageUtils.verifyGuardrailTitle(page, guardrailCatalogName);
		Assertions.assertEquals(guardrailCatalogName, actualGuardrailTitle, "Guardrail title does not match");
	}

	private static List<String> toList(String commaSeparated) {
		return Arrays.asList(commaSeparated.split(", "));
	}
}
