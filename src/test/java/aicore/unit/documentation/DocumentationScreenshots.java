package aicore.unit.documentation;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import aicore.utils.CaptureScreenShotUtils;
import aicore.utils.FolderUtils;
import aicore.utils.CaptureElementUtils;

/*
 * Captures documentation screenshots into a baseline folder and compares them against
 * previous baselines. One instance per test; call start() before capturing.
 */
public class DocumentationScreenshots {

	private final Page page;
	private String currentFolder;

	public DocumentationScreenshots(Page page) {
		this.page = page;
	}

	/** Sets the baseline sub folder the following screenshots are written to */
	public void start(String subFolderName) {
		this.currentFolder = FolderUtils.getCurrentBaselineFolder(subFolderName);
	}

	/**
	 * Screenshot with the given elements highlighted, named after the element names.
	 * Types and names are comma separated and matched by position.
	 */
	public void captureAndHighlight(String elementTypes, String elementNames) throws IOException {
		String[] names = trimAll(elementNames.split(","));
		capture(elementTypes, elementNames, String.join("_", names));
	}

	/** Same as captureAndHighlight, but saved under the given file name */
	public void captureAndHighlight(String elementTypes, String elementNames, String fileName) throws IOException {
		// CaptureScreenShotUtils.captureScreenshot already lets the page settle before the screenshot
		capture(elementTypes, elementNames, fileName);
	}

	public void captureScreenshot(String folderName) throws IOException {
		CaptureScreenShotUtils.captureScreenshot(page, Paths.get(currentFolder, folderName + ".png"));
	}

	public void captureFormScreenshot(String formName) throws IOException {
		CaptureScreenShotUtils.captureFormScreenshot(page, Paths.get(currentFolder, formName + ".png"));
	}

	public void captureAppScreensScreenshot(String formName) throws IOException {
		CaptureScreenShotUtils.captureAppScreensScreenshot(page, Paths.get(currentFolder, formName + ".png"));
	}

	/**
	 * Restores the viewport every test starts with (1280x720, see PlaywrightExtension). Form and app screen captures
	 * change it, so tests that capture several former scenarios in a row call this before each one.
	 */
	public void resetViewport() {
		page.setViewportSize(1280, 720);
	}

	/** Compares this run's screenshots with the baseline and stores the results */
	public void completeAndCompare(String catalogName) throws Exception {
		CaptureScreenShotUtils.compareAndStoreResultsIfReady(page, catalogName);
	}

	private void capture(String elementTypes, String elementNames, String fileName) throws IOException {
		String[] types = trimAll(elementTypes.split(","));
		String[] names = trimAll(elementNames.split(","));

		List<Locator> allLocators = new ArrayList<>();
		for (int i = 0; i < types.length; i++) {
			String name = (i < names.length) ? names[i] : "";
			allLocators.addAll(CaptureElementUtils.getLocatorsForTypeAndName(page, types[i], name));
		}
		Path path = Paths.get(currentFolder, fileName + ".png");
		CaptureScreenShotUtils.captureScreenshot(page, allLocators, path);
	}

	private static String[] trimAll(String[] values) {
		for (int i = 0; i < values.length; i++) {
			values[i] = values[i].trim();
		}
		return values;
	}
}
