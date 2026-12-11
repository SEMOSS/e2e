package aicore.unit.documentation.platformnavigation.adminsettings;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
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
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.SettingsPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/AdminSettings/ConfigurationDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class ConfigurationDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(ConfigurationDocumentationTests.class);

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
	@DisplayName("Settings - Configuration documentation")
	void settingsConfigurationDocumentation(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Configuration");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Settings");
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode(page);
		screenshots.captureAndHighlight("button", "Admin On");
		screenshots.captureAndHighlight("button", "Configuration");
		SettingsPageUtils.checkCardVisible(page, "Configuration");
		SettingsPageUtils.clickOnCard(page, "Configuration");
		screenshots.captureScreenshot("ConfigurationPage");
		screenshots.completeAndCompare("ConfigurationPage");
	}

	/** "User enable admin mode" */
	private void enableAdminMode(Page page) {
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		} else {
			logger.info("Admin button is not visible");
		}
	}
}
