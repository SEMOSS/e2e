package aicore.unit.documentation.platformnavigation.adminsettings;

import aicore.utils.TestTags;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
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
import aicore.utils.UserManagementPageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.SettingsPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/AdminSettings/MemberSettingDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation
 */
@Tag(TestTags.DOCUMENTATION)
public class MemberSettingDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(MemberSettingDocumentationTests.class);

	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	@Test
	@DisplayName("Settings - Member Settings")
	void settingsMemberSettings(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/AdminSettings/Member Settings");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Settings");
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode(page);
		screenshots.captureAndHighlight("button", "Admin On");
		screenshots.captureAndHighlight("button", "Member Settings");
		clickOnCard(page, "Member Settings");
		screenshots.captureAndHighlight("button", "Add Member");
		screenshots.captureScreenshot("MemberSettingsPage");
		UserManagementPageUtils.clickAddUserButton(page);
		screenshots.captureFormScreenshot("AddMemberform");
		screenshots.completeAndCompare("Member Settings");
	}

	@Test
	@DisplayName("Settings - Member Settings")
	void settingsMemberSettingsAddAdminDetails(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/AdminSettings/Member Settings");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode(page);
		clickOnCard(page, "Member Settings");
		UserManagementPageUtils.clickAddUserButton(page);
		screenshots.captureFormScreenshot("AddAdminDetails");
		screenshots.completeAndCompare("AdminSettings");
	}

	/** "User enable admin mode" */
	private void enableAdminMode(Page page) {
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		} else {
			logger.info("Admin button is not visible");
		}
	}

	private void clickOnCard(Page page, String cardName) {
		SettingsPageUtils.checkCardVisible(page, cardName);
		SettingsPageUtils.clickOnCard(page, cardName);
	}
}
