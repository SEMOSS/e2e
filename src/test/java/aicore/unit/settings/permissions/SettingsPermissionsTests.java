package aicore.unit.settings.permissions;

import aicore.utils.TestTags;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.microsoft.playwright.Page;

import aicore.framework.SemossApi;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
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
		loginAuthor(page);
		this.page = page;
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		try {
			HomePageUtils.navigateToHomePage(page);
			// @DeleteCreatedTestApp
			deleteCreatedApp(page);
			// @DeleteTestCatalog
			deleteTestCatalogs(page);
		} finally {
			logout(page);
		}
	}

	@ParameterizedTest(name = "Validate user access permissions of ''{0}''")
	@DisplayName("Validate user access permissions of '<CATALOG>'")
	@ResourceUploadLock(TestResources.LLAMA3_70B_INSTRUCT_ZIP)
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	@ResourceUploadLock(TestResources.LOCAL_MINIO_ZIP)
	@ResourceUploadLock(TestResources.TEST_VECTOR_ZIP)
	@CsvSource({
			"Model, Add Model, Model/Llama3-70B-Instruct.zip, Llama3-70B-Instruct",
			"Database, Add Database, Database/TestDatabase.zip, TestDatabase",
			"Function, Add Function, Function/weatherFunctionTest.zip, WeatherFunctionTest",
			"Storage, Add Storage, Storage/Localminio.zip, localminio",
			"Vector, Add Vector, VectorDatabase/TestVector.zip, TestVector" })
	void validateUserAccessPermissionsOfCatalog(String catalog, String buttonName, String fileName,
			String catalogName, @PWPage Page page) throws InterruptedException {
		String catalogId = createCatalogFromZip(page, catalog, catalogName, fileName);

		// Author adds Editor and Read users
		openCatalogMembers(page, catalog, catalogId);
		addMemberWithRole("Editor");
		addMemberWithRole("Read");
		verifyUsersWithPermissions(EXPECTED_USER_PERMISSIONS);
		verifyPermissionDateWithUserAddedTime(PERMISSION_DATE_ROLES);

		// Editor
		logout(page);
		loginEditor(page);
		openCatalogMembers(page, catalog, catalogId);
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Read");
		SettingsPermissionsPageUtils.changeUserRole(page, "Read-Only", "Editor");
		verifyRoleChangedInMembersList("Editor");
		SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
		verifyRoleChangedInMembersList("Read-Only");
		// the Read user is listed (as Read-Only again); the editor removes them and adds them back below
		SettingsPermissionsPageUtils.deleteUserFromMembersList(page, "Read-Only");
		verifyRoleUserRemovedFromMembersList("Read-Only");
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Author");
		verifyOptionDisabledForRole("Editor", "Edit", "Author");
		verifyOptionDisabledForRole("Editor", "Delete", "Author");
		addMemberWithRole("Read");

		// Read: cannot see or change the members (no Access Control tab)
		logout(page);
		loginReadOnly(page);
		verifyAccessControlNotOffered(page, catalog, catalogId);

		// Author
		logout(page);
		loginAuthor(page);
		openCatalogMembers(page, catalog, catalogId);
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Editor");
		SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
		verifyRoleChangedInMembersList("Read-Only");
		SettingsPermissionsPageUtils.deleteUserFromMembersList(page, "Read-Only");
		verifyRoleUserRemovedFromMembersList("Read-Only");
	}

	// Some steps are commented out in the feature due to bug #2762; they are omitted here as well.
	@ParameterizedTest(name = "Validate user access permissions of ''{0}''")
	@DisplayName("Validate user access permissions of '<CATALOG>' (Guardrail)")
	@ResourceUploadLock(TestResources.GLINER_ZIP)
	@CsvSource({ "Guardrail, Add Guardrail, Guardrail/Gliner.zip, Gliner" })
	void validateUserAccessPermissionsOfGuardrail(String catalog, String buttonName, String fileName,
			String catalogName, @PWPage Page page) throws InterruptedException {
		String catalogId = createCatalogFromZip(page, catalog, catalogName, fileName);

		// Author adds Editor and Read users
		openCatalogMembers(page, catalog, catalogId);
		addMemberWithRole("Editor");
		addMemberWithRole("Read");
		verifyUsersWithPermissions(EXPECTED_USER_PERMISSIONS);
		verifyPermissionDateWithUserAddedTime(PERMISSION_DATE_ROLES);

		// Editor
		logout(page);
		loginEditor(page);
		openCatalogMembers(page, catalog, catalogId);
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Read");
		SettingsPermissionsPageUtils.changeUserRole(page, "Read-Only", "Editor");
		verifyRoleChangedInMembersList("Editor");
		SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
		verifyRoleChangedInMembersList("Read-Only");
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Author");
		verifyOptionDisabledForRole("Editor", "Edit", "Author");
		verifyOptionDisabledForRole("Editor", "Delete", "Author");

		// Read: cannot see or change the members (no Access Control tab)
		logout(page);
		loginReadOnly(page);
		verifyAccessControlNotOffered(page, catalog, catalogId);

		// Author
		logout(page);
		loginAuthor(page);
		openCatalogMembers(page, catalog, catalogId);
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Editor");
		SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
		verifyRoleChangedInMembersList("Read-Only");
	}

	@Test
	@DisplayName("Validate user access permissions of Apps")
	void validateUserAccessPermissionsOfApps(@PWPage Page page) throws InterruptedException {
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
		String appId = appIds.get(0);

		// Author adds Editor and Read users
		openCatalogMembers(page, APP, appId);
		addMemberWithRole("Editor");
		addMemberWithRole("Read");
		verifyUsersWithPermissions(EXPECTED_USER_PERMISSIONS);
		verifyPermissionDateWithUserAddedTime(PERMISSION_DATE_ROLES);

		// Editor
		logout(page);
		loginEditor(page);
		openCatalogMembers(page, APP, appId);
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Read");
		SettingsPermissionsPageUtils.changeUserRole(page, "Read-Only", "Editor");
		verifyRoleChangedInMembersList("Editor");
		SettingsPermissionsPageUtils.deleteUserFromMembersList(page, "Editor");
		verifyRoleUserRemovedFromMembersList("Editor");
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Author");
		// the editor cannot edit or remove the author
		verifyIconDisabled("Author", "delete");
		verifyIconDisabled("Author", "edit");
		addMemberWithRole("Read");

		// Read: cannot see or change the members (no Access Control tab)
		logout(page);
		loginReadOnly(page);
		verifyAccessControlNotOffered(page, APP, appId);

		// Author
		logout(page);
		loginAuthor(page);
		openCatalogMembers(page, APP, appId);
		SettingsPermissionsPageUtils.searchUserInUserSearchbar(page, "Editor");
		SettingsPermissionsPageUtils.changeUserRole(page, "Editor", "Read-Only");
		verifyRoleChangedInMembersList("Read-Only");
		SettingsPermissionsPageUtils.deleteUserFromMembersList(page, "Read-Only");
		verifyRoleUserRemovedFromMembersList("Read-Only");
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
