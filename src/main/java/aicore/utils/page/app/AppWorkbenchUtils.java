package aicore.utils.page.app;


import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;

/**
 * The app editor workbench (blocks / code apps): panels docked on the left / right / bottom rails
 * are opened and closed by their rail tab ({@code workbench-tab-{panelId}}).
 */
public class AppWorkbenchUtils {

	private static final Logger logger = LogManager.getLogger(AppWorkbenchUtils.class);

	/** Rail or tab-strip tab of a workbench panel; replace {panelId} */
	public static final String WORKBENCH_TAB_TEST_ID = "workbench-tab-{panelId}";
	private static final String WORKBENCH_TAB_CSS = "[role='tab'][data-testid^='workbench-tab-']";

	/** Body of a workbench panel; replace {panelId} */
	public static final String PANEL_HOST_TEST_ID = "workbench-panel-host-{panelId}";

	// panel ids of the blocks app workbench
	public static final String BLOCKS_PANEL = "blocks-menu";
	public static final String LAYERS_PANEL = "blocks-layers";
	public static final String VARIABLES_PANEL = "blocks-variables";
	public static final String NOTEBOOKS_PANEL = "blocks-notebook-explorer";
	public static final String BLOCK_SETTINGS_PANEL = "blocks-selected";
	public static final String EXPORT_PANEL = "blocks-export";
	public static final String FILES_PANEL = "file-explorer";
	public static final String TERMINAL_PANEL = "project-terminal";

	/** Settings button on the workbench rail; opens the project settings panel */
	public static final String PROJECT_SETTINGS_TOGGLE_TEST_ID = "workbench-project-settings-toggle";
	/** Tabs of the project settings panel (Overview, MCP, Access Control, Settings, ...); replace {tabName} */
	public static final String PROJECT_SETTINGS_TAB_TEST_ID = "appDetail-{tabName}-tab";

	/** Opens the app's settings panel in the editor (no-op when it is already shown). */
	@Step("Open app settings in the editor")
	public static void openProjectSettings(Page page) {
		Locator overviewTab = page.getByTestId(PROJECT_SETTINGS_TAB_TEST_ID.replace("{tabName}", "Overview"));
		Locator toggle = page.getByTestId(PROJECT_SETTINGS_TOGGLE_TEST_ID);
		// the toggle closes the panel when the workbench already counts it as shown (e.g. a layout
		// restored from an earlier session), so click it again when the first click hid it
		for (int attempt = 0; attempt < 2 && !overviewTab.isVisible(); attempt++) {
			Waits.waitForElementClickable(toggle);
			toggle.click();
			try {
				overviewTab.waitFor(new Locator.WaitForOptions().setTimeout(5000));
			} catch (PlaywrightException e) {
				logger.info("Settings panel not shown after toggling, toggling again");
			}
		}
		Waits.waitForElementVisible(overviewTab);
	}

	/** Opens the app settings panel and selects one of its tabs, e.g. "Access Control". */
	@Step("Open app settings tab {tabName}")
	public static void openProjectSettingsTab(Page page, String tabName) {
		openProjectSettings(page);
		Locator tab = page.getByTestId(PROJECT_SETTINGS_TAB_TEST_ID.replace("{tabName}", tabName));
		Waits.waitForElementClickable(tab);
		tab.click();
		PlaywrightAssertions.assertThat(tab).hasAttribute("aria-selected", "true");
	}

	/** Panel id for a rail tab name as shown in the UI ("Blocks", "Layers", "Block Settings", ...). */
	public static String panelIdForName(String name) {
		switch (name) {
		case "Blocks":
			return BLOCKS_PANEL;
		case "Layers":
			return LAYERS_PANEL;
		case "Variables":
			return VARIABLES_PANEL;
		case "Notebook":
		case "Notebooks":
			return NOTEBOOKS_PANEL;
		case "Files":
			return FILES_PANEL;
		case "Block Settings":
			return BLOCK_SETTINGS_PANEL;
		case "Export":
			return EXPORT_PANEL;
		case "Terminal":
			return TERMINAL_PANEL;
		default:
			throw new IllegalArgumentException("Unknown workbench panel: " + name);
		}
	}

	/**
	 * Designer tab of an app page, e.g. "page-1". Tabs are labelled with the page name; only the
	 * seeded page-1 tab has a predictable panel id, so the tab is found by its label.
	 */
	public static Locator getDesignerTab(Page page, String pageName) {
		return page.locator(WORKBENCH_TAB_CSS)
				// page names are plain ids such as "page-2", safe to use as an anchored pattern
				.filter(new Locator.FilterOptions().setHasText(Pattern.compile("^" + pageName + "$"))).first();
	}

	public static Locator getPanelTab(Page page, String panelId) {
		return page.getByTestId(WORKBENCH_TAB_TEST_ID.replace("{panelId}", panelId));
	}

	/** Body of a workbench panel (present while the panel is shown). */
	public static Locator getPanel(Page page, String panelId) {
		return page.getByTestId(PANEL_HOST_TEST_ID.replace("{panelId}", panelId));
	}

	public static boolean isPanelOpen(Page page, String panelId) {
		return "true".equals(getPanelTab(page, panelId).getAttribute("aria-selected"));
	}

	/** Opens the panel (no-op when it is already open). */
	@Step("Open workbench panel {panelId}")
	public static void openPanel(Page page, String panelId) {
		Locator tab = getPanelTab(page, panelId);
		Waits.waitForElementVisible(tab);
		if (!isPanelOpen(page, panelId)) {
			tab.click();
			// the panel body is shown once the panel is active in a measured slot
			Waits.waitForElementVisible(getPanel(page, panelId));
		}
		logger.info("Workbench panel {} open", panelId);
	}

	/** Closes the panel (no-op when it is already closed). */
	@Step("Close workbench panel {panelId}")
	public static void closePanel(Page page, String panelId) {
		Locator tab = getPanelTab(page, panelId);
		if (tab.isVisible() && isPanelOpen(page, panelId)) {
			tab.click();
			Waits.waitForElementHidden(getPanel(page, panelId));
		}
	}
}
