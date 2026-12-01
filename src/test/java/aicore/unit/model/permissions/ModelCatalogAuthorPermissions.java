package aicore.unit.model.permissions;

import aicore.utils.TestTags;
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

import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.model.settings.ModelAccessSettingsUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

/**
 * Converted from Features/model/permissions/ModelCatalogAuthorPermissions.feature
 * (@LoginWithAuthor @Regression).
 */
@Tag(TestTags.REGRESSION)
public class ModelCatalogAuthorPermissions extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(ModelCatalogAuthorPermissions.class);

	private static final String ROLE = "Author";

	private String timestamp;
	private String modelCatalogName;
	/** mirrors the @DeleteTestCatalog tag: true for every scenario except "Delete Model" */
	private boolean deleteTestCatalog;

	@BeforeEach
	void setup(@PWPage Page page) {
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		deleteTestCatalog = true;
		timestamp = CommonUtils.getTimeStampName();
		modelCatalogName = "Model" + timestamp;

		loginAuthor(page);
		// Background: Create a Model - GPT 4.1
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		ModelPageUtils.clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, "OpenAI");
		AddModelFormUtils.selectModel(page, "GPT-4.1");
		AddModelFormUtils.enterCatalogName(page, modelCatalogName);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifyModelTitle(page, modelCatalogName);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		if (deleteTestCatalog) {
			deleteTrackedCatalogs(page);
		} else {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
		logout(page);
	}

	@Test
	@DisplayName("Model Catalog - Author - View overview")
	void authorCanViewOverview(@PWPage Page page) {
		verifyAccess("Overview", "View", CatalogAccessPageUtility.canViewOverview(page));
	}

	@Test
	@DisplayName("Model Catalog - Author - View usage")
	void authorCanViewUsage(@PWPage Page page) {
		verifyAccess("Usage", "View", CatalogAccessPageUtility.canViewUsage(page));
	}

	@Test
	@DisplayName("Model Catalog - Author - SMSS Details")
	void authorCanViewSmssDetails(@PWPage Page page) {
		verifyAccess("SMSS", "View", CatalogAccessPageUtility.canViewSMSSDetails(page));
	}

	@Test
	@DisplayName("Model Catalog - Author - Edit SMSS")
	void authorCanViewEditSmss(@PWPage Page page) {
		ModelPageUtils.clickOnSMSSTab(page);
		verifyAccess("Edit SMSS button", "View", CatalogAccessPageUtility.canViewEditSMSS(page));
	}

	@Test
	@DisplayName("Model Catalog - Author -  Access Control")
	void authorCanViewAccessControl(@PWPage Page page) {
		verifyAccess("Settings", "View", CatalogAccessPageUtility.canViewAccessControl(page));
	}

	@Test
	@DisplayName("Model Catalog - Author - Member setting")
	void authorCanSeeMemberSetting(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		Assertions.assertTrue(SettingsModelPageUtils.isAddMemberButtonVisible(page),
				ROLE + " should be able to see the Add Member button, but it is not visible.");
	}

	@Test
	@DisplayName("Model Catalog - Author - Add Editor Member")
	void authorCanAddEditorMember(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Editor");
	}

	@Test
	@DisplayName("Model Catalog - Author - Add Read Member")
	void authorCanAddReadMember(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Read");
	}

	@Test
	@DisplayName("Model Catalog - Author - Delete editor Member")
	void authorCanDeleteEditorMember(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Editor");
		CatalogAccessPageUtility.searchUser(page, "Editor");
		SettingsModelPageUtils.deleteAddedMember(page, "Editor");
	}

	@Test
	@DisplayName("Model Catalog - Author - Delete read Member")
	void authorCanDeleteReadMember(@PWPage Page page) {
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Read");
		CatalogAccessPageUtility.searchUser(page, "Read");
		SettingsModelPageUtils.deleteAddedMember(page, "Read");
	}

	@Test
	@DisplayName("Model Catalog - Author - Delete Model")
	void authorCanDeleteModel(@PWPage Page page) {
		// scenario is not tagged @DeleteTestCatalog - the test itself deletes the catalog
		deleteTestCatalog = false;
		SettingsModelPageUtils.clickOnAccessControl(page);
		ModelAccessSettingsUtils.clickOnDeleteButton(page);
		Assertions.assertTrue(SettingsModelPageUtils.isDeleteSuccessful(page),
				ROLE + " should be able to delete the catalog, but permission error appeared.");
	}

	private void verifyModelTitle(Page page, String modelTitle) {
		String actualModelTitle = ModelPageUtils.verifyModelTitle(page, modelTitle);
		String expectedModelTitle = ModelPageUtils.getExpectedCatalogTitle(modelTitle);
		Assertions.assertEquals(actualModelTitle, expectedModelTitle);
	}

	/** Mirrors CatalogAccessStep "{role} user can {action} ..." assertions for the 'View' action. */
	private void verifyAccess(String section, String action, boolean visible) {
		if (action.equalsIgnoreCase("view")) {
			Assertions.assertTrue(visible, ROLE + " user cannot view the " + section);
		} else if (action.equalsIgnoreCase("not view")) {
			Assertions.assertFalse(visible, ROLE + " user should not view the " + section);
		} else {
			Assertions.fail("Invalid action: " + action);
		}
	}

	/** Deletes the catalogs created by this test */
	private void deleteTrackedCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String type = entry.getKey();
				String id = entry.getValue();
				if (id != null && !id.isBlank()) {
					boolean deleted = CommonUtils.deleteCatalogForCleanup(page, id);
					if (deleted) {
						logger.info("Catalog deleted successfully. Type: {}, ID: {}", type, id);
					} else {
						logger.warn("Failed to delete catalog. Type: {}, ID: {}", type, id);
					}
				} else {
					logger.warn("Catalog ID not available for Type: {}", type);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
