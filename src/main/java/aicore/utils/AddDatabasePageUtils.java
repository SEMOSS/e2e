package aicore.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.MouseButton;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.base.CommonSelectors;

public class AddDatabasePageUtils {
	private static final Logger logger = LogManager.getLogger(AddDatabasePageUtils.class);
	private static final String NEXT_BUTTON_FOR_CREATE_DATABASE_XPATH = "//button[@data-testid='database-form-submit']";
	private static final String METADATA_TABLE_XPATH = "//div[contains(@class,'react-flow__node-metamodel')]";
	private static final String VERTICAL_OPTIONS_XPATH = "//button[contains(@title, '{catalogName}')]/following-sibling::button/*[name()='svg']";
	private static final String COPY_ID_OPTION_TEXT = "copy";
	private static final String SELECT_FILTER_VALUE_XPATH = "//h6[text()='{filterCategory}']/..//following-sibling::div//span[text()='{filterValue}']";
	private static final String EDIT_BTN_XPATH = "//button[text()='Edit']";
	private static final String EXPORT_WITH_DATA_BUTTON = "With Data";
	private static final String EDIT_POPUP_XPATH = "//div//h2[contains(text(),'Edit')]";
	public static final String DATABASE_CATALOG_SEARCH_TEXTBOX_DATATESTID = "search-bar";
	private static final String SEARCHED_DATABASE_XPATH = "//p[text()='{catalogName}']";
	private static final String DATABASE_ID_XPATH = "//button[@aria-label=\"copy Database ID\"]/parent::span";
	private static final String DATABASE_DESCRIPTION_XPATH = "//h6[text()='{DatabaseDescription}']";
	private static final String DATABASE_NAME_XPATH = "//p[text()='{DatabaseName}']";

	private static final String APPLY_BUTTON_XPATH = "model-upload-submit-button";
	/** Sync Changes dialog (metadata refresh) */
	private static final String SYNC_BUTTON_TEST_ID = "sync-changes-apply-btn";
	private static final String SYNC_SELECT_ALL_TABLES_TEST_ID = "sync-changes-select-all-tables";
	private static final String IMPORT_DATABASE_BUTTON_XPATH = "//button[text()='Import']";
	private static final String DB_CATALOG_XPATH = "//p[text()='{dbName}']";
	private static final String COPY_ID_XPATH = "//div[text()='{message}']";
	private static final String SELECT_ALL_DATABASE_DATATESTID = "sync-changes-table-{dbName}";
	private static final String FORM_SECTION_XPATH = "//h4[text()='{sectionName}']";
	private static final String ADVANCED_SECTION_XPATH = "(//button[@data-testid='database-advanced-settings-toggle'])[1]";
	private static final String SECTION_FIELD_XPATH = "//h4[normalize-space()='{sectionName}']/ancestor::div//label[text()='{fieldName}']";
//	private static final String QUERY_ENTER_TEXTAREA_XPATH = "//div[@class='view-line']/ancestor::div[contains(@class,'monaco-editor') and @role='code']";
	private static final String DATABASE_CATALOG_HEADER_XPATH = "//p[normalize-space() ='Database Catalog']";
	private static final String DATABASE_SAVE_BUTTON_DATA_TESTID = "engineMetadata-save-btn";
	private static final String RUN_QUER_BUTTON_DATATESTID = "query-run-btn";

	// Workbench (opened from the engine header; was the Query tab): columns browser + SQL query editor
	private static final String WORKBENCH_OPEN_BUTTON_DATATESTID = CommonSelectors.ENGINE_WORKBENCH_BUTTON_TEST_ID;
	private static final String QUERY_EDITOR_DATATESTID = "sql-query-editor";
	private static final String QUERY_EDITOR_LINES_CSS = ".monaco-editor .view-line";
	private static final String RESET_QUERY_MENU_ITEM = "Reset Query";
	private static final String QUERY_RESULTS_HEADERS_CSS = "[data-testid='query-results-panel'] thead th";
	private static final String COLUMNS_BROWSER_DATATESTID = "database-columns--browser";
	private static final String COLUMNS_SEARCH_DATATESTID = "database-columns--search-input";
	private static final String COLUMNS_TOGGLE_ALL_DATATESTID = "database-columns--toggle-all-btn";
	private static final String COLUMNS_REFRESH_DATATESTID = "database-columns--refresh-btn";
	private static final String TABLE_HEADER_DATATESTID = "database-columns--table-header-{table}";
	/** Column rows of the columns browser (not their context menus) */
	private static final String DATA_COLUMNS_CSS = "[data-testid^='database-columns--column-']:not([data-testid^='database-columns--column-menu-'])";
	private static final String COLLAPSE_ALL_LABEL = "Collapse all";


	/** Resets the query from the editor's context menu (was a Reset button) */
	public static void clickOnResetButton(Page page) {
		Locator editor = page.getByTestId(QUERY_EDITOR_DATATESTID).locator(QUERY_EDITOR_LINES_CSS).first();
		AICorePageUtils.waitFor(editor);
		// close the editor's suggestions first; they keep the context menu from taking a click
		page.keyboard().press("Escape");
		editor.click(new Locator.ClickOptions().setButton(MouseButton.RIGHT));
		Locator reset = page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions().setName(RESET_QUERY_MENU_ITEM));
		AICorePageUtils.waitFor(reset);
		// Monaco's menu runs the item it has focused (hover focuses it) on Enter
		reset.hover();
		page.keyboard().press("Enter");
		page.waitForCondition(() -> getMonacoEditorText(page).isEmpty());
	}

	public static void verifyQueryFieldIsEmpty(Page page) {
		String queryText = getMonacoEditorText(page);

		if (!queryText.isEmpty()) {
			throw new AssertionError("Query field is not empty. Actual value: " + queryText);
		}
	}

	private static String getMonacoEditorText(Page page) {
		Locator lines = page.getByTestId(QUERY_EDITOR_DATATESTID).locator(QUERY_EDITOR_LINES_CSS);
		int count = lines.count();

		StringBuilder text = new StringBuilder();
		for (int i = 0; i < count; i++) {
			String line = lines.nth(i).textContent();
			if (line != null) {
				line = line.replace("\u00A0", "").replace("\u200B", "").trim();

				if (!line.isEmpty()) {
					if (text.length() > 0) {
						text.append("\n");
					}
					text.append(line);
				}
			}
		}
		return text.toString().trim();
	}

	public static boolean verifyFieldUnderSection(Page page, String sectionName, String fieldName) {
		page.locator(FORM_SECTION_XPATH.replace("{sectionName}", sectionName));
		if (sectionName.toLowerCase().equals("advanced settings")) {
			if (fieldName.toLowerCase().equals("not available")) {
				return true;
			}
			Locator dropdownLocator = page.locator(ADVANCED_SECTION_XPATH);
			AICorePageUtils.waitFor(dropdownLocator);
			String attributeVal = dropdownLocator.getAttribute("aria-expanded");
			dropdownLocator.scrollIntoViewIfNeeded();
			if (!dropdownLocator.isVisible()) {
				throw new AssertionError("Advanced Settings dropdown is not visible.");
			}
			if (attributeVal.equals("false")) {
				dropdownLocator.click();
			}
		}
		Locator fieldLocator = page
				.locator(SECTION_FIELD_XPATH.replace("{sectionName}", sectionName).replace("{fieldName}", fieldName));
		fieldLocator.scrollIntoViewIfNeeded();
		PlaywrightAssertions.assertThat(fieldLocator).isVisible();
		return true;
	}

	public static void clickOnApplyButton(Page page) {
		Locator applyButton = page.getByTestId(APPLY_BUTTON_XPATH);
		applyButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		if (!applyButton.isVisible() || !applyButton.isEnabled()) {
			throw new AssertionError("Apply button is not visible or enabled.");
		}
		applyButton.click();
	}

	/**
	 * Syncs the metamodel in the Sync Changes dialog. The dialog preselects the tables already in
	 * the metamodel; when none are (an empty metamodel), all tables are selected first.
	 */
	public static void clickApplyDatabaseButton(Page page) {
		Locator applyDatabaseButton = page.getByTestId(SYNC_BUTTON_TEST_ID);
		applyDatabaseButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		if (applyDatabaseButton.isDisabled()) {
			page.getByTestId(SYNC_SELECT_ALL_TABLES_TEST_ID).first().click();
		}
		if (!applyDatabaseButton.isVisible() || !applyDatabaseButton.isEnabled()) {
			throw new AssertionError("Apply button is not visible or enabled.");
		}
		applyDatabaseButton.click();
	}

	private static final double IMPORT_TIMEOUT_MS = 60000;

	public static void clickOnImportDatabaseButton(Page page) {
		Locator importDatabaseButton = page.locator(IMPORT_DATABASE_BUTTON_XPATH);
		importDatabaseButton.scrollIntoViewIfNeeded();
		importDatabaseButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		if (!importDatabaseButton.isVisible() || !importDatabaseButton.isEnabled()) {
			throw new AssertionError("Import database button is not visible or enabled.");
		}
		importDatabaseButton.click();
		// the import opens the new database's page; wait for it so the next navigation isn't undone by it
		importDatabaseButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED)
				.setTimeout(IMPORT_TIMEOUT_MS));
		page.getByTestId("Title").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
				.setTimeout(IMPORT_TIMEOUT_MS));
	}

	public static boolean verifyDatabaseTitle(Page page, String dbName) {
		Locator actualDatabaseTitle = page.getByTestId("Title");
		actualDatabaseTitle.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return actualDatabaseTitle.isVisible();
	}

	public static void clickOnNextButtonForCreateDatabase(Page page) {
		Locator nextButtonForCreateDatabase = page.locator(NEXT_BUTTON_FOR_CREATE_DATABASE_XPATH);
		if (!nextButtonForCreateDatabase.isVisible() && !nextButtonForCreateDatabase.isEnabled()) {
			throw new AssertionError("Next button on Create database is not visible/Active.");
		}
		nextButtonForCreateDatabase.click();
	}

	public static String verifyDatabaseNameInCatalog(Page page, String dbName) {
		Locator databaseName = page.locator(DB_CATALOG_XPATH.replace("{dbName}", dbName));
		AICorePageUtils.waitFor(databaseName);
		if (!databaseName.isVisible()) {
			throw new AssertionError("Database name '" + dbName + "' is not visible in the catalog.");
		}
		return databaseName.textContent();
	}

	public static void clickOnDatabaseNameInCatalog(Page page, String dbName) {
		page.getByText(dbName).click();
	}


	public static void clickOnMetadataTab(Page page) {
		CatalogPageUtils.clickOnMetadataTab(page);
	}

	public static void clickOnUsageTab(Page page) {
		AICorePageUtils.clickOnTabButton(page, "Usage");
	}

	public static void verifyMetaData(Page page) {
		Locator metadataTable = page.locator(METADATA_TABLE_XPATH);
		AICorePageUtils.waitFor(metadataTable);
		int tableCount = metadataTable.count();
		if (tableCount > 0) {
			for (int i = 0; i < tableCount; i++) {
				String metaDataContent = metadataTable.nth(i).textContent();
				if (!metadataTable.nth(i).isVisible() || metaDataContent == null || metaDataContent.length() <= 1) {
					throw new AssertionError("Metadata table is not present or does not contain valid content.");
				}
			}
		} else {
			throw new AssertionError("Metadata table is not present.");
		}
	}

	public static boolean verifyDatabaseIsVisibleInCatalog(Page page, String dbName) {
		boolean isDatabaseVisible = page.getByText(dbName).isVisible();
		return isDatabaseVisible;
	}

	public static void clickOnCopyID(Page page, String catalogName) {
		page.locator(VERTICAL_OPTIONS_XPATH.replace("{catalogName}", catalogName)).click();
		page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions().setName(COPY_ID_OPTION_TEXT)).click();
	}

	public static String verifyCopyIdSuccessToastMessage(Page page, String toastMessage) {
		Locator toastAlert = page.locator(COPY_ID_XPATH.replace("{message}", toastMessage));
		return toastAlert.textContent().trim();
	}

	public static void searchFilterValue(Page page, String filterValue) {
		page.getByPlaceholder("Search by...").fill(filterValue);
	}

	public static void selectFilterValue(Page page, String filterCategory, String filterValue) {
		Locator filterValueLocator = page.locator(SELECT_FILTER_VALUE_XPATH.replace("{filterCategory}", filterCategory)
				.replace("{filterValue}", filterValue));
		filterValueLocator.waitFor();
		filterValueLocator.click();
	}

	public static void verifyDatabaseName(Page page, String databaseName) {
		page.locator(DATABASE_NAME_XPATH.replace("{DbName}", databaseName)).isVisible();
	}

	public static void verifyDatabaseID(Page page) {
		page.getByText(DATABASE_ID_XPATH).isVisible();
	}

	public static void verifyDatabaseDescription(Page page, String databaseDescription) {
		page.getByText(DATABASE_DESCRIPTION_XPATH.replace("{DatabaseDescription}", databaseDescription)).isVisible();
	}

	public static Path clickOnExportButton(Page page) throws IOException {
		Locator actions = page.locator(CommonSelectors.ENGINE_ACTIONS_BUTTON_CSS);
		AICorePageUtils.waitFor(actions);
		Download download = page.waitForDownload(() -> {
			actions.click();
			page.locator(CommonSelectors.ENGINE_ACTIONS_ITEM_CSS.replace("{action}", "export")).click();
			// older UIs asked whether to include the data; the current one downloads straight away
			try {
				page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(EXPORT_WITH_DATA_BUTTON).setExact(true))
						.click(new Locator.ClickOptions().setTimeout(2000));
			} catch (com.microsoft.playwright.TimeoutError noPrompt) {
				logger.debug("No export prompt; the download starts directly");
			}
		});
		// keep the server's file name (it carries the database id)
		Path downloadPath = Files.createTempDirectory("export").resolve(download.suggestedFilename());
		download.saveAs(downloadPath);
		if (isZipFile(downloadPath)) {
			logger.info("The downloaded file is a ZIP.");
		} else {
			logger.warn("The downloaded file is NOT a ZIP.");
		}
		return downloadPath;
	}

	public static boolean isZipFile(Path file) throws IOException {
		try (InputStream is = Files.newInputStream(file)) {
			byte[] signature = new byte[4];
			is.read(signature);
			return (signature[0] == 0x50 && signature[1] == 0x4B
					&& (signature[2] == 0x03 || signature[2] == 0x05 || signature[2] == 0x07)
					&& (signature[3] == 0x04 || signature[3] == 0x06 || signature[3] == 0x08));
		}
	}

	public static void clickOnEditButton(Page page) {
		page.locator(EDIT_BTN_XPATH).isVisible();
		page.locator(EDIT_BTN_XPATH).click();
		page.locator(EDIT_POPUP_XPATH).isVisible();
	}

	public static void searchDatabaseCatalog(Page page, String catalogName) {
		Locator searchcatalog = page.getByTestId(DATABASE_CATALOG_SEARCH_TEXTBOX_DATATESTID);
		AICorePageUtils.waitFor(searchcatalog);
		// waits for the list request with this search (the box is debounced)
		CatalogPageUtils.fillCatalogSearch(page, searchcatalog, catalogName);
	}

	public static void selectDatabaseFromSearchOptions(Page page, String catalogName) {
		page.locator((SEARCHED_DATABASE_XPATH.replace("{catalogName}", catalogName))).isVisible();
		page.locator(SEARCHED_DATABASE_XPATH.replace("{catalogName}", catalogName)).click();
	}

	public static void clickDatabase(Page page, String databaseName) {
		Locator locator = page.locator(DATABASE_NAME_XPATH.replace("{DatabaseName}", databaseName));
		locator.isVisible();
		locator.click();
	}

	public static void clickOnRefreshButton(Page page) {
		page.getByTestId("engineMetadata-sync-btn").isVisible();
		page.getByTestId("engineMetadata-sync-btn").click();
	}

	public static void selectDatabaseFromDropdown(Page page, String dbName) {
		page.getByTestId(SELECT_ALL_DATABASE_DATATESTID.replace("{dbName}", dbName)).isVisible();
		page.getByTestId(SELECT_ALL_DATABASE_DATATESTID.replace("{dbName}", dbName)).click();
	}

	/** Opens the database Workbench, where queries are run (was the Query tab) */
	public static void clickOnQueryTab(Page page) {
		Locator workbench = page.getByTestId(WORKBENCH_OPEN_BUTTON_DATATESTID);
		AICorePageUtils.waitFor(workbench);
		workbench.click();
		AICorePageUtils.waitFor(page.getByTestId(QUERY_EDITOR_DATATESTID));
		AICorePageUtils.waitFor(page.getByTestId(COLUMNS_BROWSER_DATATESTID));
	}

	public static void enterQuery(Page page, String query) {
		Locator editor = page.getByTestId(QUERY_EDITOR_DATATESTID).locator(QUERY_EDITOR_LINES_CSS).first();
		AICorePageUtils.waitFor(editor);
		editor.click();
		page.keyboard().type(query);
	}

	public static List<String> getQueryResponseTableHeader(Page page) {
		Locator headers = page.locator(QUERY_RESULTS_HEADERS_CSS);
		AICorePageUtils.waitFor(headers.first());
		return headers.allTextContents().stream().map(String::trim).toList();
	}

	/** Collapses every table of the columns browser */
	public static void clickOnCollapseAllButton(Page page) {
		Locator toggleAll = page.getByTestId(COLUMNS_TOGGLE_ALL_DATATESTID);
		AICorePageUtils.waitFor(toggleAll);
		// the toggle offers "Expand all" until every table has been expanded through it
		if (!COLLAPSE_ALL_LABEL.equals(toggleAll.getAttribute("aria-label"))) {
			toggleAll.click();
			PlaywrightAssertions.assertThat(toggleAll).hasAttribute("aria-label", COLLAPSE_ALL_LABEL);
		}
		toggleAll.click();
	}

	public static boolean verifyAllColumnsAreCollapsed(Page page) {
		PlaywrightAssertions.assertThat(page.locator(DATA_COLUMNS_CSS)).hasCount(0);
		return true;
	}

	/** @param buttonName the columns browser's expand/collapse-all toggle label, e.g. "Expand all" */
	public static boolean verifyButtonNameChanged(Page page, String buttonName) {
		Locator toggleAll = page.getByTestId(COLUMNS_TOGGLE_ALL_DATATESTID);
		try {
			PlaywrightAssertions.assertThat(toggleAll).hasAttribute("aria-label", buttonName);
			return true;
		} catch (AssertionError e) {
			throw new AssertionError("Button name is not changed to " + buttonName);
		}
	}

	public static List<String> getDataColumns(Page page) {
		Locator columns = page.locator(DATA_COLUMNS_CSS);
		AICorePageUtils.waitFor(columns.first());
		return columns.allTextContents().stream().map(String::trim).filter(text -> !text.isEmpty()).toList();
	}

	public static void searchDataColumn(Page page, String columnName) {
		Locator searchBox = page.getByTestId(COLUMNS_SEARCH_DATATESTID);
		AICorePageUtils.waitFor(searchBox);
		searchBox.fill(columnName);
	}

	public static boolean verifySearchedDataColumn(Page page, String columnName) {
		Locator columns = page.locator(DATA_COLUMNS_CSS);
		Locator dataColumn = columns.filter(new Locator.FilterOptions().setHasText(columnName));
		AICorePageUtils.waitFor(dataColumn.first());
		PlaywrightAssertions.assertThat(columns).hasCount(1);
		return dataColumn.isVisible();
	}

	public static void clickOnRefreshButtonForDataColumns(Page page) {
		Locator refreshButton = page.getByTestId(COLUMNS_REFRESH_DATATESTID);
		AICorePageUtils.waitFor(refreshButton);
		refreshButton.click();
	}

	/**
	 * Whether the columns browser finished refreshing and lists the columns again (the
	 * "Refreshing database structure" tile is now a spinner on the refresh button)
	 */
	public static boolean verifyDatabaseStructureRefreshed(Page page) {
		PlaywrightAssertions.assertThat(page.getByTestId(COLUMNS_REFRESH_DATATESTID)).isEnabled();
		Locator columns = page.locator(DATA_COLUMNS_CSS);
		AICorePageUtils.waitFor(columns.first());
		return columns.first().isVisible();
	}

	/** Expands a table of the columns browser by clicking its header */
	public static void clickOnExpandTableArrow(Page page, String tableName) {
		Locator tableHeader = page.getByTestId(TABLE_HEADER_DATATESTID.replace("{table}", tableName));
		AICorePageUtils.waitFor(tableHeader);
		tableHeader.click();
	}

	public static boolean isSaveButtonDisabled(Page page) {
		Locator saveButton = page.getByTestId("engineMetadata-save-btn");
		AICorePageUtils.waitFor(saveButton);
		return saveButton.isDisabled();
	}

	public static boolean verifyDatabaseCatalogPage(Page page) {
		Locator databaseCatalogHeader = page.locator(DATABASE_CATALOG_HEADER_XPATH);
		AICorePageUtils.waitFor(databaseCatalogHeader);
		return databaseCatalogHeader.isVisible();
	}

	public static void clickOnSaveButton(Page page) {
		Locator saveButton = page.getByTestId(DATABASE_SAVE_BUTTON_DATA_TESTID);
		AICorePageUtils.waitFor(saveButton);
		saveButton.click();
	}

	public static void clickOnRunQueryButton(Page page) {
		page.getByTestId(RUN_QUER_BUTTON_DATATESTID).click();
	}


	public static void clickOnOverview(Page page) {
		String dataTestId = "engineLayout-Overview-tab";
		Locator btn = page.getByTestId(dataTestId);
		AICorePageUtils.waitFor(btn);
		btn.click();
	}
}