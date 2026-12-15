package aicore.unit.app.DragAndDrop;

import aicore.utils.page.app.AppLibrarySectionsPageUtils;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.app.settings.AppAccessControlPageUtils;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class VerifyAppFilterByTests extends AbstractPlaywrightTestBase {

	private static final String APP_NAME = "Test app";
	private static final Logger logger = LogManager.getLogger(VerifyAppFilterByTests.class);
	private String appName = "";

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		logger.info("BEFORE ALL: creating App");
		appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");

		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyPage1IsVisible(page), "Page is not visible");
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page),
				"Welcome text box not visible");
		Assertions.assertEquals("Welcome to the UI Builder! Drag and drop blocks to use in your app.",
				DragAndDropBlocksPageUtils.verifyWelcomeText(page), "Mismatch between the expected and actual message");

		
		logger.info("BEFORE ALL: setting ");
		CatalogAccessPageUtility.clickOnSettings(page);
		AppPageUtils.clickOnEditButtoninSettings(page);
		EditMetadataPageUtils.enterDetails(page, APP_NAME);
		EditMetadataPageUtils.enterDescription(page, APP_NAME);

		for (String tag : "embeddings, Test1, Test2, Test3".split(", ")) {
			AppPageUtils.enterTagNameinAppSettings(page, tag);
		}
		for (String domain : "SAP, AI, Finance".split(", ")) {
			AppPageUtils.enterDomainNameinAppSettings(page, domain);
		}
		for (String classification : "IP, PHI, PII, Public".split(", ")) {
			AppPageUtils.selectDataClassificationOptioninAppSettings(page, classification);
		}
		for (String restriction : "IP Allowed, PHI Allowed, FOUO Allowed".split(", ")) {
			AppPageUtils.selectDataRestrictionsOptioninAppSettings(page, restriction);
		}

		AppPageUtils.clickOnSubmitButtoninAppSettings(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logger.info("After ALL: delete App");
		CommonUtils.deleteAppForCleanup(page, appName);
		logout(page);
	}

	private void applyEachFilterAndValidateAppIsVisible(Page page, String appName) {
		Map<String, String> filters = new LinkedHashMap<>();
		filters.put("Tag", "embeddings, Test1");
		filters.put("Domain", "SAP, AI");
		// the filter box lists classification / restriction values as entered (no longer upper-cased)
		filters.put("Data Classification", "IP, PHI, PII, Public");
		filters.put("Data Restrictions", "IP Allowed, PHI Allowed, FOUO Allowed");

		for (Map.Entry<String, String> row : filters.entrySet()) {
			String filterCategory = row.getKey();
			String[] filterValues = row.getValue().split(", ");
			for (String filterValue : filterValues) {
				AppPageUtils.searchFilterValueOnAppPage(page, filterValue);
				AppPageUtils.selectFilterValueOnAppPage(page, filterCategory, filterValue);

				Assertions.assertTrue(AppPageUtils.isAppDisplayedOnPage(page, appName, ""),
						"App is not present in the list for ' " + filterValue + " ' filter value");

				AppPageUtils.selectFilterValueOnAppPage(page, filterCategory, filterValue);
			}
		}
	}

	/**
	 * One app with tags, domains, classifications and restrictions, filtered in each library view; the editor's view
	 * last as it switches users. Replaces three tests that each created and described their own app: TC0_1 (all
	 * apps), TC02 (discoverable apps as another user) and TC03 (bookmarked apps).
	 */
	@Test
	@DisplayName("TC01-TC03_Verify the app is visible while applying filters in the app library: all apps, "
			+ "bookmarked apps, and as another user discoverable apps")
	void testAppVisibleWhileApplyingFiltersInAppLibrary(@PWPage Page page) {
		// TC02 setup: make the app discoverable while its settings are still open
		AddFunctionPageUtils.clickOnAccessControl(page);
		AppAccessControlPageUtils.clickOnMakeDiscoverableButtoninSettings(page, appName);

		// TC0_1: all apps
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		applyEachFilterAndValidateAppIsVisible(page, appName);

		// TC03: bookmarked apps
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppLibrarySectionsPageUtils.clickBookmarkIcon(page, appName);
		AppLibrarySectionsPageUtils.clickOnBookmarkedAppTab(page);
		applyEachFilterAndValidateAppIsVisible(page, appName);

		// TC02: discoverable apps, as the editor
		logout(page);
		try {
			loginEditor(page);
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenAppLibrary(page);
			AppPageUtils.clickOnDiscoverableAppsButton(page);

			applyEachFilterAndValidateAppIsVisible(page, appName);
		} finally {
			logout(page);
			loginAdmin(page);
		}
	}
}
