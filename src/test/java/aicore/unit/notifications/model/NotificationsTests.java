package aicore.unit.notifications.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.framework.ConfigUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.notifications.NotificationsUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

/**
 * The model notification scenarios in one test (replaces verifyNewlyAddedMemberReceivesNotification,
 * verifyNewUserAndAllOwnersReceivesNotificationOperation, testAcceptRequestAndValidateMemberList and
 * verifyAccessRequestRejectedNotification, which each created a model and switched users up to five times).
 *
 * Three models: members are added to the first; the Editor requests access to the second (denied) and the third
 * (approved). Each user then logs in once per round and does its part for every scenario. The steps run in order;
 * the first failure ends the test.
 */
public class NotificationsTests extends AbstractPlaywrightTestBase {

	/** Members are added to this model */
	private String catalogName = null;
	/** The Editor's access request to this model is denied */
	private String deniedCatalogName = null;
	/** The Editor's access request to this model is approved */
	private String approvedCatalogName = null;

	@BeforeEach
	public void createModelCatalog(@PWPage Page page) {
		loginNativeAdmin(page);

		String timestamp = CommonUtils.getTimeStampName();
		catalogName = "Model" + timestamp;
		deniedCatalogName = "ModelDenied" + timestamp;
		approvedCatalogName = "ModelApproved" + timestamp;

		createModel(page, catalogName);
	}

	@Test
	@DisplayName("Validate model notifications: newly added member and all owners receive a notification, read, "
			+ "unread and clear all notifications, notification message for a denied and an accepted access request")
	public void verifyModelNotifications(@PWPage Page page) {
		String byUser = displayName("Native"); // the native admin created the catalogs and adds the members

		// Native admin (owner)
		Steps.run("Owner is notified of the added Author; read, unread and clear all", () -> {
			// Open access control tab
			SettingsModelPageUtils.clickOnAccessControl(page);
			SettingsModelPageUtils.clickOnAddMembersButton(page);
			// Add a new member as Author
			SettingsModelPageUtils.addMember(page, "Author");
			// Validate the notification message for the owner who added the new member
			NotificationsUtils.clickOnNotificationBellIcon(page);
			String actualUserAddedNotificationMessageForOwner = NotificationsUtils
					.validateUserAddedNotificationMessageForOtherOwner(page, "Author", "Author", catalogName);
			String expectedUserAddedNotificationMessageForOwner = String.format(
					"%s has been added as %s to %s by you.", displayName("Author"), "Author", catalogName);
			Assertions.assertEquals(expectedUserAddedNotificationMessageForOwner,
					actualUserAddedNotificationMessageForOwner, "The notification message is not as expected.");
			// click on the notification message to move it from the unread to the read section; the
			// Unread section no longer lists it (other notifications of this shared user may stay there)
			NotificationsUtils.clickOnUnreadTab(page);
			NotificationsUtils.clickOnNotificationMessage(page, actualUserAddedNotificationMessageForOwner);
			Assertions.assertTrue(
					NotificationsUtils.isNotificationMessageGone(page, actualUserAddedNotificationMessageForOwner),
					"The notification message is still in the Unread section after clicking on it.");
			// switching to read section and validate the notification message is present there
			NotificationsUtils.clickOnReadTab(page);
			boolean isNotificationMessagePresentInReadSection = NotificationsUtils
					.isNotificationMessagePresentInReadSection(page, actualUserAddedNotificationMessageForOwner);
			Assertions.assertTrue(isNotificationMessagePresentInReadSection,
					"The notification message is not present in the Read section after clicking on the notification message.");
			// Clear all notifications
			NotificationsUtils.clickOnClearAllButton(page);
			boolean isReadSectionBlank = NotificationsUtils.isReadSectionBlank(page);
			// Check all notifications are cleared and read section is blank
			Assertions.assertTrue(isReadSectionBlank,
					"The Read section is not blank after clearing all notifications.");
			// Close the notification pane
			NotificationsUtils.closeNotificationPane(page);
		});
		Steps.run("Add the Editor as a member", () -> {
			openModelAccessControl(page, catalogName);
			SettingsModelPageUtils.clickOnAddMembersButton(page);
			SettingsModelPageUtils.addMember(page, "Editor");
		});
		Steps.run("Create a discoverable model to deny access to", () -> {
			createModel(page, deniedCatalogName);
			makeDiscoverable(page);
		});
		Steps.run("Create a discoverable model to approve access to", () -> {
			createModel(page, approvedCatalogName);
			makeDiscoverable(page);
		});

		// Editor
		logout(page);
		loginEditor(page);
		Steps.run("Newly added member (Editor) received notification", () -> {
			String accessProvided = "Editor";
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenModel(page);
			NotificationsUtils.clickOnNotificationBellIcon(page);
			String actualUserAddedNotificationMessage = NotificationsUtils
					.validateUserAddedNotificationMessageForUser(page, accessProvided, catalogName, byUser);
			String expectedMessage = String.format("You are added as %s to %s by %s.", accessProvided, catalogName,
					byUser);
			Assertions.assertEquals(expectedMessage, actualUserAddedNotificationMessage,
					"The notification message is not as expected.");
			NotificationsUtils.closeNotificationPane(page);
		});
		Steps.run("Editor requests Author access (to be denied)", () -> requestAuthorAccess(page, deniedCatalogName));
		Steps.run("Editor requests Author access (to be approved)",
				() -> requestAuthorAccess(page, approvedCatalogName));

		// Native admin (owner) handles the access requests
		logout(page);
		loginNativeAdmin(page);
		Steps.run("Owner rejects the access request", () -> handleAccessRequest(page, deniedCatalogName, "Reject",
				"Successfully denied user permissions"));
		Steps.run("Owner approves the access request", () -> handleAccessRequest(page, approvedCatalogName,
				"Approve", "Successfully approved user permissions"));

		// Editor
		logout(page);
		loginEditor(page);
		Steps.run("Notification message for request denied",
				() -> verifyAccessRequestNotification(page, deniedCatalogName, "denied", byUser));
		Steps.run("Notification message for request accepted",
				() -> verifyAccessRequestNotification(page, approvedCatalogName, "approved", byUser));

		// Author: the other owner is notified of the Editor the native admin added
		logout(page);
		loginAuthor(page);
		Steps.run("Other owner (Author) is notified of the added Editor", () -> {
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenModel(page);
			NotificationsUtils.clickOnNotificationBellIcon(page);
			String actualUserAddedNotificationMessageForOtherOwner = NotificationsUtils
					.validateUserAddedNotificationMessageForOtherOwner(page, "Editor", catalogName, byUser);
			String expectedUserAddedNotificationMessageForOtherOwner = String.format(
					"%s has been added as %s to %s by %s.", displayName("Editor"), "Editor", catalogName, byUser);
			Assertions.assertEquals(expectedUserAddedNotificationMessageForOtherOwner,
					actualUserAddedNotificationMessageForOtherOwner, "The notification message is not as expected.");
			NotificationsUtils.closeNotificationPane(page);
		});

		// back to the owner for cleanup
		logout(page);
		loginNativeAdmin(page);
	}

	@AfterEach
	public void teardown(@PWPage Page page) {
		// Clean up: delete the test model catalogs (as the native admin, their owner)
		try {
			loginNativeAdmin(page);
			for (String name : new String[] { catalogName, deniedCatalogName, approvedCatalogName }) {
				if (name != null) {
					try {
						CommonUtils.deleteCatalogForCleanup(page, name);
					} catch (Exception e) {
						System.err.println("Failed to delete model catalog " + name + ": " + e.getMessage());
					}
				}
			}
		} finally {
			logout(page);
		}
	}

	/** Creates an OpenAI model catalog through the UI; its page is open afterwards */
	private void createModel(Page page, String name) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		// model form options
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, name);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
	}

	/** On the open model's page: makes it discoverable */
	private void makeDiscoverable(Page page) {
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Model");
	}

	/** Opens the model's page (from the model catalog) and its Access Control tab */
	private void openModelAccessControl(Page page, String name) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		EditModelPageUtils.searchModelCatalog(page, name);
		EditModelPageUtils.selectModelFromSearchOptions(page, name);
		AddFunctionPageUtils.clickOnAccessControl(page);
	}

	/** As the Editor: requests Author access to the discoverable model */
	private void requestAuthorAccess(Page page, String name) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		SettingsModelPageUtils.clickOnDiscoverableModelsButton(page);
		EditModelPageUtils.searchModelCatalog(page, name);
		EditModelPageUtils.selectModelFromSearchOptions(page, name);
		EditModelPageUtils.clickOnRequestAccessButtonOfDiscoverableCatalog(page);
		RequestAccessPopupUtils.selectAccessType(page, "author");
		RequestAccessPopupUtils.enterComment(page, "Access Request");
		RequestAccessPopupUtils.clickOnRequestButton(page);
	}

	/** As the owner: approves or rejects the model's one pending request and checks the toast */
	private void handleAccessRequest(Page page, String name, String action, String expectedToast) {
		openModelAccessControl(page, name);
		String actualCountWithText = SettingsModelPageUtils.getPendingRequestCountText(page);
		Assertions.assertEquals("1 pending request", actualCountWithText, "Pending request text not correct");
		SettingsModelPageUtils.clickOnPendingRequestsExpandButton(page);
		SettingsModelPageUtils.performActionOnPendingRequest(page, action);
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, expectedToast);
		Assertions.assertEquals(actualMessage, expectedToast, action + " toast message not correct");
	}

	/** As the Editor: the notification of the owner's action on the access request */
	private void verifyAccessRequestNotification(Page page, String name, String action, String byUser) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		NotificationsUtils.clickOnNotificationBellIcon(page);
		String actualNotificationMessage = NotificationsUtils
				.validateActionPerformOnRequestAccessNotificationMessage(page, "Author", name, action, byUser);
		Assertions.assertEquals(actualNotificationMessage,
				"Your request for Author permission on " + name + " has been " + action + " by " + byUser + ".");
		NotificationsUtils.closeNotificationPane(page);
	}

	/**
	 * Name a test user is shown with in notifications: the test users are registered with their
	 * user name as first name and "lastname" as last name (see TestUsersSetup); the
	 * native admin is shown by its user name
	 */
	private static String displayName(String role) {
		String username = ConfigUtils.getValue(role.toUpperCase() + "_USERNAME").split("@")[0];
		return "Native".equalsIgnoreCase(role) ? username : username + " lastname";
	}
}
