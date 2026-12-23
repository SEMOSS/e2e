package aicore.unit.function;

import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogValidationUtils;
import aicore.utils.CommonUtils;
import aicore.utils.FunctionTestUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.CatalogSetupUtils;

public class ViewExistingFunctionsOnCatalogPageTests extends AbstractPlaywrightTestBase {
	private static final Logger logger = LogManager.getLogger(ViewExistingFunctionsOnCatalogPageTests.class);

	private static final String FILTER_CATEGORY_NAME = "FILTER_CATEGORY";
	private static final String FILTER_VALUE_NAME = "FILTER_VALUE";

	private final String baseFunctionName = "WeatherFunctionTest";

	@BeforeEach
	void setup(@PWPage Page page) {
		logger.info("BEFORE ALL: creating function");
		loginNativeAdmin(page);
		// through the API (setup, not under test); opens the function's page
		CatalogSetupUtils.uploadCatalogZip(page, TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION,
				TestResources.WEATHER_FUNC_NAME, TestResources.WEATHER_FUNC_ZIP);
		
		EditMetadataPageUtils.clickEditIcon(page);
		for (String tag : List.of("embeddings", "Test1")) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		for (String domainName : List.of("SAP", "AI")) {
			EditMetadataPageUtils.enterDomainName(page, domainName);
		}
		for (String option: List.of("IP", "PHI")) { // data classification options
			EditMetadataPageUtils.selectDataClassificationOption(page, option);
		}
		for (String option : List.of("IP Allowed", "PHI Allowed")) {
			EditMetadataPageUtils.selectDataRestrictionsOption(page, option);
		}
		EditMetadataPageUtils.clickOnSubmit(page);
		String actualToastMessage =  AddCatalogPageBaseUtils.verifyEditSuccessfullToastMessage(page);
		Assertions.assertEquals(actualToastMessage, EditMetadataPageUtils.METADATA_SAVED_TOAST);
	}

	/** The metadata set in setup that the "My Functions" filters are checked with */
	private static List<Map<String, String>> myFunctionsFilterRows() {
		return List.of(filterRow("Tag", "embeddings, Test1"),
				filterRow("Domain", "SAP, AI"),
				filterRow("Data Classification", "IP"),
				filterRow("Data Restrictions", "IP Allowed"));
	}

	private static Map<String, String> filterRow(String filterCategory, String filterValues) {
		return Map.of(FILTER_CATEGORY_NAME, filterCategory, FILTER_VALUE_NAME, filterValues);
	}

	/**
	 * One upload + metadata edit for the read-only card checks: card content, every "My Functions" filter (was one test
	 * per filter category), the access status before and after making it public (was
	 * testValidateAccessStatusOfCreatedFunction), then the delete pop-up, which deletes the function and so comes last
	 */
	@Test
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	void testCardContentFiltersAndDeleteFromDashboard(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		FunctionTestUtils.userGetsCatalogID(page);

		// card content
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.searchFunctionCatalog(page, baseFunctionName);
		FunctionTestUtils.verifyUserSeesFunctionInCatalog(page, baseFunctionName, timestamp);
		FunctionTestUtils.userShouldSeeCatalogID(page);
		// This element on the Function card seems to have been removed
		FunctionTestUtils.verifyUserSeesTagsOnCard(page, "embeddings, Test1", TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION);
		FunctionTestUtils.verifyUserSeesCreatedDateOnCatalogCard(page);
		// the "View Logs Dashboard" card icon was removed from the UI
		FunctionTestUtils.verifyUsersSeesIconsOnContentCard(page, "lock, bookmark, delete");

		// filters (My Functions): each value is applied alone and de-selected again
		CatalogValidationUtils.validateEachCatalogFilter(baseFunctionName, FILTER_CATEGORY_NAME, FILTER_VALUE_NAME,
				myFunctionsFilterRows(), page);

		// access status: Private, then Global after making it public (was a test of its own, each uploading the
		// function)
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.searchFunctionCatalog(page, baseFunctionName);
		FunctionTestUtils.verifyUserSeesFunctionInCatalog(page, baseFunctionName, timestamp);
		EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);
		FunctionTestUtils.userSeesFunctionStatusOnTooltip(page, "Private");
		AddFunctionPageUtils.selectFunctionFromSearchOptions(page, baseFunctionName);
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeFunctionPublicButton(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.searchFunctionCatalog(page, baseFunctionName);
		FunctionTestUtils.verifyUserSeesFunctionInCatalog(page, baseFunctionName, timestamp);
		EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);
		FunctionTestUtils.userSeesFunctionStatusOnTooltip(page, "Global");

		// delete pop-up (last: it deletes the function)
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.searchFunctionCatalog(page, baseFunctionName);
		FunctionTestUtils.verifyUserSeesFunctionInCatalog(page, baseFunctionName, timestamp);
		EditModelPageUtils.clickOnCatalogCardOption(page, "Delete");
		FunctionTestUtils.verifyUserSeesDeleteConfirmationPopupWithMessage(page,
				"Are you sure you want to delete this function? This action cannot be undone.");
		FunctionTestUtils.verifyFunctionNameIsOnDeletionConfirmationPopup(page, baseFunctionName);
		FunctionTestUtils.verifyUsersSeesEngineIdOnDeleteConfirmationPopup(page);
		FunctionTestUtils.verifUserSeesButtonOnDeleteConfirmationPopup(page, "Cancel");
		FunctionTestUtils.verifUserSeesButtonOnDeleteConfirmationPopup(page, "Delete");
		StoragePageUtils.clickOnButton(page, "Delete");
		FunctionTestUtils.verifyUserSeesDeletedToastMessage(page, "Successfully deleted " + baseFunctionName);
		logout(page);
	}

	/** Makes the function discoverable once and checks both discoverable filters (was one test per filter) */
	@Test
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	void testFilterFunctionalityDiscoverableFunctionsTab(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		FunctionTestUtils.verifyUserSeesFunctionInCatalog(page, baseFunctionName, timestamp);
		AddFunctionPageUtils.clickOnFunctionNameInCatalog(page, baseFunctionName, timestamp);
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page,
				TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION);
		logout(page);
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnDiscoverableFunctionsButton(page);
		FunctionTestUtils.verifyUserSeesFunctionInCatalog(page, baseFunctionName, timestamp);
		CatalogValidationUtils.validateEachCatalogFilter(baseFunctionName, FILTER_CATEGORY_NAME, FILTER_VALUE_NAME,
				List.of(filterRow("Data Classification", "IP"), filterRow("Data Restrictions", "IP Allowed")), page);
		logout(page);
		loginNativeAdmin(page);
		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION, baseFunctionName);
		logout(page);
	}

}
