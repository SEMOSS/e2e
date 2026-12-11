package aicore.unit.app.codeApp;

import aicore.utils.page.app.AppLibrarySectionsPageUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.UploadCatalogUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;

public class BookmarkCodeAppTests extends AbstractPlaywrightTestBase {
	private String testAppName = "";
	
	@BeforeEach
	void setup(@PWPage Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		testAppName = "Code app " + timestamp; // catalog name
		
		loginNativeAdmin(page);
		// create app
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Develop in code");
		CreateAppPopupUtils.enterAppName(page, testAppName);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.enterTags(page, "MCP");
		CreateAppPopupUtils.clickOnCreateButton(page);
		String fetchName = CreateAppPopupUtils.userFetchAppName(page);
        Assertions.assertFalse(fetchName.isEmpty(), "Fetched App Name is Empty");
	}	
	
	@AfterEach
	void tearDown(@PWPage Page page) {
		CommonUtils.deleteAppForCleanup(page, testAppName);
		logout(page);
	}
	
	/**
	 * Bookmarking from the App Library, then from the app's own page. Replaces two tests that each created their own
	 * code app: testVerifyBookmarkAndUnbookmarkTheCodeApp and testBookmarkAndVerifyToastMessageAndPresenceOnAppHomePage.
	 */
	@Test
	@DisplayName("Code app bookmark: bookmark / unbookmark from the App Library (Bookmarked tab), then bookmark from "
			+ "the app's page with its toast")
	void testBookmarkCodeApp(@PWPage Page page) {
		UploadCatalogUtils.seeFileTabIsOpenByDefault(page);

		// App Library: bookmark, find it under Bookmarked, unbookmark (leaves the app unbookmarked)
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, testAppName, null);
		AppLibrarySectionsPageUtils.clickBookmarkIcon(page, testAppName);
		// the catalog no longer shows a toast on (un)bookmark; the button switches to "Unbookmark"
		Assertions.assertTrue(AppPageUtils.isAppBookmarked(page, testAppName), "App was not bookmarked");
		AppLibrarySectionsPageUtils.clickOnBookmarkedAppTab(page);
		boolean isBookmarked = AppLibrarySectionsPageUtils.isBookmarkAppDisplayedInBookmarkSection(page, testAppName);
		Assertions.assertTrue(isBookmarked, "Bookmarked section does not contain the expected app");
		AppLibrarySectionsPageUtils.clickOnUnbookmarkforApp(page, testAppName);
		Assertions.assertFalse(AppPageUtils.isAppBookmarked(page, testAppName), "App was not unbookmarked");
		isBookmarked = AppLibrarySectionsPageUtils.isBookmarkAppDisplayedInBookmarkSection(page, testAppName);
		Assertions.assertFalse(isBookmarked, "Bookmarked section contains the expected app");
		AppLibrarySectionsPageUtils.clickOnMyAppsTab(page);

		// the app's own page (its library card opens it): bookmark icon with its toast
		AppPageUtils.searchApp(page, testAppName, null);
		AppPageUtils.clickOnAppCard(page, testAppName, "");
		UploadCatalogUtils.clickOnBookmarkAppIcon(page);
		String toastMessage = "Project bookmarked";
		String actualMessage = CatalogAccessPageUtility.getToastMessage(page, toastMessage);
		Assertions.assertEquals(toastMessage, actualMessage, "Toaster is not matching with expected");
	}
}
