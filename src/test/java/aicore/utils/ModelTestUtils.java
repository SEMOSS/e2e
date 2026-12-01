package aicore.utils;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.ModelSMSSPageUtils;
import aicore.utils.page.model.ModelPageUtils;

public class ModelTestUtils {
	
	public static String addModel(Page page, String modelCatalogName) {
		String modelType = "OpenAI";
		String modelTypeName = "GPT-4.1";
		String openAIKey = "Test@1234";
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);

		// model form options
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, modelType);
		AddModelFormUtils.selectModel(page, modelTypeName);
		AddModelFormUtils.enterCatalogName(page, modelCatalogName);
		AddModelFormUtils.enterOpenAIKey(page, openAIKey);
		AddModelFormUtils.clickOnCreateModelButton(page);
		
		// get the name of the model
		// TODO there might be an easier way to do this
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
		String modelId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		return modelId;
	}

	public static void addModel(Page page, String modelType, String modelName, String catalogName,
			String openAIKey) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, modelType);
		AddModelFormUtils.selectModel(page, modelName);
		AddModelFormUtils.enterCatalogName(page, catalogName);
		AddModelFormUtils.enterOpenAIKey(page, openAIKey);
		AddModelFormUtils.clickOnCreateModelButton(page);
	}
	
	/**
	 * Test setup: uploads the model zip through the API (deleting a model left by an earlier run, the zips have a
	 * fixed id) and opens the new model's page. Returns its id.
	 */
	public static String uploadModelZip(Page page, String modelName, String fileName) {
		return CatalogSetupUtils.uploadCatalogZip(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelName, fileName);
	}

    public static String getModelID(Page page, String modelName) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		EditModelPageUtils.searchModelCatalog(page, modelName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelName);
		String modelId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		return modelId;
	}

	public static List<Map<String, String>> buildSections(String s1Name, String s1Fields, String s2Name,
			String s2Fields, String s3Name, String s3Fields) {
		List<Map<String, String>> sections = new ArrayList<>();
		addSection(sections, s1Name, s1Fields);
		addSection(sections, s2Name, s2Fields);
		addSection(sections, s3Name, s3Fields);
		return sections;
	}

	public static void verifyFormSections(Page page, List<Map<String, String>> sections) {
		for (Map<String, String> section : sections) {
			String[] fields = section.get("FIELDS").split(", ");
			for (String field : fields) {
				Assertions.assertTrue(AddModelFormUtils.fieldUnderSection(page, section.get("SECTION_NAME"), field),
						field + " is not visible under " + section.get("SECTION_NAME") + " section");
			}
		}
	}

	public static void verifyMandatoryFields(Page page, String mandatoryFields) {
		for (String field : mandatoryFields.split(", ")) {
			Assertions.assertTrue(AddModelFormUtils.isFieldMandatory(page, field), field + " is not a mandatory field");
		}
	}

	public static void fillModelCreationForm(Page page, String formFields, String timestamp) {
		for (String fieldAssignment : formFields.split(", ")) {
			if (!fieldAssignment.contains("=")) {
				continue;
			}
			String[] keyValue = fieldAssignment.split("=", 2);
			AddModelFormUtils.fillCatalogCreationForm(page, keyValue[0].trim(), keyValue[1].trim(), timestamp);
		}
	}

	/** Model token limits, kept as model metadata and shown on the Overview tab (no longer SMSS properties) */
	private static final Map<String, String> OVERVIEW_STAT_BY_FIELD = Map.of("CONTEXT_WINDOW", "Context window",
			"MAX_TOKENS", "Max output");

	/**
	 * Verifies the SMSS properties (SMSS tab must be open); CONTEXT_WINDOW and MAX_TOKENS are
	 * verified on the Overview tab afterwards
	 */
	public static void verifySmssFields(Page page, String smssFields) {
		Map<String, String> overviewStats = new LinkedHashMap<>();
		for (String fieldAssignment : smssFields.split(", ")) {
			if (!fieldAssignment.contains("=")) {
				continue;
			}
			String[] keyValue = fieldAssignment.split("=", 2);
			String fieldName = keyValue[0].trim();
			if ("NAME".equals(fieldName)) {
				fieldName = "ENGINE_DISPLAY_NAME"; // the SMSS keeps the catalog name here (it had a NAME line before)
			}
			String expectedValue = keyValue[1].trim();
			if (OVERVIEW_STAT_BY_FIELD.containsKey(fieldName)) {
				overviewStats.put(OVERVIEW_STAT_BY_FIELD.get(fieldName), expectedValue);
				continue;
			}
			String fullText = ModelSMSSPageUtils.getAllFieldsInSMSSProperties(page, fieldName);
			Assertions.assertNotNull(fullText, "No SMSS value found for field: " + fieldName);
			String normalizedText = fullText.replace("\u00A0", " ").trim().replaceAll("\\s+", " ");
			String actualValue = normalizedText;
			if (normalizedText.toUpperCase().startsWith(fieldName.toUpperCase())) {
				int firstSpaceIndex = normalizedText.indexOf(' ');
				actualValue = firstSpaceIndex >= 0 ? normalizedText.substring(firstSpaceIndex + 1).trim() : "";
			}
			if ("ENGINE_DISPLAY_NAME".equalsIgnoreCase(fieldName)) {
				actualValue = actualValue.replaceAll("\\d+$", "");
			}
			if ("INIT_MODEL_ENGINE".equalsIgnoreCase(fieldName)) {
				Assertions.assertTrue(actualValue.contains(expectedValue),
						"Field validation failed for '" + fieldName + "' ==> expected partial text: <" + expectedValue
								+ "> but was: <" + actualValue + ">");
			} else {
				Assertions.assertEquals(expectedValue, actualValue,
						"Field validation failed for '" + fieldName + "'");
			}
		}
		for (Map.Entry<String, String> stat : overviewStats.entrySet()) {
			Assertions.assertEquals(stat.getValue(), ModelPageUtils.getOverviewStatValue(page, stat.getKey()),
					"Overview validation failed for '" + stat.getKey() + "'");
		}
	}

	private static void addSection(List<Map<String, String>> sections, String sectionName, String fields) {
		if (sectionName != null && !sectionName.isBlank() && fields != null && !fields.isBlank()) {
			sections.add(Map.of("SECTION_NAME", sectionName, "FIELDS", fields));
		}
	}
}
