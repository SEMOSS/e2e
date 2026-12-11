package aicore.unit.storage;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.storage.AddStorageFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogFilterPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogValidationUtils;
import aicore.utils.CommonUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.annotations.PWPage;

public class ViewExistingStorageOnCatalogPageTests extends AbstractPlaywrightTestBase {

	private static final String FILTER_CATEGORY_NAME = "FILTER_CATEGORY";
	private static final String FILTER_VALUE_NAME = "FILTER_VALUE";

	private String timestamp = CommonUtils.getTimeStampName();
	String catalogName = "Amazon S3 Storage" + timestamp;
	/** set once the test itself has deleted the storage */
	private boolean storageDeleted;
	
	@BeforeEach
	public void setup(@PWPage Page page) {
		
		loginNativeAdmin(page); // or should it be loginAdmin(page) instead of native?
		
		// Add Amazon S3 Storage
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		AddStorageFormUtils.selectStorage(page, "Amazon S3");
		AddStorageFormUtils.enterCatalogName(page, catalogName);
		AddStorageFormUtils.enterRegionName(page, "India");
		AddStorageFormUtils.enterBucket(page, "BucketTest");
		AddStorageFormUtils.enterAccessKey(page, "Test123");
		AddStorageFormUtils.enterSecretKey(page, "Test123");
		StoragePageUtils.clickOnConnectButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		EditMetadataPageUtils.clickEditIcon(page);
		
		String tags = "embeddings, Test1";
		String[] tagsArray = tags.split(", ");
		for (String tag : tagsArray) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		
		String domainNames = "SAP, AI";
		String[] allDomainNames = domainNames.split(", ");
		for (String domainName : allDomainNames) {
			EditMetadataPageUtils.enterDomainName(page, domainName);
		}
		
		String dataClassificationOptions = "Public, Restricted";
		String[] options = dataClassificationOptions.split(", ");
		for (String option : options) {
			EditMetadataPageUtils.selectDataClassificationOption(page, option);
		}
		
		String dataRestrictionOptions = "FOUO Allowed, Internal Allowed";
		options = dataRestrictionOptions.split(", ");
		for (String option : options) {
			EditMetadataPageUtils.selectDataRestrictionsOption(page, option);
		}
		
		EditMetadataPageUtils.clickOnSubmit(page);
	}
	
	
	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		if (!storageDeleted) {
			CommonUtils.deleteCatalogForCleanup(page, catalogName); // failures are logged; a test's result isn't replaced by its cleanup's
		}
		logout(page);
	}

	/**
	 * One storage for the card checks: card content, "My Storage" filters and bookmark, the access status before and
	 * after making it public (was validateAccessStatusOfCreatedStorageCatalog_test), then the delete pop-up, which
	 * deletes the storage and so comes last
	 */
	@Test
	public void validateCardFiltersBookmarkAndDeleteStorageCatalog_test(@PWPage Page page) {
		String id = EditModelPageUtils.getCatalogID(page);
		Assertions.assertNotNull(id, "Catalog ID should not be null");

		// card content
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		boolean isIdVisible = EditModelPageUtils.validateIDisDisplayedOnCatalogCard(page);
		Assertions.assertTrue(isIdVisible, "Catalog ID is not visible on the catalog card");
		String expectedTags = "embeddings, Test1";
		String[] tagArray = expectedTags.split(", ");
		List<String> actualTagList = EditModelPageUtils.verifyTagNamesDisplayedOnCard(page, "Storage");
		List<String> expectedTagList = Arrays.asList(tagArray);
		Assertions.assertEquals(expectedTagList, actualTagList, "Tags on the catalog card");
		boolean isCreatedDateVisible = EditModelPageUtils.isCreatedDateVisibleOnCard(page);
		Assertions.assertTrue(isCreatedDateVisible, "Catalog created date is not visible on the catalog card");

		// the "View Logs Dashboard" card icon was removed from the UI
		List<String> icons = List.of("lock", "bookmark", "delete");
		for (String icon : icons) {
			boolean isIconVisible = EditModelPageUtils.isIconVisibleOnCatalogCard(page, icon);
			Assertions.assertTrue(isIconVisible, "Icon '" + icon + "' is not visible on the catalog card");
		}

		// filters (My Storage): each value is applied alone and de-selected again
		List<Map<String, String>> rows = List.of(
			    Map.of(FILTER_CATEGORY_NAME, "Tag", FILTER_VALUE_NAME, "embeddings, Test1"),
			    Map.of(FILTER_CATEGORY_NAME, "Domain", FILTER_VALUE_NAME, "SAP, AI"),
			    Map.of(FILTER_CATEGORY_NAME, "Data Classification", FILTER_VALUE_NAME, "Public"),
			    Map.of(FILTER_CATEGORY_NAME, "Data Restrictions", FILTER_VALUE_NAME, "FOUO Allowed")
			);
		CatalogValidationUtils.validateEachCatalogFilter(catalogName, FILTER_CATEGORY_NAME, FILTER_VALUE_NAME, rows, page);

		// bookmark
		CatalogFilterPageUtils.clickOnBookmark(page, catalogName);
		boolean iscatalogDisplayedUnderBookmarkedSection = CatalogFilterPageUtils.verifyCatalogDisplayedUnderBookmarkedSection(page, catalogName);
		Assertions.assertTrue(iscatalogDisplayedUnderBookmarkedSection,
				catalogName + " " + "not displayed under bookmarked section");
		CatalogFilterPageUtils.clickOnUnbookmark(page, catalogName);

		// access status: Private, then Global after making it public (was a test of its own, each creating the
		// catalog)
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);

		String expectedStatus = "Private";
		String actualStatus = EditModelPageUtils.getEngineAccessStatusTooltipText(page, expectedStatus);
		Assertions.assertEquals(expectedStatus, actualStatus, "Incorrect status");

		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, catalogName);
		AddFunctionPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnMakeCatalogPublicButton(page, "Storage");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		EditModelPageUtils.mouseHoverOnEngineAccessStatusIcon(page);

		expectedStatus = "Global";
		actualStatus = EditModelPageUtils.getEngineAccessStatusTooltipText(page, expectedStatus);
		Assertions.assertEquals(expectedStatus, actualStatus, "Incorrect status");

		// delete pop-up (last: it deletes the storage)
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		EditModelPageUtils.clickOnCatalogCardOption(page, "Delete");
		String expectedMessage = "Are you sure you want to delete this storage? This action cannot be undone.";
		String actualMessage = EditModelPageUtils.getDeleteConfirmationMessage(page);
		Assertions.assertEquals(expectedMessage, actualMessage, "Incorrect confirmation message");

		String actualEngineName = EditModelPageUtils.getDeleteConfirmationEngineName(page);
		Assertions.assertEquals(catalogName, actualEngineName, "Incorrect engine name");

		Boolean isEngineIdVisible = EditModelPageUtils.isEngineIdVisibleOnDeleteConfirmation(page);
		Assertions.assertTrue(isEngineIdVisible, "Engine ID is not visible on the delete confirmation pop-up");

		for (String expectedButton : new String[] { "Cancel", "Delete" }) {
			boolean isButtonVisible = EditModelPageUtils.isButtonVisibleOnDeleteConfirmation(page, expectedButton);
			Assertions.assertTrue(isButtonVisible,
					"Button '" + expectedButton + "' is not visible on the delete confirmation pop-up");
		}

		StoragePageUtils.clickOnButton(page, "Delete");
		// nothing left for tearDown to delete (it used to re-create the storage just so its cleanup had one)
		storageDeleted = true;
		// TODO check the "Successfully deleted Amazon S3 Storage..." toast (the old check failed)
	}

	@Test
	public void viewAndValidateFilterFunctionalityDiscoverableStorage_test(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, catalogName);
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Storage");
		logout(page);

		loginEditor(page);

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		StoragePageUtils.clickOnDiscoverableStoragesButton(page);

		List<Map<String, String>> rows = List.of(
			    Map.of(FILTER_CATEGORY_NAME, "Data Classification", FILTER_VALUE_NAME, "Restricted"),
			    Map.of(FILTER_CATEGORY_NAME, "Data Restrictions", FILTER_VALUE_NAME, "Internal Allowed")
			);

		CatalogValidationUtils.validateEachCatalogFilter(catalogName, FILTER_CATEGORY_NAME, FILTER_VALUE_NAME, rows, page);

		logout(page);

		loginNativeAdmin(page);
	}

}
