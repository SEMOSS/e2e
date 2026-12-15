package aicore.unit.app.DragAndDrop.permissions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import com.microsoft.playwright.Page;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class Appfilter extends AbstractPlaywrightTestBase{
	
	private List<String> multiApps = new ArrayList<>();
	
	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}
	
	

	@AfterEach
	void tearDown(@PWPage Page page) {
		for (String createdAppName : multiApps) {
			CommonUtils.deleteAppForCleanup(page, createdAppName);
		}
	    logout(page);
	}
	
	private void verifyAppCreated(Page page) {
	    String appName = CreateAppPopupUtils.userFetchAppName(page);
	    Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
	}
	
	private void verifySortedInAscendingOrder(Page page, String catalogName) {
	    Assertions.assertTrue(
	            AppPageUtils.verifySortedInAscendingOrder(page),
	            catalogName + " are not sorted in ascending order."
	    );
	}
	
	private void openAppLibrary(Page page) {
	    HomePageUtils.navigateToHomePage(page);
	    MainMenuUtils.openMainMenu(page);
	    MainMenuUtils.clickOnOpenAppLibrary(page);
	}
	
	private void verifySortedInDescendingOrder(Page page, String catalogName) {
	    Assertions.assertTrue(
	            AppPageUtils.verifySortedInDescendingOrder(page),
	            catalogName + " are not sorted in descending order."
	    );
	}
	
	private void verifyAppsSortedByDateLastEdited(Page page) {
	    Assertions.assertTrue(
	            AppPageUtils.verifyAppsSortedByDateLastEdited(page),
	            "Apps are not sorted by date last edited."
	    );
	}
	
	private void verifyAppsInListView(Page page) {
	    Assertions.assertTrue(
	            AppPageUtils.verifyAppsInTheListView(page),
	            "Apps are not visible in list view."
	    );
	}
	
	private void verifyAppsInGridView(Page page) {
	    Assertions.assertTrue(
	            AppPageUtils.verifyAppsInTheGridView(page),
	            "Apps are not visible in grid view."
	    );
	}
	

	// making the app discoverable and finding it as another user: VerifyAppFilterByTests#testAppVisibleWhileApplyingFiltersInAppLibrary
	/**
	 * Sorting and view options of the App Library on a shared set of new apps. Replaces three tests that each logged
	 * in and created apps: validateAscendingAndDescendingFilter_test, validateDateModifiedFilter_test (whose own extra
	 * app is now one of these) and validateViewFilter_test.
	 */
	@Test
	@DisplayName("App Library sorting and views: ascending / descending, date last edited, list / grid view")
	public void validateSortAndViewFilters_test(@PWPage Page page) {
		multiApps.addAll(TemplateCreationUtils.createMultipleDragAndDropApps(
		        page,
		        1,
		        "Drag and Drop",
		        "Descending filter test App",
		        "Pagination Test Description",
		        "Pagination, Test"
		));
		openAppLibrary(page);
		multiApps.addAll(TemplateCreationUtils.createMultipleDragAndDropApps(
		        page,
		        1,
		        "Drag and Drop",
		        "Descending filter test App",
		        "Pagination Test Description",
		        "Pagination, Test"
		));
		openAppLibrary(page);
		String viewAppName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
		multiApps.add(viewAppName);
		verifyAppCreated(page);

		// ascending / descending
		openAppLibrary(page);
		AppPageUtils.clickOnFilterButton(page, "Ascending");
		verifySortedInAscendingOrder(page, "Ascending");
		AppPageUtils.clickOnFilterButton(page, "Descending");
		verifySortedInDescendingOrder(page, "Descending");

		// date last edited
		openAppLibrary(page);
		AppPageUtils.selectSortByOption(page, "Date Last Edited");
		verifyAppsSortedByDateLastEdited(page);

		// list / grid view
		openAppLibrary(page);
		AppPageUtils.clickOnViewFilterButton(page, "List view");
		verifyAppsInListView(page);
		AppPageUtils.clickOnViewFilterButton(page, "Grid View");
		verifyAppsInGridView(page);
		CommonUtils.navigateAndDeleteApp(page, viewAppName);
	}
}
