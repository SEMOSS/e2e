package aicore.unit.settings.teampermissions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;

import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.vector.AddVectorFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CommonUtils;
import aicore.utils.LastCreatedUser;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.pages.storage.AddStorageFormUtils;
import aicore.utils.CatalogPageUtils;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.settings.SettingsPageUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.settings.TeamPermissionsSettingsUtils;
import aicore.utils.UserManagementPageUtils;
import aicore.pages.vector.VectorCatalogPageUtils;

/**
 * Shared helpers for the tests converted from
 * src/test/resources/Features/settings/TeamPermissions/*.feature. Each helper is a
 * 1:1 translation of the Cucumber step definition it is named after (see
 * MemberSettingSteps, UserManagementSteps, TeamPermissionsSettingSteps,
 * AddModelSteps, AddVectorDatabaseSteps, AddStorageSteps, AddDatabaseSteps,
 * AddFunctionSteps, CatalogAccessStep, CatalogCreationFromZipSteps and the
 * cleanup hooks in SetupHooks).
 */
abstract class AbstractTeamPermissionsTest extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(AbstractTeamPermissionsTest.class);

	protected String timestamp;
	/** Ids of the members created by the test (with the timestamp appended), deleted again at the end */
	protected final List<String> createdUserIds = new ArrayList<>();
	/** The page the tests run on (set in initPages) */
	protected Page page;
	/**
	 * Every catalog the test created, as {type, id} in creation order: the resource tracker keeps one id per type, so
	 * a test creating two catalogs of one type (e.g. two models) records them here as well
	 */
	protected final List<String[]> createdCatalogs = new ArrayList<>();

	/**
	 * Creates the page objects with a fresh timestamp (the Cucumber steps share one
	 * timestamp per feature; here every test gets its own) and resets the
	 * thread-local resource tracker used by the cleanup hooks.
	 */
	protected void initPages(Page page) {
		TestResourceTrackerHelper tracker = TestResourceTrackerHelper.getInstance();
		tracker.clearCatalogResources();
		tracker.setAppName(null);
		tracker.setTeamName(null);

		timestamp = CommonUtils.getTimeStampName();
		createdUserIds.clear();
		createdCatalogs.clear();
		this.page = page;
	}

	// ---------------------------------------------------------------- settings

	/** "User enable admin mode" / "User enables admin mode" */
	protected void enableAdminMode() {
		if (SettingsPageUtils.checkAdminButton(page)) {
			SettingsPageUtils.clickOnAdminButton(page);
		} else {
			logger.info("Admin button is not visible");
		}
	}

	/** "User clicks on {string} Card" */
	protected void clickOnCard(String cardName) {
		SettingsPageUtils.checkCardVisible(page, cardName);
		SettingsPageUtils.clickOnCard(page, cardName);
	}

	/** Opens main menu, settings, enables admin mode and clicks the given card. */
	protected void openSettingsCardInAdminMode(Page page, String cardName) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		enableAdminMode();
		clickOnCard(cardName);
	}

	// ---------------------------------------------------------------- teams

	/**
	 * Background "Team Permissions - Add team": opens Team Permissions in admin mode
	 * and adds a custom team. Name and description get " " + timestamp appended, as
	 * in TeamPermissionsSettingSteps.
	 */
	protected void addCustomTeam(Page page, String teamName, String description) {
		openSettingsCardInAdminMode(page, "Team Permissions");
		TeamPermissionsSettingsUtils.clickOnNewTeamButton(page);
		TeamPermissionsSettingsUtils.selectTypeFromDropdown(page, "Custom");
		TeamPermissionsSettingsUtils.fillTeamName(page, teamName + " " + timestamp);
		TeamPermissionsSettingsUtils.enterDescription(page, description + " " + timestamp);
		// creating the team opens its page
		TeamPermissionsSettingsUtils.clickOnCreateTeamButton(page);
	}

	/**
	 * "User fetch the team name" (stores the team for the @DeleteCreatedTestTeam cleanup); the team's page
	 * must be open
	 */
	protected void fetchTeamName() {
		String fetchName = TeamPermissionsSettingsUtils.fetchTeamName(page);
		Assertions.assertFalse(fetchName.isEmpty(), "Fetched Team Name is Empty");
	}

	/**
	 * Toast shown after giving the team access, e.g. "Test Team 123 now has Editor access to 1 engine"
	 *
	 * @param resource "engine" or "project"
	 */
	protected String accessAddedToast(String teamName, String role, String resource) {
		return teamName + " " + timestamp + " now has " + role + " access to 1 " + resource;
	}

	/** "User can see team name as {string} in the list" */
	protected void verifyTeamNameInList(String name) {
		String expectedName = name + " " + timestamp;
		String actualName = TeamPermissionsSettingsUtils.verifyName(page, expectedName);
		Assertions.assertEquals(expectedName, actualName);
	}

	/** "User can see description as {string} in the list" */
	protected void verifyTeamDescriptionInList(String description) {
		String expectedDesc = description + " " + timestamp;
		String actualDescription = TeamPermissionsSettingsUtils.validateDescription(page, expectedDesc);
		Assertions.assertEquals(expectedDesc, actualDescription);
	}

	/** "User clicks on the team name {string} in the list" */
	protected void clickOnTeamNameInList(String teamName) {
		TeamPermissionsSettingsUtils.userClickOnCreatedTeamName(page, teamName, timestamp);
	}

	/** "User select the {string} in the {string} field of Add Engine form the {string}" */
	protected void selectEngineInAddEngineForm(String catalogName, String selectCatalog, String catalogType) {
		TeamPermissionsSettingsUtils.userSelectEngineFromList(page, catalogName, timestamp, selectCatalog, catalogType);
	}

	/** "User see the added {string} in the engine list with access as {string}" */
	protected void verifyEngineInList(String catalogName, String role) {
		boolean isEnginePresent = TeamPermissionsSettingsUtils.userSeeAddedEngineInTheList(page, catalogName + timestamp, role);
		if (!isEnginePresent) {
			isEnginePresent = TeamPermissionsSettingsUtils.userSeeAddedEngineInTheList(page, catalogName, role);
		}
		Assertions.assertTrue(isEnginePresent, "Engine with the specified role is not present in the list.");
	}

	/** "User deletes the {string} added role as {string}" */
	protected void deleteAddedRole(String catalogName, String role) {
		String nameWithTimestamp = catalogName + timestamp;
		if (TeamPermissionsSettingsUtils.userSeeAddedEngineInTheList(page, nameWithTimestamp, role)) {
			TeamPermissionsSettingsUtils.deleteAddedRole(page, nameWithTimestamp, role);
		} else {
			TeamPermissionsSettingsUtils.deleteAddedRole(page, catalogName, role);
		}
	}

	/** "User sees the team {string} with {string} in Team section on the the Access Settings page" */
	protected void verifyTeamWithAccessOnAccessSettings(String teamName, String access) {
		boolean isTeamPresent = TeamPermissionsSettingsUtils.checkTeamWithAccess(page, teamName + " " + timestamp, access);
		Assertions.assertTrue(isTeamPresent, "Team with the specified access is not present in the list.");
	}

	/** "User verifies the engine added time matches catalog time for {string}" */
	protected void verifyEngineAddedTimeMatchesCatalogTime(String teamName) {
		boolean isValid = TeamPermissionsSettingsUtils.isEngineAndCatalogTimeMatching(page, teamName + " " + timestamp);
		Assertions.assertTrue(isValid, "Engine added time and catalog time are not matching within acceptable range");
	}

	// ---------------------------------------------------------------- members

	/**
	 * "User adds {int} members with name {string}, userId {string}, password {string},
	 * and email domain {string} and can see toast message as {string} for all added
	 * members". The toast is not validated by the step definition. The timestamp is appended to the
	 * user ids and names so the test only creates (and later deletes) its own users.
	 */
	protected void addMembersWithDetails(int userCount, String baseName, String baseUserId, String password,
			String emailDomain, String toastMessage) throws InterruptedException {
		for (int i = 1; i <= userCount; i++) {
			String name = baseName + timestamp + "_" + i;
			String userId = baseUserId + timestamp + "_" + i;
			String email = userId + "@" + emailDomain;
			UserManagementPageUtils.clickAddUserButton(page);
			UserManagementPageUtils.clickTypeDropdown(page);
			UserManagementPageUtils.clickNativeDropdownValue(page);
			UserManagementPageUtils.fillUserId(page, userId);
			UserManagementPageUtils.fillName(page, name);
			UserManagementPageUtils.fillEmail(page, email);
			if (i <= 9) {
				UserManagementPageUtils.fillPhoneNumber(page, "100000000" + i);
			} else if (i <= 99) {
				UserManagementPageUtils.fillPhoneNumber(page, "10000000" + i);
			} else {
				UserManagementPageUtils.fillPhoneNumber(page, "1000000" + i);
			}
			UserManagementPageUtils.fillPassword(page, password);
			// clickSaveButton waits for the dialog's Save button to be enabled
			UserManagementPageUtils.clickSaveButton(page);
			createdUserIds.add(userId);
			LastCreatedUser.setUserId(userId);
			LastCreatedUser.setPassword(password);
			LastCreatedUser.setName(name);
			LastCreatedUser.setEmail(email);
		}
	}

	/**
	 * Trailing member clean-up steps used by several scenarios: open settings, enable admin mode, Member
	 * Settings card, search the created users and delete them (the list has no bulk "Delete Selected" any
	 * more, so each member is deleted with its own trash button).
	 */
	protected void deleteCreatedMembersFromMemberSettings(Page page) {
		openSettingsCardInAdminMode(page, "Member Settings");
		for (String userId : createdUserIds) {
			UserManagementPageUtils.checkSearchButton(page);
			UserManagementPageUtils.searchUser(page, userId);
			Assertions.assertEquals(1, UserManagementPageUtils.getListedMemberDeleteButtons(page).count(),
					"Created member is not listed: " + userId);
			UserManagementPageUtils.deleteFirstListedMember(page);
		}
		createdUserIds.clear();
	}

	// ---------------------------------------------------------------- catalogs

	/** "User uploads the file {string}" */
	protected void uploadFile(Page page, String fileName) {
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		if (fileName.contains("/")) {
			String[] actualFileName = fileName.split("/");
			Assertions.assertEquals(actualFileName[actualFileName.length - 1], uploadedFileName,
					"file is not uploaded successfully");
		} else {
			Assertions.assertEquals(fileName, uploadedFileName, "file is not uploaded successfully");
		}
	}

	/** "User can see the Catalog title as {string}" */
	protected void verifyCatalogTitle(String name) {
		boolean isTitleVisible = AddDatabasePageUtils.verifyDatabaseTitle(page, name);
		Assertions.assertTrue(isTitleVisible, "Database title is not visible");
	}

	/** "User sees success toast message {string}" */
	protected void verifySuccessToastMessage(String toastMessage) {
		String actualMessage = AddFunctionPageUtils.verifySuccessToastMessage(page, toastMessage);
		Assertions.assertEquals(toastMessage, actualMessage, "Toaster is not matching with expected");
		AddFunctionPageUtils.closeToastMessage(page);
	}

	/** "User can see a toast message as {string}" */
	protected void verifyToastMessage(String toastMessage) {
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, toastMessage);
		Assertions.assertEquals(actualMessage, toastMessage, "Model creation failed");
	}

	/** "User can see create storage success toast message as {string}" */
	protected void verifyStorageCreatedToastMessage(String expectedMessage) {
		String actualMessage = StoragePageUtils.verifyStorageCreatedToastMessage(page, expectedMessage);
		Assertions.assertEquals(actualMessage, expectedMessage, "Storage creation is failed");
	}

	/** "User can see vector database created success toast message as {string}" */
	protected void verifyVectorCreatedToastMessage(String expectedToastMessage) {
		boolean toasterMessage = VectorCatalogPageUtils.verifyToastMessage(page, expectedToastMessage);
		Assertions.assertTrue(toasterMessage,
				"Toaster Message is not visible or not matching expected message: " + expectedToastMessage);
	}

	/** "User can see the Model title as {string}" */
	protected void verifyModelTitle(String modelTitle) {
		String actualModelTitle = ModelPageUtils.verifyModelTitle(page, modelTitle + timestamp);
		String expectedModelTitle = ModelPageUtils.getExpectedCatalogTitle(modelTitle + timestamp);
		Assertions.assertEquals(actualModelTitle, expectedModelTitle);
	}

	/**
	 * Steps: "User clicks on Add Model", "User selects 'OpenAI' type", "User selects
	 * 'GPT-4.1'", "User enters Catalog Name as {string}", "User enters Open AI Key as
	 * 'Test@1234'", "User clicks on Create Model button". The catalog name gets the
	 * timestamp appended.
	 */
	protected void fillAndCreateOpenAIModel(Page page, String catalogName) {
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, catalogName + timestamp);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
	}

	/** "User clicks on Edit button", "User add Tags {string} and presses Enter", "User clicks on Submit button" */
	protected void addTagsToCatalog(Page page, String tags) {
		EditMetadataPageUtils.clickEditIcon(page);
		for (String tag : tags.split(", ")) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		EditMetadataPageUtils.clickOnSubmit(page);
	}

	/**
	 * Vector form steps: "User clicks on Add Vector button" through "User clicks on
	 * Create Vector button". The embedder model name is resolved as in
	 * AddVectorDatabaseSteps (timestamp appended unless it is a well-known model).
	 */
	protected void fillAndCreateVector(Page page, String connection, String catalogName, String modelName,
			String chunkingStrategy, String contentLength, String contentOverlap) {
		CatalogPageUtils.clickAddCatalogButton(page, "Vector");
		AddVectorFormUtils.selectConnections(page, connection);
		AddVectorFormUtils.enterVectorCatalogName(page, catalogName + timestamp);
		switch (modelName) {
		case "TextEmbeddings BAAI-Large-En-V1.5":
		case "Llama3-70B-Instruct":
		case "Model":
			AddVectorFormUtils.selectModelfromEmbedderDropdown(page, modelName);
			break;
		default:
			AddVectorFormUtils.selectModelfromEmbedderDropdown(page, modelName + timestamp);
		}
		AddVectorFormUtils.selectStrategyfromChunkingStrategyDropdown(page, chunkingStrategy);
		AddVectorFormUtils.enterContentLength(page, contentLength);
		AddVectorFormUtils.enterContentOverlap(page, contentOverlap);
		AddVectorFormUtils.clickOnCreateVectorButton(page);
	}

	/**
	 * Amazon S3 storage form steps: "User clicks on Add Storage button" through "User
	 * clicks on Connect button to create storage". The catalog name gets the timestamp
	 * appended as in AddStorageSteps.
	 */
	protected void fillAndCreateAmazonS3Storage(String catalogName) {
		StoragePageUtils.clickOnAddStorageButton(page);
		AddStorageFormUtils.selectStorage(page, "Amazon S3");
		AddStorageFormUtils.enterCatalogName(page, catalogName + timestamp);
		AddStorageFormUtils.enterRegionName(page, "India");
		AddStorageFormUtils.enterBucket(page, "BucketTest");
		AddStorageFormUtils.enterAccessKey(page, "Test123");
		AddStorageFormUtils.enterSecretKey(page, "Test123");
		StoragePageUtils.clickOnConnectButton(page);
	}

	// ---------------------------------------------------------------- cleanup hooks

	/**
	 * Reads the open catalog's id (CatalogAccessPageUtility.getCatalogAndCopyId, which also tracks it by type) and
	 * records it in createdCatalogs, so it is deleted even when a later catalog of the same type replaces it in the
	 * tracker
	 */
	protected String copyCatalogId(Page page) {
		String id = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		String type = TestResourceTrackerHelper.getInstance().getCatalogType().entrySet().stream()
				.filter(e -> id.equals(e.getValue())).map(Map.Entry::getKey).findFirst().orElse("");
		createdCatalogs.add(new String[] { type, id });
		return id;
	}

	/**
	 * Deletes the catalogs recorded by copyCatalogId (newest first, so a vector goes before its embedder model), then
	 * whatever else the tracker holds
	 */
	protected void deleteTestCatalogs(Page page) {
		List<String> deletedIds = new ArrayList<>();
		for (int i = createdCatalogs.size() - 1; i >= 0; i--) {
			String type = createdCatalogs.get(i)[0];
			String id = createdCatalogs.get(i)[1];
			try {
				if (CommonUtils.deleteCatalogForCleanup(page, id)) {
					logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
				} else {
					logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
				}
			} catch (Exception | Error e) {
				logger.error("Error deleting catalog. Type: " + type + ", ID: " + id, e);
			}
			deletedIds.add(id);
		}
		createdCatalogs.clear();
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (deletedIds.contains(id)) {
					continue;
				}
				if (id != null && !id.isBlank()) {
					try {
						boolean deleted = CommonUtils.navigateAndDeleteCatalog(page, type, id);
						if (deleted) {
							logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
						} else {
							logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
						}
					} catch (Exception | Error e) {
						logger.error("Error deleting catalog. Type: " + type + ", ID: " + id, e);
					}
				} else {
					logger.warn("Catalog ID not available for Type: {}", type);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}

	/** Deletes the app created by this test */
	protected void deleteCreatedApp(Page page) {
		try {
			String appName = TestResourceTrackerHelper.getInstance().getAppName();
			if (appName != null && !appName.isBlank()) {
				boolean deleted = CommonUtils.deleteAppForCleanup(page, appName);
				if (deleted) {
					logger.info("App deleted successfully. Name: {}", appName);
				} else {
					logger.warn("Failed to delete App: {}", appName);
				}
			} else {
				logger.warn("App name not available for deletion.");
			}
		} catch (Exception | Error e) {
			logger.error("Error deleting app", e);
		} finally {
			TestResourceTrackerHelper.getInstance().setAppName(null);
		}
	}

	/** Deletes the members a failed test created but did not delete itself */
	protected void deleteLeftoverMembers(Page page) {
		if (createdUserIds.isEmpty()) {
			return;
		}
		try {
			deleteCreatedMembersFromMemberSettings(page);
		} catch (Exception | Error e) {
			logger.error("Error deleting created members " + createdUserIds, e);
		}
	}

	/** Deletes the team created by this test */
	protected void deleteCreatedTeam(Page page) {
		try {
			String teamName = TestResourceTrackerHelper.getInstance().getTeamName();
			if (teamName != null && !teamName.isBlank()) {
				// teams are deleted through the admin API: the test may have ended as a non-admin user
				loginNativeAdmin(page);
				boolean deleted = CommonUtils.deleteTeamForCleanup(page, teamName);
				if (deleted) {
					logger.info("Team deleted successfully. Name: {}", teamName);
				} else {
					logger.warn("Failed to delete Team: {}", teamName);
				}
			} else {
				logger.warn("Team name not available for deletion.");
			}
		} catch (Exception | Error e) {
			logger.error("Error deleting team", e);
		} finally {
			TestResourceTrackerHelper.getInstance().setTeamName(null);
		}
	}
}
