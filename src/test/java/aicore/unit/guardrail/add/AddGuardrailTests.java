package aicore.unit.guardrail.add;

import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.guardrail.AddGuardrailFormUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.GuardrailPageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;

public class AddGuardrailTests extends AbstractPlaywrightTestBase {
	@BeforeEach
	public void setup(@PWPage Page page) throws IOException {
		// login with native user before tests
		loginNativeAdmin(page);
	}

	@Test
	void testGlinerGuardrail(@PWPage Page page) {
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

		// TODO toast message
//		String toastMessage = "Successfully added new guardrail to catalog";
//		ModelPageUtils.modelCreationToastMessage(page, toastMessage);

		String actualGuardrailTitle = GuardrailPageUtils.verifyGuardrailTitle(page, catalogName);
		Assertions.assertEquals(catalogName, actualGuardrailTitle, "Guardrail title does not match");

		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_GUARDRAIL, id);
		
		// TODO validate inputs in SMSS file
	}

	@Test
	void testDetoxifyGuardrail(@PWPage Page page) {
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

		// TODO toast message
//		String toastMessage = "Successfully added new guardrail to catalog";
//		ModelPageUtils.modelCreationToastMessage(page, toastMessage);

		String actualGuardrailTitle = GuardrailPageUtils.verifyGuardrailTitle(page, catalogName);
		Assertions.assertEquals(catalogName, actualGuardrailTitle, "Guardrail title does not match");

		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_GUARDRAIL, id);
		
		// TODO validate inputs in SMSS file
	}

}
