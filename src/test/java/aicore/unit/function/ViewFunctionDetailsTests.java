package aicore.unit.function;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.FunctionTestUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.page.model.ModelPageUtils;
import aicore.utils.CatalogSetupUtils;
import aicore.utils.Steps;
import aicore.utils.ViewUsagePageUtils;

public class ViewFunctionDetailsTests extends AbstractPlaywrightTestBase {
	
	private String functionId;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		// through the API (setup, not under test); opens the function's page
		functionId = CatalogSetupUtils.uploadCatalogZip(page, TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION,
				TestResources.WEATHER_FUNC_NAME, TestResources.WEATHER_FUNC_ZIP);
	}	
	@AfterEach
	void tearDown(@PWPage Page page) {
		loginNativeAdmin(page); // a failed section can leave another user logged in
		CommonUtils.deleteCatalogForCleanup(page, TestResources.WEATHER_FUNC_NAME);
		logout(page);
	}

	/**
	 * One upload of the function for every check on its page (was 3 tests, each uploading it). Each section starts
	 * from the function's page as admin; the first failing section ends the test.
	 */
	@Test
	@DisplayName("Function page: usage, tools after MCP generation, and the Change Access button of a read-only member")
	@ResourceUploadLock(TestResources.WEATHER_FUNC_ZIP)
	void testFunctionPage(@PWPage Page page) {
		Steps.run(
				section(page, "Usage", () -> testViewUsageDetailsInUsageTabForSelectedFunction(page)),
				section(page, "Validate the available tool and their input parameter after MCP Generation for Function",
						() -> testValidateToolsAfterMCPGeneration(page)),
				section(page, "Overview with a read-only member", () -> testViewOverviewTabDetails(page)));
	}

	/** A section that starts on the function's page */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			CatalogSetupUtils.openCatalogPage(page, TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION, functionId,
					TestResources.WEATHER_FUNC_NAME);
			body.execute();
		});
	}

	private void testViewOverviewTabDetails(Page page) {
		String timestamp = CommonUtils.getTimeStampName();
		FunctionTestUtils.userCanSeeCatalogTitle(page, TestResources.WEATHER_FUNC_NAME);
		AddFunctionPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "read");
		logout(page);
		loginReadOnly(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnFunctionNameInCatalog(page, TestResources.WEATHER_FUNC_NAME, timestamp);
		AddFunctionPageUtils.verifyChangeAccessButton(page, "Change Access");
		logout(page);
		loginNativeAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.verifyFunctionNameInCatalog(page, TestResources.WEATHER_FUNC_NAME, timestamp);
		AddFunctionPageUtils.clickOnFunctionNameInCatalog(page, TestResources.WEATHER_FUNC_NAME, timestamp);
	}

	private void testViewUsageDetailsInUsageTabForSelectedFunction(Page page) {
		FunctionTestUtils.userCanSeeCatalogTitle(page, TestResources.WEATHER_FUNC_NAME);
		ViewUsagePageUtils.clickUsageTab(page, "Usage");
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in REST via Pixel"));
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in Python"));
		assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in Java"));
	}

	private void testValidateToolsAfterMCPGeneration(Page page) {
		String toastMessage = "MCP generated";
		FunctionTestUtils.userCanSeeCatalogTitle(page, TestResources.WEATHER_FUNC_NAME);
		AICorePageUtils.clickOnTabButton(page, "MCP");
		EditModelPageUtils.clickOnGenerateMCPButtonFromMCPUsageTab(page);
		String actualMessage = ModelPageUtils.modelCreationToastMessage(page, toastMessage);
		Assertions.assertEquals(actualMessage, toastMessage, "Generate MCP creation failed");
		Map<String, List<String>> toolData = new HashMap<>();
		// the generated MCP now exposes the function itself (its metadata name and parameters)
		toolData.put("Weather Function", Arrays.asList("lat", "lon"));
		toolData.forEach((toolName, parameters) -> {
			boolean isToolPresent = EditModelPageUtils.verifyToolsInGeneratedMCP(page, toolName);
			Assertions.assertTrue(isToolPresent, "Tool not displayed: " + toolName);
			boolean isParamPresent = EditModelPageUtils.verifyInputParameters(page, toolName, parameters);
			Assertions.assertTrue(isParamPresent, "Parameters not correct for: " + toolName);
		});
	}

}
