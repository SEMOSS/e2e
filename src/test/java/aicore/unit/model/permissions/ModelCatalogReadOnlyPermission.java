package aicore.unit.model.permissions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

/**
 * Converted from Features/model/permissions/ModelCatalogReadOnlyPermissions.feature: a Read member of a model sees
 * its Overview and Usage, but not its SMSS (nor the Edit SMSS button) or Access Control (nor the Add Member button).
 */
public class ModelCatalogReadOnlyPermission extends AbstractPlaywrightTestBase {

	private static final String ROLE = "Read";

	private String modelCatalogName;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		openModelPage(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		modelCatalogName = "Catalog" + CommonUtils.getTimeStampName();
		AddModelFormUtils.enterCatalogName(page, modelCatalogName);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		ModelPageUtils.verifyModelTitle(page, modelCatalogName);
		ModelPageUtils.clickCopyModelId(page);
		verifyModelTitle(page, modelCatalogName);
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, ROLE);
		logout(page);
		loginReadOnly(page);
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
		verifyModelTitle(page, modelCatalogName);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the model's owner deletes it, whichever user the test ended as (login switches users)
		loginNativeAdmin(page);
		CommonUtils.deleteCatalogForCleanup(page, modelCatalogName);
		logout(page);
	}

	@Test
	@DisplayName("Model Catalog - Read - View Overview,Usage; Not View SMSS,Edit SMSS,Access Control,Member setting")
	public void readMemberSeesOverviewAndUsageOnly(@PWPage Page page) {
		verifyAccess("Overview", "View", CatalogAccessPageUtility.canViewOverview(page));
		verifyAccess("Usage", "View", CatalogAccessPageUtility.canViewUsage(page));
		verifyAccess("SMSS", "Not View", CatalogAccessPageUtility.canViewSMSSDetails(page));
		verifyAccess("Edit SMSS button", "Not View", CatalogAccessPageUtility.canViewEditSMSS(page));
		verifyAccess("Access Control", "Not View", CatalogAccessPageUtility.canViewAccessControl(page));
		Assertions.assertFalse(SettingsModelPageUtils.isAddMemberButtonVisible(page),
				ROLE + " should NOT be able to see the Add Member button, but it is visible.");
	}

	private void openModelPage(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
	}

	private void verifyModelTitle(Page page, String modelTitle) {
		String actualModelTitle = ModelPageUtils.verifyModelTitle(page, modelTitle);
		String expectedModelTitle = ModelPageUtils.getExpectedCatalogTitle(modelTitle);
		Assertions.assertEquals(expectedModelTitle, actualModelTitle, "Model title does not match");
	}

	/** Mirrors CatalogAccessStep "{role} user can {action} ..." assertions. */
	private void verifyAccess(String section, String action, boolean visible) {
		if (action.equalsIgnoreCase("view")) {
			Assertions.assertTrue(visible, ROLE + " user cannot view the " + section);
		} else if (action.equalsIgnoreCase("not view")) {
			Assertions.assertFalse(visible, ROLE + " user should not view the " + section);
		} else {
			Assertions.fail("Invalid action: " + action);
		}
	}
}
