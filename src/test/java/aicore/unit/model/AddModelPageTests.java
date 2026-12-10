package aicore.unit.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.ModelSMSSPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.ModelTestUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;


public class AddModelPageTests extends AbstractPlaywrightTestBase {
	
	private String modelCatalogName = null;

	@BeforeEach
    public void setup(@PWPage Page page) {
        // login with admin user before tests
		loginNativeAdmin(page);

        // setup models
        String timestamp = CommonUtils.getTimeStampName();
		modelCatalogName = "Model" + timestamp;
		String modelType = "OpenAI";
		String modelName = "GPT-4.1";
		String openAIKey = "Test@1234";

        // add model 
        ModelTestUtils.addModel(page, modelType, modelName, modelCatalogName, openAIKey);

        // need to return back to main engine page
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
    }

	@AfterEach
    public void tearDown(@PWPage Page page) {
        loginNativeAdmin(page);
		// Clean up: delete the test model catalog
		CommonUtils.deleteCatalogForCleanup(page, modelCatalogName); // failures are logged; a test's result isn't replaced by its cleanup's
        logout(page);
    }
	
	/**
	 * One model for every check on its page (was 5 tests, each creating the same model). Each section starts from the
	 * model's page; the first failing section ends the test. Generating the MCP tags the model "MCP", so
	 * it comes after the metadata edit (which checks the tags), and the SMSS edit changes VAR_NAME, which the SMSS view
	 * checks, so it comes last.
	 */
	@Test
	@DisplayName("Model page: view SMSS, catalog id in usage examples, edit metadata, tools after MCP generation, and edit SMSS")
	public void testModelPage(@PWPage Page page) {
		Steps.run(
				section(page, "View SMSS", () -> testViewSMSS(page)),
				section(page, "Catalog id in usage examples", () -> testViewModelCatalogId(page)),
				section(page, "Edit model metadata", () -> testEditModel(page)),
				section(page, "Validate the available tool and their input parameter after MCP Generation for Model",
						() -> testValidateToolsAfterMCPGeneration(page)),
				section(page, "Edit SMSS", () -> testEditSMSS(page)));
	}

	/** A section that starts on the model's page, opened from the model catalog */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			HomePageUtils.navigateToHomePage(page);
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenModel(page);
			EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
			EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
			body.execute();
		});
	}

	private void testViewSMSS(Page page) {
		ModelPageUtils.verifyModelTitle(page, modelCatalogName);
		ModelPageUtils.clickOnSMSSTab(page);
		String fullModelNameSmss = ModelSMSSPageUtils.verifyNameInSMSS(page);
		String actualModelName = CommonUtils.splitTrimValue(fullModelNameSmss, "ENGINE_DISPLAY_NAME");
		String expectedNameProps = ModelPageUtils.getExpectedCatalogTitle(modelCatalogName);
		Assertions.assertEquals(actualModelName, expectedNameProps, "Model name is not matching");
		String fullModelVarNameSmss = ModelSMSSPageUtils.verifyVarNameInSMSS(page);
		String actualVarName = CommonUtils.splitTrimValue(fullModelVarNameSmss, "VAR_NAME");
		Assertions.assertEquals(actualVarName, "myModel", "Var name is not matching");
	}

	private void testEditSMSS(Page page) {
		ModelPageUtils.verifyModelTitle(page, modelCatalogName);
		ModelPageUtils.clickOnSMSSTab(page);
		SettingsModelPageUtils.clickOnEditSMSSButton(page);
		SettingsModelPageUtils.editSMSSFieldValues(page, "KEEP_CONVERSATION_HISTORY", "True");
		SettingsModelPageUtils.editSMSSFieldValues(page, "VAR_NAME", "New_Name");
		SettingsModelPageUtils.clickOnUpdateSMSSButton(page);
		SettingsModelPageUtils.pageReload(page);
		String fullModelVarNameSmss = ModelSMSSPageUtils.verifyVarNameInSMSS(page);
		String actualVarName = CommonUtils.splitTrimValue(fullModelVarNameSmss, "VAR_NAME");
		Assertions.assertEquals(actualVarName, "New_Name", "Var name is not matching");
		String fullConversationHistory = ModelSMSSPageUtils.verifyKeepConversationHistoryValueInSMSS(page,
				"KEEP_CONVERSATION_HISTORY");
		actualVarName = CommonUtils.splitTrimValue(fullConversationHistory, "KEEP_CONVERSATION_HISTORY");
		Assertions.assertEquals(actualVarName, "True", "Conversation history setting is not matching");
	}

	private void testEditModel(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
		EditMetadataPageUtils.clickEditIcon(page);

		String detailsText = "GPT-4.1 model";
		EditMetadataPageUtils.enterDetails(page, detailsText);

		String descriptionText = "This is GPT-4.1 test model";
		EditMetadataPageUtils.enterDescription(page, descriptionText);

		String tagNames = "embeddings, Test1";
		String[] tagsArray = tagNames.split(", ");
		for (String tag : tagsArray) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}

		String domainNames = "SAP, AI, Finance";
		String[] allDomainNames = domainNames.split(", ");
		for (String domainName : allDomainNames) {
			EditMetadataPageUtils.enterDomainName(page, domainName);
		}

		String dataClassificationOptions = "IP, PHI, PII, Public";
		String[] classificationOptions = dataClassificationOptions.split(", ");
		for (String option : classificationOptions) {
			EditMetadataPageUtils.selectDataClassificationOption(page, option);
		}

		String dataRestrictionOptions = "IP Allowed, PHI Allowed, FOUO Allowed";
		String[] restrictionsOptions = dataRestrictionOptions.split(", ");
		for (String option : restrictionsOptions) {
			EditMetadataPageUtils.selectDataRestrictionsOption(page, option);
		}

		// save edit changes
		EditMetadataPageUtils.clickOnSubmit(page);

		// verify model description
		String actualDescriptionText = EditModelPageUtils.verifyDescriptionText(page);
		Assertions.assertEquals(actualDescriptionText, descriptionText);
		// verify model details
		String actualDetailsText = EditModelPageUtils.verifyDetailsTextUnderOverview(page);
		Assertions.assertEquals(actualDetailsText, detailsText);
		// verify tags
		List<String> expectedTagList = Arrays.asList(tagsArray);
		List<String> actualTagList = EditModelPageUtils.verifyTagNamesUnderOverview(page);
		Assertions.assertEquals(actualTagList, expectedTagList);
		// verify domains
		List<String> expectedDomainList = Arrays.asList(allDomainNames);
		List<String> actualDomainList = EditModelPageUtils.verifyDomainValuesUnderOverview(page);
		Assertions.assertEquals(actualDomainList, expectedDomainList);
		// verify data classification
		List<String> expectedDataClassificationOptionsList = Arrays.asList(classificationOptions);
		List<String> actualDataClassificationOptionsList = EditModelPageUtils
				.verifyDataClassificationOptionsUnderOverview(page);
		Assertions.assertEquals(actualDataClassificationOptionsList, expectedDataClassificationOptionsList);
		// verfy data restrctions
		List<String> expectedDataRestrictionOptionsList = Arrays.asList(restrictionsOptions);
		List<String> actualDataRestrictionOptionsList = EditModelPageUtils
				.verifyDataRestrictionOptionsUnderOverview(page);
		Assertions.assertEquals(actualDataRestrictionOptionsList, expectedDataRestrictionOptionsList);
	}

	private void testViewModelCatalogId(Page page) {
		ModelPageUtils.verifyModelTitle(page, modelCatalogName);
		String modelId = SettingsModelPageUtils.copyModelID(page);
		AICorePageUtils.clickOnTabButton(page, "Usage");

		// Create test data structure to replace DataTable
		// Each entry: [section name, expected count]
		Object[][] testData = { { "How to use in REST via Pixel", 8 }, { "How to use in Python", 1 },
				{ "How to use with LangChain API", 1 },
				{ "How to use with the OpenAI API", 13 },
				{ "How to use in Java", 1 } };

		// Validate model catalog id occurences in each section
		for (Object[] data : testData) {
			String sectionName = (String) data[0];
			int expectedCount = (int) data[1];

			String copiedSectionContents = SettingsModelPageUtils.getFullSectionCodeByHeading(page, sectionName);
			int countIdOccurances = CommonUtils.countIdOccurances(copiedSectionContents, modelId);

			Assertions.assertEquals(expectedCount, countIdOccurances,
					"Model id count does not match for section '" + sectionName + "'");
		}
	}

	private void testValidateToolsAfterMCPGeneration(Page page) {
		String toastMessage = "MCP generated";
		ModelPageUtils.verifyModelTitle(page, modelCatalogName);
		String modelId = SettingsModelPageUtils.copyModelID(page);
		AICorePageUtils.clickOnTabButton(page, "MCP");
		EditModelPageUtils.clickOnGenerateMCPButtonFromMCPUsageTab(page);
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, toastMessage);
		Assertions.assertEquals(actualMessage, toastMessage, "Generate MCP creation failed");
		Map<String, List<String>> toolData = new HashMap<>();
		toolData.put("LLM",
				Arrays.asList("useHistory", "paramValues", "media", "engine", "context", "command", "roomId", "url"));
		toolData.forEach((toolName, parameters) -> {
			boolean isToolPresent = EditModelPageUtils.verifyToolsInGeneratedMCP(page, toolName);
			Assertions.assertTrue(isToolPresent, "Tool not displayed: " + toolName);
			boolean isParamPresent = EditModelPageUtils.verifyInputParameters(page, toolName, parameters);
			Assertions.assertTrue(isParamPresent, "Parameters not correct for: " + toolName);
		});
	}
}
