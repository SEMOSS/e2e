package aicore.unit.settings.permissions;

import aicore.utils.TestTags;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.framework.SemossApi;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.CatalogSetupUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.settings.SettingsPermissionsPageUtils;

/**
 * Converted from src/test/resources/Features/settings/SettingsPermissions.feature
 *
 * Every scenario is tagged @LoginWithAuthor, so each test starts as the Author user
 * and switches users mid-test exactly as the feature does.
 *
 * The members are managed on the catalog item's own Access Control tab: the per-type
 * "<catalog> Settings" pages of Settings were replaced by the admin-only Resource Governance.
 * That tab is shown to editors and owners only, so where the feature checked that the Read user
 * sees the Edit/Delete buttons of the other members disabled, the tests now check that the Read
 * user does not get the Access Control tab at all.
 */
@Tag(TestTags.REGRESSION)
public class SettingsPermissionsTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(SettingsPermissionsTests.class);

	private static final List<Map<String, String>> EXPECTED_USER_PERMISSIONS = List.of(
			Map.of("USER_TYPE", "Author", "ROLE", "Author"),
			Map.of("USER_TYPE", "Editor", "ROLE", "Editor"),
			Map.of("USER_TYPE", "Read", "ROLE", "Read-Only"));

	private static final List<String> PERMISSION_DATE_ROLES = List.of("Author", "Editor", "Read-Only");

	/** Catalog type of apps, for the catalog page helpers */
	private static final String APP = "App";

	private String timestamp;
	/** The page the tests run on (set in setup) */
	private Page page;
	@BeforeEach
	void setup(@PWPage Page page) {
		clearTrackedResources();
		timestamp = CommonUtils.getTimeStampName();
		// the Author uploads the zips, but can't delete an engine with the same fixed id that an earlier run left
		// under another owner (the upload then fails with "Engine id already exists"): remove leftovers as the admin
		loginNativeAdmin(page);
		for (Item item : ITEMS) {
			if (item.fileName() != null) {
				SemossApi.deleteEngineLeftFromZip(page, item.fileName());
			}
		}
		logout(page);
		loginAuthor(page);
		this.page = page;
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		try {
			// the Author owns what the test created; a failure may have left the Editor or Read user logged in
			logout(page);
			loginAuthor(page);
			HomePageUtils.navigateToHomePage(page);
			// @DeleteCreatedTestApp
			deleteCreatedApp(page);
			// @DeleteTestCatalog
			deleteTestCatalogs(page);
		} finally {
			logout(page);
		}
	}

	/**
	 * Every catalog item of the former tests, with the steps that differ between them: the five engine rows of
	 * validateUserAccessPermissionsOfCatalog, the Guardrail row of validateUserAccessPermissionsOfGuardrail (some
	 * steps commented out in the feature due to bug #2762) and validateUserAccessPermissionsOfApps
	 */
	private enum Variant {
		ENGINE, GUARDRAIL, APP
	}

	private record Item(String catalog, String fileName, String catalogName, Variant variant) {
	}

	private static final List<Item> ITEMS = List.of(
			new Item("Model", "Model/Llama3-70B-Instruct.zip", "Llama3-70B-Instruct", Variant.ENGINE),
			new Item("Database", "Database/TestDatabase.zip", "TestDatabase", Variant.ENGINE),
			new Item("Function", "Function/weatherFunctionTest.zip", "WeatherFunctionTest", Variant.ENGINE),
			new Item("Storage", "Storage/Localminio.zip", "localminio", Variant.ENGINE),
			new Item("Vector", "VectorDatabase/TestVector.zip", "TestVector", Variant.ENGINE),
			new Item("Guardrail", "Guardrail/Gliner.zip", "Gliner", Variant.GUARDRAIL),
			new Item(APP, null, null, Variant.APP));

	/**
	 * The permission scenarios of every catalog type and of apps in one test (replaces the five rows of
	 * validateUserAccessPermissionsOfCatalog, validateUserAccessPermissionsOfGuardrail and
	 * validateUserAccessPermissionsOfApps). Each former test switched Author, Editor, Read, Author; here each user
	 * logs in once and does its part for every item in turn. The first failure ends the test.
	 */
	@Test
	@DisplayName("Validate user access permissions of Model, Database, Function, Storage, Vector, Guardrail and Apps")
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	@ResourceUploadLock(TestResources.LOCAL_MINIO_ZIP)
	@ResourceUploadLock(TestResources.TEST_VECTOR_ZIP)
	@ResourceUploadLock(TestResources.GLINER_ZIP)
	void validateUserAccessPermissions(@PWPage Page page) {
		Map<Item, String> ids = new LinkedHashMap<>();

		// Author creates each item and adds Editor and Read users (right after creating it: the Author's
		// permission date is checked against the current time)
		Steps.forEachCase(ITEMS, item -> item.catalog() + " - Author adds Editor and Read users", item -> {
			String id = item.variant() == Variant.APP ? createApp(page)
					: createCatalogFromZip(page, item.catalog(), item.catalogName(), item.fileName());
			ids.put(item, id);
			openCatalogMembers(page, item.catalog(), id);
			addMemberWithRole("Editor");
			addMemberWithRole("Read");
			verifyUsersWithPermissions(EXPECTED_USER_PERMISSIONS);
			verifyPermissionDateWithUserAddedTime(PERMISSION_DATE_ROLES);
		});

		// Editor
		logout(page);
		loginEditor(page);
		Steps.forEachCase(ITEMS, item -> item.catalog() + " - Editor", item -> editorSteps(page, item, ids.get(item)));

		// Read: cannot see or change the members (no Access Control tab)
		logout(page);
		loginReadOnly(page);
		Steps.forEachCase(ITEMS, item -> item.catalog() + " - Read",
				item -> verifyAccessControlNotOffered(page, item.catalog(), ids.get(item)));

		// Author
		logout(page);
		loginAuthor(page);
		Steps.forEachCase(ITEMS, item -> item.catalog() + " - Author", item -> {
			openCatalogMembers(page, item.catalog(), ids.get(item));
			SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Editor");
			SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
			verifyRoleChangedInMembersList("Read-Only");
			if (item.variant() != Variant.GUARDRAIL) {
				SettingsPermissionsPageUtils.deleteUserFromMembersList(page, "Read-Only");
				verifyRoleUserRemovedFromMembersList("Read-Only");
			}
		});
	}

	/** The Editor's part: changes the Read user's role and back, cannot edit or remove the Author */
	private void editorSteps(Page page, Item item, String id) throws InterruptedException {
		openCatalogMembers(page, item.catalog(), id);
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Read");
		SettingsPermissionsPageUtils.changeUserRole(page, "Read-Only", "Editor");
		verifyRoleChangedInMembersList("Editor");
		switch (item.variant()) {
		case ENGINE:
			SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
			verifyRoleChangedInMembersList("Read-Only");
			// the Read user is listed (as Read-Only again); the editor removes them and adds them back below
			SettingsPermissionsPageUtils.deleteUserFromMembersList(page, "Read-Only");
			verifyRoleUserRemovedFromMembersList("Read-Only");
			SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Author");
			verifyOptionDisabledForRole("Editor", "Edit", "Author");
			verifyOptionDisabledForRole("Editor", "Delete", "Author");
			addMemberWithRole("Read");
			break;
		case GUARDRAIL:
			SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
			verifyRoleChangedInMembersList("Read-Only");
			SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Author");
			verifyOptionDisabledForRole("Editor", "Edit", "Author");
			verifyOptionDisabledForRole("Editor", "Delete", "Author");
			break;
		case APP:
			SettingsPermissionsPageUtils.deleteUserFromMembersList(page, "Editor");
			verifyRoleUserRemovedFromMembersList("Editor");
			SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Author");
			// the editor cannot edit or remove the author
			verifyIconDisabled("Author", "delete");
			verifyIconDisabled("Author", "edit");
			addMemberWithRole("Read");
			break;
		}
	}

	/** Creates the app of the Apps scenario through the UI; returns its id */
	private String createApp(Page page) {
		// unique, so the settings search cannot pick up an app left by an earlier run
		String appName = "Test App permissions " + timestamp;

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
		List<String> appIds = SemossApi.appIdsByName(page, appName);
		Assertions.assertEquals(1, appIds.size(), "Expected one app named " + appName + ", found " + appIds);
		return appIds.get(0);
	}

	/** Precondition for the permission checks, so through the API as the logged-in Author; returns its id */
	private String createCatalogFromZip(Page page, String catalog, String catalogName, String fileName) {
		return CatalogSetupUtils.uploadCatalogZip(page, catalog, catalogName, fileName);
	}

	/** The catalog item's members, on its page's Access Control tab */
	private void openCatalogMembers(Page page, String catalogType, String catalogId) {
		SettingsPermissionsPageUtils.openCatalogMembers(page, catalogType, catalogId);
	}

	/** A read-only member gets the catalog item's page, but not its Access Control tab (the members) */
	private void verifyAccessControlNotOffered(Page page, String catalogType, String catalogId) {
		SettingsPermissionsPageUtils.openCatalogPage(page, catalogType, catalogId);
		Assertions.assertFalse(SettingsPermissionsPageUtils.isAccessControlTabVisible(page, catalogType),
				"Read-only user is offered the Access Control tab of " + catalogType + " " + catalogId);
	}

	private void addMemberWithRole(String role) throws InterruptedException {
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, role);
	}

	private void verifyUsersWithPermissions(List<Map<String, String>> userRoleData) {
		for (Map<String, String> row : userRoleData) {
			String userType = row.get("USER_TYPE");
			String expectedRole = row.get("ROLE");
			SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, userType);
			boolean isRadioButtonSelected = SettingsPermissionsPageUtils.validateUserPermissions(page, expectedRole);
			Assertions.assertTrue(isRadioButtonSelected,
					"for " + userType + "user " + expectedRole + " radio button is selected");
		}
	}

	private void verifyPermissionDateWithUserAddedTime(List<String> roles) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		for (String role : roles) {
			String expectedTimeWithDate = CommonUtils.getCurrentUtcTime();
			SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, role);
			String actualTimeWithDate = SettingsPermissionsPageUtils.getUserPermissionDate(page, role);
			LocalDateTime expected = LocalDateTime.parse(expectedTimeWithDate, formatter);
			LocalDateTime actual = LocalDateTime.parse(actualTimeWithDate, formatter);
			long secondsDiff = Math.abs(Duration.between(expected, actual).getSeconds());
			Assertions.assertTrue(secondsDiff <= 30, "For role '" + role
					+ "' permission time differs by more than 30 seconds (difference = " + secondsDiff + "s)");
		}
	}

	private void verifyRoleChangedInMembersList(String role) {
		boolean isRadioButtonSelected = SettingsPermissionsPageUtils.validateUserPermissions(page, role);
		Assertions.assertTrue(isRadioButtonSelected, "Role not changed to " + role);
	}

	private void verifyRoleUserRemovedFromMembersList(String role) {
		boolean isUserPresent = SettingsPermissionsPageUtils.verifyUserIsExists(page, role);
		Assertions.assertFalse(isUserPresent, role + " user is not removed from members list");
	}

	private void verifyOptionDisabledForRole(String currentRole, String option, String role) {
		boolean isOptionDisabled = SettingsPermissionsPageUtils.isOptionDisabled(page, currentRole, option, role);
		Assertions.assertTrue(isOptionDisabled,
				"for " + currentRole + " user " + option + " option is not disabled for role " + role);
	}

	private void verifyIconDisabled(String role, String iconType) {
		boolean isIconDisabled = SettingsPermissionsPageUtils.isIconDisabled(page, role, iconType);
		Assertions.assertTrue(isIconDisabled, "for " + role + " user " + iconType + " icon is not disabled");
	}

	private void clearTrackedResources() {
		TestResourceTrackerHelper tracker = TestResourceTrackerHelper.getInstance();
		tracker.clearCatalogResources();
		tracker.setAppName(null);
		tracker.setTeamName(null);
	}

	/** Deletes the catalogs created by this test */
	private void deleteTestCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (id != null && !id.isBlank()) {
					try {
						boolean deleted = CommonUtils.deleteCatalogForCleanup(page, id);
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
	private void deleteCreatedApp(Page page) {
		try {
			String appName = TestResourceTrackerHelper.getInstance().getAppName();
			if (appName != null && !appName.isBlank()) {
				boolean deleted = CommonUtils.deleteAppForCleanup(page, appName);
				if (deleted) {
					logger.info("App deleted successfully. Name: {}", appName);
				} else {
					logger.warn("Failed to delete App: {}", appName);
				}
			}
		} catch (Exception | Error e) {
			logger.error("Error deleting app", e);
		} finally {
			TestResourceTrackerHelper.getInstance().setAppName(null);
		}
	}
}
