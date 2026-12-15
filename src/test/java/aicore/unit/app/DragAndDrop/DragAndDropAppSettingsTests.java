package aicore.unit.app.DragAndDrop;

import java.util.Arrays;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.app.AppSettingsPageUtils;
import aicore.utils.page.app.AppWorkbenchUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class DragAndDropAppSettingsTests extends AbstractPlaywrightTestBase {
	private static final Logger logger = LogManager.getLogger(DragAndDropAppSettingsTests.class);
	private String appName = "";

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		
		logger.info("BEFORE ALL: creating App");

		appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");

		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyPage1IsVisible(page), "Page is not visible");
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page),
				"Welcome text box not visible");
		Assertions.assertEquals("Welcome to the UI Builder! Drag and drop blocks to use in your app.",
				DragAndDropBlocksPageUtils.verifyWelcomeText(page), "Mismatch between the expected and actual message");

		
		DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);

	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logger.info("After ALL: Delete App");
		CommonUtils.deleteAppForCleanup(page, appName);
		logout(page);
	}
	
	private void assertSectionVisible(Page page, String sectionName) {
		Assertions.assertTrue(CatalogAccessPageUtility.userCanSeeSectionUnderSetting(page, sectionName),
				sectionName + " section is not visible");
	}

	private void assertToastMessage(Page page, String expectedToast) {
		Assertions.assertEquals(expectedToast, CatalogAccessPageUtility.getToastMessage(page, expectedToast),
				"Toaster is not matching with expected");
	}

	private void addThenRemoveMember(Page page, String role) {
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, role);
		CatalogAccessPageUtility.searchUserBasedOnRole(page, role);
		SettingsModelPageUtils.deleteAddedMember(page, role);
	}
	
	

	private void assertToggleToastMatches(Page page, Runnable toggleAction, String expectedWord) {
		toggleAction.run();
		String message = CatalogAccessPageUtility.getToasterMessage(page);
		Assertions.assertTrue(message.toLowerCase().matches("successfully made .* " + expectedWord),
				"Expected pattern: Successfully made .* " + expectedWord + ", but got: " + message);
	}

	/**
	 * One drag and drop app through every project-settings check. Replaces four tests that each created their own
	 * app: TC01 (Access Control members), TC02 (Settings tab apps options), TC03 (Access Control general options)
	 * and TC04 (MCP tab sections and copy buttons).
	 */
	@Test
	@DisplayName("TC01-TC04_Drag and drop app settings: MCP tab sections and copy buttons, Access Control members and "
			+ "visibility toggles, publish portal / compile reactors / update app, Delete App section")
	void testDragAndDropAppSettings(@PWPage Page page) {
		CatalogAccessPageUtility.clickOnSettings(page);

		// TC04: MCP tab, every section shows and its copy button copies
		AppWorkbenchUtils.openProjectSettingsTab(page, "MCP");
		assertSectionVisible(page, "Available Tools");
		List<String> sectionNames = Arrays.asList(
				"VS Code (MCP Integration)",
				"Claude Desktop (MCP Server Connection)",
				"Claude with custom backend and MCP (Best for AI Tooling)",
				"OpenAI Codex / CLI Tools (MCP Connection)",
				"Terminal Command (npx mcp-remote)",
				"cURL Command (Manual MCP JSON-RPC Request)",
				"JavaScript (Node.js — fetch / axios)",
				"Python (requests)");
		for (String section : sectionNames) {
			assertSectionVisible(page, section);
			// the copy button confirms with "Copied" (no toast anymore)
			AppSettingsPageUtils.clickOnMcpCopyButton(page, section);
			Assertions.assertTrue(AppSettingsPageUtils.isMcpCodeCopied(page, section),
					"Code was not copied for section: " + section);
		}

		// TC01: Access Control tab, members
		AddFunctionPageUtils.clickOnAccessControl(page);
		assertSectionVisible(page, "Access Settings");
		assertSectionVisible(page, "Pending Requests");
		addThenRemoveMember(page, "Editor");
		addThenRemoveMember(page, "Read");

		// TC03: Access Control tab, visibility toggles
		assertToggleToastMatches(page, () -> CatalogAccessPageUtility.setToggleStateForPrivate(page), "public");
		assertToggleToastMatches(page, () -> CatalogAccessPageUtility.setToggleStateForPrivate(page), "private");
		assertToggleToastMatches(page, () -> CatalogAccessPageUtility.setToggleStateForNonDiscovrable(page),
				"discoverable");
		assertToggleToastMatches(page, () -> CatalogAccessPageUtility.setToggleStateForNonDiscovrable(page),
				"undiscoverable");

		// TC02: Settings tab; the portal is published from the Portal section (no "enable publishing" toggle)
		AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.PORTAL_SECTION);
		Assertions.assertTrue(AppSettingsPageUtils.isCardVisible(page, "Portal"), "Portal section is not visible");
		Assertions.assertTrue(AppSettingsPageUtils.clickOnPublishPortalButton(page),
				"Publish Portal button is not enabled");
		assertToastMessage(page, "Published the portal");

		// reactors are compiled and deployed in one step
		AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.REACTORS_SECTION);
		Assertions.assertTrue(AppSettingsPageUtils.isCardVisible(page, "Reactors"), "Reactors section is not visible");
		AppSettingsPageUtils.clickOnCompileAndDeployReactors(page);
		assertToastMessage(page, "Compiled and deployed the reactors to every server");

		AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.IMPORT_EXPORT_SECTION);
		Assertions.assertTrue(AppSettingsPageUtils.isCardVisible(page, "Update App"),
				"Update App section is not visible");
		AppSettingsPageUtils.selectFileToUpdateApp(page, "dummy-pdf.pdf");
		Assertions.assertTrue(AppSettingsPageUtils.isUpdateAppButtonEnabled(page),
				"Update button is not enabled after selecting a file");

		// TC03: deleting the app moved from Access Control to the Settings tab's Dangerous section (the app itself
		// is deleted by the cleanup)
		AppSettingsPageUtils.openSection(page, AppSettingsPageUtils.DANGEROUS_SECTION);
		Assertions.assertTrue(AppSettingsPageUtils.isCardVisible(page, "Delete App"),
				"Delete App section is not visible on the Settings page");
	}
}
