package aicore.unit.notifications.app;

import aicore.utils.page.app.AppLibrarySectionsPageUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.framework.ConfigUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.notifications.NotificationsUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.model.ModelPageUtils;

public class AppNotificationTests extends AbstractPlaywrightTestBase {
	private String appName = null;
	String timestamp = CommonUtils.getTimeStampName();

	@BeforeEach
	public void createApp(@PWPage Page page) {
		loginNativeAdmin(page);
		String appType = "Drag and Drop";
		appName = "Testapp";
		// Create app
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, appType);
		CreateAppPopupUtils.enterAppName(page, appName + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		CreateAppPopupUtils.userFetchAppName(page);
	}

	/**
	 * One app through both notification flows. Replaces two tests that each created their own app:
	 * verifyNewlyAddedMemberInAppReceivesNotification and testAcceptRequestAndValidateMemberList. Between the two,
	 * the editor is removed from the app again so that it can request access.
	 */
	@Test
	@DisplayName("App notifications: a newly added member is notified, then (after removing the member) an access "
			+ "request approved by the owner notifies the requester")
	public void verifyAppMemberAndAccessRequestNotifications(@PWPage Page page) {
		String fullAppName = appName + timestamp;
		String byUser = ConfigUtils.getValue("NATIVE_USERNAME").split("@")[0];

		// newly added member receives a notification
		String accessProvided = "Editor";
		CatalogAccessPageUtility.clickOnSettings(page);
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, accessProvided);
		logout(page);
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		NotificationsUtils.clickOnNotificationBellIcon(page);
		String actualUserAddedNotificationMessage = NotificationsUtils.validateUserAddedNotificationMessageForUser(page,
				accessProvided, fullAppName, byUser);
		String expectedMessage = String.format("You are added as %s to %s by %s.", accessProvided, fullAppName,
				byUser);
		Assertions.assertEquals(expectedMessage, actualUserAddedNotificationMessage,
				"The notification message is not as expected.");
		NotificationsUtils.closeNotificationPane(page);
		logout(page);

		// remove the editor again (it requests access below) and make the app discoverable
		loginNativeAdmin(page);
		openAppSettingsAccessControl(page);
		CatalogAccessPageUtility.searchUser(page, accessProvided);
		SettingsModelPageUtils.deleteAddedMember(page, accessProvided);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, fullAppName);
		logout(page);

		// the editor requests Author access to the discoverable app
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppLibrarySectionsPageUtils.clickOnDiscovrableApps(page);
		AppPageUtils.searchApp(page, fullAppName, "");
		AppPageUtils.clickOnAppCard(page, appName, timestamp);
		EditModelPageUtils.clickOnRequestAccessButtonOfDiscoverableCatalog(page);
		RequestAccessPopupUtils.selectAccessType(page, "author");
		RequestAccessPopupUtils.enterComment(page, "Access Request");
		RequestAccessPopupUtils.clickOnRequestButton(page);
		logout(page);

		// the owner approves the pending request
		loginNativeAdmin(page);
		openAppSettingsAccessControl(page);
		String actualCountWithText = SettingsModelPageUtils.getPendingRequestCountText(page);
		Assertions.assertEquals("1 pending request", actualCountWithText, "Pending request text not correct");
		SettingsModelPageUtils.clickOnPendingRequestsExpandButton(page);
		SettingsModelPageUtils.performActionOnPendingRequest(page, "Approve");
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, "Successfully approved user permissions");
		Assertions.assertEquals(actualMessage, "Successfully approved user permissions",
				"Approval toast message not correct");
		logout(page);

		// the requester is notified of the approval
		loginEditor(page);
		NotificationsUtils.clickOnNotificationBellIcon(page);
		String actualNotificationMessage = NotificationsUtils.validateActionPerformOnRequestAccessNotificationMessage(
				page, "Author", fullAppName, "approved", byUser);
		Assertions.assertEquals(actualNotificationMessage, "Your request for Author permission on " + fullAppName
				+ " has been approved by " + byUser + ".");
		NotificationsUtils.closeNotificationPane(page);
		logout(page);
		loginNativeAdmin(page);
	}

	/** Opens the app from the App Library in edit mode and its settings' Access Control tab */
	private void openAppSettingsAccessControl(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName + timestamp, "");
		AppPageUtils.clickOnAppCard(page, appName, timestamp);
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		CatalogAccessPageUtility.clickOnSettings(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
	}

	@AfterEach
	void tearDownEachTest(@PWPage Page page) {
		// a failed test may have stopped while logged in as the editor, who can't delete the admin's app
		logout(page);
		loginNativeAdmin(page);
		CommonUtils.deleteAppForCleanup(page, appName + timestamp);
		logout(page);
	}

}
