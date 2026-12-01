package aicore.unit.settings.teampermissions;

import aicore.utils.TestTags;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.pages.database.AddDatabaseFormUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.settings.TeamPermissionsSettingsUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Converted from src/test/resources/Features/settings/TeamPermissions/TeamPermissionAddEngine.feature
 *
 * Login: the Cucumber hook uses the first source tag of the first scenario, which is
 * the feature-level '@DeleteCreatedTestTeam' tag, so the feature actually ran as the
 * native user (the scenario-level @LoginWithAdmin tags were never used for login).
 */
@Tag(TestTags.REGRESSION)
public class TeamPermissionAddEngineTests extends AbstractTeamPermissionsTest {

	private static final String TEAM_NAME = "Test Team";

	@BeforeEach
	void setup(@PWPage Page page) {
		initPages(page);
		loginNativeAdmin(page);

		// Background: Team Permissions - Add team
		addCustomTeam(page, TEAM_NAME, "Test Description");
		fetchTeamName();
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

	@ParameterizedTest(name = "Add Engine for Database Users role: {0}")
	@DisplayName("Add Engine for Database Users role")
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@ValueSource(strings = { "Author", "Editor", "Read-Only" })
	void addEngineForDatabaseUsersRole(String role, @PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenDatabase(page);
		AddFunctionPageUtils.deleteCatalog(page, "Database", "TestDatabase");
		AddDatabaseFormUtils.clickAddDatabaseButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Database/TestDatabase.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifyCatalogTitle("TestDatabase");

		addEngineToTeamAndVerify(page, "TestDatabase", "Database", role);
	}

	@ParameterizedTest(name = "Add Engine for Function Users role: {0}")
	@DisplayName("Add Engine for Function Users role")
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	@ValueSource(strings = { "Author", "Editor", "Read-Only" })
	void addEngineForFunctionUsersRole(String role, @PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.deleteCatalog(page, "Function", "weatherFunctionTest");
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);

		addEngineToTeamAndVerify(page, "WeatherFunctionTest", "Function", role);
	}

	@ParameterizedTest(name = "Add Engine for Storage Users role: {0}")
	@DisplayName("Add Engine for Storage Users role")
	@ValueSource(strings = { "Author", "Editor", "Read-Only" })
	void addEngineForStorageUsersRole(String role, @PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		fillAndCreateAmazonS3Storage("Amazon S3 Storage");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifyStorageCreatedToastMessage("Successfully added new storage to catalog");

		addEngineToTeamAndVerify(page, "Amazon S3 Storage", "Storage", role);
	}

	@ParameterizedTest(name = "Add Engine for Vector Users role: {0}")
	@DisplayName("Add Engine for Vector Users role")
	@ValueSource(strings = { "Author", "Editor", "Read-Only" })
	void addEngineForVectorUsersRole(String role, @PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		fillAndCreateOpenAIModel(page, "Catalog");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		addTagsToCatalog(page, "embeddings");
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenVector(page);
		fillAndCreateVector(page, "FAISS", "FAISS Vector DB01", "Catalog", "Token", "510", "17");
		verifyVectorCreatedToastMessage("Successfully added vector database to catalog");
		VectorCatalogPageUtils.verifyVectorTitle(page, "FAISS Vector DB01" + timestamp);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);

		addEngineToTeamAndVerify(page, "FAISS Vector DB01", "Vector", role);
	}

	/**
	 * Common tail of every scenario: open Team Permissions, open the team, add the
	 * engine with the given role, verify it and delete the added role.
	 */
	private void addEngineToTeamAndVerify(Page page, String catalogName, String catalogType, String role) {
		openSettingsCardInAdminMode(page, "Team Permissions");
		verifyTeamNameInList(TEAM_NAME);
		clickOnTeamNameInList(TEAM_NAME);
		TeamPermissionsSettingsUtils.userClickOnAddEngineButton(page, "Add Engine");
		selectEngineInAddEngineForm(catalogName, "Select Engine", catalogType);
		TeamPermissionsSettingsUtils.userSelectEngineAccessRole(page, role);
		TeamPermissionsSettingsUtils.clickOnAddSelectedResourcesButton(page);
		TeamPermissionsSettingsUtils.validateToastMessage(page, accessAddedToast(TEAM_NAME, role, "engine"));
		verifyEngineInList(catalogName, role);
		deleteAddedRole(catalogName, role);
	}
}
