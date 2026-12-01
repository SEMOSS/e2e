package aicore.unit.database;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;

public class AllDatabaseSortTests extends AbstractPlaywrightTestBase {
	private String TEST_DB_ID = null;
	private String DIABETES_DB_ID = null;

	@BeforeEach
	public void setupAddDB(@PWPage Page page) throws IOException {
		loginNativeAdmin(page);	

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		// add 2 zip db
//		acquireTestDatabaseZipLock(() ->
		TEST_DB_ID = DatabaseTestUtils.uploadDatabaseZip(page, TestResources.TEST_DATABASE_NAME, TestResources.TEST_DATABASE_ZIP);
		//);
//		TEST_DB_ID = DatabaseTestUtils.getDatabaseID(page, TestResources.TEST_DATABASE_NAME);
//		acquireDiabetesDatabaseZipLock(()->
		DIABETES_DB_ID = DatabaseTestUtils.uploadDatabaseZip(page, TestResources.DIABETES_DATABASE_NAME, TestResources.DIABETES_DATABASE_ZIP);
//		);
//		DIABETES_DB_ID = DatabaseTestUtils.getDatabaseID(page, TestResources.DIABETES_DATABASE_NAME);
		// need to return back to main engine page
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
	}
	
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@ResourceUploadLock(TestResources.DIABETES_DATABASE_ZIP)
	void testNameSort(@PWPage Page page) {
		CatalogPageUtils.clickSortOrder(page, "Ascending");
		Assertions.assertTrue(isInOrder(CatalogPageUtils.getCatalogItemNames(page), String.CASE_INSENSITIVE_ORDER, true),
				"Database are not sorted in ascending order");

		CatalogPageUtils.clickSortOrder(page, "Descending");
		Assertions.assertTrue(isInOrder(CatalogPageUtils.getCatalogItemNames(page), String.CASE_INSENSITIVE_ORDER, false),
				"Database are not sorted in descending order");
	}

	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@ResourceUploadLock(TestResources.DIABETES_DATABASE_ZIP)
	void testDateCreatedSort(@PWPage Page page) {
		CatalogPageUtils.selectSortBy(page, "Date Created");
		CatalogPageUtils.clickSortOrder(page, "Ascending");
		Assertions.assertTrue(isInOrder(CatalogPageUtils.getCatalogItemCreatedDates(page), Comparator.naturalOrder(), true),
				"Database are not sorted by date created in ascending order");

		CatalogPageUtils.clickSortOrder(page, "Descending");
		Assertions.assertTrue(isInOrder(CatalogPageUtils.getCatalogItemCreatedDates(page), Comparator.naturalOrder(), false),
				"Database are not sorted by date created in descending order");
	}

	private static <T> boolean isInOrder(List<T> values, Comparator<? super T> comparator, boolean ascending) {
		for (int i = 1; i < values.size(); i++) {
			int compare = comparator.compare(values.get(i - 1), values.get(i));
			if (ascending ? compare > 0 : compare < 0) {
				return false;
			}
		}
		return true;
	}

	@AfterEach
	void cleanUp(@PWPage Page page) {
		loginNativeAdmin(page);
//		releaseDiabetesDatabaseZipLock(()-> 
		CommonUtils.deleteCatalogForCleanup(page, TEST_DB_ID); // failures are logged; a test's result isn't replaced by its cleanup's
		//);
//		releaseTestDatabaseZipLock(()-> 
		CommonUtils.deleteCatalogForCleanup(page, DIABETES_DB_ID); // failures are logged; a test's result isn't replaced by its cleanup's
//		);
		logout(page);
	}
}
