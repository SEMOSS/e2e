package aicore.unit.documentation;

import org.junit.jupiter.api.extension.ExtendWith;
import aicore.utils.extensions.DocumentationVersionCondition;
import aicore.utils.TestTags;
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
import aicore.utils.annotations.PWPage;

/*
 * Converted from Features/Documentation/HomePageDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class HomePageDocumentationTests extends AbstractPlaywrightTestBase {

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
	@DisplayName("Home Page Documentation")
	void homePageDocumentation(@PWPage Page page) throws Exception {
		screenshots.start("RAG");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button, button", "sidebar, Vector", "HomeMenu");
		screenshots.completeAndCompare("Home Page");
	}
}
