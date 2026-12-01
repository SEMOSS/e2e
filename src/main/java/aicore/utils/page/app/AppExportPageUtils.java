package aicore.utils.page.app;

import aicore.pages.base.CommonSelectors;
import aicore.utils.PageScoped;
import aicore.utils.waitLayer.Waits;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Exporting data from an app: export options, file type, frame, direct export, and the downloaded file. */
public final class AppExportPageUtils {

	private AppExportPageUtils() {
	}

	private static final String EXPORTED_FILE_IN_NOTEBOOK_SECTION_XPATH = "//span[text()='export_{frameId}_{fileType}']";

	private static final String SELECT_FILE_OPTION_XPATH = "//select[option[@value='tsv']]";

	private static final String SELECT_FRAME_OPTION_XPATH = "//select[contains(@id,'export-frame-select')]";

	private static final String CLICK_ON_EXPORT_BUTTON_XPATH = "//button[text()='{buttonName}']";

	private static final String DIRECT_EXPORT_TOGGLE_XPATH = "//div//p[text()='Direct Export']/following::button[@role='switch']";

	private static final String EXPORT_DATA_SUCCESS_TOAST_MESSAGE_XPATH = CommonSelectors.SUCCESS_TOAST_XPATH;

	/** The last "Export Data" download of each test page */
	private static final PageScoped<Download> LAST_DOWNLOAD = new PageScoped<>();

	/** Opens the Export panel (right rail). */
	public static void clickOnExportOption(Page page) {
		AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.EXPORT_PANEL);
	}

	public static boolean isExportDataSectionVisible(Page page) {
		Locator exportPanel = AppWorkbenchUtils.getPanel(page, AppWorkbenchUtils.EXPORT_PANEL)
				.locator(SELECT_FRAME_OPTION_XPATH);
		Waits.waitForElementVisible(exportPanel);
		return exportPanel.isVisible();
	}

	public static boolean isExportedFileVisibleInNotebookSection(Page page, String frameId, String fileType) {
		Locator exportedFile = page.locator(
				EXPORTED_FILE_IN_NOTEBOOK_SECTION_XPATH.replace("{frameId}", frameId).replace("{fileType}", fileType));
		PlaywrightAssertions.assertThat(exportedFile).isVisible();
		return true;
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
			Download download = page.waitForDownload(() -> {
				exportOptionLocator.click();
			});
			LAST_DOWNLOAD.set(page, download);
			Path downloadPath = Paths.get("downloads", download.suggestedFilename());
			try {
				Files.createDirectories(downloadPath.getParent());
				download.saveAs(downloadPath);
			} catch (IOException e) {
				throw new RuntimeException("Failed to save downloaded file", e);
			}
			// return downloadPath;
		} else {
			exportOptionLocator.click();
		}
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
		Download download = LAST_DOWNLOAD.get(page);
		if (download == null) {
			throw new AssertionError("No download was initiated");
		}
		String fileName = download.suggestedFilename();
		fileType = fileType.replace(".", "").toLowerCase();
		return fileName.toLowerCase().endsWith("." + fileType);
	}
}
