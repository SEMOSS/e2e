package aicore.unit.documentation.platformnavigation;

import aicore.utils.TestTags;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.app.AppSettingsPageUtils;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.function.AddFunctionFormUtils;
import aicore.pages.function.FunctionAccessSettingsUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.unit.documentation.DocumentationScreenshots;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CatalogCreationFromZipUtil;
import aicore.utils.CommonUtils;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;
import aicore.pages.EmbedDocumentPageUtils;

/*
 * Converted from Features/Documentation/PlatformNavigation/FunctionCatalogDocumentation.feature
 * Scenario tags: @LoginWithAdmin @SkipIfVersionMatch @Documentation, plus @DeleteTestCatalog on every scenario
 * except "Create a Function Form Document" (which creates no catalog, so the shared tearDown cleanup is a no-op).
 */
@Tag(TestTags.DOCUMENTATION)
public class FunctionCatalogDocumentationTests extends AbstractPlaywrightTestBase {

	private static final Logger logger = LogManager.getLogger(FunctionCatalogDocumentationTests.class);

	private static final String WEATHER_URL = "https://api.api-ninjas.com/v1/weather";
	private static final List<Map<String, String>> FUNCTION_PARAMETERS = List.of(
			Map.of("parameterName", "lat", "parameterType", "String", "parameterDescription", "The lat of the location"),
			Map.of("parameterName", "lon", "parameterType", "String", "parameterDescription", "lon of the location"));
	private static final List<String> FUNCTION_REQUIRED_PARAMETERS = List.of("lat", "lon");
	private static final String FUNCTION_DESCRIPTION = "a function to call weather based on lat and long";
	private static final String FUNCTION_ADDED_TOAST = "Successfully added function database to catalog";

	private String timestamp;
	private DocumentationScreenshots screenshots;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
		TestResourceTrackerHelper.getInstance().clearCatalogResources();
		Assumptions.assumeFalse(CommonUtils.getVersion(page), "Skipping scenario due to version match.");
		timestamp = CommonUtils.getTimeStampName();
		screenshots = new DocumentationScreenshots(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		HomePageUtils.navigateToHomePage(page);
		deleteTestCatalogs(page);
		logout(page);
	}

	@Test
	@DisplayName("Create a Function")
	void createAFunction(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		screenshots.captureAndHighlight("button", "Function");
		MainMenuUtils.clickOnOpenFunction(page);
		screenshots.captureAndHighlight("button", "Add Function");
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		screenshots.captureScreenshot("Function Options");
		fillRestFunctionForm(page, "TestFunction", "WeatherFunction");
		screenshots.captureAndHighlight("buttontype", "submit", "Create function");
		AddFunctionFormUtils.clickOnConnectButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifySuccessToastMessage(page, FUNCTION_ADDED_TOAST);
		// Export is in the header's Actions menu; details are edited in the Settings tab
		screenshots.captureAndHighlight("button", "Actions", "Export");
		screenshots.captureAndHighlight("tab", "Settings", "Edit");
		screenshots.captureAndHighlight("button", "Access Control");
		AppSettingsPageUtils.clickOnAccessControlButton(page);
		screenshots.captureAndHighlight("text", "Pending Requests");
		AICorePageUtils.clickOnTabButton(page, "Usage");
		screenshots.captureAndHighlight("tab", "Usage");
		EditMetadataPageUtils.clickEditIcon(page);
		screenshots.captureFormScreenshot("Edit Function Options");
		EditMetadataPageUtils.clickOnClose(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Function");
		logout(page);
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnDiscoverableFunctionsButton(page);
		screenshots.captureAndHighlight("button", "Discoverable Functions");
		verifyFunctionNameInCatalog(page, "TestFunction");
		AddFunctionPageUtils.clickOnFunctionNameInCatalog(page, "TestFunction", timestamp);
		screenshots.captureScreenshot("Request Access");
		EmbedDocumentPageUtils.clickOnRequestAccessButton(page);
		RequestAccessPopupUtils.selectAccessType(page, "author");
		screenshots.captureScreenshot("Access Request");
		RequestAccessPopupUtils.clickOnRequestButton(page);
		logout(page);
		loginAdmin(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		screenshots.captureScreenshot("Function ZIP");
		StoragePageUtils.clickOnButton(page, "Close");
		MainMenuUtils.openMainMenu(page);
		screenshots.completeAndCompare("Function Catalog");
	}

	@Test
	@DisplayName("Create a Function document for the Edit button")
	void createAFunctionDocumentForTheEditButton(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		fillRestFunctionForm(page, "TestFunctionExport", "WeatherFunctionExport");
		AddFunctionFormUtils.clickOnConnectButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifySuccessToastMessage(page, FUNCTION_ADDED_TOAST);
		screenshots.captureAndHighlight("tab", "Settings", "Edit");
		screenshots.completeAndCompare("Function Catalog");
	}

	@Test
	@DisplayName("Create a Function document for the Export button")
	void createAFunctionDocumentForTheExportButton(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		fillRestFunctionForm(page, "TestFunctionExport", "WeatherFunctionExport");
		AddFunctionFormUtils.clickOnConnectButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifySuccessToastMessage(page, FUNCTION_ADDED_TOAST);
		screenshots.captureAndHighlight("button", "Actions", "Export");
		screenshots.completeAndCompare("Function Catalog Export Button");
	}

	@Test
	@DisplayName("Create Function - Capture function AccessControl Screenshot")
	void createFunctionCaptureAccessControlScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		fillRestFunctionForm(page, "TestFunction", "WeatherFunction");
		AddFunctionFormUtils.clickOnConnectButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		AppSettingsPageUtils.clickOnAccessControlButton(page);
		screenshots.captureScreenshot("functionAccessControl");
		screenshots.completeAndCompare("Function Engines");
	}

	@Test
	@DisplayName("Create Function - Capture function RequestAccess Screenshot")
	void createFunctionCaptureRequestAccessScreenshot(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		fillRestFunctionForm(page, "TestFunction", "WeatherFunction");
		AddFunctionFormUtils.clickOnConnectButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		AppSettingsPageUtils.clickOnAccessControlButton(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Function");
		logout(page);
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnDiscoverableFunctionsButton(page);
		verifyFunctionNameInCatalog(page, "TestFunction");
		AddFunctionPageUtils.clickOnFunctionNameInCatalog(page, "TestFunction", timestamp);
		EmbedDocumentPageUtils.clickOnRequestAccessButton(page);
		screenshots.captureScreenshot("functionRequestAccess");
		StoragePageUtils.clickOnButton(page, "Cancel");
		logout(page);
		loginAdmin(page);
		screenshots.completeAndCompare("Function Engines");
	}

	@Test
	@DisplayName("Create a Function Form Document")
	void createAFunctionFormDocument(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, "Azure Document Intelligence");
		screenshots.captureScreenshot("create_func");
		screenshots.completeAndCompare("Function Engines");
	}

	@Test
	@DisplayName("Function Engine Edit Interface Document")
	void functionEngineEditInterfaceDocument(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.deleteCatalog(page, "Function", "WeatherFunctionTest");
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifySuccessToastMessage(page, "Successfully Created Function Database");
		EditMetadataPageUtils.clickEditIcon(page);
		resizeBrowserWindow(page, "1200,1100");
		screenshots.captureScreenshot("EditInterface");
		resizeBrowserWindow(page, "1280,720");
		screenshots.completeAndCompare("EditInterface");
	}

	@Test
	@DisplayName("Function Engine - Capture Azure Document Intelligence form")
	void functionEngineCaptureAzureDocumentIntelligenceForm(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		screenshots.captureAndHighlight("testidelement, testidelement",
				"importPageContent-connect-to-Azure-Document-Intelligence-img,tabs", "azure");
		screenshots.completeAndCompare("FunctionEngines");
	}

	@Test
	@DisplayName("Function Engine - properties")
	void functionEngineProperties(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, "Azure Document Intelligence");
		screenshots.captureAndHighlight("catalogformpage", "function-form-box", "func-prop");
		screenshots.completeAndCompare("FunctionEngines");
	}

	@Test
	@DisplayName("Function Engine add zip Document")
	void functionEngineAddZipDocument(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		screenshots.captureScreenshot("add_zip");
		screenshots.completeAndCompare("EditInterface");
	}

	@Test
	@DisplayName("Function Engine - properties")
	void functionEnginePropertiesCreateButton(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, "Azure Document Intelligence");
		screenshots.captureAndHighlight("testidelement", AddFunctionFormUtils.CONNECT_BUTTON_DATA_TESTID, "create_func");
		screenshots.completeAndCompare("FunctionEngines");
	}

	@Test
	@DisplayName("Function Engines - Function Access Control Documentation")
	void functionEnginesFunctionAccessControlDocumentation(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.deleteCatalog(page, "Function", "WeatherFunctionTest");
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		verifySuccessToastMessage(page, "Successfully Created Function Database");
		AddFunctionPageUtils.clickOnAccessControl(page);
		screenshots.captureScreenshot("functionAccessControl");
		screenshots.completeAndCompare("Function Access Control Page");
	}

	@Test
	@DisplayName("Function Engines - Discoverable Function Documenatation")
	void functionEnginesDiscoverableFunctionDocumentation(@PWPage Page page) throws Exception {
		screenshots.start("PlatformNavigation/Function Catalog");
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.deleteCatalog(page, "Function", "WeatherFunctionTest");
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		CatalogCreationFromZipUtil.clickOnFileUploadIcon(page);
		uploadFile(page, "Function/weatherFunctionTest.zip");
		CatalogCreationFromZipUtil.clickOnUploadButton(page, "Upload");
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		AddFunctionPageUtils.clickOnAccessControl(page);
		FunctionAccessSettingsUtils.clickOnMakeDiscoverableButton(page, "Function");
		logout(page);
		loginEditor(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnDiscoverableFunctionsButton(page);
		verifyFunctionNameInCatalog(page, "WeatherFunctionTest");
		screenshots.captureAndHighlight("testidelement", AddFunctionPageUtils.DISCOVERABLE_FUNCTIONS_BUTTON_TESTID,
				"discoverableFunction");
		screenshots.completeAndCompare("Discoverable Function page");
	}

	/** Fills the REST function form (everything before "User clicks on Connect button to create function") */
	private void fillRestFunctionForm(Page page, String catalogName, String functionName) {
		AddFunctionFormUtils.selectFunction(page, "REST");
		AddFunctionFormUtils.enterCatalogName(page, catalogName, timestamp);
		AddFunctionFormUtils.enterUrl(page, WEATHER_URL);
		AddFunctionFormUtils.selectHttpMethod(page, "GET");
		AddFunctionFormUtils.selectPostBodyMessage(page, "json");
		AddFunctionFormUtils.enterFunctionParameters(page, FUNCTION_PARAMETERS);
		AddFunctionFormUtils.enterFunctionRequiredParameters(page, FUNCTION_REQUIRED_PARAMETERS);
		AddFunctionFormUtils.enterFunctionName(page, functionName);
		AddFunctionFormUtils.enterFunctionDescription(page, FUNCTION_DESCRIPTION);
	}

	/** "User sees the function name '...' in the function catalog" */
	private void verifyFunctionNameInCatalog(Page page, String functionName) {
		String actualFunctionName = AddFunctionPageUtils.verifyFunctionNameInCatalog(page, functionName, timestamp);
		String expectedFunctionName = functionName.replace("{Timestamp}", " " + timestamp);
		Assertions.assertEquals(expectedFunctionName, actualFunctionName,
				"Function is not present in the function catalog");
	}

	/** "User sees success toast message '...'" */
	private void verifySuccessToastMessage(Page page, String toastMessage) {
		String actualMessage = AddFunctionPageUtils.verifySuccessToastMessage(page, toastMessage);
		Assertions.assertEquals(toastMessage, actualMessage, "Toaster is not matching with expected");
		AddFunctionPageUtils.closeToastMessage(page);
	}

	/** "User resize the browser window size to 'width,height'" */
	private void resizeBrowserWindow(Page page, String size) {
		String[] dimensions = size.split(",");
		int width = Integer.parseInt(dimensions[0].trim());
		int height = Integer.parseInt(dimensions[1].trim());
		CatalogAccessPageUtility.changeBrowserWindowSize(page, width, height);
	}

	/** "User uploads the file '...'" */
	private void uploadFile(Page page, String fileName) {
		String uploadedFileName = CatalogCreationFromZipUtil.uploadFile(page, fileName);
		String expectedFileName = fileName.substring(fileName.lastIndexOf('/') + 1);
		Assertions.assertEquals(expectedFileName, uploadedFileName, "file is not uploaded successfully");
	}

	/** Same cleanup as the @DeleteTestCatalog hook */
	private void deleteTestCatalogs(Page page) {
		try {
			Map<String, String> catalogMap = TestResourceTrackerHelper.getInstance().getCatalogType();
			for (Map.Entry<String, String> entry : catalogMap.entrySet()) {
				String id = entry.getValue();
				if (id != null && !id.isBlank()
						&& !CommonUtils.deleteCatalogForCleanup(page, id)) {
					logger.warn("Failed to Delete catalog: Type: " + entry.getKey() + ", ID = " + id);
				}
			}
		} finally {
			TestResourceTrackerHelper.getInstance().clearCatalogResources();
		}
	}
}
