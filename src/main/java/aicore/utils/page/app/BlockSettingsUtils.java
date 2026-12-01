package aicore.utils.page.app;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;

import aicore.utils.CommonUtils;
import aicore.utils.waitLayer.Waits;

public class BlockSettingsUtils {

	private static final Logger logger = LogManager.getLogger(BlockSettingsUtils.class);

	private static final String APP_SETTINGS_DATA_TEST_ID = "MenuIcon";
	public static final String PERMISSION_SETTINGS_DATA_TEST_ID = "SettingsIcon";
	private static final String COLOR_BOX_XPATH = "//input[@type='color']";
	private static final String QUERY_DROPDOWN_XPATH = "//span[@data-slot='select-value' and text()='Notebook']/ancestor::button[@role='combobox']";

	private static final String DATA_TAB_XPATH = "//button[normalize-space()='Data']";
	private static final String DRAG_COLUMN_NAME_XPATH = "//span[@title='{columnName}']";
	
	
	private static final int DROP_TARGET_SETTLE_ATTEMPTS = 10;
	private static final int DRAG_START_OFFSET = 10;
	private static final String DROP_FIELD_XPATH = "//span[normalize-space()= '{fieldName}']/parent::div/following-sibling::div";
	private static final String SEARCH_FRAME_PLACEHOLDER = "Select frame";
	
	/** native frame select of the e-chart blocks' Data tab */
	private static final String SELECT_FRAME_NATIVE_XPATH = "//select[option[@value='Select frame'] or option[normalize-space()='Select frame']]";

	private static final String DROPPED_COLUMN_IN_FIELD_XPATH = "//span[contains(normalize-space(), '{fieldName}')]/parent::div/following-sibling::div[contains(@id,'{columnName}')]";
	private static final String OPTION_XPATH = "//p[text()='{optionName}']/../following-sibling::div//button";

	public static void clickOnBlockSettingsOption(Page page) {
		AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
	}

	public static Locator clickOnAppSettingsOption(Page page) {
		logger.info("Starting: clickOnAppSettingsOption");
		Locator locator = page.getByTestId(APP_SETTINGS_DATA_TEST_ID);
		Waits.waitForElementVisible(locator);
		if (!page.getByTestId("MenuOpenIcon").isVisible()) {
			if (!locator.getAttribute("class").contains("flexlayout__border_button--selected")) {
				locator.click();
			}
		} else {
			Locator openIcon = page.getByTestId("MenuOpenIcon");
			Waits.waitForElementVisible(openIcon);
			logger.info("Completed: clickOnAppSettingsOption - settings already open");
			return openIcon;
		}
		logger.info("Completed: clickOnAppSettingsOption");
		return locator;
	}

	public static Locator clickOnPermissionSettingsOption(Page page) {
		logger.info("Starting: clickOnPermissionSettingsOption");
		Locator locator = page.getByTestId(PERMISSION_SETTINGS_DATA_TEST_ID);
		Waits.waitForElementClickable(locator);
		locator.click();
		logger.info("Completed: clickOnPermissionSettingsOption");
		return locator;
	}

	public static void userSelectsTheAppearanceTab(Page page) {
		logger.info("Starting: userSelectsTheAppearanceTab");
		Locator appearanceTab = settingsPanel(page).getByRole(AriaRole.TAB,
				new Locator.GetByRoleOptions().setName("Appearance"));
		Waits.waitForElementClickable(appearanceTab);
		appearanceTab.click();
		logger.info("Completed: userSelectsTheAppearanceTab");
	}

	public static void enterDestination(Page page, String destination) {
		logger.info("Starting: enterDestination with destination '{}'", destination);
		fillSetting(page, "Destination", destination);
		logger.info("Completed: enterDestination with destination '{}'", destination);
	}

	/** Block Settings panel (right rail) */
	private static Locator settingsPanel(Page page) {
		return AppWorkbenchUtils.getPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
	}

	/** A setting's input, found by its label in the Block Settings panel. */
	public static Locator getSettingInput(Page page, String label) {
		return settingsPanel(page).getByLabel(label, new Locator.GetByLabelOptions().setExact(true)).first();
	}

	private static void fillSetting(Page page, String label, String value) {
		Locator input = getSettingInput(page, label);
		Waits.waitForElementVisible(input);
		input.click();
		input.fill(value);
		// kept: InputSettings writes the value to the block after a 300ms debounce, and nothing in the
		// settings panel changes when it does (the input already shows the typed value)
		page.waitForTimeout(500);
	}

	public static void enterText(Page page, String text) {
		logger.info("Starting: enterText with text '{}'", text);
		fillSetting(page, "Text", text);
		logger.info("Completed: enterText with text '{}'", text);
	}

	public static void enterMarkdown(Page page, String markdown) {
		logger.info("Starting: enterMarkdown with markdown '{}'", markdown);
		fillSetting(page, "Markdown", markdown);
		logger.info("Completed: enterMarkdown with markdown '{}'", markdown);
	}

	public static void selectTextStyle(Page page, String textStyles) {
		logger.info("Starting: selectTextStyle with textStyles '{}'", textStyles);
		String[] textStyle = textStyles.split(", ");
		for (String style : textStyle) {
			Locator styleButton = settingsPanel(page).getByRole(AriaRole.BUTTON,
					new Locator.GetByRoleOptions().setName(style.trim()).setExact(true));
			Waits.waitForElementClickable(styleButton);
			styleButton.click();
			// kept: button-group settings write to the block after a 300ms debounce with no visible
			// effect in the panel; let each style be applied before clicking the next
			page.waitForTimeout(300);
		}
		logger.info("Completed: selectTextStyle with textStyles '{}'", textStyles);
	}

	public static void selectTextFont(Page page, String fontName) {
		logger.info("Starting: selectTextFont with fontName '{}'", fontName);
		fillSetting(page, "Font", fontName);
		logger.info("Completed: selectTextFont with fontName '{}'", fontName);
	}

	public static void selectTextColor(Page page, String hexColor) {
		logger.info("Starting: selectTextColor with hexColor '{}'", hexColor);
		Locator colorBox = settingsPanel(page).locator(COLOR_BOX_XPATH).first();
		Waits.waitForElementVisible(colorBox);
		colorBox.fill(hexColor);
		// kept: ColorSettings writes the value to the block after a debounce with no visible effect in the panel
		page.waitForTimeout(500);
		logger.info("Completed: selectTextColor with hexColor '{}'", hexColor);
	}

	public static void selectTextAlign(Page page, String textAlign) {
		logger.info("Starting: selectTextAlign with textAlign '{}'", textAlign);
		Locator alignButton = settingsPanel(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(textAlign).setExact(true));
		Waits.waitForElementClickable(alignButton);
		alignButton.click();
		// kept: button-group settings write to the block after a 300ms debounce with no visible effect in the panel
		page.waitForTimeout(300);
		logger.info("Completed: selectTextAlign with textAlign '{}'", textAlign);
	}

	

	public static void selectQueryFromList(Page page, String queryName) {
	    logger.info("Starting: selectQueryFromList with queryName '{}'", queryName);
	    Locator queryDropdown = page.locator(QUERY_DROPDOWN_XPATH);
	    Waits.waitForElementVisible(queryDropdown);
	    queryDropdown.click();
	    Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(queryName));
	    Waits.waitForElementClickable(option);
	    option.click();
	    logger.info("Completed: selectQueryFromList with queryName '{}'", queryName);
	}


	public static void clickOnDataTab(Page page) {
		logger.info("Starting: clickOnDataTab");
		Locator dataTab = page.locator(DATA_TAB_XPATH);
		Waits.waitForElementClickable(dataTab);
		dataTab.click();
		logger.info("Completed: clickOnDataTab");
	}


	public static void selectFrame(Page page, String frameId) {
		logger.info("Starting: selectFrame with frameId '{}'", frameId);
		Locator nativeSelect = page.locator(SELECT_FRAME_NATIVE_XPATH).first();
		Locator trigger = page.locator("span[data-slot='select-value']")
				.filter(new Locator.FilterOptions().setHasText(SEARCH_FRAME_PLACEHOLDER))
				.locator("xpath=ancestor::button | ancestor::*[@data-slot='select-trigger']")
				.first();
		// e-chart blocks use a native select, notebook cells and grids a combobox
		Waits.waitForElementVisible(nativeSelect.or(trigger).first());
		if (nativeSelect.isVisible()) {
			// the select is disabled until the app's frames are loaded
			Waits.waitForElementEnabled(nativeSelect);
			nativeSelect.selectOption(frameId);
			// the select is controlled by the block's frame name: it keeps the value once the block has it
			PlaywrightAssertions.assertThat(nativeSelect).hasValue(frameId);
			logger.info("Completed: selectFrame with frameId '{}'", frameId);
			return;
		}
		trigger.scrollIntoViewIfNeeded();
		trigger.click();
		// the option count below does not wait: wait for the dropdown to open first
		Waits.waitForElementVisible(page.getByRole(AriaRole.LISTBOX).first());
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(frameId));
		if (option.count() == 0) {
			option = page.locator("[role='option']").filter(new Locator.FilterOptions().setHasText(frameId));
		}
		Waits.waitForElementVisible(option.first(), Waits.SHORT_TIMEOUT);
		option.first().click();
		PlaywrightAssertions.assertThat(page.locator("span[data-slot='select-value']")
				.filter(new Locator.FilterOptions().setHasText(frameId)).first()).isVisible();
		logger.info("Completed: selectFrame with frameId '{}'", frameId);
	}



	public static void dragColumnToTargetField(Page page, String columnName, String targetField) {
		logger.info("Starting: dragColumnToTargetField with columnName '{}' and targetField '{}'", columnName,
				targetField);
		Locator sourceLocator = page.locator(DRAG_COLUMN_NAME_XPATH.replace("{columnName}", columnName));
		Locator targetLocator = page.locator(DROP_FIELD_XPATH.replace("{fieldName}", targetField)).first();
		Waits.waitForElementVisible(sourceLocator);
		Waits.waitForElementVisible(targetLocator);
		// only the column is scrolled to before the mouse goes down: the drag library offsets the dragged
		// column by however far the panel scrolls between mouse down and drag start. Once the drag has
		// started it follows the panel's scrolling, so the field is scrolled to after that.
		// The pauses below are kept: this is a raw mouse drag with @hello-pangea/dnd, which picks up
		// pointer moves and scrolls on animation frames and exposes no DOM state to wait on between steps
		sourceLocator.scrollIntoViewIfNeeded();
		page.waitForTimeout(300); // drag step (see above)
		CommonUtils.moveMouseToCenter(page, sourceLocator, 5);
		page.waitForTimeout(200); // drag step (see above)
		page.mouse().down();
		BoundingBox sourceBox = sourceLocator.boundingBox();
		page.mouse().move(sourceBox.x + sourceBox.width / 2 + DRAG_START_OFFSET,
				sourceBox.y + sourceBox.height / 2 + DRAG_START_OFFSET, new Mouse.MoveOptions().setSteps(5));
		page.waitForTimeout(300); // drag step (see above)
		targetLocator.evaluate("el => el.scrollIntoView({ block: 'center', behavior: 'instant' })");
		page.waitForTimeout(300); // drag step (see above)
		CommonUtils.moveMouseToCenter(page, targetLocator, 20);
		// the panel can auto-scroll while dragging near its edge: follow the field until it stops moving
		for (int i = 0; i < DROP_TARGET_SETTLE_ATTEMPTS; i++) {
			double previousY = targetLocator.boundingBox().y;
			page.waitForTimeout(300); // drag step (see above)
			CommonUtils.moveMouseToCenter(page, targetLocator, 5);
			if (Math.abs(targetLocator.boundingBox().y - previousY) < 1) {
				break;
			}
		}
		page.waitForTimeout(300); // drag step (see above)
		page.mouse().up();
		// no wait here: the drop is applied after hello-pangea's drop animation, and
		// verifyColumnDroppedInCorrectField (always called next) waits for the dropped column
		logger.info("Completed: dragColumnToTargetField with columnName '{}' and targetField '{}'", columnName,
				targetField);
	}
	public static boolean verifyColumnDroppedInCorrectField(Page page, String columnName, String targetField) {
		logger.info("Starting: verifyColumnDroppedInCorrectField with columnName '{}' and targetField '{}'",
				columnName, targetField);
		Locator tag = page.locator(
				DROPPED_COLUMN_IN_FIELD_XPATH.replace("{fieldName}", targetField).replace("{columnName}", columnName));
		// the column shows in the field once the drop animation ends and the block is updated
		PlaywrightAssertions.assertThat(tag.first())
				.isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(Waits.SHORT_TIMEOUT));
		logger.info("Completed: verifyColumnDroppedInCorrectField");
		return true;
	}

	public static void enterValueInGraphTD(Page page, String value) {
		logger.info("Starting: enterValueInGraphTD with value '{}'", value);
		Locator editor = page.locator(".monaco-editor");
		Waits.waitForElementVisible(editor);
		editor.click();
		// Locator inputArea = page.locator(".monaco-editor textarea.inputarea");
		// inputArea.click();
		// inputArea.press("Control+End");
		// inputArea.pressSequentially(value);
		page.keyboard().press("Control+End");
		page.keyboard().type(value);
		logger.info("Completed: enterValueInGraphTD with value '{}'", value);
	}

	public static void closeBlockSettings(Page page) {
		AppWorkbenchUtils.closePanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
	}

	public static void clickOnOption(Page page, String option) {
		logger.info("Starting: clickOnOption with option '{}'", option);
		Locator optionLocator = page.locator(OPTION_XPATH.replace("{optionName}", option));
		Waits.waitForElementClickable(optionLocator);
		optionLocator.click();
		logger.info("Completed: clickOnOption with option '{}'", option);
	}
}
