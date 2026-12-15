package aicore.unit.settings.admin;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.ResourceGovernancePageUtils;
import aicore.utils.settings.SettingAdminThemeUtils;
import aicore.utils.settings.SettingsPageUtils;

public class AdminSettingsPageTests extends AbstractPlaywrightTestBase {

	// The per-type tiles ("App, Agent, & Skill Settings", "Database Settings", "Function Settings",
	// "Model Settings", "Storage Settings", "Vector Settings") were replaced by "Resource Governance";
	// the Resource Governance section checks that each of those types is still administered there.
	private static final List<String> TILES = List.of("Resource Governance", "Jobs", "Member Settings",
			"Team Permissions", "Configuration", "Admin Query", "My Profile");

	/** The types of the former per-type tiles: apps, agents and skills, then each engine type */
	private static final List<String> RESOURCE_GOVERNANCE_TYPES = List.of("Code", "Blocks", "Agent", "Skill",
			"Database", "Function", "Model", "Storage", "Vector", "Guardrail");

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		openAdminSettings(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	/**
	 * The admin settings pages after one login (replaces testSettingOptionsAndSearch, testResourceGovernanceTypes and
	 * AdminThemePageTests#testPageLoad / #testCreateAdminTheme). One section per former test, in order; the first
	 * failure ends the test. Each later section opens Settings afresh.
	 */
	@Test
	@DisplayName("Admin settings: tiles and search, Resource Governance types, Admin Theme page load, create and "
			+ "delete an admin theme")
	void testAdminSettingsPages(@PWPage Page page) {
		Steps.run(Steps.step("Tiles and search", () -> settingOptionsAndSearch(page)),
				Steps.step("Resource Governance types", () -> {
					openAdminSettings(page);
					resourceGovernanceTypes(page);
				}), Steps.step("Admin Theme page load", () -> {
					openAdminTheme(page);
					adminThemePageLoad(page);
				}), Steps.step("Create and delete an admin theme", () -> {
					openAdminTheme(page);
					createAndDeleteAdminTheme(page);
				}));
	}

	/** Main menu > Settings with admin mode on */
	private void openAdminSettings(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		SettingsPageUtils.clickOnAdminButton(page);
	}

	private void openAdminTheme(Page page) {
		openAdminSettings(page);
		SettingsPageUtils.clickOnCard(page, "Admin Theme");
	}

	/** Every admin tile is shown, then searching filters the tiles */
	private void settingOptionsAndSearch(Page page) {
		for (String tileName : TILES) {
			assertTrue(SettingsPageUtils.checkCardVisible(page, tileName), "Tile not visible: " + tileName);
		}
		// was "mod" for "Model Settings"; no tile has "mod" in its title any more
		SettingsModelPageUtils.clickOnSearchBox(page, "resource");
		String tileName = ResourceGovernancePageUtils.RESOURCE_GOVERNANCE_CARD;
		boolean isTileVisible = SettingsPageUtils.checkCardVisible(page, tileName);
		assertTrue(isTileVisible, "Tile not visible: " + tileName);
		assertThat(SettingsPageUtils.getCard(page, "Jobs")).isHidden();
	}

	/** Resource Governance lists each type, checked in order; the first missing type ends the test */
	private void resourceGovernanceTypes(Page page) {
		ResourceGovernancePageUtils.openResourceGovernance(page);
		Steps.forEachCase(RESOURCE_GOVERNANCE_TYPES, typeLabel -> typeLabel, typeLabel -> {
			ResourceGovernancePageUtils.selectType(page, typeLabel);
			assertThat(ResourceGovernancePageUtils.getTypeSelect(page)).containsText(typeLabel);
			assertThat(ResourceGovernancePageUtils.getSearchBox(page, typeLabel)).isVisible();
		});
	}

	/** The former AdminThemePageTests#testPageLoad */
	private void adminThemePageLoad(Page page) {
		boolean isTitleDisplay = SettingAdminThemeUtils.verifyPageTitleIsDisplay(page, "Admin Theme");
		Assertions.assertTrue(isTitleDisplay, "Page title is not displayed as expected.");

		boolean isBreadcrumbDisplay = SettingAdminThemeUtils.verifyBreadcrumbIsDisplay(page, "Admin Theme");
		Assertions.assertTrue(isBreadcrumbDisplay, "Breadcrumb is not displayed as expected.");

		String optionName = "Admin On";
		boolean isOptionVisible = SettingAdminThemeUtils.verifyAdminOptionIsDisplay(page, optionName);
		Assertions.assertTrue(isOptionVisible, "Option '" + optionName + "' is not visible in the dropdown.");

		boolean isSubtitleDisplay = SettingAdminThemeUtils.verifySubtitleIsDisplay(page,
				"Update theming for the instance");
		Assertions.assertTrue(isSubtitleDisplay, "Subtitle is not displayed as expected.");

		boolean isDropdownVisible = SettingAdminThemeUtils.verifyDropdownIsDisplay(page);
		Assertions.assertTrue(isDropdownVisible, "Dropdown '" + "' is not visible.");

		String buttonName = "Activate";
		boolean isButtonVisible = SettingAdminThemeUtils.verifyButtonIsDisplay(page, buttonName);
		Assertions.assertTrue(isButtonVisible, "Button '" + buttonName + "' is not visible.");

		buttonName = "Delete";
		isButtonVisible = SettingAdminThemeUtils.verifyButtonIsDisplay(page, buttonName);
		Assertions.assertTrue(isButtonVisible, "Button '" + buttonName + "' is not visible.");

		buttonName = "New Theme";
		isButtonVisible = SettingAdminThemeUtils.verifyButtonIsDisplay(page, buttonName);
		Assertions.assertTrue(isButtonVisible, "Button '" + buttonName + "' is not visible.");

		// the theme editor (name, JSON editor, save) only shows for a selected or new theme
		SettingAdminThemeUtils.clickOnButton(page, "New Theme");

		String inputFieldName = "Name";
		boolean isInputFieldVisible = SettingAdminThemeUtils.verifyInputFieldIsDisplay(page, inputFieldName);
		Assertions.assertTrue(isInputFieldVisible, "Input field '" + inputFieldName + "' is not visible.");

		String editorSectionName = "JSON";
		boolean isEditorSectionVisible = SettingAdminThemeUtils.verifyJsonEditorSectionIsDisplay(page,
				editorSectionName);
		Assertions.assertTrue(isEditorSectionVisible, "Editor section '" + editorSectionName + "' is not visible.");

		// a new theme is saved with "Create" (an existing one with "Save")
		buttonName = "Create";
		isButtonVisible = SettingAdminThemeUtils.verifyButtonIsDisplay(page, buttonName);
		Assertions.assertTrue(isButtonVisible, "Button '" + buttonName + "' is not visible.");

		SettingAdminThemeUtils.clickOnButton(page, "Cancel");
	}

	/** The former AdminThemePageTests#testCreateAdminTheme */
	private void createAndDeleteAdminTheme(Page page) {
		String buttonName = "New Theme";
		SettingAdminThemeUtils.clickOnButton(page, buttonName);

		String themeName = "Test Theme " + CommonUtils.getTimeStampName();
		SettingAdminThemeUtils.enterThemeName(page, themeName);

		buttonName = "Create";
		SettingAdminThemeUtils.clickCreateButton(page, buttonName);

		String expectedMessage = "Theme created successfully";
		boolean isToastVisible = SettingAdminThemeUtils.verifyToastMessage(page, expectedMessage);
		Assertions.assertTrue(isToastVisible, "Expected toast message '" + expectedMessage + "' is not visible.");

		// delete theme
		buttonName = "Delete";
		SettingAdminThemeUtils.clickOnButton(page, buttonName);

		expectedMessage = "Theme deleted";
		isToastVisible = SettingAdminThemeUtils.verifyToastMessage(page, expectedMessage);
		Assertions.assertTrue(isToastVisible, "Expected toast message '" + expectedMessage + "' is not visible.");
	}
}
