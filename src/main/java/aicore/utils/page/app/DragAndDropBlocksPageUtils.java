package aicore.utils.page.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;

public class DragAndDropBlocksPageUtils {

	private static final Logger logger = LogManager.getLogger(DragAndDropBlocksPageUtils.class);
	private static final String PAGE_1_XPATH = "//div[@id='page-1']";
	private static final String PAGE_SELECTION_XPATH = "//div[contains(@class,'flexlayout__tab_button_top')]//div[text()='{pageName}']";
	private static final String BLOCK_SEARCH_BOX_XPATH = "//*[@data-testid='TuneIcon']/../../../..//input[@placeholder='Search']";
	private static final String WELCOME_TEXT_BLOCK_TEXT = "Welcome to the UI Builder! Drag and drop blocks to use in your app.";
	private static final String EDIT_BUTTON_DATATESTID = "viewAppPage-edit-btn";
	public static final String PREVIEW_APP_BUTTON_DATA_TEST_ID = "PlayArrowIcon";
	public static final String SHARE_APP_BUTTON_DATA_TEST_ID = "ShareRoundedIcon";
	public static final String SAVE_APP_BUTTON_DATA_TEST_ID = "SaveOutlinedIcon";
	public static final String SHOW_BUTTON_XPATH = "//a[span[text()='Show']]";
	public static final String BROWSE_TEMPLATES_XPATH = "text=Start build with a template";
	private static final String SAVE_APP_BUTTON_XPATH = "//button//*[name()='svg'][contains(@class,'lucide-save')]";

	// Blocks section
	private static final String BLOCKS_FILTER_OPTION_XPATH = "//input[@placeholder='Search']/following-sibling::button";
	private static final String BLOCKS_FILTER_MENU_OPTION_XPATH = "//span[text()='{filterOption}']/..//button";
	private static final String BLOCKS_FILTER_SELECTED_OPTION_XPATH = "//div//p[text()='{filterOption}']";
	private static final String APPLY_BTN_XPATH = "//button[text()='Apply']";
	private static final String CLEAR_ALL_BTN_XPATH = "//button[text()='Clear All']";
	private static final String BLOCKS_OPTION_XPATH = "//div[contains(@class,'flexlayout__border_button')][@title='Blocks']";
    private static final String LEFT_PANEL_TAB_XPATH = "//div[contains(@class,'flexlayout__border_button')][@title='{tabName}']";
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
	private static final String MENU_OPTION_XPATH = "//button[contains(@class,'MuiButtonBase-root MuiIconButton-root MuiIconButton-edgeStart')]";
	private static final String MENU_CLOSED_ICON_XPATH = "//button[@aria-label='menu']//*[local-name()='svg' and @data-testid='MenuIcon']";
	private static final String APP_LOGO_ON_EDIT_PAGE_XPATH = "//h6[text()='{appName}']";
	private static final String LOGS_BLOCK_ON_PAGE_XPATH = "//div[contains(@data-block,'logs')]//span[text()='{logsText}']";
	private static final String INPUT_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Input";
	private static final String DATA_GRID_DATA_TESTID = "blockMenuCardContent-card-Data-Grid";
	private static final String COLUMN_HEADERS_XPATH = "//div[contains(@class,'MuiDataGrid-columnHeaderTitleContainerContent')]//div";
	private static final String DELETE_COLUMN_BUTTON_XPATH = "//div[span[@title='{columnName}']]//following-sibling::div";
    private static final String DATA_GRID_ROWS_COUNT_XPATH = "//tbody//tr";
    private static final String DATA_GRID_INFO_XPATH = "//span[text()='Rows per page:']/parent::div/following-sibling::span";
    private static final String PAGINATION_DROP_DOWN_XPATH = "//span[text()='Rows per page:']/following-sibling::button[@role='combobox']";
    private static final String PAGINATION_CONTROLS_XPATH = "//span[text()='Rows per page:']/parent::div/following-sibling::div/button";
	private static final String CHIP_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Chip";
	private static final String ICON_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Icon";

	private static final String IFRAME_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Iframe";
	private static final String IMAGE_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Image";
	private static final String PROGRESS_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Progress";
	// drag and dropped blocks on page
	private static final String CHART_XPATH = "//div[@class='echarts-for-react ']";
	private static final String DROPPED_TEXT_BLOCK_XPATH = "//p[text()='Hello world']";
	private static final String DROPPED_LINK_BLOCK_XPATH = "//a[text()='Insert text']";
	private static final String DROPPED_MARKDOWN_BLOCK_XPATH = "//p[strong[text()='Hello world']]";
	private static final String DROPPED_LOGS_BLOCK_XPATH = "//div[text()='Attach Query']";
	private static final String DROPPED_INPUT_BLOCK_XPATH = "//label[text()='Example Input']";
	private static final String DROPPED_DATA_GRID_BLOCK_XPATH = "//div[./span[normalize-space()='grid--1']]";

	private static final String DROPPED_AREA_CHART_XPATH = "//div[@class='vega-embed']";
	private static final String DROPPED_MERMAID_CHART_XPATH = "//pre[@class='mermaid']";
	private static final String DROPPED_ACCORDION_BLOCK_XPATH = "//div[@data-block='accordion--1']";
	private static final String DROPPED_BUTTON_BLOCK_XPATH = "//button[span[text()='Submit']]";
	private static final String DROPPED_CHIP_BLOCK_XPATH = "//div[@data-block='chip--1']";
	private static final String DROPPED_ICON_BLOCK_XPATH = "//div[@data-block='icon--1']";

	private static final String DROPPED_IFRAME_BLOCK_XPATH = "//span[@data-block='iframe--1']";
	private static final String DROPPED_IMAGE_BLOCK_XPATH = "//div[@data-block='image--1']";
	private static final String DROPPED_PROGRESS_BLOCK_XPATH = "//div[@data-block='progress--1']";
	// Area Chart
	private static final String AREA_CHART_DATA_TESTID = "blockMenuCardContent-card-Area-Chart";
	private static final String DUPLICATE_ICON_XPATH = "//button[@aria-label='Duplicate' or .//img[@alt='Duplicate Icon']]";
	private static final String DELETE_ICON_XPATH = "//button[.//*[name()='svg' and contains(@class,'lucide-trash2')]]";
	private static final String CLICK_ON_AREA_CHART_VIEW_OPTIONS = "//div[@aria-label='Vega visualization']";
	private static final String DUPLICATE_TOOLTIP_MESSAGE_XPATH = "//div[contains(@class, 'MuiTooltip-tooltip') and text()='Duplicate']";
	private static final String DELETE_TOOLTIP_MESSAGE_XPATH = "//div[contains(@class, 'MuiTooltip-tooltip') and text()='Delete']";
	private static final String CHART_COUNT_ON_PAGE_XPATH = "//canvas[@class='marks']";

	// Bookmark app
	private static final String BOOKMARKED_APP_TAB_DATA_TESTID = "appCatalogPage-bookmarked-btn";
	private static final String MY_APPS_TAB_DATA_TESTID = "appCatalogPage-myApps-btn";
	private static final String APP_BOOKMARK_XPATH = "//button[@aria-label='Add bookmark']";
	private static final String APP_UNBOOKMARK_XPATH = "//button[@aria-label='Remove bookmark']";
	private static final String BOOKMARKED_APP_XPATH = "//h3[text()='{appName}']";
	// App section
	private static final String APP_DISPALY_APP_SECTION = "//button[@data-testid='appCatalogPage-myApps-btn']/ancestor::div//h3[text()='{appName}']";
	private static final String APP_DISCOVRABLE_SECTION_DATATESTID = "appCatalogPage-discoverable-btn";
	private static final String CREATED_APP_DISPLAY_DISCOVEABLE_SECTION_XPATH = "//div[contains(@data-testid,'appTileCard')]";
	private static final String APP_SYSTEM_SECTION_DATATESTID = "appCatalogPage-systemApps-btn";
	private static final String APP_DISPLAY_IN_SYSTEM_SECTION_DATATESTID = "appTileCard-{appName}-filler";
	private static final String APP_BOOKMARK_FOR_APP_XPATH = "//div[contains(@data-testid,'appTileCard')][.//h3[contains(text(),'{appName}')]]//button[@aria-label='Add bookmark']";


	// Bar Chart tool
	private static final String BARCHART_ISVISIBLE_XPATH = "//div[@class='echarts-for-react ']";	
	private static final String ADD_CUSTOME_COLOR_PALETTE_XPATH = "//button[text()='+ Add Custom Color Palette']";
	private static final String COLOR_PALETTE_ICON_XPATH = "//button[@aria-label='select colour']";
	private static final String COLOR_CHECK_ICON_XPATH = "//button[.//*[contains(@class,'lucide-check')]]";	
	private static final String ADD_COLOR_XPATH ="//button[normalize-space()='Add']";
	private static final String ADDED_COLOR_PALETTE_XPATH = "//div[normalize-space()='MyPalette']";
	private static final String LEGEND_OPTION_XPATH = "//span[text()='Legend']";
	private static final String LEGEND_OPTION_CHECKBOX_XPATH = "//span[normalize-space(.)='Show Legend']/preceding-sibling::button[@role='switch']";
	private static final String EDIT_AXIS_OPTION_XPATH = "//span[text()='Edit {axis}']";
	public static final String VALUE_LABELS_DROPDOWN_XPATH = "//li[normalize-space()='{valueLabelPosition}']";
	private static final String SHOW_AXIS_TITLE_XPATH = "//span[normalize-space(.)='Show Axis Title']/preceding-sibling::button[@role='switch']";
	private static final String AXIS_TITLE_XPATH = "//span[contains(text(),'Set Axis Title')]/parent::div//input";
	private static final String AXIS_FONT_SIZE_XPATH = "//span[contains(text(),'Edit Axis Title Font Size')]/parent::div//input";
	private static final String AXIS_GAP_XPATH = "//span[normalize-space(.)='Axis Gap']/parent::div//input";
	private static final String AXIS_LABEL_FONT_SIZE_XPATH = "//span[contains(text(),'Edit Label Font Size:')]/parent::div//input";
	private static final String AXIS_SHOW_LABELS_XPATH = "//span[normalize-space(.)='Show {axis} Labels']/preceding-sibling::button[@role='switch']";
	private static final String AXIS_ROATATE_VALUE_XPATH = "//span[normalize-space(.)='Rotate {axis} Values:']/parent::div//span[@role='slider']";
	private static final String AXIS_LINE_TICK_XPATH = "//span[normalize-space(.)='Show {axis} Line Ticks']/preceding-sibling::button[@role='switch']";
	private static final String AXIS_ZOOM_XPATH = "//span[normalize-space(.)='Show / Hide {axis} Zoom']/preceding-sibling::button[@role='switch']";
	private static final String SHOW_VALUE_LABEL_XPATH = "//p[normalize-space()='Show Value Labels']/preceding-sibling::span//input[@type='checkbox']";
	private static final String SHOW_VALUE_LABEL_POSITION_XPATH = "//div[@id='label-position']";
	private static final String SHOW_VALUE_LABEL_SELECT_ALIGNMENT_XPATH = "//div[@id='alignment-label']";
	private static final String SHOW_VALUE_LABEL_FONT_XPATH = "//div[@id='font']";
	private static final String SHOW_VALUE_LABEL_FONT_SIZE_XPATH = "//input[@id='font-size']";
	private static final String SHOW_VALUE_LABEL_FONT_WEIGHT_XPATH = "//div[@id='font-weight']";
	private static final String SHOW_VALUE_LABEL_SELECT_COLOR_XPATH = "//button[@aria-label='select colour']";
	private static final String SHOW_VALUE_LABEL_CHOOSE_COLOR_XPATH = "//div[@title='#000000']";
	private static final String BAR_STYLE_CHHOSE_COLOR_XPATH = "//div[@title='#4A90E2']";
	private static final String SHOW_ROATATE_VALUE_LABEL_XPATH = "//input[@id='rotate-label']";
	private static final String CHART_TOOL_NAME_XPATH = "//span[text()='{toolName}']";
	private static final String BAR_STYLE_WIDTH_OPTION_XPATH = "//label[normalize-space()='Bar Width']/following::input[@aria-orientation='horizontal']";
	private static final String CHART_TITLE_SELECT_ALIGNMENT_XPATH = "//span[normalize-space(.)='Select Alignment']/following-sibling::button[@role='combobox']";
	private static final String CHART_TITLE_SELECT_FONT_FAMILY_XPATH = "//span[normalize-space(.)='Select Font Family']/following-sibling::button[@role='combobox']";
	private static final String CHART_TITLE_FONT_WEIGHT_XPATH = "//span[normalize-space(.)='Select Font Weight']/following-sibling::button[@role='combobox']";
	private static final String SELECT_OPTION_XPATH = "//*[@role='option'][normalize-space()='{option}']";
	private static final String CHART_TITLE_NAME_XPATH = "//input[@id='name']";
	private static final String CHART_TITLE_SIZE_XPATH = "//input[@id='size']";
	private static final String CHART_SHOW_TITLE_XPATH = "//span[normalize-space(.)='Show Title']/preceding-sibling::button[@role='switch']";
	private static final String RESIZING_HEIGHT_XPATH = "//span[normalize-space(.)='Height']/parent::div/following-sibling::div//input";
	private static final String RESIZING_WIDTH_XPATH = "//span[normalize-space(.)='Width']/parent::div/following-sibling::div//input";
	private static final String BLOCK_SETTINGS_XPATH = "//div[@class='flexlayout__border_button_content' and text()='Block Settings']/parent::div";
	private static final String CONTAINER_SETTING_DATATESTID = "blockMenuCardContent-card-Container";
	private static final String BLOCK_SECTION_XPATH = "//p[text()='{textName}'] | //div[text()='{textName}']";
	private static final String DELETE_BLOCK_ON_PAGE_XPATH = "//button[@aria-label='Delete']";
	private static final String SEARCH_BLOCKS_SECTION_XPATH = "//div[text()='{blockName}']";
	private static final String HTML_BLOCK_DATA_TESTID = "blockMenuCardContent-card-HTML";
	private static final String THEME_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Theme-Block";
	private static final String BUTTON_BLOCK_DATA_TESTID = "blockMenuCardContent-card-Button";
	private static final String SETTINGS_PANEL_TITLE_XPATH = "//span[normalize-space()='{sectionName}']";
	private static final String SECTION_ON_BLOCK_SETTINGS_XPATH = "//button[normalize-space()='{sectionName}']";
	private static final String OPTION_UNDER_SECTION_XPATH = "//p[text()='{section}']/parent::div/following-sibling::div//div[text()='{optionName}']";
	private static final String APP_LEFT_PANEL_OPTION_DATATESTID = "workspace-{option}-image";
	private static final String NEW_ACTION_XPATH = "//*[text()='{blockName}']//../../../..//button//*[@data-testid='AddIcon']";
	private static final String ICON_OPTION_FROM_GENERAL_SETTING_XPATH = "//p[text()='{optionName}']/following::input";
	private static final String EXPORT_BUTTON_XPATH = "//div[contains(@class,'button--unselected')]//div[text()='Export']";
	private static final String EXPORT_DATA_SECTION_XPATH = "//h6[text()='Export Data']/ancestor::div[@class='flexlayout__tab_moveable']";
	private static final String EXPORTED_FILE_IN_NOTEBOOK_SECTION_XPATH = "//span[text()='export_{frameId}_{fileType}']";
	private static final String SELECT_FILE_OPTION_XPATH = "//select[contains(@class,'w-full rounded border')]";
	private static final String SELECT_FRAME_OPTION_XPATH = "//select[contains(@id,'export-frame-select')]";
	private static final String CLICK_ON_EXPORT_BUTTON_XPATH = "//button[text()='{buttonName}']";
	private static final String DIRECT_EXPORT_TOGGLE_XPATH = "//div//p[text()='Direct Export']/following::button[@role='switch']";
	private static final String EXPORT_DATA_SUCCESS_TOAST_MESSAGE_XPATH = "//li[@data-type='success']";
	private static Download download;

	public static boolean verifyPage1IsVisible(Page page) {
		Locator element = page.locator(PAGE_1_XPATH).first();
		element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return element.isVisible();
	}
	
	
	

	public static boolean verifyWelcomeTextboxIsVisible(Page page) {
		boolean isWelcomeTextboxVisible = page.getByText(WELCOME_TEXT_BLOCK_TEXT).isVisible();
		return isWelcomeTextboxVisible;
	}

	public static String verifyWelcomeText(Page page) {
		String actualWelcomeText = page.getByText(WELCOME_TEXT_BLOCK_TEXT).textContent().trim();
		return actualWelcomeText;
	}

	public static void navigateToHomePageFromAppEditPage(Page page) {
		String appNameWithLogo = ConfigUtils.getValue(AICoreTestConstants.APP_NAME);
		if (page.locator(MENU_CLOSED_ICON_XPATH).isVisible()) {
			page.locator(MENU_OPTION_XPATH).click();
		}
		page.locator(APP_LOGO_ON_EDIT_PAGE_XPATH.replace("{appName}", appNameWithLogo)).click();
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
    
    @Step("Click on left panel tab: {tabName}")
    public static void clickOnLeftPanelTab(Page page, String tabName) {
        Locator tab = page.locator(LEFT_PANEL_TAB_XPATH.replace("{tabName}", tabName)).first();
        Waits.waitForElementClickable(tab);
        tab.click();
    }

    public static boolean isLeftPanelTabSelected(Page page, String tabName) {
        Locator tab = page.locator(LEFT_PANEL_TAB_XPATH.replace("{tabName}", tabName)).first();
        Waits.waitForElementVisible(tab);
        String classAttr = tab.getAttribute("class");
        return classAttr != null && classAttr.contains("flexlayout__border_button--selected");
    }

    public static void clickOnBlocksOption(Page page) {
        logger.info("Starting: clickOnBlocksOption");
        Locator blocksOption = page.locator(BLOCKS_OPTION_XPATH);
        Waits.waitForElementVisible(blocksOption);
        String classAttr = blocksOption.getAttribute("class");
        if (classAttr == null || !classAttr.contains("flexlayout__border_button--selected")) {
            blocksOption.click();
            page.waitForTimeout(300); 
        }
        logger.info("Completed: clickOnBlocksOption");
    }


	public static void clickOnBlocksFilterOption(Page page) {
		Locator blockFilterOption = page.locator(BLOCKS_FILTER_OPTION_XPATH);
		blockFilterOption.click();
	}

	public static void clickBlockFilterMenuOption(Page page, String filterOption) {
		Locator blockFilterOption = page.locator(BLOCKS_FILTER_MENU_OPTION_XPATH.replace("{filterOption}", filterOption));
		blockFilterOption.click();
	}

	public static boolean isBlockVisibleForSelectedFilter(Page page, String filterOption) {
		Locator blockFilterOption = page.locator(BLOCKS_FILTER_SELECTED_OPTION_XPATH.replace("{filterOption}", filterOption));
		return blockFilterOption.isVisible();
	}

	public static void clickApplyBtn(Page page) {
		page.waitForTimeout(500); // Add a short wait to ensure the UI has updated after selecting the filter option
		Locator applyBtn = page.locator(APPLY_BTN_XPATH);
		applyBtn.click();
	}

	public static void clickClearAllBtn(Page page) {
		Locator clearAllBtn = page.locator(CLEAR_ALL_BTN_XPATH);
		clearAllBtn.click();
		page.waitForTimeout(500); // Add a short wait to ensure the UI has cleared the filters after clicking Clear All
	}

	public static void closeBlocksOption(Page page) {
		Locator blocksOption = page.locator(BLOCKS_OPTION_XPATH);
		if (blocksOption.getAttribute("class").contains("flexlayout__border_button--selected")) {
			blocksOption.click();
		}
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
	        break;
	    default:
	        Locator targetBox1 = page.getByText(WELCOME_TEXT_BLOCK_TEXT);
	        Waits.waitForElementVisible(targetBox1); 
	        if (!targetBox1.isVisible()) {
	            logger.error("Drop target (welcome textbox / canvas) is not visible");
	            throw new AssertionError("Drop target is not visible - canvas may not be rendered");
	        }
	        CommonUtils.moveMouseToCenterWithMargin(page, targetBox1, 0, 20);
	        page.mouse().up();
	    }
	    logger.info("Completed: blockDropPosition for block '{}'", blockName);
	}


	public static void enterTextInTextField(Page page, String text) {
		page.getByRole(AriaRole.REGION).filter(new Locator.FilterOptions().setHasText("TextEnable Typewriting"))
				.getByPlaceholder("Enter text or select query").click();
		page.getByRole(AriaRole.REGION).filter(new Locator.FilterOptions().setHasText("TextEnable Typewriting"))
				.getByPlaceholder("Enter text or select query").fill(text);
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
			DroppedBlockLocator.click();
		}
	}
	
	public static void mouseHoverOnBlock(Page page, String blockName) {
	    logger.info("Starting: mouseHoverOnBlock for block '{}'", blockName);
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
        page.locator(SAVE_APP_BUTTON_XPATH).click();
        try {
            page.waitForLoadState(LoadState.NETWORKIDLE, new Page.WaitForLoadStateOptions().setTimeout(5000));
        } catch (RuntimeException e) {
            page.waitForTimeout(1500);
        }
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

	public static void selectPage(Page page, String pageName) {
        logger.info("Starting: selectPage ");
		page.locator(PAGE_SELECTION_XPATH.replace("{pageName}", pageName)).first().click();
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

	public static void takeChartScreenshot(Page page, String actualImagePath, String chart) {
		Locator chartLocator;
		switch (chart) {
		case "Mermaid Chart":
			chartLocator = page.locator(DROPPED_MERMAID_CHART_XPATH);
			break;
		case "Color Pallette Tool":
			chartLocator = page.locator(CHART_XPATH);
			break;
		case "Legend Chart Tool":
			chartLocator = page.locator(CHART_XPATH);
			break;

		case "Edit X-Axix Tool":
			chartLocator = page.locator(CHART_XPATH);
			break;

		default:
			chartLocator = page.locator(CHART_XPATH);
		}
		Path path = Paths.get(actualImagePath);
		page.waitForTimeout(4000);
		chartLocator.screenshot(new Locator.ScreenshotOptions().setPath(path));
	}
	
	public static void clickOnAreaChartTOViewOptions(Page page) {
		page.locator(CLICK_ON_AREA_CHART_VIEW_OPTIONS).click();
	}

	public static int getInitialcount(Page page, String blockName) {
		Locator droppedBlockLocator;
		switch (blockName) {
		case "Scatter Plot":
		case "Line Chart":
		case "Bar Chart":
		case "Bar Chart - Stacked":
		case "Pie Chart":
		case "Gantt Chart":
		case "Dendrogram Chart":
		case "World Map Chart":
			droppedBlockLocator = page.locator(CHART_XPATH);
			break;
		case "Data Grid":
			droppedBlockLocator = page.locator(DROPPED_DATA_GRID_BLOCK_XPATH);
			break;
		case "Area Chart":
			droppedBlockLocator = page.locator(DROPPED_AREA_CHART_XPATH);
			break;
		case "Mermaid Chart":
			droppedBlockLocator = page.locator(DROPPED_MERMAID_CHART_XPATH);
			break;
		default:
			logger.error("Invalid block name: " + blockName);
			throw new IllegalArgumentException("Invalid block name: " + blockName);
		}
		return droppedBlockLocator.count();
	}

	public static boolean canSeeDuplicateIcon(Page page) {
		return page.locator(DUPLICATE_ICON_XPATH).isVisible();
	}


	public static void clickOnDuplicateIcon(Page page) {
		Locator duplicateButton = page.locator(DUPLICATE_ICON_XPATH).first();
		if (duplicateButton.isVisible()) {
			duplicateButton.click();
			return;
		}
		Locator moreActionsButton = page.getByTitle("More actions");
		AICorePageUtils.waitFor(moreActionsButton);
		moreActionsButton.click();

		Locator duplicateOption = page.getByText("Duplicate", new Page.GetByTextOptions().setExact(true));
		AICorePageUtils.waitFor(duplicateOption);
		duplicateOption.click();
	}


	public static boolean duplicatedChartIsVisiable(Page page, int previousCount, String blockName) {
		Locator droppedBlockLocator;
		switch (blockName) {
		case "Scatter Plot":
		case "Line Chart":
		case "Bar Chart":
		case "Bar Chart - Stacked":
		case "Pie Chart":
		case "Gantt Chart":
		case "Dendrogram Chart":
		case "World Map Chart":
			droppedBlockLocator = page.locator(CHART_XPATH);
			break;
		case "Data Grid":
			droppedBlockLocator = page.locator(DROPPED_DATA_GRID_BLOCK_XPATH);
			break;
		case "Area Chart":
			droppedBlockLocator = page.locator(DROPPED_AREA_CHART_XPATH);
			break;
		case "Mermaid Chart":
			droppedBlockLocator = page.locator(DROPPED_MERMAID_CHART_XPATH);
			break;
		default:
			logger.error("Invalid block name: " + blockName);
			throw new IllegalArgumentException("Invalid block name: " + blockName);
		}
		page.waitForCondition(() -> droppedBlockLocator.count() == previousCount + 1);
		if (droppedBlockLocator.count() > 0) {
			droppedBlockLocator.last().scrollIntoViewIfNeeded();
		}
		int updatedChartCount = droppedBlockLocator.count();
		return updatedChartCount == previousCount + 1;
	}

	public static boolean canSeeDeleteIcon(Page page) {
		return page.locator(DELETE_ICON_XPATH).isVisible();
	}

	public static void clickOnDeleteIcon(Page page) {
		page.locator(DELETE_ICON_XPATH).click();
	}

	public static boolean chartIsRemoved(Page page, int previousCount, String chartName) {
		Locator chartLocator;
		switch (chartName) {
		case "Scatter Plot":
		case "Line Chart":
		case "Bar Chart":
		case "Bar Chart - Stacked":
		case "Pie Chart":
		case "Gantt Chart":
		case "Dendrogram Chart":
		case "World Map Chart":
			chartLocator = page.locator(CHART_XPATH);
			break;
		case "Data Grid":
			chartLocator = page.locator(DROPPED_DATA_GRID_BLOCK_XPATH);
			break;
		case "Area Chart":
			chartLocator = page.locator(DROPPED_AREA_CHART_XPATH);
			break;
		case "Mermaid Chart":
			chartLocator = page.locator(DROPPED_MERMAID_CHART_XPATH);
			break;
		default:
			logger.error("Invalid block name: " + chartName);
			throw new IllegalArgumentException("Invalid block name: " + chartName);
		}
		page.waitForCondition(() -> chartLocator.count() == previousCount - 1);
		int updatedChartCount = chartLocator.count(); // Count charts again
		return updatedChartCount == previousCount - 1;
	}

	public static void hoverOnDuplicateIcon(Page page) {
		page.locator(DUPLICATE_ICON_XPATH).hover();
	}

	public static boolean checkTooltipMessageOfDuplicate(Page page, String expectedresult) {
		String actualResult = page.locator(DUPLICATE_TOOLTIP_MESSAGE_XPATH).textContent();
		return actualResult != null && actualResult.contains(expectedresult);
	}

	public static void hoverOnDeleteIcon(Page page) {
		page.locator(DELETE_ICON_XPATH).hover();
	}

	public static boolean checkTooltipMessageOfDeleteIcon(Page page, String expectedresult) {
		String actualResult = page.locator(DELETE_TOOLTIP_MESSAGE_XPATH).textContent();
		return actualResult != null && actualResult.contains(expectedresult);
	}

	public static void clickOnDuplicateIconMultipleTimes(int count, Page page) {
		for (int i = 0; i < count; i++) {
			Locator duplicateIcon = page.locator(DUPLICATE_ICON_XPATH); // Step 1: Click on Duplicate icon
			duplicateIcon.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
			duplicateIcon.click();
			page.waitForTimeout(500); 
			if (i < count - 1) {
				Locator firstChart = page.locator(CHART_COUNT_ON_PAGE_XPATH).first();

				firstChart.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
				firstChart.click();
				page.waitForTimeout(300); 
			}
		}
	}

	public static int countCheck(Page page) {
		return page.locator(CHART_COUNT_ON_PAGE_XPATH).count();
	}

	public static int waitForChartCount(Page page, int expectedCount) {
		Locator charts = page.locator(CHART_COUNT_ON_PAGE_XPATH);
		int retries = 20;
		for (int i = 0; i < retries; i++) {
			int currentCount = charts.count();
			if (currentCount == expectedCount) {
				return currentCount;
			}
			page.waitForTimeout(500);
		}
		int finalCount = charts.count();
		throw new RuntimeException("Expected " + expectedCount + " charts, but found " + finalCount);
	}

	public static void clickOnSyncChangesButton(Page page) {
		page.getByTestId("SyncIcon").click();
	}

	public static List<String> checkDataGridColumnNamesOnUI(Page page) {
		Locator columnNames = page.locator(COLUMN_HEADERS_XPATH);
		columnNames.last().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return columnNames.allTextContents();
	}

	public static void removeColumnFromDataGrid(Page page, String columnName) {
		page.locator(DELETE_COLUMN_BUTTON_XPATH.replace("{columnName}", columnName)).isVisible();
		page.locator(DELETE_COLUMN_BUTTON_XPATH.replace("{columnName}", columnName)).click();
	}

        private static int waitForRowsAtMost(Page page, int maxRows) {
                int count = page.locator(DATA_GRID_ROWS_COUNT_XPATH).count();
                for (int attempt = 0; attempt < 20 && count > maxRows; attempt++) {
                        page.waitForTimeout(500);
                        count = page.locator(DATA_GRID_ROWS_COUNT_XPATH).count();
                }
                return count;
        }

	public static void validatePaginationForRowsPerPageOptions(Page page, List<String> rowsPerPageOptions) {
		for (String rowsPerPage : rowsPerPageOptions) {
			page.locator(PAGINATION_DROP_DOWN_XPATH).click();
			page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(rowsPerPage).setExact(true)).click();
                    int actualRowsCount = waitForRowsAtMost(page, Integer.parseInt(rowsPerPage));
			if (actualRowsCount > Integer.parseInt(rowsPerPage)) {
				throw new AssertionError(
						"Displayed record rows " + actualRowsCount + " exceed selected rows per page " + rowsPerPage);
			}
			String displayedRowsText = page.locator(DATA_GRID_INFO_XPATH).textContent().trim();
			String[] parts = displayedRowsText.split("of");
			String secondValue = parts[1].trim();
			int totalRows = Integer.parseInt(secondValue);
			int expectedPages = (int) Math.ceil((double) totalRows / Integer.parseInt(rowsPerPage));

			for (int i = 1; i < expectedPages; i++) {
				page.locator(PAGINATION_CONTROLS_XPATH).first().isVisible();
				page.locator(PAGINATION_CONTROLS_XPATH).last().isEnabled();
				page.locator(PAGINATION_CONTROLS_XPATH).last().click();
			}
			for (int i = 1; i < expectedPages; i++) {
				page.locator(PAGINATION_CONTROLS_XPATH).first().isVisible();
				page.locator(PAGINATION_CONTROLS_XPATH).first().isEnabled();
				page.locator(PAGINATION_CONTROLS_XPATH).first().click();
			}
		}
	}

	public static void clickBookmarkIcon(Page page, String appName) {
		Locator bookmarkIcon = page.locator(APP_BOOKMARK_FOR_APP_XPATH.replace("{appName}", appName)).first();
		AICorePageUtils.waitFor(bookmarkIcon);
		bookmarkIcon.scrollIntoViewIfNeeded();
		bookmarkIcon.click();
	}

	public static void clickOnBookmarkedAppTab(Page page) {
		Locator bookmarkedTab = page.getByTestId(BOOKMARKED_APP_TAB_DATA_TESTID);
		AICorePageUtils.waitFor(bookmarkedTab);
		bookmarkedTab.click();
	}

	public static void clickOnMyAppsTab(Page page) {
		Locator myAppsTab = page.getByTestId(MY_APPS_TAB_DATA_TESTID);
		AICorePageUtils.waitFor(myAppsTab);
		myAppsTab.click();
	}

	public static boolean isBookmarkAppDisplayedInBookmarkSection(Page page, String appName) {
		Locator bookmarkedSection = page.locator(BOOKMARKED_APP_XPATH.replace("{appName}", appName)).first();
		return bookmarkedSection.isVisible();
	}

	public static void clickOnUnbookmarkforApp(Page page, String appName) {
		Locator unbookmarkIcon = page.locator(APP_UNBOOKMARK_XPATH).first();
		AICorePageUtils.waitFor(unbookmarkIcon);
		unbookmarkIcon.scrollIntoViewIfNeeded();
		unbookmarkIcon.click();
	}

	public static boolean isAppDisplayedInAllAppsSection(Page page, String appName) {
		Locator appInAllAppsSection = page.locator(APP_DISPALY_APP_SECTION.replace("{appName}", appName));
		AICorePageUtils.waitFor(appInAllAppsSection);
		return appInAllAppsSection.isVisible();
	}

	public static void clickOnDiscovrableApps(Page page) {
		Locator discovrableApp = page.getByTestId(APP_DISCOVRABLE_SECTION_DATATESTID);
		discovrableApp.isVisible();
		discovrableApp.click();
	}

	public static boolean createdAppDisplayInDiscoverableApp(Page page, String appName) {
		Locator appDispalyInDiscoverable = page.locator(CREATED_APP_DISPLAY_DISCOVEABLE_SECTION_XPATH);
		return appDispalyInDiscoverable.isVisible();
	}

	public static void clickOnSystemApps(Page page) {
		page.getByTestId(APP_SYSTEM_SECTION_DATATESTID).click();
	}

	public static boolean isAppDisplayedInSystemAppsSection(Page page, String appName) {
		return page.getByTestId(APP_DISPLAY_IN_SYSTEM_SECTION_DATATESTID.replace("{appName}", appName)).isVisible();
	}

	public static void clickOnToolTab(Page page) {
		page.locator("//button[normalize-space()='Tools']").click();
	}

	public static void applyConditional(Page page, String value) {
		page.getByTestId("selectInputSettings-Show-Block-e-chart--1-select").click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value)).click();
	}

	public static boolean isBarChartVisible(Page page) {
		page.waitForTimeout(500);
		return page.locator(BARCHART_ISVISIBLE_XPATH).isVisible();
	}

	public static boolean performAddColor(Page page) {
		page.locator(ADD_CUSTOME_COLOR_PALETTE_XPATH).click();
		page.getByPlaceholder("Enter Palette Name").fill("MyPalette");
		page.locator(COLOR_PALETTE_ICON_XPATH).click();
		page.locator("//input[@type='color']").fill("#d30d11");
		page.locator(COLOR_CHECK_ICON_XPATH).click();
		page.locator("//input[@type='color']").fill("#0d14d3");		
		page.locator(COLOR_CHECK_ICON_XPATH).click();		
		page.locator(ADD_COLOR_XPATH).click();
		return page.locator(ADDED_COLOR_PALETTE_XPATH).first().isVisible();
		
	}

	public static void performCheckColor(Page page) {
		page.waitForTimeout(3000);
		page.locator(ADDED_COLOR_PALETTE_XPATH).first().click();
	}

	public static void clickOnLegendOptionAndTurnOnTheToggle(Page page) {
		page.locator(LEGEND_OPTION_XPATH).click();
		page.locator(LEGEND_OPTION_CHECKBOX_XPATH).check();
	}

	public static void clickOnEditXAxisOption(Page page, String axis) {
		page.locator(EDIT_AXIS_OPTION_XPATH.replace("{axis}", axis)).click();
	}

	private static void setSliderValue(Locator thumb, int target) {
		thumb.focus();
		for (int i = 0; i < 400; i++) {
			int current = Integer.parseInt(thumb.getAttribute("aria-valuenow"));
			if (current == target) {
				return;
			}
			thumb.press(current < target ? "ArrowRight" : "ArrowLeft");
		}
		throw new AssertionError("Slider did not reach " + target);
	}

	public static void updateToolSettings(Page page, String valueName, String values) {
		String axisName = valueName.replace(" ", "");
		String axisNameWithDash = valueName.replace(" ", "-");
		for (String pair : values.split(", ")) {
			if (!pair.contains("=")) {
				throw new AssertionError("Invalid parameter: " + pair);
			}
			String[] kv = pair.split("=", 2);
			String key = kv[0];
			String value = kv[1].trim();
			switch (key) {
			case "Show Axis Title":
				boolean shouldShowTitle = Boolean.parseBoolean(value);
				boolean currentTitle = page.locator(SHOW_AXIS_TITLE_XPATH).isChecked();
				if (currentTitle != shouldShowTitle) {
					page.locator(SHOW_AXIS_TITLE_XPATH).click();
				}
				break;

			case "Set Axis Title":
				page.locator(AXIS_TITLE_XPATH).fill(value);
				break;

			case "Edit Axis Title Font Size":
				page.locator(AXIS_FONT_SIZE_XPATH).fill(value);
				break;

			case "Axis Gap":
				page.locator(AXIS_GAP_XPATH).fill(value);
				break;

			case "Edit Label Font Size":
				page.locator(AXIS_LABEL_FONT_SIZE_XPATH).fill(value);
				break;

			case "Show XAxis Labels":
			case "Show YAxis Labels":
				boolean shouldShow = Boolean.parseBoolean(value);
				boolean current = page.locator(AXIS_SHOW_LABELS_XPATH.replace("{axis}", axisName)).isChecked();
				if (current != shouldShow) {
					page.locator(AXIS_SHOW_LABELS_XPATH.replace("{axis}", axisName)).click();
				}
				break;

			case "Rotate X-Axis Values":
			case "Rotate Y-Axis Values":
				setSliderValue(page.locator(AXIS_ROATATE_VALUE_XPATH.replace("{axis}", axisNameWithDash)), Integer.parseInt(value));
				break;

			case "Show XAxis Line Ticks":
			case "Show YAxis Line Ticks":
				boolean ticks = Boolean.parseBoolean(value);
				boolean currentTicks = page.locator(AXIS_LINE_TICK_XPATH.replace("{axis}", axisName)).isChecked();
				if (currentTicks != ticks) {
					page.locator(AXIS_LINE_TICK_XPATH.replace("{axis}", axisName)).click();
				}
				break;

			case "Show / Hide X-Axis Zoom":
			case "Show / Hide Y-Axis Zoom":
				boolean zoom = Boolean.parseBoolean(value);
				boolean currentZoom = page.locator(AXIS_ZOOM_XPATH.replace("{axis}", axisNameWithDash)).isChecked();
				if (currentZoom != zoom) {
					page.locator(AXIS_ZOOM_XPATH.replace("{axis}", axisNameWithDash)).click();
				}
				break;
			case "Show Title":
				boolean shouldShowTitle1 = Boolean.parseBoolean(value);
				boolean currentTitle1 = page.locator(CHART_SHOW_TITLE_XPATH).isChecked();
				if (currentTitle1 != shouldShowTitle1) {
					page.locator(CHART_SHOW_TITLE_XPATH).click();
				}
				break;
			case "Title Name":
				page.locator(CHART_TITLE_NAME_XPATH).fill(value);
				break;
			case "Text Size":
				page.locator(CHART_TITLE_SIZE_XPATH).fill(value);
				break;
			case "Select Font Family":
				page.locator(CHART_TITLE_SELECT_FONT_FAMILY_XPATH).click();
				page.locator(SELECT_OPTION_XPATH.replace("{option}", value)).click();
				break;

			case "Select Font Weight":
				page.locator(CHART_TITLE_FONT_WEIGHT_XPATH).click();
				page.locator(SELECT_OPTION_XPATH.replace("{option}", value)).click();
				break;
			case "Select Colour":
				page.locator(SHOW_VALUE_LABEL_SELECT_COLOR_XPATH).click();
				page.locator("//input[@type='color']").fill("#000000");
				page.keyboard().press("Escape");
				break;
			case "Select Alignment":
				page.locator(CHART_TITLE_SELECT_ALIGNMENT_XPATH).click();
				page.locator(SELECT_OPTION_XPATH.replace("{option}", value)).click();
				break;
			case "Height":
				page.locator(RESIZING_HEIGHT_XPATH).fill(value);
				break;
			case "Width":
				page.locator(RESIZING_WIDTH_XPATH).fill(value);
				break;

			default:
				throw new AssertionError("Unknown Value setting: " + key);
			}
		}

	}

	public static void turnOnValueLabelToggle(Page page) {
		Locator valueLabelToggle = page.locator(SHOW_VALUE_LABEL_XPATH);
		if (!valueLabelToggle.isChecked()) {
			valueLabelToggle.click();
		}
	}

	public static void updateValueLabelSettings(Page page, String values) {
		for (String pair : values.split(", ")) {
			if (!pair.contains("=")) {
				throw new AssertionError("Invalid parameter: " + pair);
			}
			String[] kv = pair.split("=", 2);
			String key = kv[0];
			String value = kv[1].trim();
			switch (key) {
			case "Position":
				page.locator(SHOW_VALUE_LABEL_POSITION_XPATH).click();
				page.locator(VALUE_LABELS_DROPDOWN_XPATH.replace("{valueLabelPosition}", value)).click();
				break;
			case "Rotate Label":
				page.locator(SHOW_ROATATE_VALUE_LABEL_XPATH).fill(value);
				break;
			case "Select Alignment":
				page.locator(SHOW_VALUE_LABEL_SELECT_ALIGNMENT_XPATH).click();
				page.locator(VALUE_LABELS_DROPDOWN_XPATH.replace("{valueLabelPosition}", value)).click();
				break;
			case "Select Font":
				page.locator(SHOW_VALUE_LABEL_FONT_XPATH).click();
				page.locator(VALUE_LABELS_DROPDOWN_XPATH.replace("{valueLabelPosition}", value)).click();
				break;
			case "Select Font Size ":
				page.locator(SHOW_VALUE_LABEL_FONT_SIZE_XPATH).fill(value);
				break;
			case "Select Font Weight":
				page.locator(SHOW_VALUE_LABEL_FONT_WEIGHT_XPATH).click();
				page.locator(VALUE_LABELS_DROPDOWN_XPATH.replace("{valueLabelPosition}", value)).click();
				break;
			case "Select Colour":
				page.locator(SHOW_VALUE_LABEL_SELECT_COLOR_XPATH).click();
				page.locator(SHOW_VALUE_LABEL_CHOOSE_COLOR_XPATH).click();
				page.keyboard().press("Escape");
				break;
			default:
				throw new AssertionError("Unknown Value Label setting: " + key);
			}
		}

	}

	public static void clickOnToolOption(Page page, String toolName) {
		page.locator(CHART_TOOL_NAME_XPATH.replace("{toolName}", toolName)).click();

	}

	public static void updateBarStyle(Page page, String barStyleValue) {
		for (String pair : barStyleValue.split(", ")) {
			if (!pair.contains("=")) {
				throw new AssertionError("Invalid parameter: " + pair);
			}
			String[] kv = pair.split("=", 2);
			String key = kv[0];
			String value = kv[1].trim();
			switch (key) {
			case "Bar Width":
				page.locator(BAR_STYLE_WIDTH_OPTION_XPATH).fill(value);
				break;
			case "Select Colour":
				page.locator(SHOW_VALUE_LABEL_SELECT_COLOR_XPATH).click();
				page.locator(BAR_STYLE_CHHOSE_COLOR_XPATH).click();
				page.keyboard().press("Escape");
				break;
			default:
				throw new AssertionError("Unknown Bar Style setting: " + key);
			}

		}
	}

	public static void clickOnBlockSettingsOption(Page page) {
		logger.info("Starting: clickOnBlockSettingsOption");
		Locator blockSetting = page.locator(BLOCK_SETTINGS_XPATH);
		Waits.waitForElementVisible(blockSetting);
		if (blockSetting.isVisible()) {
			blockSetting.click(new Locator.ClickOptions().setForce(true));
		}
		logger.info("Completed : clickOnBlockSettingsOption ");
	}

	public static void deleteBlockOnPage(Page page, String blockName) {
		page.locator(BLOCK_SECTION_XPATH.replace("{textName}", blockName)).click();
		page.locator(DELETE_BLOCK_ON_PAGE_XPATH).click();
	}

	public static void searchBlockFromBlocksSection(Page page, String blockName) {
		Locator block = page.locator(SEARCH_BLOCKS_SECTION_XPATH.replace("{blockName}", blockName));
		block.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
		block.scrollIntoViewIfNeeded();
	}

	public static void clickOnBlockOnPage(Page page, String blockName) {
		page.locator(SEARCH_BLOCKS_SECTION_XPATH.replace("{blockName}", blockName)).click();
	}

	public static void highlightThePage(Page page, String pageName) {
		Locator selectPage1 = page.locator(SEARCH_BLOCKS_SECTION_XPATH.replace("{blockName}", pageName)).first();
		CommonUtils.moveMouseToCenterWithMargin(page, selectPage1, 50, 30);
		page.mouse().down();
		page.waitForTimeout(100);
		page.mouse().up();
	}

	public static String getBlockSettingsPanelTitle(Page page, String expectedTitle, String option) {
		page.getByTestId(APP_LEFT_PANEL_OPTION_DATATESTID.replace("{option}", option)).first().isEnabled();
		return page.locator(SETTINGS_PANEL_TITLE_XPATH.replace("{sectionName}", expectedTitle)).textContent();
	}

	public static boolean userSeesTheSection(Page page, String sectionName) {
		Locator sectionLocator = page.locator(SECTION_ON_BLOCK_SETTINGS_XPATH.replace("{sectionName}", sectionName));
		return sectionLocator.isVisible();
	}

	public static boolean isOptionVisibleUnderSection(Page page, String sectionName, String optionName) {
		Locator optionLocator = page.locator(
				OPTION_UNDER_SECTION_XPATH.replace("{section}", sectionName).replace("{optionName}", optionName));
		optionLocator.scrollIntoViewIfNeeded();
		return optionLocator.isVisible();
	}

	public static void clickOnNewActionButton(Page page, String blockName) {
		Locator newActionButton = page.locator(NEW_ACTION_XPATH.replace("{blockName}", blockName));
		if (!newActionButton.isVisible()) {
			throw new AssertionError("New Action button is not visible");
		}
		newActionButton.click();
	}

	public static void selectActionOptionFromDropdown(Page page, String actionOption) {
		Locator queryCombobox = page.getByRole(AriaRole.COMBOBOX,
				new Page.GetByRoleOptions().setName(actionOption).setExact(true));
		AICorePageUtils.waitFor(queryCombobox);
		if (!queryCombobox.isVisible()) {
			throw new AssertionError("Action dropdown for '" + actionOption + "' is not visible");
		}
		queryCombobox.click();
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

	public static void clickOnIconOptionFromGeneralSetting(Page page, String optionName) {
		Locator selectOption = page.locator(ICON_OPTION_FROM_GENERAL_SETTING_XPATH.replace("{optionName}", optionName))
				.first();
		selectOption.click();
		selectOption.clear();
	}

	public static void selectValueForsettingOption(Page page, String value, String optionName) {
		Locator valueInput = page.locator(ICON_OPTION_FROM_GENERAL_SETTING_XPATH.replace("{optionName}", optionName))
				.first();
		valueInput.click();
		page.getByRole(AriaRole.REGION).filter(new Locator.FilterOptions().setHasText("IconShow Badge"))
				.getByRole(AriaRole.COMBOBOX).click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value)).click();
	}

	public static void clickOnExportOption(Page page) {
		Locator exportOptionLocator = page.locator(EXPORT_BUTTON_XPATH);
		if (exportOptionLocator.isVisible()) {
			exportOptionLocator.click();
		}
	}

	public static boolean isExportDataSectionVisible(Page page) {
		Locator exportDataSection = page.locator(EXPORT_DATA_SECTION_XPATH);
		return exportDataSection.isVisible();
	}

	public static boolean isExportedFileVisibleInNotebookSection(Page page, String frameId, String fileType) {
		Locator exportedFile = page.locator(
				EXPORTED_FILE_IN_NOTEBOOK_SECTION_XPATH.replace("{frameId}", frameId).replace("{fileType}", fileType));
		return exportedFile.isVisible();
	}

	public static void selectFileTypeAs(Page page, String fileType) {
		Locator fileTypeDropdown = page.locator(SELECT_FILE_OPTION_XPATH);
		fileTypeDropdown.click();
		fileTypeDropdown.selectOption(new SelectOption().setValue(fileType));
	}

	public static void selectFrameForExportData(Page page, String frameId) {
		Locator frameOption = page.locator(SELECT_FRAME_OPTION_XPATH);
		frameOption.click();
		frameOption.selectOption(new SelectOption().setValue(frameId));
	}

	public static void clickOnExportOption(Page page, String exportOption) {
		Locator exportOptionLocator = page.locator(CLICK_ON_EXPORT_BUTTON_XPATH.replace("{buttonName}", exportOption));
		if (exportOption.equalsIgnoreCase("Export Data")) {
			download = page.waitForDownload(() -> {
				exportOptionLocator.click();
			});
			Path downloadPath = Paths.get("downloads", download.suggestedFilename());
			try {
				Files.createDirectories(downloadPath.getParent());
				download.saveAs(downloadPath);
			} catch (IOException e) {
				throw new RuntimeException("Failed to save downloaded file", e);
			}
		}
		exportOptionLocator.click();

	}

	public static void setDirectExportToggle(Page page, String action) {
		Locator directExportToggle = page.locator(DIRECT_EXPORT_TOGGLE_XPATH);
		if (!directExportToggle.isChecked() && action.equalsIgnoreCase("Turn ON")) {
			directExportToggle.click();
		} else if (directExportToggle.isChecked() && action.equalsIgnoreCase("Turn OFF")) {
			directExportToggle.click();
		}

	}

	public static String getExportDataSuccessToastMessage(Page page) {
		Locator toastMessage = page.locator(EXPORT_DATA_SUCCESS_TOAST_MESSAGE_XPATH).first();
		toastMessage.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return toastMessage.textContent().trim();
	}

	public static boolean isDownloadedFileVisible(Page page, String fileType) {
		if (download == null) {
			throw new AssertionError("No download was initiated");
		}
		String fileName = download.suggestedFilename();
		fileType = fileType.replace(".", "").toLowerCase();
		return fileName.toLowerCase().endsWith("." + fileType);
	}

}