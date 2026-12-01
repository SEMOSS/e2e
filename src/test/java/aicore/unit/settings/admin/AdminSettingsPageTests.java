package aicore.unit.settings.admin;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import aicore.utils.settings.ResourceGovernancePageUtils;
import aicore.utils.settings.SettingsPageUtils;

public class AdminSettingsPageTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenSettings(page);
		SettingsPageUtils.clickOnAdminButton(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	// The per-type tiles ("App, Agent, & Skill Settings", "Database Settings", "Function Settings",
	// "Model Settings", "Storage Settings", "Vector Settings") were replaced by "Resource Governance";
	// testResourceGovernanceTypes checks that each of those types is still administered there.
	@ParameterizedTest(name = "Verify tile is visible: {0}")
	@ValueSource(strings = {
		"Resource Governance",
		"Jobs",
		"Member Settings",
		"Team Permissions",
		"Configuration",
		"Admin Query",
		"My Profile"
	})
	void testSettingOptions(String tileName, @PWPage Page page) {
		boolean isTileVisible = SettingsPageUtils.checkCardVisible(page, tileName);
		assertTrue(isTileVisible, "Tile not visible: " + tileName);
	}

	/** The types of the former per-type tiles: apps, agents and skills, then each engine type */
	@ParameterizedTest(name = "Resource Governance lists type: {0}")
	@ValueSource(strings = { "Code", "Blocks", "Agent", "Skill", "Database", "Function", "Model", "Storage", "Vector",
			"Guardrail" })
	void testResourceGovernanceTypes(String typeLabel, @PWPage Page page) {
		ResourceGovernancePageUtils.openResourceGovernance(page);
		ResourceGovernancePageUtils.selectType(page, typeLabel);
		assertThat(ResourceGovernancePageUtils.getTypeSelect(page)).containsText(typeLabel);
		assertThat(ResourceGovernancePageUtils.getSearchBox(page, typeLabel)).isVisible();
	}

	@Test
	void testSearch(@PWPage Page page) {
		// was "mod" for "Model Settings"; no tile has "mod" in its title any more
		SettingsModelPageUtils.clickOnSearchBox(page, "resource");
		String tileName = ResourceGovernancePageUtils.RESOURCE_GOVERNANCE_CARD;
		boolean isTileVisible = SettingsPageUtils.checkCardVisible(page, tileName);
		assertTrue(isTileVisible, "Tile not visible: " + tileName);
		assertThat(SettingsPageUtils.getCard(page, "Jobs")).isHidden();
	}
}
