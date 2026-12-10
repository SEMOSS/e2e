package aicore.unit.settings.teampermissions;

import java.util.List;

import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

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
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.pages.model.EditModelPageUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.Steps;
import aicore.utils.settings.TeamPermissionsSettingsUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Converted from src/test/resources/Features/settings/TeamPermissions/TeamPermissions.feature
 * (feature tags: @LoginWithAdmin @DeleteTestCatalog @Regression @DeleteCreatedTestTeam),
 * TeamPermissionAddEngine.feature and TeamPermissionAddProject.feature.
 *
 * One test: the team is created once and every catalog type (and an app) is given to it in turn. This replaced the
 * six per-catalog tests of this class (database, model, vector, storage, function and guardrail, each creating its
 * own team) and the three role rows of TeamPermissionAddProjectTests (each creating a team and an app). The engine
 * roles (the former TeamPermissionAddEngineTests) are each added, checked and removed again on the catalog the
 * section created; the app roles likewise on one app.
 */
@Tag(TestTags.REGRESSION)
public class TeamPermissionsTests extends AbstractTeamPermissionsTest {

	private static final String TEAM_NAME = "Test Team";
	/** The engine roles a team can be given (TeamPermissionAddEngine.feature) */
	private static final String[] ENGINE_ROLES = { "Author", "Editor", "Read-Only" };
	/** The app roles a team can be given (TeamPermissionAddProject.feature) */
	private static final List<String> APP_ROLES = List.of("Author", "Editor", "Read-Only");
	private static final String APP_NAME = "Test for add project";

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
			// @DeleteCreatedTestApp
			deleteCreatedApp(page);
			// @DeleteTestCatalog
			deleteTestCatalogs(page);
			// @DeleteCreatedTestTeam
			deleteCreatedTeam(page);
		} finally {
			logout(page);
		}
	}

	/**
	 * One section per catalog type and one for apps, run in order; the first failure ends the test. Each section
	 * starts from the home page.
	 */
	@Test
	@DisplayName("Team permissions - add each engine role and app role to one team: Database, Model, Vector, Storage, "
			+ "Function and Guardrail catalogs are shown with the team's access in their Access Control, and an app "
			+ "can be added with each role")
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	void teamPermissionsForEveryCatalogTypeAndApp(@PWPage Page page) {
		Steps.run(section(page, "Database Catalog", () -> databaseCatalogTeamDisplayedAfterAddingEngine(page)),
				section(page, "Model Catalog", () -> modelCatalogTeamDisplayedAfterAddingEngine(page)),
				section(page, "Vector Catalog", () -> vectorCatalogTeamDisplayedAfterAddingEngine(page)),
				section(page, "Storage Catalog", () -> storageCatalogTeamDisplayedAfterAddingEngine(page)),
				section(page, "Function Catalog", () -> functionCatalogTeamDisplayedAfterAddingEngine(page)),
				section(page, "Guardrail Catalog", () -> guardrailCatalogTeamDisplayedAfterAddingEngine(page)),
				section(page, "App", () -> addProjectForDifferentUsersRole(page)));
	}

	/** A section starts from the home page and names itself in a failure */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			HomePageUtils.navigateToHomePage(page);
			body.execute();
		});
	}

	/** Database Catalog - Verify team is displayed in Catalog team section after adding engine to team */
	private void databaseCatalogTeamDisplayedAfterAddingEngine(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddFunctionPageUtils.deleteCatalog(page, "Database", "TestDatabase");
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Database/TestDatabase.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		copyCatalogId(page);
		verifySuccessToastMessage("Successfully Created Database");
		verifyCatalogTitle("TestDatabase");

		addAndRemoveEachEngineRole(page, "TestDatabase", "TestDatabase", "Database");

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

	/** Model Catalog - Verify team is displayed in Catalog team section after adding engine to team */
	private void modelCatalogTeamDisplayedAfterAddingEngine(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, "ModelTest" + timestamp);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		copyCatalogId(page);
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

	/** Vector Catalog - Verify team is displayed in Catalog team section after adding engine to team */
	private void vectorCatalogTeamDisplayedAfterAddingEngine(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		fillAndCreateOpenAIModel(page, "Catalog");
		copyCatalogId(page);
		addTagsToCatalog(page, "embeddings");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		fillAndCreateVector(page, "FAISS", "FAISS Vector", "Catalog", "Token", "510", "17");
		verifyVectorCreatedToastMessage("Successfully added vector database to catalog");
		copyCatalogId(page);
		VectorCatalogPageUtils.verifyVectorTitle(page, "FAISS Vector" + timestamp);

		addAndRemoveEachEngineRole(page, "FAISS Vector", "FAISS Vector", "Vector");

		addEngineToTeam(page, "FAISS Vector", "FAISS Vector", "Vector", "Editor");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, "FAISS Vector" + timestamp);
		VectorCatalogPageUtils.addedVectorCard(page, "FAISS Vector" + timestamp);
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Editor");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	/** Storage Catalog - Verify team is displayed in Catalog team section after adding engine to team */
	private void storageCatalogTeamDisplayedAfterAddingEngine(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		fillAndCreateAmazonS3Storage("Amazon S3 Storage");
		copyCatalogId(page);
		verifyStorageCreatedToastMessage("Successfully added new storage to catalog");

		addAndRemoveEachEngineRole(page, "Amazon S3 Storage", "Amazon S3 Storage", "Storage");

		addEngineToTeam(page, "Amazon S3 Storage", "Amazon S3 Storage", "Storage", "Author");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, "Amazon S3 Storage" + timestamp);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, "Amazon S3 Storage" + timestamp);
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Author");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	/** Function Catalog - Verify team is displayed in Catalog team section after adding engine to team */
	private void functionCatalogTeamDisplayedAfterAddingEngine(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.deleteCatalog(page, "Function", "WeatherFunctionTest");
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		copyCatalogId(page);
		verifySuccessToastMessage("Successfully Created Function Database");
		verifyCatalogTitle("WeatherFunctionTest");

		addAndRemoveEachEngineRole(page, "weatherFunctionTest", "WeatherFunctionTest", "Function");

		addEngineToTeam(page, "weatherFunctionTest", "WeatherFunctionTest", "Function", "Author");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.searchFunctionCatalog(page, "WeatherFunctionTest");
		AddFunctionPageUtils.selectFunctionFromSearchOptions(page, "WeatherFunctionTest");
		SettingsModelPageUtils.clickOnAccessControl(page);
		verifyTeamWithAccessOnAccessSettings(TEAM_NAME, "Author");
		verifyEngineAddedTimeMatchesCatalogTime(TEAM_NAME);
	}

	/** Guardrail Catalog - Verify team is displayed in Catalog team section after adding engine to team */
	private void guardrailCatalogTeamDisplayedAfterAddingEngine(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.clickOnAddGuardrailButton(page);
		AddModelFormUtils.selectModel(page, "Gliner");
		AddGuardrailFormUtils.enterCatalogName(page, "Gliner guardrail" + timestamp);
		AddGuardrailFormUtils.enterNerLabels(page, "label");
		AddGuardrailFormUtils.enterDefaultThreshold(page, "1");
		StoragePageUtils.clickOnButton(page, "Connect");
		copyCatalogId(page);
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
	 * Add Project for different Users role (the former TeamPermissionAddProjectTests rows): one app is created, then
	 * for each role it is added to the team, the toast and the listed access are checked, and (before the next role)
	 * the access is removed again. The roles are checked in order; the first failing role ends the test.
	 */
	private void addProjectForDifferentUsersRole(Page page) {
		// unique: cleanup deletes the app by name
		String appName = APP_NAME + " " + timestamp;
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, "Drag and Drop");
		HomePageUtils.enterAppNameToCreateApp(page, appName);
		CreateAppPopupUtils.enterAppDescription(page, "Created by automation script");
		CreateAppPopupUtils.enterTags(page, "Test1, Test2");
		CreateAppPopupUtils.clickOnCreateButton(page);
		String fetchedAppName = CreateAppPopupUtils.userFetchAppName(page);
		Assertions.assertFalse(fetchedAppName.isEmpty(), "Fetched App Name is Empty");
		// the app editor's url holds the new app's id (#/app/{id}/...); other apps may have the same name
		String appId = page.url().replaceAll(".*#/app/([^/?]+).*", "$1");

		openTeam(page);
		String lastRole = APP_ROLES.get(APP_ROLES.size() - 1);
		Steps.forEachCase(APP_ROLES, role -> role, role -> {
			TeamPermissionsSettingsUtils.userClickOnAddEngineButton(page, "Add Apps");
			TeamPermissionsSettingsUtils.userSelectAppFromList(page, appName, appId, "Select App");
			TeamPermissionsSettingsUtils.userSelectEngineAccessRole(page, role);
			TeamPermissionsSettingsUtils.clickOnAddSelectedResourcesButton(page);
			TeamPermissionsSettingsUtils.validateToastMessage(page, accessAddedToast(TEAM_NAME, role, "project"));
			boolean isAppPresent = TeamPermissionsSettingsUtils.userSeeAddedAppInTheList(page, appName, role);
			Assertions.assertTrue(isAppPresent, "App with the specified access is not present in the list.");
			// the next role starts without access to the app
			if (!role.equals(lastRole)) {
				TeamPermissionsSettingsUtils.deleteAddedRole(page, appName, role);
			}
		});
	}

	/**
	 * Steps from "User opens Main Menu" up to "User see the added {string} in the
	 * engine list with access as {string}". The feature uses a different spelling for
	 * the selected engine and the verified engine in the Function scenario, so both
	 * names are passed through.
	 */
	private void addEngineToTeam(Page page, String engineToSelect, String engineToVerify, String catalogType,
			String role) {
		openTeam(page);
		addEngineOnOpenTeam(page, engineToSelect, engineToVerify, catalogType, role);
	}

	/** Opens Team Permissions (admin mode) and the test's team */
	private void openTeam(Page page) {
		openSettingsCardInAdminMode(page, "Team Permissions");
		verifyTeamNameInList(TEAM_NAME);
		clickOnTeamNameInList(TEAM_NAME);
	}

	/** On the open team's page: adds the engine with the role and checks the toast and the listed access */
	private void addEngineOnOpenTeam(Page page, String engineToSelect, String engineToVerify, String catalogType,
			String role) {
		TeamPermissionsSettingsUtils.userClickOnAddEngineButton(page, "Add Engine");
		selectEngineInAddEngineForm(engineToSelect, "Select Engine", catalogType);
		TeamPermissionsSettingsUtils.userSelectEngineAccessRole(page, role);
		TeamPermissionsSettingsUtils.clickOnAddSelectedResourcesButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, accessAddedToast(TEAM_NAME, role, "engine"));
		verifyEngineInList(engineToVerify, role);
	}

	/**
	 * TeamPermissionAddEngine.feature on the catalog the test already created: opens the team, then for each engine
	 * role adds the engine with that role, checks the toast and the listed access, and removes the access again. The
	 * roles are checked in order; the first failing role ends the test.
	 */
	private void addAndRemoveEachEngineRole(Page page, String engineToSelect, String engineToVerify, String catalogType) {
		openTeam(page);
		Steps.forEachCase(List.of(ENGINE_ROLES), role -> role, role -> {
			addEngineOnOpenTeam(page, engineToSelect, engineToVerify, catalogType, role);
			deleteAddedRole(engineToVerify, role);
		});
	}
}
