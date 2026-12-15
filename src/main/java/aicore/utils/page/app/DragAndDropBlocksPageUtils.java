package aicore.utils.page.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.Position;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.utils.PageScoped;
import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;

public class DragAndDropBlocksPageUtils {

	private static final Logger logger = LogManager.getLogger(DragAndDropBlocksPageUtils.class);

	private static final String PAGE_1_XPATH = "//div[@id='page-1']";

	private static final String PAGE_ROUTE_SETTING_LABEL = "Route";

	private static final String NO_BLOCK_SELECTED_TEXT = "No block selected";

	private static final String PAGE_XPATH = "//div[@id='{pageName}']";

	private static final String BLOCK_SEARCH_BOX_XPATH = "//button[@aria-label='Filter blocks']/ancestor::div[.//input[@placeholder='Search']][1]//input[@placeholder='Search']";

	private static final String WELCOME_TEXT_BLOCK_TEXT = "Welcome to the UI Builder! Drag and drop blocks to use in your app.";

	public static final String EDIT_BUTTON_DATATESTID = "viewAppPage-edit-btn";

	public static final String PREVIEW_APP_BUTTON_DATA_TEST_ID = "PlayArrowIcon";

	public static final String SHARE_APP_BUTTON_DATA_TEST_ID = "ShareRoundedIcon";

	public static final String SAVE_APP_BUTTON_DATA_TEST_ID = "SaveOutlinedIcon";

	public static final String SHOW_BUTTON_XPATH = "//a[span[text()='Show']]";

	public static final String BROWSE_TEMPLATES_XPATH = "text=Start build with a template";

	private static final String SAVE_APP_BUTTON_LABEL = "Save App (ctrl/command + s)";

	// Blocks section
	/** Blocks panel filter: a button beside the search box opening a popover of block sections */
	private static final String BLOCKS_FILTER_BUTTON_LABEL = "Filter blocks";

	static final String POPOVER_CONTENT_XPATH = "//div[@data-slot='popover-content']";

	private static final String BLOCKS_FILTER_POPOVER_XPATH = POPOVER_CONTENT_XPATH;

	/** Clicking a section's row toggles its checkbox */
	private static final String BLOCKS_FILTER_MENU_OPTION_XPATH = BLOCKS_FILTER_POPOVER_XPATH + "//span[normalize-space()='{filterOption}']";

	/** Section heading of the blocks list */
	private static final String BLOCKS_FILTER_SELECTED_OPTION_XPATH = "//h3[normalize-space()='{filterOption}']";

	private static final String APPLY_BTN_XPATH = BLOCKS_FILTER_POPOVER_XPATH + "//button[normalize-space()='Apply']";

	private static final String CLEAR_ALL_BTN_XPATH = BLOCKS_FILTER_POPOVER_XPATH + "//button[normalize-space()='Clear All']";

	private static final String LINK_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Link";

	private static final String HEADING_1_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Text-(h1)";

	private static final String HEADING_2_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Text-(h2)";

	private static final String HEADING_3_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Text-(h3)";

	private static final String HEADING_4_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Text-(h4)";

	private static final String HEADING_5_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Text-(h5)";

	private static final String HEADING_6_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Text-(h6)";

	private static final String TEXT_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Text";

	private static final String LOGS_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Logs";

	private static final String MARKDOWN_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Markdown";

	private static final String LINE_CHART_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Line-Chart";

	private static final String SCATTER_PLOT_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Scatter-Plot";

	private static final String BAR_CHART_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Bar-Chart";

	private static final String BAR_CHART_STACKED_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Bar-Chart---Stacked";

	private static final String PIE_CHART_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Pie-Chart";

	private static final String GANTT_CHART_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Gantt-Chart";

	private static final String DENDROGRAM_CHART_DATA_TESTID = "blockMenuCardContent-card-Dendrogram-Chart";

	private static final String MERMAID_CHART_DATA_TESTID = "blockMenuCardContent-card-Mermaid-Chart";

	private static final String WORLD_MAP_CHART_DATA_TESTID = "blockMenuCardContent-card-World-Map-Chart";

	private static final String ACCORDION_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Accordion";

	private static final String HEADING_BLOCK_HELLO_WORLD_XPATH = "//h1[text()='Hello world']";

	private static final String LOGS_BLOCK_ON_PAGE_XPATH = "//div[contains(@data-block,'logs')]//span[text()='{logsText}']";

	private static final String INPUT_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Input";

	private static final String DATA_GRID_DATA_TESTID = "blockMenuCardContent-card-Data-Grid";

	static final String DROPPED_DATA_GRID_BLOCK_XPATH = "//div[@data-block='grid--1']";

	private static final String CHIP_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Chip";

	private static final String ICON_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Icon";

	private static final String IFRAME_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Iframe";

	private static final String IMAGE_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Image";

	private static final String PROGRESS_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Progress";

	// drag and dropped blocks on page
	static final String CHART_XPATH = "//div[contains(@class,'echarts-for-react')]";

	private static final String DROPPED_TEXT_BLOCK_XPATH = "//p[text()='Hello world']";

	private static final String DROPPED_LINK_BLOCK_XPATH = "//a[text()='Insert text']";

	private static final String DROPPED_MARKDOWN_BLOCK_XPATH = "//p[strong[text()='Hello world']]";

	private static final String DROPPED_LOGS_BLOCK_XPATH = "//div[text()='Attach Notebook']";

	private static final String DROPPED_INPUT_BLOCK_XPATH = "//label[text()='Example Input']";

	static final String DROPPED_AREA_CHART_XPATH = "//div[contains(@class,'vega-embed')]";

	static final String DROPPED_MERMAID_CHART_XPATH = "//pre[@class='mermaid']";

	private static final String DROPPED_ACCORDION_BLOCK_XPATH = "//div[@data-block='accordion--1']";

	private static final String DROPPED_BUTTON_BLOCK_XPATH = "//button[span[text()='Submit']]";

	private static final String DROPPED_CHIP_BLOCK_XPATH = "//div[@data-block='chip--1']";

	private static final String DROPPED_ICON_BLOCK_XPATH = "//div[@data-block='icon--1']";

	private static final String DROPPED_IFRAME_BLOCK_XPATH = "//span[@data-block='iframe--1']";

	private static final String DROPPED_IMAGE_BLOCK_XPATH = "//div[@data-block='image--1']";

	private static final String DROPPED_PROGRESS_BLOCK_XPATH = "//div[@data-block='progress--1']";

	// Area Chart
	private static final String AREA_CHART_DATA_TESTID = "blockMenuCardContent-card-Area-Chart";

	private static final int BLOCK_CORNER_HOVER_TIMEOUT = 2000;

	private static final String CONTAINER_SETTING_DATATESTID = "blockMenuCardContent-card-Container";

	private static final String BLOCK_SECTION_XPATH = "//p[text()='{textName}'] | //div[text()='{textName}']";

	private static final String DELETE_BLOCK_ON_PAGE_XPATH = "//button[@aria-label='Delete']";

	private static final String SEARCH_BLOCKS_SECTION_XPATH = "//div[text()='{blockName}']";

	private static final String HTML_BLOCK_DATA_TESTID = "blockMenuCardContent-card-HTML";

	private static final String THEME_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Theme-Block";

	private static final String BUTTON_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Button";

	private static final String LEFT_PANEL_HEADER_CSS = "[data-border-header='left']";

	private static final String SECTION_ON_BLOCK_SETTINGS_XPATH = "//button[normalize-space()='{sectionName}']";

	private static final String OPTION_UNDER_SECTION_XPATH = "//h3[normalize-space()='{section}']/parent::div/following-sibling::div//div[text()[normalize-space()='{optionName}']]";

	private static final String TEXT_SETTING_LABEL = "Text";

	private static final String LEGACY_QUERY_ACTION = "Query";

	private static final String RUN_NOTEBOOK_ACTION = "Run Notebook";

	private static final String NEW_ACTION_XPATH = "//*[normalize-space(text())='{blockName}']/ancestor::*[.//button[normalize-space()='New Action']][1]//button[normalize-space()='New Action']";

	// select of a block setting (e.g. the Icon block's "Icon"), found by its label
	static final String BASE_SETTING_SECTION_XPATH = "//div[contains(@class,'base-setting-section')][./div[1][normalize-space()='{optionName}']]";

	private static final String ICON_OPTION_FROM_GENERAL_SETTING_XPATH = BASE_SETTING_SECTION_XPATH + "//button[@role='combobox']";
	private static final String LEFT_PANEL_TAB_XPATH = "//div[contains(@class,'flexlayout__border_button')][@title='{tabName}']";

	public static boolean verifyPage1IsVisible(Page page) {
		Locator element = page.locator(PAGE_1_XPATH).first();
		element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return element.isVisible();
	}

	public static boolean verifyWelcomeTextboxIsVisible(Page page) {
		PlaywrightAssertions.assertThat(page.getByText(WELCOME_TEXT_BLOCK_TEXT)).isVisible();
		return true;
	}

	public static String verifyWelcomeText(Page page) {
		String actualWelcomeText = page.getByText(WELCOME_TEXT_BLOCK_TEXT).textContent().trim();
		return actualWelcomeText;
	}

	@Step("Click on Edit button")
    public static void clickOnEditButton(Page page) {
        logger.info("Starting: Attempting to click on Edit button");
        Locator editButton = page.getByTestId(EDIT_BUTTON_DATATESTID);
        Waits.waitForElementClickable(editButton);
        editButton.click();
        Waits.waitForPageLoad(page);
        logger.info("Completed :Successfully clicked on Edit button");
    }

	public static void clickOnBlocksOption(Page page) {
		AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.BLOCKS_PANEL);
	}

	public static void clickOnBlocksFilterOption(Page page) {
		Locator blockFilterOption = page.getByLabel(BLOCKS_FILTER_BUTTON_LABEL);
		blockFilterOption.click();
	}

	public static void clickBlockFilterMenuOption(Page page, String filterOption) {
		Locator blockFilterOption = page.locator(BLOCKS_FILTER_MENU_OPTION_XPATH.replace("{filterOption}", filterOption));
		blockFilterOption.click();
	}

	public static boolean isBlockVisibleForSelectedFilter(Page page, String filterOption) {
		Locator blockFilterOption = page.locator(BLOCKS_FILTER_SELECTED_OPTION_XPATH.replace("{filterOption}", filterOption));
		PlaywrightAssertions.assertThat(blockFilterOption).isVisible(new LocatorAssertions.IsVisibleOptions()
				.setTimeout(Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT))));
		return true;
	}

	public static void clickApplyBtn(Page page) {
		// no wait needed: selecting a filter option only updates the menu's local state, which React
		// applies synchronously within the click, and the Apply click below auto-waits for the button
		Locator applyBtn = page.locator(APPLY_BTN_XPATH);
		applyBtn.click();
	}

	public static void clickClearAllBtn(Page page) {
		Locator clearAllBtn = page.locator(CLEAR_ALL_BTN_XPATH);
		clearAllBtn.click();
		// Clear All resets the filters and closes the filter popover
		Waits.waitForElementHidden(page.locator(BLOCKS_FILTER_POPOVER_XPATH));
	}

	public static void closeBlocksOption(Page page) {
		AppWorkbenchUtils.closePanel(page, AppWorkbenchUtils.BLOCKS_PANEL);
	}

	public static void blockDropPosition(Page page, String blockName) {
	    logger.info("Starting: blockDropPosition for block '{}'", blockName);
	    switch (blockName) {
	    case "Container":
	        Locator targetBox = page.getByText(WELCOME_TEXT_BLOCK_TEXT);
	        Waits.waitForElementVisible(targetBox);
	        CommonUtils.moveMouseToCenterWithMargin(page, targetBox, 0, 35);
	        page.mouse().up();
	        break;
	    case "Markdown":
	        Locator addContent = page.getByText("Add Content");
	        if (addContent.isVisible()) {
	            CommonUtils.moveMouseToCenterWithMargin(page, addContent, -5, 20);
	            page.mouse().up();
	        } else {
	            Locator targetBox1 = page.getByText(WELCOME_TEXT_BLOCK_TEXT);
	            Waits.waitForElementVisible(targetBox1);
	            CommonUtils.moveMouseToCenterWithMargin(page, targetBox1, 0, 20);
	            page.mouse().up();
	        }
	        break; // <-- كان ناقص! ده كان bug تاني: من غير break كان بيقع في الـ default case كمان
	    default:
	        Locator targetBox1 = page.getByText(WELCOME_TEXT_BLOCK_TEXT);
	        Waits.waitForElementVisible(targetBox1); // <-- الإصلاح الأساسي: استنى العنصر قبل ما تتفاعل معاه
	        if (!targetBox1.isVisible()) {
	            logger.error("Drop target (welcome textbox / canvas) is not visible");
	            throw new AssertionError("Drop target is not visible - canvas may not be rendered");
	        }
	        CommonUtils.moveMouseToCenterWithMargin(page, targetBox1, 0, 20);
	        page.mouse().up();
	    }
	    logger.info("Completed: blockDropPosition for block '{}'", blockName);
	}

	/** Fills the selected Text block's "Text" setting */
	public static void enterTextInTextField(Page page, String text) {
		Locator textField = AppWorkbenchUtils.getPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL).getByLabel(TEXT_SETTING_LABEL, new Locator.GetByLabelOptions().setExact(true));
		Waits.waitForElementVisible(textField);
		textField.click();
		textField.fill(text);
	}

	/** Whether the Block Settings panel shows the page's settings (its Route field), i.e. no block is selected. */
	private static boolean isPageSelected(Page page) {
		if (!AppWorkbenchUtils.isPanelOpen(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL)) {
			AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
			// let the panel render the current selection before reading it, and have the designer
			// re-measure its selection overlay (delete / duplicate buttons) for the narrower canvas.
			// Kept: the canvas narrowing and the overlay re-measure leave nothing in the DOM to wait on
			page.waitForTimeout(1500);
			page.evaluate("() => window.dispatchEvent(new Event('resize'))");
			page.waitForTimeout(300); // see the comment above
		}
		Locator panel = AppWorkbenchUtils.getPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
		return panel.getByLabel(PAGE_ROUTE_SETTING_LABEL, new Locator.GetByLabelOptions().setExact(true)).isVisible()
				|| panel.getByText(NO_BLOCK_SELECTED_TEXT).isVisible();
	}

	public static void clickOnDroppedBlock(Page page, String blockName) {
		Locator DroppedBlockLocator = null;
		switch (blockName) {
		case "Text (h1)":
		case "Text (h2)":
		case "Text (h3)":
		case "Text (h4)":
		case "Text (h5)":
		case "Text (h6)":
			DroppedBlockLocator = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Hello world"));
			break;
		case "Text":
			DroppedBlockLocator = page.locator(DROPPED_TEXT_BLOCK_XPATH);
			break;
		case "Link":
			DroppedBlockLocator = page.locator(DROPPED_LINK_BLOCK_XPATH);
			break;
		case "Markdown":
			DroppedBlockLocator = page.locator(DROPPED_MARKDOWN_BLOCK_XPATH);
			break;
		case "Logs":
			DroppedBlockLocator = page.locator(DROPPED_LOGS_BLOCK_XPATH);
			break;
		case "Input":
			DroppedBlockLocator = page.locator(DROPPED_INPUT_BLOCK_XPATH);
			break;
		case "Scatter Plot":
		case "Line Chart":
		case "Bar Chart":
		case "Bar Chart - Stacked":
		case "Pie Chart":
		case "Gantt Chart":
		case "Dendrogram Chart":
		case "World Map Chart":
			DroppedBlockLocator = page.locator(CHART_XPATH);
			break;
		case "Data Grid":
			DroppedBlockLocator = page.locator(DROPPED_DATA_GRID_BLOCK_XPATH);
			break;
		case "Area Chart":
			DroppedBlockLocator = page.locator(DROPPED_AREA_CHART_XPATH);
			break;
		case "Mermaid Chart":
			DroppedBlockLocator = page.locator(DROPPED_MERMAID_CHART_XPATH);
			break;
		case "Accordion":
			DroppedBlockLocator = page.locator(DROPPED_ACCORDION_BLOCK_XPATH);
			break;
		case "Button":
			DroppedBlockLocator = page.locator(DROPPED_BUTTON_BLOCK_XPATH);
			break;
		case "Chip":
			DroppedBlockLocator = page.locator(DROPPED_CHIP_BLOCK_XPATH);
			break;
		case "Icon":
			DroppedBlockLocator = page.locator(DROPPED_ICON_BLOCK_XPATH);
			break;
		case "Iframe":
			DroppedBlockLocator = page.locator(DROPPED_IFRAME_BLOCK_XPATH);
			break;
		case "Image":
			DroppedBlockLocator = page.locator(DROPPED_IMAGE_BLOCK_XPATH);
			break;
		case "Progress":
			DroppedBlockLocator = page.locator(DROPPED_PROGRESS_BLOCK_XPATH);
			break;
		default:
			logger.error("Invalid block name: " + blockName);
			throw new IllegalArgumentException("Invalid block name: " + blockName);
		}
		AICorePageUtils.waitFor(DroppedBlockLocator);
		if (!blockName.equals("Link")) {
			selectBlockOnCanvas(page, DroppedBlockLocator);
		}
	}

	/**
	 * Selects a block on the canvas. Clicking a selected block hands the selection back to the page
	 * (a dropped block starts out selected), so it clicks again when the page ends up selected.
	 */
	private static void selectBlockOnCanvas(Page page, Locator block) {
		for (int attempt = 0; attempt < 2; attempt++) {
			// near the block's top-left corner: chart canvases handle clicks in their middle. A selected
			// block's name tag can cover that corner, then use the bottom-left corner instead
			Position corner = new Position(5, 5);
			try {
				block.hover(new Locator.HoverOptions().setPosition(corner).setTrial(true)
						.setTimeout(BLOCK_CORNER_HOVER_TIMEOUT));
			} catch (PlaywrightException e) {
				corner = new Position(5, Math.max(5, block.boundingBox().height - 5));
			}
			// the hover marks the block as hovered (synchronously, on mouseover); the click selects it and the
			// Block Settings panel re-renders from the designer's selection within the same click, so
			// isPageSelected can read the panel right away
			block.hover(new Locator.HoverOptions().setPosition(corner));
			block.click(new Locator.ClickOptions().setPosition(corner));
			if (!isPageSelected(page)) {
				break;
			}
		}
	}

	public static void mouseHoverOnBlock(Page page, String blockName) {
	    logger.info("Starting: mouseHoverOnBlock for block '{}'", blockName);
	    // open Block Settings before dropping: opening it afterwards narrows the canvas and leaves the
	    // dropped block's selection overlay (delete / duplicate buttons) at stale positions
	    if (!AppWorkbenchUtils.isPanelOpen(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL)) {
	        // openPanel waits for the panel to be shown in its slot
	        AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
	    }
	    boolean isValidBlock = true;
	    Locator blockLocator = null;
	    switch (blockName) {
	    case "Text (h1)":
	        blockLocator = page.getByTestId(HEADING_1_BLOCK_DATA_TESTID);
	        break;
	    case "Text (h2)":
	        blockLocator = page.getByTestId(HEADING_2_BLOCK_DATA_TESTID);
	        break;
	    case "Text (h3)":
	        blockLocator = page.getByTestId(HEADING_3_BLOCK_DATA_TESTID);
	        break;
	    case "Text (h4)":
	        blockLocator = page.getByTestId(HEADING_4_BLOCK_DATA_TESTID);
	        break;
	    case "Text (h5)":
	        blockLocator = page.getByTestId(HEADING_5_BLOCK_DATA_TESTID);
	        break;
	    case "Text (h6)":
	        blockLocator = page.getByTestId(HEADING_6_BLOCK_DATA_TESTID);
	        break;
	    case "Text":
	        blockLocator = page.getByTestId(TEXT_BLOCK_DATA_TESTID);
	        break;
	    case "Link":
	        blockLocator = page.getByTestId(LINK_BLOCK_DATA_TESTID);
	        break;
	    case "Markdown":
	        blockLocator = page.getByTestId(MARKDOWN_BLOCK_DATA_TESTID);
	        break;
	    case "Logs":
	        blockLocator = page.getByTestId(LOGS_BLOCK_DATA_TESTID);
	        break;
	    case "Scatter Plot":
	        blockLocator = page.getByTestId(SCATTER_PLOT_BLOCK_DATA_TESTID);
	        break;
	    case "Line Chart":
	        blockLocator = page.getByTestId(LINE_CHART_BLOCK_DATA_TESTID);
	        break;
	    case "Bar Chart":
	        blockLocator = page.getByTestId(BAR_CHART_BLOCK_DATA_TESTID);
	        break;
	    case "Bar Chart - Stacked":
	        blockLocator = page.getByTestId(BAR_CHART_STACKED_BLOCK_DATA_TESTID);
	        break;
	    case "Pie Chart":
	        blockLocator = page.getByTestId(PIE_CHART_BLOCK_DATA_TESTID);
	        break;
	    case "Gantt Chart":
	        blockLocator = page.getByTestId(GANTT_CHART_BLOCK_DATA_TESTID);
	        break;
	    case "Area Chart":
	        blockLocator = page.getByTestId(AREA_CHART_DATA_TESTID);
	        break;
	    case "Data Grid":
	        blockLocator = page.getByTestId(DATA_GRID_DATA_TESTID);
	        break;
	    case "Input":
	        blockLocator = page.getByTestId(INPUT_BLOCK_DATA_TESTID);
	        break;
	    case "Dendrogram Chart":
	        blockLocator = page.getByTestId(DENDROGRAM_CHART_DATA_TESTID);
	        break;
	    case "Mermaid Chart":
	        blockLocator = page.getByTestId(MERMAID_CHART_DATA_TESTID);
	        break;
	    case "World Map Chart":
	        blockLocator = page.getByTestId(WORLD_MAP_CHART_DATA_TESTID);
	        break;
	    case "Accordion":
	        blockLocator = page.getByTestId(ACCORDION_BLOCK_DATA_TESTID);
	        break;
	    case "Container":
	        blockLocator = page.getByTestId(CONTAINER_SETTING_DATATESTID);
	        break;
	    case "HTML":
	        blockLocator = page.getByTestId(HTML_BLOCK_DATA_TESTID);
	        break;
	    case "Theme Block":
	        blockLocator = page.getByTestId(THEME_BLOCK_DATA_TESTID);
	        break;
	    case "Button":
	        blockLocator = page.getByTestId(BUTTON_BLOCK_DATA_TESTID);
	        break;
	    case "Chip":
	        blockLocator = page.getByTestId(CHIP_BLOCK_DATA_TESTID);
	        break;
	    case "Icon":
	        blockLocator = page.getByTestId(ICON_BLOCK_DATA_TESTID);
	        break;
	    case "Iframe":
	        blockLocator = page.getByTestId(IFRAME_BLOCK_DATA_TESTID);
	        break;
	    case "Image":
	        blockLocator = page.getByTestId(IMAGE_BLOCK_DATA_TESTID);
	        break;
	    case "Progress":
	        blockLocator = page.getByTestId(PROGRESS_BLOCK_DATA_TESTID);
	        break;
	    default:
	        isValidBlock = false;
	        logger.error("Invalid block name: " + blockName);
	        throw new IllegalArgumentException("Invalid block name: " + blockName);
	    }
	    Waits.waitForElementVisible(blockLocator);
	    blockLocator.scrollIntoViewIfNeeded();
	    if (!blockLocator.isVisible()) {
	        logger.error("Block '{}' is not visible after scrollIntoView", blockName);
	        throw new AssertionError("Block '" + blockName + "' is not visible on the Blocks panel");
	    }
	    blockLocator.hover();
	    if (isValidBlock) {
	        page.mouse().down();
	    }
	    logger.info("Completed: mouseHoverOnBlock for block '{}'", blockName);
	}

	public static String verifyHeadingBlockTextMessage(Page page) {
		String headingBlockTextMessage = page.locator(HEADING_BLOCK_HELLO_WORLD_XPATH).textContent().trim();
		return headingBlockTextMessage;
	}

	public static void clickOnSaveAppButton(Page page) {
        logger.info("Starting: clickOnSaveAppButton ");
		Locator save = page.getByLabel(SAVE_APP_BUTTON_LABEL, new Page.GetByLabelOptions().setExact(true));
		Waits.waitForElementClickable(save);
		save.click();
		logger.info("Completed: clickOnSaveAppButton ");

	}

	public static void clickOnSaveQueryButton(Page page) {
		Locator saveQueryButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save"));
		AICorePageUtils.waitFor(saveQueryButton);
		if (!saveQueryButton.isVisible()) {
			throw new AssertionError("Save query button is not visible");
		}
		saveQueryButton.click();
	}

	public static Locator textSectionDragAndDroppedBlockLocator(Page page, String blockName, String blockText) {
		Locator textBlockLocator = null;
		switch (blockName) {
		case "Link":
			textBlockLocator = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(blockText));
			break;
		case "Text":
			textBlockLocator = page.locator("p", new Page.LocatorOptions().setHasText(blockText));
			break;
		case "Markdown":
			textBlockLocator = page.locator("//div[contains(@data-block,'markdown')]");
			break;
		case "Logs":
			textBlockLocator = page.locator(LOGS_BLOCK_ON_PAGE_XPATH.replace("{logsText}", blockText));
			break;
		default:
			textBlockLocator = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(blockText));
			break;
		}
		AICorePageUtils.waitFor(textBlockLocator);
		return textBlockLocator;
	}

	public static String getBlockText(Page page, String blockName, String blockText) {
		textSectionDragAndDroppedBlockLocator(page, blockName, blockText)
				.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return textSectionDragAndDroppedBlockLocator(page, blockName, blockText).textContent().trim();
	}

	public static String getBlockTextFont(Page page, String blockName, String blockText) {
		logger.info("Starting: getBlockTextFont ");
		return textSectionDragAndDroppedBlockLocator(page, blockName, blockText)
				.evaluate("el => el.style.fontFamily || getComputedStyle(el).fontFamily").toString()
				.replaceAll("^\"|\"$", "");
	}

	public static String getBlockTextStyle(Page page, String blockName, String blockText) {
		return textSectionDragAndDroppedBlockLocator(page, blockName, blockText).evaluate("el => el.style.fontWeight")
				.toString();
	}

	public static String getBlockTextColor(Page page, String blockName, String blockText) {
		logger.info("Starting: getBlockTextColor ");
		return textSectionDragAndDroppedBlockLocator(page, blockName, blockText)
				.evaluate("el => getComputedStyle(el).color").toString().trim();
	}

	public static String getBlockTextAlign(Page page, String blockName, String blockText) {
		logger.info("Starting: getBlockTextAlign ");
		return textSectionDragAndDroppedBlockLocator(page, blockName, blockText)
				.evaluate("el => getComputedStyle(el).textAlign").toString();
	}

	public static void clickOnLink(Page page, String blockText) {
		logger.info("Starting: clickOnLink ");
		Locator link = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(blockText));
		link.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		link.click();
		logger.info("Completed: clickOnLink ");
	}

	public static String getDestinationUrl(Page page, String url) {
		page.waitForURL(url);
		return page.url();
	}

	public static void navigateToPreviosPage(Page page) {
		logger.info("Starting: navigateToPreviosPage ");
		page.goBack();
		page.waitForLoadState(LoadState.LOAD);
		logger.info("Completed: navigateToPreviosPage ");
	}

	/**
	 * Brings an app page into the designer: selects its designer tab when it is open, otherwise
	 * opens it from the Layers panel.
	 */
	public static void selectPage(Page page, String pageName) {
		logger.info("Starting: selectPage {}", pageName);
		Locator designerTab = AppWorkbenchUtils.getDesignerTab(page, pageName);
		if (!designerTab.isVisible()) {
			LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
			LayersPageUtils.clickOnPageInLeftPane(page, "/" + pageName);
		}
		Waits.waitForElementVisible(designerTab);
		designerTab.click();
		Waits.waitForElementVisible(page.locator(PAGE_XPATH.replace("{pageName}", pageName)));
		logger.info("Completed: selectPage ");
	}

	public static void searchBlock(Page page, String blockName) {
		page.locator(BLOCK_SEARCH_BOX_XPATH).fill(blockName);
	}

	public static void clickOnTerminalCard(Page page) {
		Locator terminalCard = page.getByTestId("appTileCard-Terminal-row");
		AICorePageUtils.waitFor(terminalCard);
		terminalCard.click();
	}

	public static void clickOnBlockSettingsOption(Page page) {
		AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
	}

	/** Selects the block showing the given text and deletes it with the selection's Delete button */
	public static void deleteBlockOnPage(Page page, String blockName) {
		Locator blocks = page.locator(BLOCK_SECTION_XPATH.replace("{textName}", blockName));
		Locator block = blocks.first();
		AICorePageUtils.waitFor(block);
		selectBlockOnCanvas(page, block);
		Locator deleteButton = page.locator(DELETE_BLOCK_ON_PAGE_XPATH);
		AICorePageUtils.waitFor(deleteButton);
		int blocksBefore = blocks.count();
		deleteButton.click();
		// wait for the deleted block to leave the canvas
		Waits.waitForCondition(page, p -> blocks.count() < blocksBefore, Waits.SHORT_TIMEOUT);
	}

	public static void searchBlockFromBlocksSection(Page page, String blockName) {
		Locator block = page.locator(SEARCH_BLOCKS_SECTION_XPATH.replace("{blockName}", blockName));
		block.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
		block.scrollIntoViewIfNeeded();
	}

	public static void clickOnBlockOnPage(Page page, String blockName) {
		page.locator(SEARCH_BLOCKS_SECTION_XPATH.replace("{blockName}", blockName)).click();
	}

	/** Selects the page itself (not one of its blocks) by clicking an empty spot near its bottom corner */
	public static void highlightThePage(Page page, String pageName) {
		Locator pageRoot = page.locator(PAGE_XPATH.replace("{pageName}", pageName));
		Waits.waitForElementVisible(pageRoot);
		BoundingBox box = pageRoot.boundingBox();
		pageRoot.click(new Locator.ClickOptions().setPosition(box.width - 10, box.height - 10));
	}

	/** Opens a left-rail panel ("Blocks", "Layers", ...) and returns the title shown in its header. */
	public static String getBlockSettingsPanelTitle(Page page, String expectedTitle, String option) {
		AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.panelIdForName(option));
		Locator header = page.locator(LEFT_PANEL_HEADER_CSS);
		Waits.waitForElementVisible(header);
		return header.innerText().trim();
	}

	public static boolean userSeesTheSection(Page page, String sectionName) {
		Locator sectionLocator = page.locator(SECTION_ON_BLOCK_SETTINGS_XPATH.replace("{sectionName}", sectionName));
		PlaywrightAssertions.assertThat(sectionLocator).isVisible();
		return true;
	}

	public static boolean isOptionVisibleUnderSection(Page page, String sectionName, String optionName) {
		Locator optionLocator = page.locator(
				OPTION_UNDER_SECTION_XPATH.replace("{section}", sectionName).replace("{optionName}", optionName));
		optionLocator.scrollIntoViewIfNeeded();
		PlaywrightAssertions.assertThat(optionLocator).isVisible();
		return true;
	}

	public static void clickOnNewActionButton(Page page, String blockName) {
		if (!AppWorkbenchUtils.isPanelOpen(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL)) {
			AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.BLOCK_SETTINGS_PANEL);
		}
		Locator newActionButton = page.locator(NEW_ACTION_XPATH.replace("{blockName}", blockName));
		newActionButton.scrollIntoViewIfNeeded();
		if (!newActionButton.isVisible()) {
			throw new AssertionError("New Action button is not visible");
		}
		newActionButton.click();
	}

	/**
	 * In the "Add {listener}" action dialog, picks the action type. The old "Query" action is now
	 * called "Run Notebook".
	 */
	public static void selectActionOptionFromDropdown(Page page, String actionOption) {
		String option = LEGACY_QUERY_ACTION.equals(actionOption) ? RUN_NOTEBOOK_ACTION : actionOption;
		Locator typeSelect = page.locator(CommonSelectors.DIALOG_CONTENT_XPATH).getByRole(AriaRole.COMBOBOX).first();
		AICorePageUtils.waitFor(typeSelect);
		typeSelect.click();
		Locator optionLocator = page.getByRole(AriaRole.OPTION,
				new Page.GetByRoleOptions().setName(option).setExact(true));
		AICorePageUtils.waitFor(optionLocator);
		optionLocator.click();
	}

	public static void selectOptionFromActionList(Page page, String optionName) {
		Locator optionLocator = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionName));
		AICorePageUtils.waitFor(optionLocator);
		if (!optionLocator.isVisible()) {
			throw new AssertionError("Option '" + optionName + "' is not visible in the list");
		}
		optionLocator.click();
	}

	public static void dragBlock(Page page, String blockName) {
		Locator block = page.locator(SEARCH_BLOCKS_SECTION_XPATH.replace("{blockName}", blockName)).first();
		CommonUtils.moveMouseToCenterWithMargin(page, block, -1, 5);
	}

	/** Opens the options of a select block setting, e.g. the Icon block's "Icon" */
	public static void clickOnIconOptionFromGeneralSetting(Page page, String optionName) {
		Locator selectOption = page.locator(ICON_OPTION_FROM_GENERAL_SETTING_XPATH.replace("{optionName}", optionName))
				.first();
		Waits.waitForElementClickable(selectOption);
		selectOption.click();
	}

	/** Picks a value of a select block setting, opening its options first when they are not shown */
	public static void selectValueForsettingOption(Page page, String value, String optionName) {
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value).setExact(true));
		if (!option.isVisible()) {
			clickOnIconOptionFromGeneralSetting(page, optionName);
		}
		Waits.waitForElementClickable(option);
		option.click();
	}

	    @Step("Click on left panel tab: {tabName}")
    public static void clickOnLeftPanelTab(Page page, String tabName) {
        Locator tab = page.locator(LEFT_PANEL_TAB_XPATH.replace("{tabName}", tabName)).first();
        AICorePageUtils.waitFor(tab);
        tab.click();
    }

	    public static boolean isLeftPanelTabSelected(Page page, String tabName) {
        Locator tab = page.locator(LEFT_PANEL_TAB_XPATH.replace("{tabName}", tabName)).first();
        AICorePageUtils.waitFor(tab);
        String classAttr = tab.getAttribute("class");
        return classAttr != null && classAttr.contains("flexlayout__border_button--selected");
    }
}
