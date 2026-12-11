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
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/LowCode/DragAndDrop-EditApp.feature
 * (Feature: Documentation for Drag and Drop App Block & windows block)
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class DragAndDropEditAppTests extends AbstractPlaywrightTestBase {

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

	private void createDragAndDropApp(Page page, String name) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		CreateAppPopupUtils.enterAppName(page, name + " " + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		appName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
	}

	/**
	 * A new Drag and Drop app, then its Blocks and Block Settings panels. Replaces the former tests editAppScreenshot
	 * and blocksAndBlockSettingsScreenshot (feature scenario titles "DragAndDrop - Documentation for Accordion
	 * Dimensions" and "... Accordion Color"), which created the same app.
	 */
	@Test
	@DisplayName("DragAndDrop - Documentation for Edit App and Block Settings")
	void editAppScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("DragAndDrop");
		createDragAndDropApp(page, "Drag and Drop Test");
		screenshots.captureScreenshot("EditApp");
		screenshots.completeAndCompare("EditApp Block");

		// former blocksAndBlockSettingsScreenshot, on the same new app
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		screenshots.captureAndHighlight("blocktitle, blocktitle", "Blocks, Block Settings", "BlockSettings");
		screenshots.completeAndCompare("BlockSettings Settings");
	}
}
