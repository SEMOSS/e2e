package aicore.pages;

import java.nio.file.Paths;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;
import aicore.utils.page.app.AppWorkbenchUtils;

/*
 * Embedding documents into a vector catalog (Workbench > Documents panel) and the catalog's access buttons.
 */
public class EmbedDocumentPageUtils {

	private static final String TOAST_MESSAGE_XPATH = "//div[starts-with(text(),'Successfully embedded')]";
	private static final String EMBED_DOCUMENT_DATATESTID = "embed-new-document-btn";
	private static final String DOCUMENTS_PANEL_TAB_NAME = "Documents";
	private static final String EMBED_BUTTON_DATATESTID = "upload-modal-embed-btn";
	private static final String UPLOAD_MODAL_FILE_INPUT_CSS = "[data-testid='file-upload-modal'] input[type='file']";
	private static final String TEST_DATA_DIR = "src/test/resources/data/";
	private static final String CHANGE_ACCESS_XPATH = "//button[text()='Change Access']";
	private static final String REQUEST_ACCESS_BUTTON = "//button[text()='Request Access']";

	public static void clickOnAddEmbedDocument(Page page) {
		Locator embedButton = page.getByTestId(EMBED_DOCUMENT_DATATESTID);
		AICorePageUtils.waitFor(embedButton);
		embedButton.click(new Locator.ClickOptions().setForce(true));
	}

	/** Selects a file in the "Embed New Document" dialog; path relative to src/test/resources/data/ */
	public static void uploadDocument(Page page, String fileName) {
		page.locator(UPLOAD_MODAL_FILE_INPUT_CSS).setInputFiles(Paths.get(TEST_DATA_DIR + fileName));
	}

	public static void clickOnEmbedDocument(Page page) {
		Locator embedButton = page.getByTestId(EMBED_BUTTON_DATATESTID);
		AICorePageUtils.waitFor(embedButton);
		embedButton.click();
	}

	public static String verifyToastMessage(Page page) {
		page.locator(TOAST_MESSAGE_XPATH).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		String toastMessage = page.locator(TOAST_MESSAGE_XPATH).textContent();
		return toastMessage;
	}

	public static void clickOnAccessControlButton(Page page) {
		page.locator(CHANGE_ACCESS_XPATH).click();
	}

	public static void clickOnRequestAccessButton(Page page) {
		page.locator(REQUEST_ACCESS_BUTTON).click();
	}

	/** Opens the vector's Workbench, whose Documents panel lists and embeds documents (was the Documents tab) */
	public static void clickOnDocumentsTab(Page page) {
		Locator workbench = page.getByTestId(CommonSelectors.ENGINE_WORKBENCH_BUTTON_TEST_ID);
		AICorePageUtils.waitFor(workbench);
		workbench.click();
		Locator documentsTab = AppWorkbenchUtils.getDesignerTab(page, DOCUMENTS_PANEL_TAB_NAME);
		AICorePageUtils.waitFor(documentsTab);
		documentsTab.click();
		AICorePageUtils.waitFor(page.getByTestId(EMBED_DOCUMENT_DATATESTID));
	}

}
