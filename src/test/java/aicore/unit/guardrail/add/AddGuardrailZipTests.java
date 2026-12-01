package aicore.unit.guardrail.add;

import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.TestResources;

public class AddGuardrailZipTests extends AbstractPlaywrightTestBase {
	
	private String GUARDRAIL_ID = null;

	@BeforeEach
	public void setup(@PWPage Page page) throws IOException {
		// login with native user before tests
		loginNativeAdmin(page);
	}
	
	@Test
	@ResourceUploadLock(TestResources.GLINER_ZIP)
	void testGlinerGuardrailZip(@PWPage Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		// the zip has a fixed engine id, so a guardrail left from an earlier run blocks the upload
		GuardrailPageUtils.deleteGuardrailIfExists(page, TestResources.GLINER_NAME);
		GuardrailPageUtils.clickOnAddGuardrailButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		String fileName = TestResources.GLINER_ZIP;
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);;
		if (fileName.contains("/")) {
			String[] ActualFileName = fileName.split("/");
			int fileNameIndex = ActualFileName.length - 1;
			Assertions.assertEquals(ActualFileName[fileNameIndex], uploadedFileName,
					"file is not uploaded successfully");
		} else {
			Assertions.assertEquals(fileName, uploadedFileName, "file is not uploaded successfully");
		}
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		
		GUARDRAIL_ID = CatalogAccessPageUtility.getCatalogAndCopyId(page);

		// TODO toast message
//		String toastMessage = "Successfully added new guardrail to catalog";
//		ModelPageUtils.modelCreationToastMessage(page, toastMessage);

		String catalogName = "Gliner";
		String actualGuardrailTitle = GuardrailPageUtils.verifyGuardrailTitle(page, catalogName);
		Assertions.assertEquals(catalogName, actualGuardrailTitle, "Guardrail title does not match");


	}
	
	@AfterEach
	void deleteGuardrail(@PWPage Page page) {
		CommonUtils.deleteCatalogForCleanup(page, GUARDRAIL_ID);
	}
}
