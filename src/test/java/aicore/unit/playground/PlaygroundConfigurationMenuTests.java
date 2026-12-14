package aicore.unit.playground;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestTags;
import aicore.utils.annotations.PWPage;

public class PlaygroundConfigurationMenuTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundConfigurationMenuTests.class);
	private static final String EMBEDDER_MODEL = "PlaygroundEmbedModel";
	private static final String VECTOR_NAME = "PlaygroundVector";

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("Adding embedder model {}", EMBEDDER_MODEL);
		PlaygroundTestUtils.addTaggedOpenAiModel(page, EMBEDDER_MODEL, "embeddings");
		logger.info("Adding vector {}", VECTOR_NAME);
		PlaygroundTestUtils.addFaissVector(page, VECTOR_NAME, "MCP", EMBEDDER_MODEL);
	}

	@AfterEach
	void teardown(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("Deleting vector {} and model {}", VECTOR_NAME, EMBEDDER_MODEL);
		// the vector depends on the embedder model, so it is removed first
		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_VECTOR,
				VECTOR_NAME));
		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL,
				EMBEDDER_MODEL));
		logout(page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	void testConfigurationTabKnowledgeMaxTokenTemperatureAndInstructions(@PWPage Page page) {
		logger.info("Opening Playground");
		HomePageUtils.navigateToHomePage(page);
		PlaygroundTestUtils.openPlayground(page);
		logger.info("Opening configuration via '{}'", PlaygroundTestUtils.OPEN_SETTINGS_BUTTON);
		// bug in setting 
		PlaygroundPageUtils.clickOnOpenConfigurationMenuButton(page, PlaygroundTestUtils.OPEN_SETTINGS_BUTTON);
		logger.info("Verifying Instructions, Max Token and Temperature sections");
		PlaygroundPageUtils.verifyInstructionsSectionIsDisplayed(page);
		PlaygroundPageUtils.verifyMaxTokenSectionIsDisplayed(page);
		PlaygroundPageUtils.verifyTemperatureSectionIsDisplayed(page, ".30");

		logger.info("Adding knowledge {}", VECTOR_NAME);
		PlaygroundPageUtils.clickOnKnowledgeDropdown(page);
		PlaygroundPageUtils.clickVerifyKnowledgeVisibleInAvailableTools(page, VECTOR_NAME);
		PlaygroundPageUtils.verifyKnowledgeIsChecked(page, VECTOR_NAME);
		PlaygroundPageUtils.saveAddedKnowledgeList(page);
		PlaygroundPageUtils.verifyAddedKnowledgeModelKnowledgeSection(page, VECTOR_NAME);

		logger.info("Removing knowledge {}", VECTOR_NAME);
		PlaygroundPageUtils.deleteAddedKnowledgeModelKnowledgeSection(page, VECTOR_NAME);
		PlaygroundPageUtils.verifyKnowledgeRemovedKnowledgeSection(page, VECTOR_NAME);

		logger.info("Searching knowledge {}", VECTOR_NAME);
		PlaygroundPageUtils.clickOnKnowledgeDropdown(page);
		PlaygroundPageUtils.searchKnowledgeInSearchbox(page, VECTOR_NAME);
	}
}
