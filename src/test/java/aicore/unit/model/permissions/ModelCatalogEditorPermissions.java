package aicore.unit.model.permissions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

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
import aicore.utils.Steps;
import aicore.utils.page.model.ModelPageUtils;

/**
 * Converted from Features/model/permissions/ModelCatalogEditorPermissions.feature: an Editor member of a model sees
 * its Overview, Usage and Access Control (with the Add Member button) but not its SMSS, and can add and remove Read
 * members. Deleting the model as its author is covered by ModelCatalogAuthorPermissions#authorCanDeleteModel.
 */
public class ModelCatalogEditorPermissions extends AbstractPlaywrightTestBase {

	private static final String ROLE = "Editor";

	private String modelCatalogName;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAuthor(page);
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
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, ROLE);
		logout(page);
		loginEditor(page);
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
		verifyModelTitle(page, modelCatalogName);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the model's author deletes it, whichever user the test ended as (login switches users)
		loginAuthor(page);
		CommonUtils.deleteCatalogForCleanup(page, modelCatalogName);
		logout(page);
	}

	/**
	 * One model for all of the Editor's checks (was 2 tests, each creating the model and adding the editor). Each
	 * section starts from the model's page as the editor; the first failing section ends the test.
	 */
	@Test
	@DisplayName("Model Catalog - Editor - View Overview,Usage,Access Control,Member setting; Not View SMSS,Edit SMSS; Add and Delete read Member")
	void permissions(@PWPage Page page) {
		Steps.run(
				section(page, "Model Catalog - Editor - View Overview,Usage,Access Control,Member setting; Not View SMSS,Edit SMSS", () -> editorCanViewOverviewUsageAccessControlButNotSmss(page)),
				section(page, "Model Catalog - Editor - Add and Delete read Member", () -> editorCanAddAndDeleteReadMember(page)));
	}

	/** A section that starts on the model's page as the editor, opened from the model catalog */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			loginEditor(page);
			openModelPage(page);
			EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
			EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
			verifyModelTitle(page, modelCatalogName);
			body.execute();
		});
	}

	private void editorCanViewOverviewUsageAccessControlButNotSmss(Page page) {
		verifyAccess("Overview", "View", CatalogAccessPageUtility.canViewOverview(page));
		verifyAccess("Usage", "View", CatalogAccessPageUtility.canViewUsage(page));
		verifyAccess("SMSS", "Not View", CatalogAccessPageUtility.canViewSMSSDetails(page));
		verifyAccess("Edit SMSS button", "Not View", CatalogAccessPageUtility.canViewEditSMSS(page));
		verifyAccess("Access Control", "View", CatalogAccessPageUtility.canViewAccessControl(page));
		SettingsModelPageUtils.clickOnAccessControl(page);
		Assertions.assertTrue(SettingsModelPageUtils.isAddMemberButtonVisible(page),
				ROLE + " should be able to see the Add Member button, but it is not visible.");
	}

	private void editorCanAddAndDeleteReadMember(Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Read");
		CatalogAccessPageUtility.searchUserBasedOnRole(page, "Read");
		SettingsModelPageUtils.deleteAddedMember(page, "Read");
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
