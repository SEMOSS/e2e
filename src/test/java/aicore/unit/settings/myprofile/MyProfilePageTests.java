package aicore.unit.settings.myprofile;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Paths;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.utils.AICoreAllureLabels;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.settings.MyProfilePageUtils;
import aicore.utils.settings.PersonalAccessTokenUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;

@Epic(AICoreAllureLabels.SETTINGS_EPIC)
@Feature(AICoreAllureLabels.MY_PROFILE_FEATURE)
public class MyProfilePageTests extends AbstractPlaywrightTestBase {

	/** The model the test created for the default model dropdowns, deleted in teardown */
	private String modelCatalogName = null;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		openMyProfile(page);
		AICorePageUtils.saveScreenshotAtStep(page, "Capture screenshot of My Profile page",
				Paths.get("PlatformNavigation", "Settings", "MyProfile"), "MyProfilePage");
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		try {
			if (modelCatalogName != null) {
				CommonUtils.deleteCatalogForCleanup(page, modelCatalogName);
			}
		} finally {
			modelCatalogName = null;
			logout(page);
		}
	}

	/**
	 * The My Profile page after one login (replaces testSectionLoad, testSelectModelInDropdown and
	 * PersonalAccessTokenTests#testGenerateKey). One section per former test, in order; the first failure ends the
	 * test.
	 */
	@Test
	@DisplayName("My Profile: sections load, generate a personal access key, select default AI model for your requests")
	@Description("Checks the My Profile sections. Creates a personal access key, validates the examples and then "
			+ "deletes the access key. Selects a new model as the default text and code generation model.")
	void testMyProfilePage(@PWPage Page page) {
		Steps.run(Steps.step("My Profile sections", () -> {
			for (String sectionName : List.of("Edit profile information", "Javascript SDK", "Python SDK",
					"Personal Access Tokens")) {
				assertTrue(MyProfilePageUtils.isSectionVisible(page, sectionName),
						"Expected section not found: " + sectionName);
			}
		}), Steps.step("Generate a personal access key", () -> generatePersonalAccessKey(page)),
				Steps.step("Select default AI model", () -> {
					HomePageUtils.navigateToHomePage(page);
					selectModelInDropdowns(page);
				}));
	}

	private void openMyProfile(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		MyProfilePageUtils.clickOnMyProfileCard(page);
	}

	/** The former PersonalAccessTokenTests#testGenerateKey: creates a key, validates the examples, deletes the key */
	private void generatePersonalAccessKey(Page page) {
		// create key
		String timestamp = CommonUtils.getTimeStampName();
		String keyName = "New Key" + timestamp;
		String description = "New desc" + timestamp;

		PersonalAccessTokenUtils.clickNewKeyButton(page);
		AICorePageUtils.saveScreenshotAtStep(page, "Capture screenshot of generating a personal access token",
				Paths.get("PlatformNavigation", "Settings", "MyProfile"), "CreateAccessToken");
		PersonalAccessTokenUtils.enterKeyName(page, keyName);
		PersonalAccessTokenUtils.enterDescription(page, description);
		PersonalAccessTokenUtils.clickGenerateButton(page);

		// Extract key info
		String accessKey = PersonalAccessTokenUtils.copyAccessKey(page);
		String secretKey = PersonalAccessTokenUtils.copySecretKey(page);

		String jsContent = PersonalAccessTokenUtils.getJavasScriptExample(page);
		int actualAccessCount = CommonUtils.countIdOccurances(jsContent, accessKey);
		int actualSecretCount = CommonUtils.countIdOccurances(jsContent, secretKey);
		Assertions.assertEquals(1, actualAccessCount, "Access Key mismatch in JS");
		Assertions.assertEquals(1, actualSecretCount, "Secret Key mismatch in JS");

		String pyConent = PersonalAccessTokenUtils.getPyExample(page);
		actualAccessCount = CommonUtils.countIdOccurances(pyConent, accessKey);
		actualSecretCount = CommonUtils.countIdOccurances(pyConent, secretKey);
		Assertions.assertEquals(1, actualAccessCount, "Access Key mismatch in PY");
		Assertions.assertEquals(1, actualSecretCount, "Secret Key mismatch in PY");

		PersonalAccessTokenUtils.clickOnCloseBtn(page);

		// see personal access tokens on table in page
		String actualKeyName = PersonalAccessTokenUtils.validateGeneratedKey(page, keyName);
		Assertions.assertEquals(actualKeyName, keyName);

		String actualDescription = PersonalAccessTokenUtils.validateDescriptionName(page, description);
		Assertions.assertEquals(actualDescription, description);

		PersonalAccessTokenUtils.clickOnDeleteIcon(page, keyName);
		// TODO validate delete toast message
	}

	private void createModelCatalog(Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		modelCatalogName = "ProfileModel" + timestamp;
		String modelType = "OpenAI";
		String modelName = "GPT-4.1";
		String openAIKey = "Test@1234";
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, modelType);
		AddModelFormUtils.selectModel(page, modelName);
		AddModelFormUtils.enterCatalogName(page, modelCatalogName);
		AddModelFormUtils.enterOpenAIKey(page, openAIKey);
		AddModelFormUtils.clickOnCreateModelButton(page);
	}

	/** The former testSelectModelInDropdown: "Select default AI model for your requests" */
	private void selectModelInDropdowns(Page page) {
		// Create model catalog
		createModelCatalog(page);
		// Perform validation on my profile card
		openMyProfile(page);
		MyProfilePageUtils.selectModelFromTextGenerationModelDropdown(page, modelCatalogName);
		String actualToastMessage = MyProfilePageUtils.getToastMessage(page);
		String expectedMessage = "Default text generation model saved";
		Assertions.assertEquals(actualToastMessage, expectedMessage,
				"Toast message mismatch after selecting text generation model from dropdown");
		MyProfilePageUtils.selectModelFromCodeGenerationModelDropdown(page, modelCatalogName);
		String actualCodeGenToastMessage = MyProfilePageUtils.getToastMessage(page);
		String expectedCodeGenMessage = "Default code generation model saved";
		Assertions.assertEquals(actualCodeGenToastMessage, expectedCodeGenMessage,
				"Toast message mismatch after selecting code generation model from dropdown");
	}
}
