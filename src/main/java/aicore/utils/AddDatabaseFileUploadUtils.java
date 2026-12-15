package aicore.utils;

import java.nio.file.Paths;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

import io.qameta.allure.Step;

public class AddDatabaseFileUploadUtils {
	private static final Logger logger = LogManager.getLogger(AddDatabaseFileUploadUtils.class);

	private static final String TAB_SELECTION_TESTID = "tab-{tabName}";
	private static final String DATABASE_TYPE_SELECTION_TESTID = "database-form-option-DATABASE_TYPE-{dbType}";
	private static final String DATABASE_TYPE_DROPDOWN_XPATH = "//*[@data-testid='database-form-input-DATABASE_TYPE']";
	private static final String METAMODEL_TYPE_DROPDOWN_XPATH = "//*[@data-testid='database-form-input-METAMODEL_TYPE']";
	private static final String METAMODEL_TYPE_SELECTION_TESTID = "database-form-option-METAMODEL_TYPE-{metaModelType}";
	private static final String DATABASE_NAME_INPUT_XPATH = "//input[@data-testid='database-form-input-CATALOG_NAME']";
	private static final String COLUMNS_XPATH = "//*[(@data-testid='column-name-input-0-{columnIndex}')]";
	private static final String TOGGLE_BUTTON_TESTID = "toggle-button-0-{columnIndex}";
	private static final String EDIT_BUTTON_TESTID = "edit-button-0-{columnIndex}";
	private static final String FULL_SCREEN_BUTTON_TESTID = "engineMetadata-fullscreen-btn";
	private static final String TABLE_LIST_BUTTON_TESTID = "engineMetadata-tablelist-btn";
	private static final String REFRESH_BUTTON_TESTID = "engineMetadata-refresh-btn";
	private static final String SAVE_BUTTON_TESTID = "engineMetadata-save-btn";
	private static final String CANCEL_BUTTON_TESTID = "engineMetadata-cancel-btn";
	private static final String CREATE_RELATIONSHIP_BUTTON_TESTID = "engineMetadata-createrelationship-btn";
	private static final String ADD_RELATIONSHIP_BUTTON_TESTID = "add-connection";
	private static final String SAVE_RELATIONSHIP_BUTTON_TESTID = "save-connection";
	private static final Pattern PARENT_TABLE_PLACEHOLDER = Pattern.compile("^Select (parent table|start node)$");
	private static final Pattern CHILD_TABLE_PLACEHOLDER = Pattern.compile("^Select (child table|child node)$");
	private static final String FULL_SCREEN_CLOSE_BUTTON_XPATH = "//button[@aria-label='Close']";
	private static final String VIEWING_DATA_SOURCE_XPATH = "//span[normalize-space()='Viewing:']/following-sibling::button[@role='combobox']";
	/** The form's data file input (FILE_UPLOAD), a hidden input behind the drop zone */
	private static final String FILE_UPLOAD_INPUT_TESTID = "database-form-input-FILE_UPLOAD";
	private static final String TEST_DATA_DIR = "src/test/resources/data/";

	public static void selectTab(Page page, String tabName) {
		logger.info("CLICK ON TAB: " + tabName);
		page.getByTestId(TAB_SELECTION_TESTID.replace("{tabName}", tabName)).click();
	}

	@Step("Select File Type as: {fileType}")
	public static void selectFileType(Page page, String fileType) {
		logger.info("SELECT FILE TYPE: " + fileType);
		page.getByText(fileType).click();
	}

	public static void selectDatabaseType(Page page, String dbType) {
		logger.info("SELECT DB TYPE: " + dbType);
		page.locator(DATABASE_TYPE_DROPDOWN_XPATH).click();
		page.getByTestId(DATABASE_TYPE_SELECTION_TESTID.replace("{dbType}", dbType)).click();
	}

	@Step("Select Metamodel Type as: {metaModelType}")
	public static void selectMetamodelType(Page page, String metaModelType) {
		logger.info("SELECT METAMODEL TYPE: " + metaModelType);
		page.locator(METAMODEL_TYPE_DROPDOWN_XPATH).click();
		page.getByTestId(METAMODEL_TYPE_SELECTION_TESTID.replace("{metaModelType}", metaModelType)).click();
	}

	/** Adds a data file (path under src/test/resources/data) to the file upload form */
	@Step("Upload data file: {fileName}")
	public static void uploadFile(Page page, String fileName) {
		logger.info("UPLOAD DATA FILE: " + fileName);
		page.getByTestId(FILE_UPLOAD_INPUT_TESTID).setInputFiles(Paths.get(TEST_DATA_DIR + fileName));
	}

	@Step("Enter Database Name: {dbName}")
	public static void enterDatabaseName(Page page, String dbName) {
		logger.info("ENTER DATABASE NAME: " + dbName);
		page.locator(DATABASE_NAME_INPUT_XPATH).fill(dbName);
	}

	public static void checkColumnsAreEditable(Page page) {
		logger.info("CHECK IF COLUMNS ARE EDITABLE");
		int index = 0;
		while (true) {
			String xpath = COLUMNS_XPATH.replace("{columnIndex}", String.valueOf(index));
			Locator column = page.locator(xpath);
			if (column.count() == 0) {
				break;
			}
			// check column is visible
			if (!column.isVisible()) {
				throw new AssertionError("Column at index " + index + " is not visible");
			}
			// check toggle button visibility and enabled state
			String toggleTestId = TOGGLE_BUTTON_TESTID.replace("{columnIndex}", String.valueOf(index));
			Locator toggleButton = page.getByTestId(toggleTestId);
			if (toggleButton.count() == 0 || !toggleButton.isVisible() || !toggleButton.isEnabled()) {
				throw new AssertionError(
						"Toggle button for column " + index + " is missing, not visible or not enabled");
			}
			// check edit button visibility and enabled state
			String editTestId = EDIT_BUTTON_TESTID.replace("{columnIndex}", String.valueOf(index));
			Locator editButton = page.getByTestId(editTestId);
			if (editButton.count() == 0 || !editButton.isVisible() || !editButton.isEnabled()) {
				throw new AssertionError("Edit button for column " + index + " is missing, not visible or not enabled");
			}
			index++;
		}
	}

	/**
	 * Whether the metamodel editor is showing the uploaded table (its "Viewing" file picker shows
	 * the file, e.g. "Employee.tsv" for table "Employee")
	 */
	public static boolean verifyTableName(Page page, String tableName) {
		Locator viewing = page.locator(VIEWING_DATA_SOURCE_XPATH);
		AICorePageUtils.waitFor(viewing);
		PlaywrightAssertions.assertThat(viewing).containsText(tableName);
		return true;
	}

	public static void verifyFullScreenBtn(Page page) {
		page.getByTestId(FULL_SCREEN_BUTTON_TESTID).isVisible();
		page.getByTestId(FULL_SCREEN_BUTTON_TESTID).isEnabled();
		page.getByTestId(FULL_SCREEN_BUTTON_TESTID).click();
		if (page.locator(FULL_SCREEN_CLOSE_BUTTON_XPATH).first().isVisible()) {
			page.locator(FULL_SCREEN_CLOSE_BUTTON_XPATH).first().click();
		} else {
			throw new AssertionError("Full screen button is not enabled");
		}
	}

	public static void verifySelectTableBtn(Page page) {
		Locator selectTable = page.getByTestId(TABLE_LIST_BUTTON_TESTID);
		AICorePageUtils.waitFor(selectTable);
		page.getByTestId(TABLE_LIST_BUTTON_TESTID).isEnabled();
		page.getByTestId(TABLE_LIST_BUTTON_TESTID).click();
		if (page.getByRole(AriaRole.MENU).isVisible()) {
			page.locator("html").click();
		} else {
			throw new AssertionError("Select table Menu is not enabled");
		}
	}

	public static void verifyResetBtn(Page page) {
		Locator resetButton = page.getByTestId(REFRESH_BUTTON_TESTID);
		AICorePageUtils.waitFor(resetButton);
		resetButton.isEnabled();
		resetButton.click(new Locator.ClickOptions().setForce(true));
	}

	/** Opens Create Relationship and picks the parent and child (an RDF database calls them start/child nodes) */
	public static void verifyCreateRealtionshipBtn(Page page, String parentTable, String childTable) {
		page.getByTestId(CREATE_RELATIONSHIP_BUTTON_TESTID).click();
		selectRelationshipTable(page, PARENT_TABLE_PLACEHOLDER, parentTable);
		selectRelationshipTable(page, CHILD_TABLE_PLACEHOLDER, childTable);
	}

	private static void selectRelationshipTable(Page page, Pattern placeholder, String table) {
		Locator select = page.getByRole(AriaRole.COMBOBOX).filter(new Locator.FilterOptions().setHasText(placeholder));
		AICorePageUtils.waitFor(select);
		select.click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(table).setExact(true)).click();
	}

	public static void verifySaveBtn(Page page) {
		Locator saveButton = page.getByTestId(SAVE_BUTTON_TESTID);
		AICorePageUtils.waitFor(saveButton);
		saveButton.isEnabled();
	}

	public static void verifyCancelBtn(Page page) {
		page.getByTestId(CANCEL_BUTTON_TESTID).isVisible();
		page.getByTestId(CANCEL_BUTTON_TESTID).isEnabled();
	}

	public static void verifyAddBtnForCreateConnection(Page page) {
		Locator addButton = page.getByTestId(ADD_RELATIONSHIP_BUTTON_TESTID);
		AICorePageUtils.waitFor(addButton);
		addButton.hover();
		addButton.click();
	}

	public static void verifySaveBtnForCreateRelationship(Page page) {
		Locator createRelationshipButton = page.getByTestId(SAVE_RELATIONSHIP_BUTTON_TESTID);
		AICorePageUtils.waitFor(createRelationshipButton);
		createRelationshipButton.focus();
		createRelationshipButton.click(new Locator.ClickOptions().setForce(true));
	}
}