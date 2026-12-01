package aicore.unit.settings.teampermissions;

import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.guardrail.AddGuardrailFormUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.pages.database.AddDatabaseFormUtils;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.settings.TeamPermissionsSettingsUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Converted from src/test/resources/Features/settings/TeamPermissions/TeamPermissions.feature
 * (feature tags: @LoginWithAdmin @DeleteTestCatalog @Regression @DeleteCreatedTestTeam)
 */
@Tag(TestTags.REGRESSION)
public class TeamPermissionsTests extends AbstractTeamPermissionsTest {

	private static final String TEAM_NAME = "Test Team";

	@BeforeEach
	void setup(@PWPage Page page) {
		initPages(page);
		loginAdmin(page);

		// Background: Team Permissions - Add team
		addCustomTeam(page, TEAM_NAME, "Test Description");
		fetchTeamName();
		openSettingsCardInAdminMode(page, "Team Permissions");
		verifyTeamNameInList(TEAM_NAME);
		verifyTeamDescriptionInList("Test Description");
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		try {
			HomePageUtils.navigateToHomePage(page);
			// @DeleteTestCatalog
			deleteTestCatalogs(page);
			// @DeleteCreatedTestTeam
			deleteCreatedTeam(page);
		} finally {
			logout(page);
		}
	}

	@Test
	@DisplayName("Database Catalog - Verify team is displayed in Catalog team section after adding engine to team")
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	void databaseCatalogTeamDisplayedAfterAddingEngine(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddFunctionPageUtils.deleteCatalog(page, "Database", "TestDatabase");
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Database/TestDatabase.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifySuccessToastMessage("Successfully Created Database");
		verifyCatalogTitle("TestDatabase");

		addEngineToTeam(page, "TestDatabase", "TestDatabase", "Database", "Editor");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddDatabasePageUtils.searchDatabaseCatalog(page, "TestDatabase");
		String databaseNameInCatalog = AddDatabasePageUtils.verifyDatabaseNameInCatalog(page, "TestDatabase");
		Assertions.assertTrue(databaseNameInCatalog.contains("TestDatabase"),
				"Database name is not visible in the database catalog");
		AddDatabasePageUtils.clickOnDatabaseNameInCatalog(page, "TestDatabase");
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Editor");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	@Test
	@DisplayName("Model Catalog - Verify team is displayed in Catalog team section after adding engine to team")
	void modelCatalogTeamDisplayedAfterAddingEngine(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, "ModelTest" + timestamp);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifyModelTitle("ModelTest");

		addEngineToTeam(page, "ModelTest", "ModelTest", "Model", "Editor");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		// AddModelSteps appends the timestamp unless the name contains "Perplexity"
		EditModelPageUtils.searchModelCatalog(page, "ModelTest" + timestamp);
		EditModelPageUtils.selectModelFromSearchOptions(page, "ModelTest" + timestamp);
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Editor");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	@Test
	@DisplayName("Vector Catalog - Verify team is displayed in Catalog team section after adding engine to team")
	void vectorCatalogTeamDisplayedAfterAddingEngine(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		fillAndCreateOpenAIModel(page, "Catalog");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		addTagsToCatalog(page, "embeddings");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		fillAndCreateVector(page, "FAISS", "FAISS Vector", "Catalog", "Token", "510", "17");
		verifyVectorCreatedToastMessage("Successfully added vector database to catalog");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		VectorCatalogPageUtils.verifyVectorTitle(page, "FAISS Vector" + timestamp);

		addEngineToTeam(page, "FAISS Vector", "FAISS Vector", "Vector", "Editor");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, "FAISS Vector" + timestamp);
		VectorCatalogPageUtils.addedVectorCard(page, "FAISS Vector" + timestamp);
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Editor");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	@Test
	@DisplayName("Storage Catalog - Verify team is displayed in Catalog team section after adding engine to team")
	void storageCatalogTeamDisplayedAfterAddingEngine(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		fillAndCreateAmazonS3Storage("Amazon S3 Storage");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifyStorageCreatedToastMessage("Successfully added new storage to catalog");

		addEngineToTeam(page, "Amazon S3 Storage", "Amazon S3 Storage", "Storage", "Author");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, "Amazon S3 Storage" + timestamp);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, "Amazon S3 Storage" + timestamp);
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Author");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	@Test
	@DisplayName("Function Catalog - Verify team is displayed in Catalog team section after adding engine to team")
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	void functionCatalogTeamDisplayedAfterAddingEngine(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.deleteCatalog(page, "Function", "WeatherFunctionTest");
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifySuccessToastMessage("Successfully Created Function Database");
		verifyCatalogTitle("WeatherFunctionTest");

		addEngineToTeam(page, "weatherFunctionTest", "WeatherFunctionTest", "Function", "Author");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.searchFunctionCatalog(page, "WeatherFunctionTest");
		AddFunctionPageUtils.selectFunctionFromSearchOptions(page, "WeatherFunctionTest");
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Author");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	@Test
	@DisplayName("Guardrail Catalog - Verify team is displayed in Catalog team section after adding engine to team")
	void guardrailCatalogTeamDisplayedAfterAddingEngine(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.clickOnAddGuardrailButton(page);
		AddModelFormUtils.selectModel(page, "Gliner");
		AddGuardrailFormUtils.enterCatalogName(page, "Gliner guardrail" + timestamp);
		AddGuardrailFormUtils.enterNerLabels(page, "label");
		AddGuardrailFormUtils.enterDefaultThreshold(page, "1");
		StoragePageUtils.clickOnButton(page, "Connect");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifyToastMessage("Successfully added new guardrail to catalog");

		addEngineToTeam(page, "Gliner guardrail", "Gliner guardrail", "Guardrail", "Author");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.searchGuardrailCatalog(page, "Gliner guardrail" + timestamp);
		GuardrailPageUtils.selectTheGuardrailCatalog(page, "Gliner guardrail" + timestamp);
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Author");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	/**
	 * Steps from "User opens Main Menu" up to "User see the added {string} in the
	 * engine list with access as {string}". The feature uses a different spelling for
	 * the selected engine and the verified engine in the Function scenario, so both
	 * names are passed through.
	 */
	private void addEngineToTeam(Page page, String engineToSelect, String engineToVerify, String catalogType,
			String role) {
		openSettingsCardInAdminMode(page, "Team Permissions");
		verifyTeamNameInList(TEAM_NAME);
		clickOnTeamNameInList(TEAM_NAME);
		TeamPermissionsSettingsUtils.userClickOnAddEngineButton(page, "Add Engine");
		selectEngineInAddEngineForm(engineToSelect, "Select Engine", catalogType);
		TeamPermissionsSettingsUtils.userSelectEngineAccessRole(page, role);
		TeamPermissionsSettingsUtils.clickOnAddSelectedResourcesButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, accessAddedToast(TEAM_NAME, role, "engine"));
		verifyEngineInList(engineToVerify, role);
	}
}
