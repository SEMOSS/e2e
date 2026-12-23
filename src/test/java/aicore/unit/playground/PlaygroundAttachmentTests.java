package aicore.unit.playground;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.Steps;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;

public class PlaygroundAttachmentTests extends AbstractPlaywrightTestBase {

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the playground is a separate app: log out from the main app (the test accepts the prompt a pending
		// attachment shows when leaving the page)
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

	private static final List<String> FILES = List.of(TestResources.EMPLOYEE_XLSX, TestResources.IMAGE_PNG,
			TestResources.MCP_ZIP, TestResources.TEST_TXT, TestResources.CUCUMBERREPORT_HTML, TestResources.DUMMY_PDF);

	/**
	 * Attaches each file in turn to one playground chat, after one login (replaces the six rows of the parameterized
	 * testUploadAttachments). The files have different extensions, so each check finds its own attachment. One check
	 * per file, in order; the first failure ends the test.
	 */
	@Test
	@DisplayName("Playground upload attachments: xlsx, png, zip, txt, html and pdf")
	void testUploadAttachments(@PWPage Page page) {
		loginNativeAdmin(page);
		// leaving the playground with a pending attachment asks before leaving the page: accept
		page.onDialog(dialog -> dialog.accept());
		openPlayground(page);
		Steps.forEachCase(FILES, fileName -> "Attachment " + fileName, fileName -> uploadAttachment(page, fileName));
	}

	private void openPlayground(Page page) {
		HomePageUtils.navigateToHomePage(page);
		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		PlaygroundPageUtils.closeTourButton(page);
	}

	private void uploadAttachment(Page page, String fileName) {
		PlaygroundPageUtils.clickOnAddFilesButton(page);
		String optionName = "Attach Files";
		boolean isOptionDisplay = PlaygroundPageUtils.selectOption(page, optionName);
		Assertions.assertTrue(isOptionDisplay, "Option '" + optionName + "' is not visible in the Option settings.");

		PlaygroundPageUtils.uploadFileInPlaygrounds(page, fileName);
		String fileType = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
		String actualFileName = PlaygroundPageUtils.verifyUploadedFile(page, fileType);

		String expectedFileName = fileName;
		if (fileName.contains("/")) {
			expectedFileName = fileName.substring(fileName.lastIndexOf("/") + 1);
		}

		Assertions.assertTrue(actualFileName != null && actualFileName.toLowerCase().contains(expectedFileName.toLowerCase()),
				"File upload verification failed. Expected File: " + expectedFileName + " Actual File from UI: "
						+ actualFileName);
	}
}
