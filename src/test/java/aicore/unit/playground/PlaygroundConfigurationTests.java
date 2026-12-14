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

public class PlaygroundConfigurationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(PlaygroundConfigurationTests.class);
	private static final String FIRST_MODEL = "PlaygroundModel1";
	private static final String SECOND_MODEL = "PlaygroundModel2";

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("Adding models {} and {}", FIRST_MODEL, SECOND_MODEL);
		PlaygroundTestUtils.addTaggedOpenAiModel(page, FIRST_MODEL, "text-generation");
		PlaygroundTestUtils.addTaggedOpenAiModel(page, SECOND_MODEL, "text-generation");
	}

	@AfterEach
	void teardown(@PWPage Page page) {
		loginNativeAdmin(page);
		logger.info("Deleting models {} and {}", FIRST_MODEL, SECOND_MODEL);
		for (String modelName : new String[] { FIRST_MODEL, SECOND_MODEL }) {
			assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL,
					modelName));
		}
		logout(page);
	}

	@Test
	@Tag(TestTags.REGRESSION)
	void testConfigurationTabAddAndSearchModel(@PWPage Page page) {
		logger.info("Opening Playground");
		HomePageUtils.navigateToHomePage(page);

		PlaygroundTestUtils.openPlayground(page);
		
		//bug in setting .
		logger.info("Opening configuration via '{}'", PlaygroundTestUtils.OPEN_SETTINGS_BUTTON);
		PlaygroundPageUtils.clickOnOpenConfigurationMenuButton(page, PlaygroundTestUtils.OPEN_SETTINGS_BUTTON);
		logger.info("Verifying Model catalog dropdown is present");
		PlaygroundPageUtils.verifyModelCatalogDropdownPresent(page, "Model");

		logger.info("Opening Model catalog dropdown and verifying 'default' is checked");
		PlaygroundPageUtils.clickOnModelCatalogDropdown(page);
		PlaygroundPageUtils.verifyModelIsChecked(page, "default");

		logger.info("Searching model {}", SECOND_MODEL);
		PlaygroundPageUtils.clickOnModelCatalogDropdown(page);
		PlaygroundPageUtils.searchModelInSearchbox(page, SECOND_MODEL);
		PlaygroundPageUtils.verifyModelVisibleInDropdown(page, SECOND_MODEL);

		logger.info("Selecting model {} and verifying it is checked", SECOND_MODEL);
		PlaygroundPageUtils.selectModelFromDropdown(page, SECOND_MODEL);
		PlaygroundPageUtils.clickOnModelCatalogDropdown(page);
		PlaygroundPageUtils.verifyModelIsChecked(page, SECOND_MODEL);
	}
}
