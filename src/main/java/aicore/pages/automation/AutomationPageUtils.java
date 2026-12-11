package aicore.pages.automation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;

/**
 * The automation catalog and editor: an automation is a workflow of steps on a canvas, starting at a Start node. A
 * new step is added from the "+" handle of the step before it and configured in the Inspector panel; Run shows each
 * step's result in the Run details panel.
 */
public final class AutomationPageUtils {
	private static final Logger logger = LogManager.getLogger(AutomationPageUtils.class);

	// catalog and the New Automation dialog (shared with new apps)
	private static final String CREATE_BUTTON_TEST_ID = "ProjectPage-create-new-app-btn";
	private static final String NAME_TEXTBOX_TEST_ID = "newAppModal-textField-name";
	private static final String CREATE_CONFIRM_BUTTON_TEST_ID = "newAppModal-create-btn";

	// editor
	private static final String EDITOR_PANEL_TEST_ID = "workbench-panel-host-automation-editor";
	private static final String INSPECTOR_PANEL_TEST_ID = "workbench-panel-host-automation-inspector";
	private static final String RUN_DETAILS_PANEL_TEST_ID = "workbench-panel-host-automation-trace";
	/** Canvas nodes; each step's test id is rf__node-{type}-{uuid}, the start node's rf__node-start */
	private static final String NODE_CSS = "[data-testid^='rf__node-']";
	private static final String START_NODE_TEST_ID = "rf__node-start";
	private static final String ADD_STEP_HANDLE_CSS = "[aria-label='Add node or drag to connect']";
	/** An entry of the engine picker; replace {engineId} */
	private static final String ENGINE_OPTION_CSS = "[role=option][data-value='{engineId}']";
	private static final String RUN_COMPLETED_TEXT = "Run completed successfully.";
	private static final String NO_ROWS_TEXT = "No rows";
	private static final double RUN_TIMEOUT_MS = 60_000;

	// catalog card: its Actions menu, and the menu item and confirm button that delete it; replace {name}
	private static final String CARD_ACTIONS_LABEL = "Actions for {name}";
	private static final String DELETE_LABEL = "Delete";

	// step names in the "Add a workflow node" menu
	public static final String QUERY_DATABASE_STEP = "Query database";
	public static final String DELETE_DATABASE_ROWS_STEP = "Delete database rows";

	private AutomationPageUtils() {
	}

	/**
	 * In the automation catalog: creates an automation with this name and waits for its editor. Returns the
	 * automation's id.
	 */
	@Step("Create automation {name}")
	public static String createAutomation(Page page, String name) {
		Locator create = page.getByTestId(CREATE_BUTTON_TEST_ID);
		Waits.waitForElementClickable(create);
		create.click();
		page.getByTestId(NAME_TEXTBOX_TEST_ID).fill(name);
		page.getByTestId(CREATE_CONFIRM_BUTTON_TEST_ID).click();
		page.waitForURL(Pattern.compile("#/automation/[^/]+/edit$"));
		AICorePageUtils.waitFor(page.getByTestId(START_NODE_TEST_ID));
		String id = page.url().replaceFirst(".*#/automation/([^/]+)/edit$", "$1");
		logger.info("Created automation {} ({})", name, id);
		return id;
	}

	/** The Start node of the workflow */
	public static Locator startNode(Page page) {
		return page.getByTestId(START_NODE_TEST_ID);
	}

	/**
	 * Adds a step after {@code previous} (from its "+" handle) and returns the new step's node; the new step is
	 * selected, so its form is open in the Inspector
	 */
	@Step("Add step {stepName}")
	public static Locator addStepAfter(Page page, Locator previous, String stepName) {
		List<String> before = nodeTestIds(page);
		previous.locator(ADD_STEP_HANDLE_CSS).click();
		// each menu entry is a button named by the step's label followed by its description
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(Pattern.compile("^" + CommonUtils.escapeForJsRegex(stepName))))
				.click();
		Locator nodes = page.getByTestId(EDITOR_PANEL_TEST_ID).locator(NODE_CSS);
		page.waitForCondition(() -> nodes.count() > before.size());
		List<String> after = nodeTestIds(page);
		after.removeAll(before);
		if (after.size() != 1) {
			throw new IllegalStateException("Expected one new step after adding " + stepName + ", found " + after);
		}
		logger.info("Added step {} ({})", stepName, after.get(0));
		return page.getByTestId(after.get(0));
	}

	private static List<String> nodeTestIds(Page page) {
		List<String> ids = new ArrayList<>();
		for (Object id : (List<?>) page.getByTestId(EDITOR_PANEL_TEST_ID).locator(NODE_CSS)
				.evaluateAll("nodes => nodes.map(n => n.getAttribute('data-testid'))")) {
			ids.add(String.valueOf(id));
		}
		return ids;
	}

	/**
	 * In the Inspector of the selected database step (query, insert, update or delete): picks the database and sets
	 * the SQL
	 */
	@Step("Configure the database step: {sql}")
	public static void configureDatabaseStep(Page page, String databaseId, String sql) {
		Locator inspector = page.getByTestId(INSPECTOR_PANEL_TEST_ID);
		Locator enginePicker = inspector.locator("button[role=combobox]").first();
		Waits.waitForElementClickable(enginePicker);
		enginePicker.click();
		page.locator(ENGINE_OPTION_CSS.replace("{engineId}", databaseId)).click();
		inspector.getByRole(AriaRole.TEXTBOX, new Locator.GetByRoleOptions().setName("Query")).fill(sql);
	}

	/** Saves the workflow and waits for the server to store it */
	@Step("Save the automation")
	public static void save(Page page) {
		page.waitForResponse(r -> r.url().contains("runPixel") && r.request().postData() != null
				&& r.request().postData().contains("SaveAutomation"),
				() -> page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save").setExact(true)).click());
	}

	/** Runs the workflow and waits until the Run details report that the run completed */
	@Step("Run the automation")
	public static void run(Page page) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Run").setExact(true)).click();
		Locator completed = page.getByTestId(RUN_DETAILS_PANEL_TEST_ID).getByText(RUN_COMPLETED_TEXT);
		completed.waitFor(new Locator.WaitForOptions().setTimeout(RUN_TIMEOUT_MS));
	}

	/**
	 * In the Run details of the latest run: the rows a step returned, as column name to value; empty when the step
	 * returned none.
	 *
	 * @param stepPosition the step's position in the run, counting Start as 1 (as the Run details list them)
	 */
	@Step("Read the run output of step {stepPosition}. {stepName}")
	public static List<Map<String, String>> getStepOutputRows(Page page, int stepPosition, String stepName) {
		Locator runDetails = page.getByTestId(RUN_DETAILS_PANEL_TEST_ID);
		runDetails.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions()
				.setName(Pattern.compile("^" + stepPosition + "\\. " + CommonUtils.escapeForJsRegex(stepName)))).click();
		Locator table = runDetails.locator("table");
		Locator noRows = runDetails.getByText(NO_ROWS_TEXT, new Locator.GetByTextOptions().setExact(true));
		AICorePageUtils.waitFor(table.or(noRows).first());
		List<Map<String, String>> rows = new ArrayList<>();
		if (!table.isVisible()) {
			return rows;
		}
		List<String> headers = table.locator("thead th").allInnerTexts();
		for (Locator row : table.locator("tbody tr").all()) {
			List<String> cells = row.locator("td").allInnerTexts();
			Map<String, String> values = new LinkedHashMap<>();
			for (int i = 0; i < headers.size() && i < cells.size(); i++) {
				values.put(headers.get(i).trim(), cells.get(i).trim());
			}
			rows.add(values);
		}
		return rows;
	}

	/**
	 * Goes to the automation catalog (main menu), finds the automation, and deletes it from its card's Actions menu
	 * (Delete, then confirm). Waits for the server to delete it and for the card to go away.
	 */
	@Step("Delete automation {name} from the catalog")
	public static void deleteAutomation(Page page, String name) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAutomation(page);
		AppPageUtils.searchApp(page, name, "");
		Locator card = AppPageUtils.getAppCard(page, name);
		Locator actions = card.getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(CARD_ACTIONS_LABEL.replace("{name}", name)).setExact(true));
		Waits.waitForElementClickable(actions);
		actions.click();
		page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions().setName(DELETE_LABEL).setExact(true)).click();
		Locator confirm = page.getByRole(AriaRole.DIALOG)
				.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(DELETE_LABEL).setExact(true));
		Waits.waitForElementClickable(confirm);
		page.waitForResponse(r -> r.url().contains("runPixel") && r.request().postData() != null
				&& r.request().postData().contains("DeleteProject"), confirm::click);
		card.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
		logger.info("Deleted automation {}", name);
	}
}
