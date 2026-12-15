package aicore.utils.page.app;

import java.nio.file.Paths;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AICorePageUtils;

public class BISystemAppUtils {

	private static final String WELCOME_POPUP_CLOSE_XPATH = "//div[@class='smss-overlay__wrapper__header__times']";
	
	// app options
	private static final String APP_OPTION_ID = "#home-nav__item--new-insight";
	
	// catalog options
	private static final String CATALOG_OPTION_ID = "#home-nav__item--catalog";
	private static final String ENTER_DATABASE_NAME_TEXTBOX_XPATH = "//input[@placeholder='Database Name']";
	private static final String UPLOAD_FILE_BUTTON_XPATH = "(//input[@type='file'])[2]";
	private static final String DATABASE_CREATED_TOAST_MESSAGE_XPATH = "//div[@class='smss-alert__content smss-alert__content--closable']";
	private static final String SELECT_STARTING_POINT_TEXT_XPATH = "//span[text()='Select a Starting Point']";
	private static final String EXCEL_OPTION_XPATH = "//div[@class='smss-block__text']//span[text()='Excel']";


	// insight options
	private static final String SEARCH_DATABASE_TEXTBOX_XPATH = "//input[@id='smss-search__input' and @placeholder='Search...']";
	private static final String DATABASE_SEARCH_LIST_XPATH = "//span[text()='{DatabaseName}']";
	private static final String ADD_ALL_BUTTON_XPATH = "//button[@title='Add All']";
	private static final String IMPORT_ALL_BUTTON_XPATHS = "//button[@class='smss-btn--outline smss-btn']//span[normalize-space(text())='Import']";
	private static final String DATABASE_FRAME_XPATH = "#pipeline__component__box";
	private static final String VISUALIZE_THIS_DATA_OPTION_XPATH = "//button[@title='Visualize this data']";
	private static final String SAVE_WORKSPACE_BUTTON_XPATH = "//button[@title='Save Workspace']";
	private static final String INSIGHT_NAME_TEXTBOX_ID = "#smss-typeahead__input";
	private static final String PROJECT_NAME_DROPDOWN_XPATH = "//div[@class='smss-dropdown__toggle__text']//div[@class='app-list-dropdown__item__text']";
	private static final String PROJECT_SEARCH_TEXTBOX_XPATH = "//input[@id='smss-search__input' and @placeholder='Search']";
	private static final String PROJECT_SEARCH_LIST_XPATH = "//div[@class='smss-dropdown__list__option__label']";
	private static final String INSIGHT_SAVE_BUTTON_XPATH = "//div[@class='smss-action workspace-save__action']//span[normalize-space(text())='Save']";
	private static final String INSIGHT_SAVE_TOAST_MESSAGE_XPATH = "//div[@class='smss-alert__content smss-alert__content--closable']";

	// visualization options
	private static final String VISUALIZATION_TYPE_OPTION_XPATH = "//span[text()='{type}']";
	private static final String X_AXIS_DROPPABLE_AREA_XPATH = "//span[text()='{axis}']//../../..//ul";
	private static final String FIELD_BUTTON_XPATH = "//div[@title='{fieldName} is a Number']";
	private static final String TOOLS_OPTION_XPATH = "//span[text()='{optionName}']";
	private static final String CHART_TABLE_XPATH = "//div[@role='grid']";

	public static void navigateToBIApp(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.openSystemApp(page, "BI");
		BISystemAppUtils.closeWelcomePopup(page);
	}
	
	public static void closeWelcomePopup(Page page) {
		// accepting browser cookies
		try {
			page.getByText("Accept").click();
		} catch (Exception e) {
		}

		// welcome popup
		try {
			Locator closeBtn = page.locator(WELCOME_POPUP_CLOSE_XPATH);
			AICorePageUtils.waitFor(closeBtn);
			closeBtn.click();
		} catch (Exception e) {
			// no popup
		}
	}
	
	public static void clickOnCatalogOption(Page page) {
		page.click(CATALOG_OPTION_ID);
	}
	
	public static void clickOnAddDatabaseButton(Page page) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add Database")).click();
	}
	
	public static void enterDatabaseName(Page page, String databaseName) {
		Locator databaseNameTextbox = page.locator(ENTER_DATABASE_NAME_TEXTBOX_XPATH);
		AICorePageUtils.waitFor(databaseNameTextbox);
		databaseNameTextbox.fill(databaseName);
	}
	
	public static void uploadCSVFile(Page page) {
		page.setInputFiles(UPLOAD_FILE_BUTTON_XPATH,
				Paths.get(ConfigUtils.getValue(AICoreTestConstants.BI_IMPORT_CSV_FILE)));
	}
	
	public static String verifyDBCreatedToastMessage(Page page) {
		Locator toast = page.locator(DATABASE_CREATED_TOAST_MESSAGE_XPATH).first();
		toast.isVisible();
		return toast.textContent().trim();
	}
	
	public static void clickOnAppOption(Page page) {
		page.click(APP_OPTION_ID);
		Locator startingPointText = page.locator(SELECT_STARTING_POINT_TEXT_XPATH);
		AICorePageUtils.waitFor(startingPointText);
		startingPointText.hover();
	}
	
	public static void searchDatabaseName(Page page, String databaseName) {
		page.fill(SEARCH_DATABASE_TEXTBOX_XPATH, databaseName);
		page.click(DATABASE_SEARCH_LIST_XPATH.replace("{DatabaseName}", databaseName));
	}
	
	public static void clickOnAddAllOption(Page page) {
		page.click(ADD_ALL_BUTTON_XPATH);
	}
	
	public static void clickOnImportButtonOfSelectedColumns(Page page) {
		page.click(IMPORT_ALL_BUTTON_XPATHS);
	}
	
	public static void mouseHoverOnDatabaseFrame(Page page) {
		page.hover(DATABASE_FRAME_XPATH);
	}
	
	public static void clickOnVisualizeDataOption(Page page) {
		page.click(VISUALIZE_THIS_DATA_OPTION_XPATH);
		// kept: the legacy BI app (not in the client source) opens the visualization with no known element to
		// wait on, and callers screenshot right after
		page.waitForTimeout(300);
	}
	
	public static void clickOnWorkspaceSaveButton(Page page) {
		page.click(SAVE_WORKSPACE_BUTTON_XPATH);
	}
	
	// createdInsightName does not have " " whitespace separator between the name and timestamp,
	// unlike appNameTesting (in CreateAppPopupUtils.java) and createdDatabaseName (in this file)
	public static void enterInsightName(Page page, String insightName) {
		page.fill(INSIGHT_NAME_TEXTBOX_ID, insightName);
	}
	
	public static void selectProjectName(Page page, String projectName) {
		page.click(PROJECT_NAME_DROPDOWN_XPATH);
		page.fill(PROJECT_SEARCH_TEXTBOX_XPATH, projectName);
		page.waitForSelector(PROJECT_SEARCH_LIST_XPATH);
		page.click(PROJECT_SEARCH_LIST_XPATH);
		page.click(INSIGHT_SAVE_BUTTON_XPATH);
	}
	
	public static String verifySavedInsightSuccessMsg(Page page) {
		Locator toast = page.locator(INSIGHT_SAVE_TOAST_MESSAGE_XPATH).last();
		return toast.textContent().trim();
	}
	
	public static void selectExcelOption(Page page) {
		page.click(EXCEL_OPTION_XPATH);
	}
	
	public static void uploadExcelFile(Page page) {
		page.setInputFiles(UPLOAD_FILE_BUTTON_XPATH,
				Paths.get(ConfigUtils.getValue(AICoreTestConstants.BI_IMPORT_EXCEL_FILE)));
	}

	public static void clickOnNewProjectButton(Page page) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("New project")).click();
	}

	public static void selectVisualizationType(Page page, String visualizationType) {
		page.locator(VISUALIZATION_TYPE_OPTION_XPATH.replace("{type}", visualizationType)).click();
	}

	public static void dragFieldToXAxis(Page page, String fieldName, String axis) {
		page.dragAndDrop(FIELD_BUTTON_XPATH.replace("{fieldName}", fieldName.toUpperCase()),
				X_AXIS_DROPPABLE_AREA_XPATH.replace("{axis}", axis));
	}

	public static void clickOnToolsOption(Page page) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("TOOLS")).isVisible();
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("TOOLS")).click();
	}

	public static void selectToolOption(Page page, String toolOption) {
		page.click(TOOLS_OPTION_XPATH.replace("{optionName}", toolOption));
	}

	public static void hoverAddPanelAndSelectAddChart(Page page, String panelType) {
		page.getByTitle("Add Panel").hover();
		page.getByTitle(panelType).click();
		page.locator(CHART_TABLE_XPATH).hover();
	}

	public static void clickOnPresentationModeOption(Page page) {
		page.getByTitle("Toggle Presentation").click();
	}

	public static void clickOnSideMenuOption(Page page) {
		page.getByTitle("Share or Export").click();
	}
}
