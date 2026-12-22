package aicore.utils;

import java.nio.file.Paths;

import aicore.framework.UiCoverage;

import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;

import aicore.pages.base.CommonSelectors;
import aicore.utils.page.app.AppWorkbenchUtils;
import aicore.utils.waitLayer.Waits;

public class UploadCatalogUtils {

	// file explorer (code apps, function/storage files) - libs/shared file-explorer
	private static final String UNZIP_CHECKBOX_XPATH = "//input[@type='checkbox' and @title='Extract this ZIP after upload']";
	private static final String PUBLISH_BUTTON_TESTID = "workbench-project-publish-button";
	/** File or folder name in the file explorer tree; replace {folderName} */
	private static final String FOLDER_NAME_XPATH = "//button[contains(@data-testid,'-name-button') and normalize-space()='{folderName}']";
	private static final String FILE_EXPLORER_ITEM_TESTID_PREFIX = "file-explorer-item-";
	private static final String NEW_FILE_NAME_INPUT_TESTID = "new-file-overlay-name-input";
	private static final String NEW_FILE_ACTION_XPATH = "//button[starts-with(@data-testid,'new-file-overlay-action-')][.//*[normalize-space()='{action}']]";
	private static final String NEW_FILE_DIALOG_BUTTON_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH + "//div[@data-slot='dialog-footer']//button[normalize-space()='{buttonName}']";
	private static final String NEW_FILE_DIALOG_FILE_INPUT_XPATH = CommonSelectors.DIALOG_CONTENT_XPATH + "//input[@type='file']";
	private static final String FILE_EDITOR_XPATH = "//div[contains(@class,'monaco-editor')]//div[contains(@class,'view-lines')]";
	private static final String FILES_REFRESH_TESTID = "file-explorer-refresh-button";
	private static final String CREATE_AT_TESTID = "file-explorer-new-button";
	private static final String FILES_RECOMPILE_REACTOR_XPATH = "//button[@aria-label='Recompile reactors']";
	private static final String FILES_PANEL_TAB_TESTID = "workbench-tab-file-explorer";
	private static final String TEST_DATA_DIR = "src/test/resources/data/";
	/** The tab opened by openNewTab, per test thread (tests run in parallel) */
	private static final ThreadLocal<Page> NEW_TAB = new ThreadLocal<>();
	private static final String SHARE_APP_BUTTON_LABEL = "Share App";
	private static final String COPY_LINK_BUTTON_TESTID = "shareAppDialog-link-copy-btn";
	private static final String EDIT_TITLE_OF_TITLE_SECOND_TEXT_XPATH = "//div[contains(@class,'monaco-editor')]//div[@class='view-line']//span//span[contains(normalize-space(.),'Stock')]";
	private static final String EDIT_TITLE_OF_TITLE_FIRST_TEXT_XPATH = "//div[contains(@class,'monaco-editor')]//div[@class='view-line']//span//span[contains(normalize-space(.),'Get')]";
	private static final String CODEAPPBOOKMARK_ICON_DATATESTID = "viewAppPage-bookmark-btn";
	/** "More actions for {fileName}" button of a file explorer item */
	private static final String MORE_ACTIONS_LABEL = "More actions for {fileName}";
	private static final String MENU_ITEM_XPATH = "//div[@role='menuitem' and normalize-space()='{optionName}']";

	/** Opens the Files panel of the app editor (no-op when it is already open). */
	public static void clickOnFileUploadButton(Page page) {
		Locator filesTab = page.getByTestId(FILES_PANEL_TAB_TESTID);
		Waits.waitForElementVisible(filesTab);
		if (!"true".equals(filesTab.getAttribute("aria-selected"))) {
			filesTab.click();
		}
	}

	public static void clickOnUnzipCheckbox(Page page) {
		page.locator(UNZIP_CHECKBOX_XPATH).first().check();
	}

	public static void clickOnPublishButton(Page page) {
		page.getByTestId(PUBLISH_BUTTON_TESTID).click();
	}

	public static boolean userCanSeeFolder(Page page, String folderName) {
		Locator folderLocator = page.locator(FOLDER_NAME_XPATH.replace("{folderName}", folderName)).first();
		Waits.waitForElementVisible(folderLocator);
		return folderLocator.isVisible();
	}

	public static void clickOnCreateNewFolderIcon(Page page) {
		clickOnCreateAtIconOnFileSection(page);
		selectAction(page, "New Directory");
	}

	public static void enterFolderName(Page page, String folderName) {
		page.getByTestId(NEW_FILE_NAME_INPUT_TESTID).fill(folderName);
	}

	/** Create button of the "Create File or Directory" dialog; waits for the dialog to close. */
	public static void clickOnCreateButton(Page page) {
		clickOnNewFileDialogButton(page, "Create");
	}

	private static void clickOnNewFileDialogButton(Page page, String buttonName) {
		Locator button = page.locator(NEW_FILE_DIALOG_BUTTON_XPATH.replace("{buttonName}", buttonName));
		Waits.waitForElementClickable(button);
		button.click();
		Waits.waitForElementHidden(page.locator(CommonSelectors.DIALOG_CONTENT_XPATH));
	}

	/**
	 * Selects a file in the upload step of the "Create File or Directory" dialog.
	 *
	 * @param fileName path relative to src/test/resources/data/
	 */
	public static void selectFileToUpload(Page page, String fileName) {
		page.locator(NEW_FILE_DIALOG_FILE_INPUT_XPATH).setInputFiles(Paths.get(TEST_DATA_DIR + fileName));
	}

	/** Names of the files selected in the upload step of the "Create File or Directory" dialog. */
	public static boolean isFileSelectedForUpload(Page page, String fileName) {
		Locator selected = page.locator(CommonSelectors.DIALOG_CONTENT_XPATH + "//span[normalize-space()='" + fileName + "']");
		Waits.waitForElementVisible(selected);
		return selected.isVisible();
	}

	public static void clickOnCreateNewFileIcon(Page page) {
		clickOnCreateAtIconOnFileSection(page);
		selectAction(page, "New File");
	}

	public static void enterFileName(Page page, String fileName) {
		page.getByTestId(NEW_FILE_NAME_INPUT_TESTID).fill(fileName);
	}

	public static boolean userCanSeeFile(Page page, String fileName) {
		return userCanSeeFolder(page, fileName);
	}

	public static void userSelectTheFolder(Page page, String folderName) {
		page.locator(FOLDER_NAME_XPATH.replace("{folderName}", folderName)).first().click();
	}

	/** Waits until the file explorer lists {@code /parentFolderName/folderName}. */
	public static void userCanSeeFolderUnderParentFolder(Page page, String folderName, String parentFolderName) {
		Locator item = page.getByTestId(FILE_EXPLORER_ITEM_TESTID_PREFIX
				+ toFileExplorerTestIdSegment("/" + parentFolderName + "/" + folderName)).first();
		Waits.waitForElementVisible(item);
	}

	/** Same as the UI's getFileExplorerTestIdSegment: "/a/b c" becomes "root-a-b-c". */
	private static String toFileExplorerTestIdSegment(String path) {
		String segment = path.replaceFirst("^/", "root-").replaceAll("[^a-zA-Z0-9]+", "-").replaceAll("^-+|-+$", "")
				.toLowerCase();
		return segment.isEmpty() ? "root" : segment;
	}

	public static void userCanSeeFileUnderParentFolder(Page page, String fileName, String parentFolderName) {
		userCanSeeFolderUnderParentFolder(page, fileName, parentFolderName);
	}

	public static void userSelectTheFile(Page page, String fileName) {
		page.locator(FOLDER_NAME_XPATH.replace("{folderName}", fileName)).first().click();
	}

	public static void userEditFileWithSomeContentAs(Page page, String content) {
		Locator editFile = page.locator(FILE_EDITOR_XPATH).first();
		Waits.waitForElementVisible(editFile);
		editFile.click();
		page.keyboard().type(content);
	}

	/** Saves the open file with the editor's "Save file" button. */
	public static void userSaveTheFile(Page page) {
		Locator save = page.getByLabel("Save file", new Page.GetByLabelOptions().setExact(true)).first();
		Waits.waitForElementClickable(save);
		save.click();
	}

	public static void seeFileTabIsOpenByDefault(Page page) {
		clickOnFileUploadButton(page);
	}

	public static boolean isRefreshFilesOptionVisible(Page page) {
		Locator refresh = page.getByTestId(FILES_REFRESH_TESTID).first();
		Waits.waitForElementVisible(refresh);
		PlaywrightAssertions.assertThat(refresh).isEnabled();
		return true;
	}

	public static void isRefreshFilesOptionClickable(Page page) {
		page.getByTestId(FILES_REFRESH_TESTID).first().click();
	}

	public static boolean isRecompileRefactorOptionVisible(Page page) {
		page.locator(FILES_RECOMPILE_REACTOR_XPATH).isVisible();
		return page.locator(FILES_RECOMPILE_REACTOR_XPATH).isEnabled();
	}

	public static void isRecompileRefactorOptionClickable(Page page) {
		page.locator(FILES_RECOMPILE_REACTOR_XPATH).click();
	}

	public static void clickOnShareAppLink(Page page) {
		page.getByLabel(SHARE_APP_BUTTON_LABEL, new Page.GetByLabelOptions().setExact(true)).first().click();
	}

	public static void clickOnCopyButtonForUrl(Page page) {
		Locator copyButton = page.getByTestId(COPY_LINK_BUTTON_TESTID);
		Waits.waitForElementClickable(copyButton);
		copyButton.click();
	}

	public static String getCopiedUrl(Page page) {
		return (String) page.evaluate("() => navigator.clipboard.readText()");
	}

	public static void openNewTab(Page page) {
		NEW_TAB.set(page.context().newPage());
	}

	public static void pasteTheUrlOnNewTab(Page page) {
		String copiedUrl = getCopiedUrl(page);
		if (copiedUrl == null || copiedUrl.isEmpty()) {
			throw new RuntimeException("Clipboard is empty so URL was not copied.");
		}
		NEW_TAB.get().navigate(copiedUrl);
		NEW_TAB.get().waitForLoadState(LoadState.DOMCONTENTLOADED);
		NEW_TAB.get().waitForLoadState(LoadState.NETWORKIDLE);
	}

	public static boolean isAppVisibleOnNewTab(String appName) {
		Locator appLocator = NEW_TAB.get().frameLocator("iframe[data-test^='iframe--']").getByRole(AriaRole.HEADING,
				new FrameLocator.GetByRoleOptions().setName(appName));
		AICorePageUtils.waitFor(appLocator);
		return appLocator.isVisible();
	}

	public static void moveToMainPage(Page page) {
		if (NEW_TAB.get() != null && !NEW_TAB.get().isClosed()) {
			UiCoverage.save(NEW_TAB.get());
			NEW_TAB.get().close();
			NEW_TAB.remove();
		}
		page.bringToFront();
		page.waitForLoadState(LoadState.DOMCONTENTLOADED);
	}

	public static void userEditFileForTitleAsUpdatedContent(Page page, String content) {
		Locator EditTitle = page.locator(EDIT_TITLE_OF_TITLE_SECOND_TEXT_XPATH);
		EditTitle.dblclick();
		page.keyboard().press("Delete");
		page.keyboard().press("Backspace");
		page.locator(EDIT_TITLE_OF_TITLE_FIRST_TEXT_XPATH).dblclick();
		page.keyboard().press("Delete");
		page.keyboard().type(content);
	}

	/** Whether the shared app opened in the new tab shows the given title (h3) in its iframe. */
	public static boolean isAppTitleVisible(Page page, String appName) {
		Locator appTitle = NEW_TAB.get().frameLocator("//iframe[contains(@data-test,'iframe-')]")
				.locator("//h3[normalize-space()='" + appName + "']");
		PlaywrightAssertions.assertThat(appTitle).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(30000));
		return true;
	}

	public static void clickOnBookmarkAppIcon(Page page) {
		page.getByTestId(CODEAPPBOOKMARK_ICON_DATATESTID).click();
	}

	public static void clickOnSettingsTab(Page page) {
		AppWorkbenchUtils.openProjectSettings(page);
	}

	public static void clickOnGeneralTab(Page page) {
		page.getByLabel("General").click();
	}

	public static void clickOnAppsTab(Page page) {
		page.getByLabel("Apps").click();
	}

	/** "New" (create at current path) button of the file explorer; opens the "Create File or Directory" dialog. */
	public static void clickOnCreateAtIconOnFileSection(Page page) {
		Locator newButton = page.getByTestId(CREATE_AT_TESTID).first();
		Waits.waitForElementClickable(newButton);
		newButton.click();
	}

	/** Picks an action in the "Create File or Directory" dialog: "Upload Files", "New File" or "New Directory". */
	public static void selectAction(Page page, String action) {
		Locator actionButton = page.locator(NEW_FILE_ACTION_XPATH.replace("{action}", action));
		Waits.waitForElementClickable(actionButton);
		actionButton.click();
	}

	public static void clickOnUploadButtonToCreateCodeApp(Page page, String buttonName) {
		clickOnNewFileDialogButton(page, buttonName);
	}

	public static void clickOnThreeDotIcon(Page page, String fileName) {
		Locator moreActions = page.getByLabel(MORE_ACTIONS_LABEL.replace("{fileName}", fileName),
				new Page.GetByLabelOptions().setExact(true)).first();
		page.locator(FOLDER_NAME_XPATH.replace("{folderName}", fileName)).first().hover();
		moreActions.click();
	}

	public static void userSelectTheOptionFromThreeDotIcon(Page page, String optionName) {
		page.locator(MENU_ITEM_XPATH.replace("{optionName}", optionName)).click();
	}
}
