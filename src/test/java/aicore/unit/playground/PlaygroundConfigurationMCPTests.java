package aicore.unit.playground;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.PlaygroundTestUtils;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.TemplateCreationUtils;

public class PlaygroundConfigurationMCPTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundConfigurationMCPTests.class);
	private static final String APP_NAME_PREFIX = "PlaygroundMCP app";
	private List<String> appNames;
	private String firstApp;
	private String secondApp;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("Logged in, creating MCP apps");
		appNames = TemplateCreationUtils.createMultipleDragAndDropApps(page, 2, "Drag and Drop", APP_NAME_PREFIX,
				"Created for Playground", "MCP");
		firstApp = appNames.get(0);
		secondApp = appNames.get(1);
		logger.info("Created apps: {}, {}", firstApp, secondApp);
	}

	@AfterEach
	void teardown(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("Deleting apps: {}", appNames);
		for (String appName : appNames) {
			assertTrue(CommonUtils.navigateAndDeleteApp(page, appName), "Failed to delete app " + appName);
		}
		logout(page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	void testConfigurationTabAddAndSearchMcpApp(@PWPage Page page) {
		logger.info("Opening Playground configuration");
		HomePageUtils.navigateToHomePage(page);
		PlaygroundTestUtils.openPlayground(page);
		//Bugs ( missing setting button in e2e enviromnets )
		PlaygroundPageUtils.clickOnOpenConfigurationMenuButton(page, PlaygroundTestUtils.OPEN_SETTINGS_BUTTON);

		logger.info("Adding MCP app {}", secondApp);
		PlaygroundPageUtils.clickOnToolboxDropdown(page);
		PlaygroundPageUtils.clickOverifyMCPAppVisibleInAvailableTools(page, secondApp);
		PlaygroundPageUtils.verifyAddedMCPAppSelectedList(page, APP_NAME_PREFIX);
		PlaygroundPageUtils.saveAddedMCPList(page);
		PlaygroundPageUtils.verifyAddedMCPModelMCPSection(page, secondApp);

		logger.info("Removing MCP app {}", secondApp);
		PlaygroundPageUtils.deleteAddedMCPModelMCPSection(page, secondApp);
		PlaygroundPageUtils.verifyMCPRemovedToolboxSection(page, secondApp);

		logger.info("Searching and adding MCP app {}", firstApp);
		PlaygroundPageUtils.clickOnToolboxDropdown(page);
		PlaygroundPageUtils.searchAndSelectMCPModel(page, firstApp);
		PlaygroundPageUtils.verifyAddedMCPAppSelectedList(page, firstApp);
		PlaygroundPageUtils.saveAddedMCPList(page);
		PlaygroundPageUtils.verifyAddedMCPModelMCPSection(page, firstApp);
		logger.info("MCP configuration test completed");
	}
}
