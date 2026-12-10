package aicore.unit.documentation.buildingapps.lowcode;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.UploadCatalogUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-AppSharingDocumentation.feature
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DragAndDropAppSharingDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String APP_NAME = "Share App";

	private String timestamp;
	private String appName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		appName = null;
		screenshots = new DocumentationScreenshots(page);

		// Background: Create Drag and Drop app
		screenshots.start("AppSharing");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, APP_NAME + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// leave any open dialog or editor so the sidebar is reachable for logout
		HomePageUtils.navigateToHomePage(page);
		// @DeleteCreatedTestApp
		if (appName != null && !appName.isBlank()) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		logout(page);
	}

	private void skipIfVersionMatch(Page page) {
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
	}

	private void openShareAppLink(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnAppCard(page, appName, "");
		UploadCatalogUtils.clickOnShareAppLink(page);
	}

	/**
	 * The app's share dialog with its URL and IFrame options. Replaces the former tests urlSharingScreenshot and
	 * iframeSharingScreenshot, which opened the same dialog.
	 */
	@Test
	@DisplayName("Capture screenshots of URL and IFrame sharing for documentation")
	void urlAndIframeSharingScreenshots(@PWPage Page page) throws Exception {
		openShareAppLink(page);
		screenshots.captureAndHighlight("button", "Copy", "UrlSharing");
		screenshots.completeAndCompare("AppSharing");

		// former iframeSharingScreenshot, in the same dialog
		CreateAppPopupUtils.clickOnIframeButton(page);
		screenshots.captureAndHighlight("button", "Copy", "IframeSharing");
		screenshots.completeAndCompare("AppSharing");
	}
}
