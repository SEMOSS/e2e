package aicore.unit.documentation.platformnavigation.settings;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.JobPageUtils;
import aicore.utils.settings.SettingsPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/Settings/JobsDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
@ResourceLock("jobs") // JobPageTests expects no jobs while these run
public class JobsDocumentationTests extends AbstractPlaywrightTestBase {

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	/**
	 * Jobs page, the Add Job form, and the page with a job added. Replaces the former tests settingsJobsPage and
	 * settingsJobPage: the second one opened the same Add Job form, so it now fills in the form the first one
	 * captured.
	 */
	@Test
	@DisplayName("Settings - Jobs page, Add Job form and added job")
	void settingsJobsPage(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Settings/Jobs Management");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Settings");
		MainMenuUtils.clickOnOpenSettings(page);
		enablesAdminMode(page);
		screenshots.captureFormScreenshot("Settings Page");
		screenshots.captureAndHighlight("button", "Jobs");
		SettingsPageUtils.checkCardVisible(page, "Jobs");
		SettingsPageUtils.clickOnCard(page, "Jobs");
		screenshots.captureScreenshot("Jobs Page");
		JobPageUtils.clickOnAddJobButton(page);
		screenshots.captureFormScreenshot("AddJobForm");
		screenshots.completeAndCompare("Jobs Management");

		// former settingsJobPage: add a job from the same form
		screenshots.resetViewport();
		String jobName = "Test Job" + " " + timestamp;
		JobPageUtils.fillName(page, jobName);
		JobPageUtils.fillPixel(page, "2+2");
		JobPageUtils.clickAddButton(page);
		try {
			screenshots.captureScreenshot("Settings11");
			screenshots.completeAndCompare("SettingsJobPage");
		} finally {
			// the jobs page tests expect no leftover jobs
			JobPageUtils.clickDeleteIcon(page, jobName);
		}
	}

	/** "User enables admin mode" */
	private void enablesAdminMode(Page page) {
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		}
	}
}
