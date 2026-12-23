package aicore.unit.documentation;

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
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;

/*
 * Converted from Features/Documentation/ConstructAnAgentAppDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @DeleteCreatedTestApp @Documentation
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class ConstructAnAgentAppDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(ConstructAnAgentAppDocumentationTests.class);

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().setAppName(null);
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		// @DeleteCreatedTestApp
		try {
			String appName = TestResourceTrackerHelper.getInstance().getAppName();
			if (appName != null && !appName.isBlank()) {
				if (!CommonUtils.deleteAppForCleanup(page, appName)) {
					logger.warn("Failed to delete App: " + appName);
				}
			} else {
				logger.warn("App name not available for deletion.");
			}
		} finally {
			TestResourceTrackerHelper.getInstance().setAppName(null);
		}
		logout(page);
	}

	@Test
	@DisplayName("Construct an Agent App Documentation")
	void constructAnAgentAppDocumentation(@PWPage Page page) throws Exception {
		screenshots.start("RAG");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		// the app type card includes its Get Started button
		screenshots.captureAndHighlight("appTypeTile", "Construct an agent", "ConstructAnAgent");
		screenshots.completeAndCompare("ConstructAnAgent Overview");
	}
}
