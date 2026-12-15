package aicore.unit.guardrail.add;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.guardrail.AddGuardrailFormUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CommonUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.Steps;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.page.model.ModelPageUtils;

public class AddGuardrailTests extends AbstractPlaywrightTestBase {

	/** Guardrails this test created, deleted in teardown in case the test stopped before deleting them */
	private final List<String> createdGuardrailIds = new ArrayList<>();

	@BeforeEach
	public void setup(@PWPage Page page) throws IOException {
		// login with native user before tests
		loginNativeAdmin(page);
	}

	@AfterEach
	void deleteGuardrails(@PWPage Page page) {
		for (String id : createdGuardrailIds) {
			CommonUtils.deleteCatalogForCleanup(page, id); // failures are logged
		}
		createdGuardrailIds.clear();
	}

	/**
	 * One login to add a guardrail of each kind (was testGlinerGuardrail, testDetoxifyGuardrail and
	 * AddGuardrailZipTests). The first failing kind ends the test.
	 */
	@Test
	@DisplayName("Add Gliner and Detoxify guardrails through the form, and a Gliner guardrail from a zip")
	@ResourceUploadLock(TestResources.GLINER_ZIP)
	void testAddGuardrails(@PWPage Page page) {
		Steps.run(
				Steps.step("Gliner guardrail", () -> testGlinerGuardrail(page)),
				Steps.step("Detoxify guardrail", () -> testDetoxifyGuardrail(page)),
				Steps.step("Gliner guardrail from a zip", () -> testGlinerGuardrailZip(page)));
	}

	private void testGlinerGuardrail(Page page) {
		// inputs
		String timestamp = CommonUtils.getTimeStampName();
		String modelNameType = "Gliner";
		String catalogName = "Gliner guardrail" + timestamp;
		String nerLabel = "label";
		String threshold = "1";

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.clickOnAddGuardrailButton(page);
		AddModelFormUtils.selectModel(page, modelNameType);
		AddGuardrailFormUtils.enterCatalogName(page, catalogName);
		AddGuardrailFormUtils.enterNerLabels(page, nerLabel);
		AddGuardrailFormUtils.enterDefaultThreshold(page, threshold);
		AddGuardrailFormUtils.clickOnConnectButton(page);

		// get guardrail id
		String id = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		createdGuardrailIds.add(id);

		// the creation toast check from the removed ValidateGuardrailCatalogTests (the one Gliner create-through-the-form test)
		String expectedToast = "Successfully added new guardrail to catalog";
		Assertions.assertEquals(expectedToast, ModelPageUtils.modelCreationToastMessage(page, expectedToast),
				"Guardrail creation toast");

		String actualGuardrailTitle = GuardrailPageUtils.verifyGuardrailTitle(page, catalogName);
		Assertions.assertEquals(catalogName, actualGuardrailTitle, "Guardrail title does not match");

		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_GUARDRAIL, id);

		// TODO validate inputs in SMSS file
	}

	private void testDetoxifyGuardrail(Page page) {
		// inputs
		String timestamp = CommonUtils.getTimeStampName();
		String modelNameType = "Detoxify";
		String catalogName = "detoxify guardrail" + timestamp;
		String threshold = "1";

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		GuardrailPageUtils.clickOnAddGuardrailButton(page);
		AddModelFormUtils.selectModel(page, modelNameType);
		AddGuardrailFormUtils.enterCatalogName(page, catalogName);
		AddGuardrailFormUtils.enterDefaultThreshold(page, threshold);
		AddGuardrailFormUtils.clickOnConnectButton(page);

		// get guardrail id
		String id = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		createdGuardrailIds.add(id);

		// TODO toast message
//		String toastMessage = "Successfully added new guardrail to catalog";
//		ModelPageUtils.modelCreationToastMessage(page, toastMessage);

		String actualGuardrailTitle = GuardrailPageUtils.verifyGuardrailTitle(page, catalogName);
		Assertions.assertEquals(catalogName, actualGuardrailTitle, "Guardrail title does not match");

		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_GUARDRAIL, id);
		
		// TODO validate inputs in SMSS file
	}

	/** Was AddGuardrailZipTests */
	private void testGlinerGuardrailZip(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnGuardrail(page);
		// the zip has a fixed engine id, so a guardrail left from an earlier run blocks the upload
		GuardrailPageUtils.deleteGuardrailIfExists(page, TestResources.GLINER_NAME);
		GuardrailPageUtils.clickOnAddGuardrailButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		String fileName = TestResources.GLINER_ZIP;
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		if (fileName.contains("/")) {
			String[] ActualFileName = fileName.split("/");
			int fileNameIndex = ActualFileName.length - 1;
			Assertions.assertEquals(ActualFileName[fileNameIndex], uploadedFileName,
					"file is not uploaded successfully");
		} else {
			Assertions.assertEquals(fileName, uploadedFileName, "file is not uploaded successfully");
		}
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		
		createdGuardrailIds.add(CatalogAccessPageUtility.getCatalogAndCopyId(page));

		// TODO toast message
//		String toastMessage = "Successfully added new guardrail to catalog";
//		ModelPageUtils.modelCreationToastMessage(page, toastMessage);

		String catalogName = "Gliner";
		String actualGuardrailTitle = GuardrailPageUtils.verifyGuardrailTitle(page, catalogName);
		Assertions.assertEquals(catalogName, actualGuardrailTitle, "Guardrail title does not match");
	}
}
