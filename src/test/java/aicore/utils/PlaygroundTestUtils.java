package aicore.utils;

import com.microsoft.playwright.Page;

import aicore.utils.CatalogPageUtils;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.vector.AddVectorFormUtils;
import io.qameta.allure.Step;

public class PlaygroundTestUtils {

	public static final String OPEN_SETTINGS_BUTTON = "Open settings";
	public static final String PROMPT_PLACEHOLDER = "How can I help you today?";

	@Step("Open playground")
	public static void openPlayground(Page page) {
		HomePageUtils.navigateToHomePage(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		PlaygroundPageUtils.closeTourButton(page);
	}

	@Step("Add tagged open ai model '{catalogName}' '{tag}'")
	public static void addTaggedOpenAiModel(Page page, String catalogName, String tag) {
		ModelTestUtils.addModel(page, "OpenAI", "GPT-4.1", catalogName, "Test@1234");
		EditMetadataPageUtils.clickEditIcon(page);
		EditMetadataPageUtils.enterTagName(page, tag);
		EditMetadataPageUtils.clickOnSubmit(page);
	}

	@Step("Add faiss vector '{vectorName}' '{tag}'")
	public static void addFaissVector(Page page, String vectorName, String tag, String embedderModelName) {
		MainMenuUtils.clickOnOpenVector(page);
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		AddVectorFormUtils.selectConnections(page, "FAISS");
		AddVectorFormUtils.enterVectorCatalogName(page, vectorName);
		AddVectorFormUtils.enterVectorTag(page, tag);
		AddVectorFormUtils.selectModelfromEmbedderDropdown(page, embedderModelName);
		AddVectorFormUtils.clickOnCreateVectorButton(page);
	}

	@Step("Create workspace '{name}' '{description}'")
	public static void createWorkspace(Page page, String name, String description) {
		HomePageUtils.navigateToHomePage(page);
		openPlayground(page);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.clickOnCreateNewWorkspaceButton(page);
		PlaygroundPageUtils.enterWorkspaceName(page, name);
		PlaygroundPageUtils.enterWorkspaceDescription(page, description);
		PlaygroundPageUtils.clickOnNewCreateWorkspaceButton(page);
		PlaygroundPageUtils.verifyWorkspaceCreatedWithDescription(page, name, description);
	}

	@Step("Delete workspace '{name}'")
	public static void deleteWorkspace(Page page, String name) {
		HomePageUtils.navigateToHomePage(page);
		openPlayground(page);
		PlaygroundPageUtils.clickOnWorkspaceButton(page);
		PlaygroundPageUtils.selectWorkspaceFromList(page, name);
		PlaygroundPageUtils.clickOnDeleteWorkspaceButton(page);
	}
	
	
	
}
