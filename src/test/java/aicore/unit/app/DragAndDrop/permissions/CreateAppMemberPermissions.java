package aicore.unit.app.DragAndDrop.permissions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.microsoft.playwright.Page;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.app.AppSettingsPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

/**
 * What an Editor and a Read member of a drag and drop app may do, on one app. Replaces CreateAppEditorPermission and
 * CreateAppReadUserPermission, which each created their own app.
 */
public class CreateAppMemberPermissions extends AbstractPlaywrightTestBase {

	private String Editor = "Editor";
	private String Read = "Read";
	private String appName;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
		verifyAppCreated(page);
		verifyWelcomePage(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the test switches users: delete the app as its owner (also when the test failed as another user)
		logout(page);
		loginNativeAdmin(page);
		CommonUtils.deleteAppForCleanup(page, appName);
		logout(page);
	}

	private void verifyWelcomePage(Page page) {
	    Assertions.assertTrue(
	            DragAndDropBlocksPageUtils.verifyPage1IsVisible(page),
	            "Page is not visible");

	    Assertions.assertTrue(
	            DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page),
	            "Welcome text box is not visible");

	    Assertions.assertEquals(
	            "Welcome to the UI Builder! Drag and drop blocks to use in your app.",
	            DragAndDropBlocksPageUtils.verifyWelcomeText(page),
	            "Mismatch between the expected and actual welcome message");
	}

	private void openAppLibrary(Page page) {
	    HomePageUtils.navigateToHomePage(page);
	    MainMenuUtils.openMainMenu(page);
	    MainMenuUtils.clickOnOpenAppLibrary(page);
	}

	private void verifyAppCreated(Page page) {
	    String appName = CreateAppPopupUtils.userFetchAppName(page);
	    Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
	}

	/** As the owner, in the app editor: adds the given member to the app, then signs out */
	private void addMemberAsOwner(Page page, String role) {
		CatalogAccessPageUtility.clickOnSettings(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, role);
		logout(page);
	}

	private void openAppFromLibrary(Page page) {
		openAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnAppCard(page, appName, "");
	}

	private void openAppInEditorAsOwner(Page page) {
		loginNativeAdmin(page);
		openAppFromLibrary(page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
	}

	/**
	 * An editor of the app can manage its members but not its owner-only settings (no Private / Non-Discoverable
	 * toggles, no Delete App); a read-only member sees no settings at all. The editor's part first: it adds and
	 * removes the read-only user, who is made a member afterwards.
	 */
	@Test
	@DisplayName("Members of a drag and drop app: an Editor adds and removes a member but cannot change visibility or "
			+ "delete the app; a Read member sees no settings, visibility toggles or delete option")
	public void MemberPermissionsOnDragAndDropApp_test(@PWPage Page page) {
		// was CreateAppEditorPermission#EditorPermissionsOnDragAndDropApp_test
		addMemberAsOwner(page, Editor);
		loginEditor(page);
		openAppFromLibrary(page);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		CatalogAccessPageUtility.clickOnSettings(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		Assertions.assertFalse(CatalogAccessPageUtility.userCanSeeAndEnablePrivateToggle(page),
				Editor + " user should not see the Private Toggle enabled.");
		Assertions.assertFalse(CatalogAccessPageUtility.userCanSeeAndEnableNonDiscoverableToggle(page),
				Editor + " user should not see the Non-Discoverable toggle enabled.");

		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, Read);
		CatalogAccessPageUtility.searchUserBasedOnRole(page, "Viewer");
		SettingsModelPageUtils.deleteAddedMember(page, "Viewer");

		// opens the Settings tab, so last; deleting moved to Settings -> Dangerous
		Assertions.assertFalse(AppSettingsPageUtils.canSeeDeleteApp(page),
				Editor + " user should not view the Delete Catalog option.");
		logout(page);

		// was CreateAppReadUserPermission#ReadButtonDisabled_test
		openAppInEditorAsOwner(page);
		addMemberAsOwner(page, Read);
		loginReadOnly(page);
		openAppFromLibrary(page);
		verifyWelcomePage(page);
		Assertions.assertFalse(CatalogAccessPageUtility.canSeeSettingOption(page),
				Read + " user should not view the Settings option");
		Assertions.assertFalse(CatalogAccessPageUtility.userCanSeeAndEnablePrivateToggle(page),
				Read + " user should not see Make Private Toggle");
		Assertions.assertFalse(CatalogAccessPageUtility.userCanSeeAndEnableNonDiscoverableToggle(page),
				Read + " user should not see Make Non-Discoverable Toggle");
		Assertions.assertFalse(CatalogAccessPageUtility.userCanSeeDeleteCatalog(page),
				Read + " user should not view Delete Catalog Option");
		logout(page);
		loginAuthor(page);
		logout(page);
		loginNativeAdmin(page);
	}
}
