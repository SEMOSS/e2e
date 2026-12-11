package aicore.unit.model;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import com.microsoft.playwright.Page;
import aicore.pages.base.CommonSelectors;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogFilterPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.StoragePageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

public class ViewExistingModelOnCatalogPage extends AbstractPlaywrightTestBase {
	private String modelCatalogName;
	
	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);	
		openModelPage(page);
	    ModelPageUtils.clickAddModelButton(page);
	    AddModelFormUtils.selectModelType(page, "OpenAI");
	    AddModelFormUtils.selectModel(page, "GPT-4.1");	
		modelCatalogName = "GPT Model" + CommonUtils.getTimeStampName();
		AddModelFormUtils.enterCatalogName(page, modelCatalogName);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		ModelPageUtils.clickCopyModelId(page);
		verifyModelTitle(page, modelCatalogName);

		
	}	
	@AfterEach
	void tearDown(@PWPage Page page) {
	    CommonUtils.deleteCatalogForCleanup(page, modelCatalogName);
	    logout(page);
	}
	
	
	private void openModelPage(Page page) {
		
	    HomePageUtils.navigateToHomePage(page);
	    MainMenuUtils.openMainMenu(page);
	    MainMenuUtils.clickOnOpenModel(page);
	}
	
	
	
	private void verifyModelTitle(Page page, String modelTitle) {
	    String actualModelTitle = ModelPageUtils.verifyModelTitle(page, modelTitle);
	    String expectedModelTitle = ModelPageUtils.getExpectedCatalogTitle(modelTitle);
	    Assertions.assertEquals(
	            expectedModelTitle,
	            actualModelTitle,
	            "Model title does not match");
	}
	
	private void addTags(Page page, String tags) {
    String[] tagNames = tags.split(",\\s*");

    for (String tagName : tagNames) {
        EditMetadataPageUtils.enterTagName(page, tagName.trim());
    	}
    
	}
	private void enterDomains(Page page, String domainNames) {
	    String[] domains = domainNames.split(",\\s*");

	    for (String domain : domains) {
	        EditMetadataPageUtils.enterDomainName(page, domain.trim());
	    }
	}

	private void verifyModelDisplayed(Page page, String modelName) {
	    String catalogName = modelName.equals("GPT Model") ? modelCatalogName : modelName;
	    boolean isModelDisplayed = EditModelPageUtils.verifyModelIsDisplayedOnCatalogPage(page, catalogName);
	    Assertions.assertTrue(isModelDisplayed, "Model is not displayed: " + catalogName);
	}
	
	private void applyModelFiltersAndVerify(Page page) {
	    List<Map<String, String>> filters = List.of(
	            Map.of("FILTER_CATEGORY", "Domain", "FILTER_VALUE", "SAP, AI"),
	            Map.of("FILTER_CATEGORY", "Tag", "FILTER_VALUE", "embeddings, Test1"),
	            Map.of("FILTER_CATEGORY", "Data Classification", "FILTER_VALUE", "IP"),
	            Map.of("FILTER_CATEGORY", "Data Restrictions", "FILTER_VALUE", "IP Allowed"));

	    for (Map<String, String> filter : filters) {
	        String[] filterValues = filter.get("FILTER_VALUE").split(",\\s*");

	        for (String filterValue : filterValues) {
	            CatalogFilterPageUtils.selectFilterValue(page, filterValue.trim());
	        }
	    }
	}
	
	private void verifyCatalogInBookmarkedSection(Page page, String catalogName) {
	    String actualCatalogName = catalogName.equals("GPT Model")
	            ? modelCatalogName
	            : catalogName;

	    boolean isCatalogDisplayed =
	            CatalogFilterPageUtils.verifyCatalogDisplayedUnderBookmarkedSection(
	                    page,
	                    actualCatalogName);

	    Assertions.assertTrue(
	            isCatalogDisplayed,
	            actualCatalogName + " is not displayed in the Bookmarked section");
	}
	
	private void selectDataRestrictions(Page page, String restrictions) {
	    String[] options = restrictions.split(",\\s*");

	    for (String option : options) {
	        EditMetadataPageUtils.selectDataRestrictionsOption(
	                page,
	                option.trim());
	    }
	}

	private void selectDataClassifications(Page page, String dataClassificationOptions) {
	    String[] options = dataClassificationOptions.split(",\\s*");

	    for (String option : options) {
	        EditMetadataPageUtils.selectDataClassificationOption(
	                page,
	                option.trim());
	    }
	}
	
	private void verifyEngineAccessStatusOnTooltip(Page page, String expectedStatus) {
	    EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);
	    String actualStatus = EditModelPageUtils.getEngineAccessStatusTooltipText(page, expectedStatus);
	    Assertions.assertEquals(expectedStatus, actualStatus, "Incorrect status");
	}
	
	private void verifyTagNamesDisplayedOnCard(Page page, String expectedTags, String catalogName) {
	    List<String> expectedTagList = Arrays.asList(expectedTags.split(",\\s*"));
	    List<String> actualTagList = EditModelPageUtils.verifyTagNamesDisplayedOnCard(page, catalogName);
	    Assertions.assertEquals(expectedTagList, actualTagList);
	}
	
	private void verifyIconsVisibleOnCatalogCard(Page page, List<String> icons) {
	    for (String icon : icons) {
	        boolean isIconVisible = EditModelPageUtils.isIconVisibleOnCatalogCard(page, icon);
	        Assertions.assertTrue(isIconVisible, "Icon '" + icon + "' is not visible on the catalog card");
	    }
	}
	
	private void verifyDeleteConfirmationEngineName(Page page, String expectedEngineName) {
	    String actualEngineName = EditModelPageUtils.getDeleteConfirmationEngineName(page);
	    Assertions.assertEquals(expectedEngineName, actualEngineName, "Incorrect engine name");
	}
	
	private void verifyDeleteToastMessage(Page page, String expectedToastMessage) {
	    String actualMessage = page.locator(CommonSelectors.SUCCESS_TOAST_XPATH).first().textContent().trim();
	    Assertions.assertEquals(expectedToastMessage, actualMessage, "Delete message doesn't match");
	}
	
	/**
	 * One model for every check on the model catalog page (was 4 tests, each creating the same model). The metadata
	 * is edited once with everything the card and filter checks need (the card test used to add the same two tags on
	 * its own). Then the card content, the filters and bookmark, the access status, and the delete pop-up, which
	 * deletes the model and so comes last. The first failing section ends the test.
	 */
	@Test
	@DisplayName("Model catalog page: card content, filters and bookmark, private to global access status, and delete from the card")
	public void viewExistingModelOnCatalogPage_test(@PWPage Page page) {
		Steps.run(
				Steps.step("Edit metadata", () -> {
					EditModelPageUtils.getCatalogID(page);
					EditMetadataPageUtils.clickEditIcon(page);
					addTags(page, "embeddings, Test1");
					enterDomains(page, "SAP, AI");
					selectDataClassifications(page, "IP, PHI");
					selectDataRestrictions(page, "IP Allowed, PHI Allowed");
					EditMetadataPageUtils.clickOnSubmit(page);
				}),
				Steps.step("Content of catalog card", () -> validateContentOfCatalogCard(page)),
				Steps.step("Filters and bookmark", () -> viewAndValidateFilterFunctionality(page)),
				Steps.step("Access status", () -> validateAccessOfModelCatalog(page)),
				Steps.step("Delete from the catalog card", () -> deleteAndValidateContentOfCatalogCard(page)));
	}

	private void viewAndValidateFilterFunctionality(Page page) {
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		verifyModelDisplayed(page, modelCatalogName);
		applyModelFiltersAndVerify(page);
		CatalogFilterPageUtils.clickOnBookmark(page, modelCatalogName);
		verifyCatalogInBookmarkedSection(page, modelCatalogName);
		CatalogFilterPageUtils.clickOnUnbookmark(page, modelCatalogName);
	}

	private void validateAccessOfModelCatalog(Page page) {
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		verifyModelDisplayed(page, modelCatalogName);
		verifyEngineAccessStatusOnTooltip(page, "Private");
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
		AddFunctionPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnMakeCatalogPublicButton(page, "Model");
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		verifyModelDisplayed(page, modelCatalogName);
		verifyEngineAccessStatusOnTooltip(page, "Global");
	}

	private void validateContentOfCatalogCard(Page page) {
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		verifyModelDisplayed(page, modelCatalogName);
		EditModelPageUtils.validateIDisDisplayedOnCatalogCard(page);
		verifyTagNamesDisplayedOnCard(page, "embeddings, Test1", "Model");
		verifyTagNamesDisplayedOnCard(page, "embeddings, Test1", "Model");
		// the "View Logs Dashboard" card icon was removed from the UI
		verifyIconsVisibleOnCatalogCard(page, List.of("lock", "bookmark", "delete"));
	}

	private void deleteAndValidateContentOfCatalogCard(Page page) {
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		verifyModelDisplayed(page, modelCatalogName);
		EditModelPageUtils.clickOnCatalogCardOption(page, "Delete");
		Assertions.assertEquals("Are you sure you want to delete this model? This action cannot be undone.",
				EditModelPageUtils.getDeleteConfirmationMessage(page), "Incorrect confirmation message");
		verifyDeleteConfirmationEngineName(page, modelCatalogName);
		EditModelPageUtils.isEngineIdVisibleOnDeleteConfirmation(page);
		EditModelPageUtils.isButtonVisibleOnDeleteConfirmation(page, "Cancel");
		EditModelPageUtils.isButtonVisibleOnDeleteConfirmation(page, "Delete");
		StoragePageUtils.clickOnButton(page, "Delete");
		verifyDeleteToastMessage(page, "Successfully deleted " + modelCatalogName);
	}
}
