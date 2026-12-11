package aicore.utils.settings;

import java.util.Locale;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.utils.AICorePageUtils;

/**
 * Settings > Resource Governance (admins, in admin mode; features/resource-governance/*): routes
 * /settings/resources/:type/:id. It replaced the per-type settings pages ("Database Settings",
 * "Model Settings", ..., "App, Agent, &amp; Skill Settings").
 *
 * The left panel has a Type dropdown (project types: Code, Blocks, Insight, Agent, Skill, Notebook,
 * Automation; engine types: Database, Model, Storage, Function, Vector, Guardrail), a search box
 * ("Search {type} projects" / "Search {type} engines") and the list of that type's resources. The
 * right panel shows the resource that is open (Access, Apps, Engines, Effective Permissions,
 * Requests, Visibility, Audit Trail, SMSS and Usage Limits tabs).
 */
public class ResourceGovernancePageUtils {

	/** Card of the Settings page */
	public static final String RESOURCE_GOVERNANCE_CARD = "Resource Governance";
	/** The Type dropdown's trigger (a combobox without an accessible name) reads "Type {label}" */
	private static final String SELECT_TRIGGER_CSS = "[data-slot='select-trigger']";
	private static final Pattern TYPE_SELECT_TEXT = Pattern.compile("^Type");
	private static final String ENGINE_TYPES = "Database Model Storage Function Vector Guardrail";

	/** Opens Resource Governance from the Settings page (admin mode must be on) */
	public static void openResourceGovernance(Page page) {
		SettingsPageUtils.clickOnCard(page, RESOURCE_GOVERNANCE_CARD);
		AICorePageUtils.waitFor(getTypeSelect(page));
	}

	public static Locator getTypeSelect(Page page) {
		return page.locator(SELECT_TRIGGER_CSS).filter(new Locator.FilterOptions().setHasText(TYPE_SELECT_TEXT));
	}

	/** Chooses a type in the Type dropdown, by its label, e.g. "Vector" or "Agent" */
	public static void selectType(Page page, String typeLabel) {
		Locator typeSelect = getTypeSelect(page);
		AICorePageUtils.waitFor(typeSelect);
		typeSelect.click();
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(typeLabel).setExact(true));
		AICorePageUtils.waitFor(option);
		option.click();
		AICorePageUtils.waitFor(getSearchBox(page, typeLabel));
	}

	/** Closes the Type dropdown's options if they are open (e.g. after a type was not offered) */
	public static void closeTypeOptions(Page page) {
		if (page.getByRole(AriaRole.LISTBOX).first().isVisible()) {
			page.keyboard().press("Escape");
		}
	}

	/** Search box of the list of the type's resources, labelled e.g. "Search vector engines" */
	public static Locator getSearchBox(Page page, String typeLabel) {
		String noun = ENGINE_TYPES.contains(typeLabel) ? "engines" : "projects";
		return page.getByLabel("Search " + typeLabel.toLowerCase(Locale.ROOT) + " " + noun,
				new Page.GetByLabelOptions().setExact(true));
	}

	/** Filters the list of the type's resources by name (the list reloads once typing pauses) */
	public static void searchResource(Page page, String typeLabel, String resourceName) {
		Locator searchBox = getSearchBox(page, typeLabel);
		AICorePageUtils.waitFor(searchBox);
		searchBox.fill(resourceName);
	}

	/** A resource in the list of the type's resources (labelled with the type), by its name */
	public static Locator getResource(Page page, String typeLabel, String resourceName) {
		return page.getByRole(AriaRole.LIST, new Page.GetByRoleOptions().setName(typeLabel).setExact(true))
				.getByRole(AriaRole.BUTTON)
				.filter(new Locator.FilterOptions().setHasText(resourceName));
	}
}
