package aicore.utils.page.app;

import aicore.utils.AICorePageUtils;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.Position;
import com.microsoft.playwright.options.WaitForSelectorState;
import aicore.utils.waitLayer.Waits;
import java.util.Map;

/** Block Settings Tools tab of a chart block: tool options, axis/value-label/bar-style/title/resizing settings, colour pickers, conditional display. */
public final class ChartToolsPageUtils {

	private ChartToolsPageUtils() {
	}

	// Bookmark app
	// App section


	// Bar Chart tool
	private static final String BARCHART_ISVISIBLE_XPATH = DragAndDropBlocksPageUtils.CHART_XPATH;

	/** "Show Block" select of the chart's Conditional tool */
	private static final String SHOW_BLOCK_SELECT_TEST_ID = "selectInputSettings-Show-Block-e-chart--1-select";

	private static final String TOOLS_TAB_XPATH = "//button[normalize-space()='Tools']";

	/** Each Tools-tab entry is a button showing its label; clicking it toggles that tool's settings */
	private static final String CHART_TOOL_NAME_XPATH = "//button[.//span[normalize-space()='{toolName}']]";

	private static final String ADD_CUSTOM_COLOR_PALETTE_XPATH = "//button[normalize-space()='+ Add Custom Color Palette']";

	/** Opens a colour picker (chart tool "Select Colour" setting, custom palette colours) */
	private static final String SELECT_COLOUR_BUTTON_XPATH = "//button[@aria-label='select colour']";

	private static final String COLOR_INPUT_XPATH = "//input[@type='color']";

	private static final String COLOR_CHECK_ICON_XPATH = "//button[.//*[contains(@class,'lucide-check')]]";

	private static final String ADD_COLOR_XPATH = "//button[normalize-space()='Add']";

	private static final String ADDED_COLOR_PALETTE_XPATH = "//div[normalize-space()='MyPalette']";

	// Chart tool settings: each control is rendered next to a caption (span/label) holding its name
	private static final String TOOL_CAPTION_XPATH = "//*[self::span or self::label][normalize-space()='{label}']";

	private static final String TOOL_SWITCH_XPATH = TOOL_CAPTION_XPATH + "/preceding-sibling::button[@role='switch']";

	/** Input or select trigger directly below the caption */
	private static final String TOOL_FIELD_XPATH = TOOL_CAPTION_XPATH + "/following-sibling::*[1]";

	private static final String TOOL_SLIDER_XPATH = TOOL_FIELD_XPATH + "/descendant-or-self::*[@role='slider']";

	// Captions of the bar chart tool settings
	private static final String SHOW_AXIS_TITLE_LABEL = "Show Axis Title";

	private static final String SET_AXIS_TITLE_LABEL = "Set Axis Title";

	private static final String AXIS_TITLE_FONT_SIZE_LABEL = "Edit Axis Title Font Size";

	private static final String AXIS_GAP_LABEL = "Axis Gap";

	private static final String AXIS_LABEL_FONT_SIZE_LABEL = "Edit Label Font Size:";

	private static final String AXIS_SHOW_LABELS_LABEL = "Show {axis} Labels";

	private static final String AXIS_ROTATE_VALUES_LABEL = "Rotate {axis} Values:";

	private static final String AXIS_LINE_TICKS_LABEL = "Show {axis} Line Ticks";

	private static final String AXIS_ZOOM_LABEL = "Show / Hide {axis} Zoom";

	private static final String SHOW_VALUE_LABELS_LABEL = "Show Value Labels";

	private static final String VALUE_LABEL_POSITION_LABEL = "Position";

	private static final String VALUE_LABEL_ROTATE_LABEL = "Rotate Label (In Degrees)";

	private static final String SELECT_ALIGNMENT_LABEL = "Select Alignment";

	private static final String VALUE_LABEL_FONT_LABEL = "Select Font";

	private static final String VALUE_LABEL_FONT_SIZE_LABEL = "Select Font Size (Default: 12)";

	private static final String SELECT_FONT_WEIGHT_LABEL = "Select Font Weight";

	private static final String BAR_WIDTH_LABEL = "Bar Width";

	private static final String SHOW_TITLE_LABEL = "Show Title";

	private static final String TITLE_NAME_LABEL = "Title Name";

	private static final String TITLE_TEXT_SIZE_LABEL = "Text Size";

	private static final String TITLE_FONT_FAMILY_LABEL = "Select Font Family";

	private static final String SHOW_LEGEND_LABEL = "Show Legend";

	private static final String LEGEND_TOOL_NAME = "Legend";

	/** Hex values for the colour names used by the chart tool tests */
	private static final Map<String, String> TOOL_COLOURS = Map.of("black", "#000000", "blue", "#4A90E2");

	// chart Resizing tool: Height / Width amount input
	private static final String RESIZE_INPUT_XPATH = DragAndDropBlocksPageUtils.BASE_SETTING_SECTION_XPATH + "//input";

	// bar chart tool
	/** Block Settings panel, which hosts the chart's Data / Tools / JSON tabs */
	private static Locator blockSettingsPanel(Page page) {
		return AppWorkbenchUtils.getPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
	}

	private static Locator toolSwitch(Page page, String label) {
		return blockSettingsPanel(page).locator(TOOL_SWITCH_XPATH.replace("{label}", label));
	}

	private static Locator toolField(Page page, String label) {
		return blockSettingsPanel(page).locator(TOOL_FIELD_XPATH.replace("{label}", label));
	}

	/** Turns the switch captioned {@code label} on or off */
	private static void setToolSwitch(Page page, String label, boolean on) {
		Locator toggle = toolSwitch(page, label);
		AICorePageUtils.waitFor(toggle);
		if (Boolean.parseBoolean(toggle.getAttribute("aria-checked")) != on) {
			toggle.click();
		}
	}

	private static void fillToolField(Page page, String label, String value) {
		Locator input = toolField(page, label);
		AICorePageUtils.waitFor(input);
		input.fill(value);
	}

	/** Opens the select captioned {@code label} and picks {@code option} */
	private static void selectToolOption(Page page, String label, String option) {
		Locator trigger = toolField(page, label);
		AICorePageUtils.waitFor(trigger);
		trigger.click();
		Locator optionLocator = page.getByRole(AriaRole.OPTION,
				new Page.GetByRoleOptions().setName(option).setExact(true));
		AICorePageUtils.waitFor(optionLocator);
		optionLocator.click();
	}

	/** Moves the slider captioned {@code label} to {@code value} with the arrow keys */
	private static void setToolSlider(Page page, String label, String value) {
		Locator thumb = blockSettingsPanel(page).locator(TOOL_SLIDER_XPATH.replace("{label}", label));
		AICorePageUtils.waitFor(thumb);
		double target = Double.parseDouble(value);
		thumb.focus();
		for (int i = 0; i < 1000; i++) {
			double current = Double.parseDouble(thumb.getAttribute("aria-valuenow"));
			if (current == target) {
				return;
			}
			thumb.press(current < target ? "ArrowRight" : "ArrowLeft");
		}
		throw new AssertionError("Could not move slider '" + label + "' to " + value);
	}

	/** The hex code the tools' "Select Colour" setting is given for a colour name such as "blue" (or the value itself) */
	public static String toolColourHex(String colour) {
		return TOOL_COLOURS.getOrDefault(colour.toLowerCase(), colour);
	}

	/** Picks a colour (a name from TOOL_COLOURS or a hex code) in the open tool's "Select Colour" setting */
	private static void selectToolColour(Page page, String colour) {
		blockSettingsPanel(page).locator(SELECT_COLOUR_BUTTON_XPATH).click();
		Locator colorInput = page.locator(DragAndDropBlocksPageUtils.POPOVER_CONTENT_XPATH + COLOR_INPUT_XPATH);
		AICorePageUtils.waitFor(colorInput);
		colorInput.fill(TOOL_COLOURS.getOrDefault(colour.toLowerCase(), colour));
		page.keyboard().press("Escape");
	}

	public static void clickOnToolTab(Page page) {
		Locator toolsTab = blockSettingsPanel(page).locator(TOOLS_TAB_XPATH);
		AICorePageUtils.waitFor(toolsTab);
		toolsTab.click();
	}

	public static void applyConditional(Page page, String value) {
		page.getByTestId(SHOW_BLOCK_SELECT_TEST_ID).click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value)).click();
	}

	public static boolean isBarChartVisible(Page page) {
		Locator chart = page.locator(BARCHART_ISVISIBLE_XPATH);
		// anchor: the Show Block select shows the value just picked at once, while the block gets it after
		// a 300ms debounce. Wait (bounded) for the chart to follow that value, then report its actual state
		String shown = page.getByTestId(SHOW_BLOCK_SELECT_TEST_ID).innerText().trim();
		WaitForSelectorState expected = "false".equalsIgnoreCase(shown) ? WaitForSelectorState.HIDDEN
				: WaitForSelectorState.VISIBLE;
		try {
			chart.waitFor(new Locator.WaitForOptions().setState(expected).setTimeout(Waits.SHORT_TIMEOUT));
		} catch (TimeoutError e) {
			// the chart did not follow the setting: fall through and report what is shown
		}
		return chart.isVisible();
	}

	public static boolean performAddColor(Page page) {
		page.locator(ADD_CUSTOM_COLOR_PALETTE_XPATH).click();
		page.getByPlaceholder("Enter Palette Name").fill("MyPalette");
		page.locator(SELECT_COLOUR_BUTTON_XPATH).click();
		page.locator(COLOR_INPUT_XPATH).fill("#d30d11");
		page.locator(COLOR_CHECK_ICON_XPATH).click();
		page.locator(COLOR_INPUT_XPATH).fill("#0d14d3");
		page.locator(COLOR_CHECK_ICON_XPATH).click();
		page.locator(ADD_COLOR_XPATH).click();
		PlaywrightAssertions.assertThat(page.locator(ADDED_COLOR_PALETTE_XPATH).first()).isVisible();
		return true;
	}

	public static void performCheckColor(Page page) {
		page.locator(ADDED_COLOR_PALETTE_XPATH).first().click();
	}

	public static void clickOnLegendOptionAndTurnOnTheToggle(Page page) {
		clickOnToolOption(page, LEGEND_TOOL_NAME);
		setToolSwitch(page, SHOW_LEGEND_LABEL, true);
	}

	/** Opens the "Edit X Axis" / "Edit Y Axis" tool ({@code axis} is "X Axis" or "Y Axis") */
	public static void clickOnEditXAxisOption(Page page, String axis) {
		clickOnToolOption(page, "Edit " + axis);
	}

	/**
	 * Applies "key=value" settings to the open axis, chart title or resizing tool.
	 * {@code valueName} is the axis ("X Axis" / "Y Axis") for the axis tools.
	 */
	public static void updateToolSettings(Page page, String valueName, String values) {
		String axisName = valueName.replace(" ", "");
		String axisNameWithDash = valueName.replace(" ", "-");
		for (String pair : values.split(", ")) {
			if (!pair.contains("=")) {
				throw new AssertionError("Invalid parameter: " + pair);
			}
			String[] kv = pair.split("=", 2);
			String key = kv[0].trim();
			String value = kv[1].trim();
			switch (key) {
			case "Show Axis Title":
				setToolSwitch(page, SHOW_AXIS_TITLE_LABEL, Boolean.parseBoolean(value));
				break;
			case "Set Axis Title":
				fillToolField(page, SET_AXIS_TITLE_LABEL, value);
				break;
			case "Edit Axis Title Font Size":
				fillToolField(page, AXIS_TITLE_FONT_SIZE_LABEL, value);
				break;
			case "Axis Gap":
				fillToolField(page, AXIS_GAP_LABEL, value);
				break;
			case "Edit Label Font Size":
				fillToolField(page, AXIS_LABEL_FONT_SIZE_LABEL, value);
				break;
			case "Show XAxis Labels":
			case "Show YAxis Labels":
				setToolSwitch(page, AXIS_SHOW_LABELS_LABEL.replace("{axis}", axisName), Boolean.parseBoolean(value));
				break;
			case "Rotate X-Axis Values":
			case "Rotate Y-Axis Values":
				setToolSlider(page, AXIS_ROTATE_VALUES_LABEL.replace("{axis}", axisNameWithDash), value);
				break;
			case "Show XAxis Line Ticks":
			case "Show YAxis Line Ticks":
				setToolSwitch(page, AXIS_LINE_TICKS_LABEL.replace("{axis}", axisName), Boolean.parseBoolean(value));
				break;
			case "Show / Hide X-Axis Zoom":
			case "Show / Hide Y-Axis Zoom":
				setToolSwitch(page, AXIS_ZOOM_LABEL.replace("{axis}", axisNameWithDash), Boolean.parseBoolean(value));
				break;
			case "Show Title":
				setToolSwitch(page, SHOW_TITLE_LABEL, Boolean.parseBoolean(value));
				break;
			case "Title Name":
				fillToolField(page, TITLE_NAME_LABEL, value);
				break;
			case "Text Size":
				fillToolField(page, TITLE_TEXT_SIZE_LABEL, value);
				break;
			case "Select Font Family":
				selectToolOption(page, TITLE_FONT_FAMILY_LABEL, value);
				break;
			case "Select Font Weight":
				selectToolOption(page, SELECT_FONT_WEIGHT_LABEL, value);
				break;
			case "Select Colour":
				selectToolColour(page, value);
				break;
			case "Select Alignment":
				selectToolOption(page, SELECT_ALIGNMENT_LABEL, value);
				break;
			case "Height":
			case "Width":
				Locator sizeInput = blockSettingsPanel(page).locator(RESIZE_INPUT_XPATH.replace("{optionName}", key));
				AICorePageUtils.waitFor(sizeInput);
				sizeInput.fill(value);
				break;
			default:
				throw new AssertionError("Unknown Value setting: " + key);
			}
		}
	}

	public static void turnOnValueLabelToggle(Page page) {
		setToolSwitch(page, SHOW_VALUE_LABELS_LABEL, true);
	}

	public static void updateValueLabelSettings(Page page, String values) {
		for (String pair : values.split(", ")) {
			if (!pair.contains("=")) {
				throw new AssertionError("Invalid parameter: " + pair);
			}
			String[] kv = pair.split("=", 2);
			String key = kv[0].trim();
			String value = kv[1].trim();
			switch (key) {
			case "Position":
				selectToolOption(page, VALUE_LABEL_POSITION_LABEL, value);
				break;
			case "Rotate Label":
				fillToolField(page, VALUE_LABEL_ROTATE_LABEL, value);
				break;
			case "Select Alignment":
				selectToolOption(page, SELECT_ALIGNMENT_LABEL, value);
				break;
			case "Select Font":
				selectToolOption(page, VALUE_LABEL_FONT_LABEL, value);
				break;
			case "Select Font Size":
				fillToolField(page, VALUE_LABEL_FONT_SIZE_LABEL, value);
				break;
			case "Select Font Weight":
				selectToolOption(page, SELECT_FONT_WEIGHT_LABEL, value);
				break;
			case "Select Colour":
				selectToolColour(page, value);
				break;
			default:
				throw new AssertionError("Unknown Value Label setting: " + key);
			}
		}
	}

	/** Opens (or, when already open, closes) a tool in the chart's Tools tab */
	public static void clickOnToolOption(Page page, String toolName) {
		Locator tool = blockSettingsPanel(page).locator(CHART_TOOL_NAME_XPATH.replace("{toolName}", toolName));
		AICorePageUtils.waitFor(tool);
		tool.click();
	}

	public static void updateBarStyle(Page page, String barStyleValue) {
		for (String pair : barStyleValue.split(", ")) {
			if (!pair.contains("=")) {
				throw new AssertionError("Invalid parameter: " + pair);
			}
			String[] kv = pair.split("=", 2);
			String key = kv[0].trim();
			String value = kv[1].trim();
			switch (key) {
			case "Bar Width":
				setToolSlider(page, BAR_WIDTH_LABEL, value);
				break;
			case "Select Colour":
				selectToolColour(page, value);
				break;
			default:
				throw new AssertionError("Unknown Bar Style setting: " + key);
			}
		}
	}
}
