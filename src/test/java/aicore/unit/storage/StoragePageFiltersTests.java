package aicore.unit.storage;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.pages.storage.AddStorageFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;

public class StoragePageFiltersTests extends AbstractPlaywrightTestBase {
	
//    Given User created a storage with the 'Amazon S3' storage, catalog name 'Ascending Amazon S3 Storage', Region 'India', Bucket 'BucketTest'
	private static final String storageType = "Amazon S3";

	String ascCatalogName = "Ascending Amazon S3 Storage";
	
	private static final String region = "India";
	private static final String bucket = "BucketTest";	
	
	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}	
	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}
	
	/** Name sort then Date Created sort, each ascending and descending, with one storage (was one storage per order) */
	@Test
	public void storagePageSortByNameAndDateCreated_test(@PWPage Page page) {
		String fullCatalogName = ascCatalogName + System.currentTimeMillis();
		AddStorageFormUtils.createStorage(page, storageType, fullCatalogName, region, bucket);

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		AppPageUtils.clickOnFilterButton(page, "Ascending");
		boolean isSortedInAscendingOrder = AppPageUtils.verifySortedInAscendingOrder(page);
		Assertions.assertTrue(isSortedInAscendingOrder, fullCatalogName + " are not sorted in ascending order");

		AppPageUtils.clickOnFilterButton(page, "Descending");
		boolean isSortedInDescendingOrder = AppPageUtils.verifySortedInDescendingOrder(page);
		Assertions.assertTrue(isSortedInDescendingOrder, fullCatalogName + " are not sorted in descending order");

		AppPageUtils.selectSortByOption(page, "Date Created");
		AppPageUtils.clickOnFilterButton(page, "Ascending");
		boolean isSortedByDateCreatedAsc = AppPageUtils.verifySortedByDateCreated(page, true);
		Assertions.assertTrue(isSortedByDateCreatedAsc, fullCatalogName + " are not sorted by date created in ascending order");

		AppPageUtils.clickOnFilterButton(page, "Descending");
		boolean isSortedByDateCreatedDesc = AppPageUtils.verifySortedByDateCreated(page, false);
		Assertions.assertTrue(isSortedByDateCreatedDesc, fullCatalogName + " are not sorted by date created in descending order");

		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_STORAGE, fullCatalogName));
	}
}
