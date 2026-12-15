package aicore.unit.documentation.buildingapps;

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
import aicore.pages.model.AddModelFormUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.AICorePageUtils;
import aicore.utils.AgentBuilderAppsUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.model.ModelPageUtils;

/*
 * Converted from Features/Documentation/Building Apps/AgentBuilderAppDocumentation.feature
 * Feature tags: @SkipIfVersionMatch @Documentation @DeleteTestCatalog. The first tag on every
 * scenario is @SkipIfVersionMatch (feature tags come first), so all scenarios log in as the native user.
 */
@Tag(TestTags.DOCUMENTATION)
@ExtendWith(DocumentationVersionCondition.class)
public class AgentBuilderAppDocumentationTests extends AbstractPlaywrightTestBase {

	private static final String MODEL_NAME = "Model";

	private String timestamp;
	private String modelCatalogId;
	/** An app a test created, deleted afterwards */
	private String createdAppName;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		skipIfVersionMatch(page);
		timestamp = CommonUtils.getTimeStampName();
		modelCatalogId = null;
		createdAppName = null;
		screenshots = new DocumentationScreenshots(page);

		// Background: Create a Model - GPT-4.1
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, MODEL_NAME + timestamp);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		modelCatalogId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		String toastMessage = "Successfully added LLM to catalog";
		Assertions.assertEquals(ModelPageUtils.modelCreationToastMessage(page, toastMessage), toastMessage,
				"Model creation failed");
		Assertions.assertEquals(ModelPageUtils.verifyModelTitle(page, MODEL_NAME + timestamp),
				ModelPageUtils.getExpectedCatalogTitle(MODEL_NAME + timestamp));
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// leave any open dialog or editor so the sidebar is reachable for logout
		HomePageUtils.navigateToHomePage(page);
		if (createdAppName != null) {
			CommonUtils.deleteAppForCleanup(page, createdAppName);
		}
		// @DeleteTestCatalog
		if (modelCatalogId != null && !modelCatalogId.isBlank()) {
			CommonUtils.deleteCatalogForCleanup(page, modelCatalogId);
		}
		logout(page);
	}

	private void skipIfVersionMatch(Page page) {
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
	}

	private void openAgentBuilder(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Construct an agent");
	}

	/**
	 * App building options, the agent builder's prompt context and prompt settings, and creating an agent app, all
	 * with the one model the background creates. Replaces the former tests agentBuilderAppOptionsNewScreenshot,
	 * agentBuilderPromptContextHighlightScreenshot, agentBuilderSettingPromptScreenshot and
	 * agentBuilderCreateAppFlowScreenshots.
	 */
	@Test
	@DisplayName("Agent builder app options, Prompt context, Setting Prompt and Create App screenshots")
	void agentBuilderDocumentation(@PWPage Page page) throws Exception {
		// each former test is a step, run in order; the first failure ends the test
		Steps.run(
				Steps.step("agentBuilderAppOptionsNewScreenshot", () -> {
					screenshots.start("BuildingApps/AgentBuilder");
					MainMenuUtils.openMainMenu(page);
					MainMenuUtils.clickOnOpenAppLibrary(page);
					AppPageUtils.clickOnCreateNewAppButton(page);
					screenshots.captureScreenshot("AppBuildingOptionsNew");
					screenshots.completeAndCompare("AppBuildingOptionsNew");
				}),
				Steps.step("agentBuilderPromptContextHighlightScreenshot", () -> {
					screenshots.start("BuildingApps/AgentBuilder");
					openAgentBuilder(page);
					screenshots.captureAndHighlight("promptcontext", "Prompt Context", "AB3");
					screenshots.completeAndCompare("Prompt context");
				}),
				Steps.step("agentBuilderSettingPromptScreenshot", () -> {
					screenshots.start("BuildingApps/AgentBuilder");
					openAgentBuilder(page);
					AgentBuilderAppsUtils.enterName(page, "Demo app1", timestamp);
					AgentBuilderAppsUtils.clickOnSelectLLM(page, MODEL_NAME + timestamp);
					AgentBuilderAppsUtils.fillPrompt(page, "Prompt");
					AICorePageUtils.clickOnButton(page, "Next");
					AgentBuilderAppsUtils.clickOnElementUsingText(page, "Prompt");
					screenshots.captureScreenshot("SettingPrompt");
				}),
				Steps.step("agentBuilderCreateAppFlowScreenshots", () -> {
					screenshots.start("BuildingApps/AgentBuilder");
					openAgentBuilder(page);
					AgentBuilderAppsUtils.enterName(page, "new demo", timestamp);
					createdAppName = "new demo " + timestamp;
					AgentBuilderAppsUtils.clickOnSelectLLM(page, MODEL_NAME + timestamp);
					AgentBuilderAppsUtils.fillPrompt(page, "Suppose you are a travel agent. The user will provide the destination number Of days of travel and their Travel place preference (slow or fast). Prepare an itinerary for them.");
					AICorePageUtils.clickOnButton(page, "Next");
					AgentBuilderAppsUtils.setInputInPrompt(page, "destination");
					AgentBuilderAppsUtils.setInputInPrompt(page, "number Of days");
					AgentBuilderAppsUtils.setInputInPrompt(page, "Travel place");
					screenshots.captureScreenshot("AB16");
					AICorePageUtils.clickOnButton(page, "Next");
					AgentBuilderAppsUtils.selectInputTypeForInput(page, "User Text", "number Of days");
					AgentBuilderAppsUtils.selectInputTypeForInput(page, "User Text", "Travel place");
					AgentBuilderAppsUtils.selectInputTypeForInput(page, "User Text", "destination");
					screenshots.captureScreenshot("AB17");
					AICorePageUtils.clickOnButton(page, "Next");
					screenshots.captureScreenshot("AB18");
					AgentBuilderAppsUtils.clickOnPreviewButton(page);
					screenshots.captureScreenshot("AB19");
					AgentBuilderAppsUtils.clickOnCreateAppButton(page);
					screenshots.captureScreenshot("AB20");
				}));
	}
}
