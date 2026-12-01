package aicore.pages.function;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.base.AbstractBasePage;
import aicore.pages.base.CatalogImportFormUtils;


public class AddFunctionFormUtils extends AbstractBasePage{
	
	private static final String CATALOG_NAME_DATA_TESTID = "function-form-input-CATALOG_NAME";
	private static final String HTTP_METHOD_DATA_TESTID = "function-form-input-HTTP_METHOD";
	private static final String POST_BODY_MESSAGE_DATA_TESTID = "function-form-input-CONTENT_TYPE";
	private static final String HEADERS_DATA_TESTID = "function-form-input-HEADERS";
	private static final String FUNCTION_PARAMETERS_DATA_TESTID = "function-form-input-FUNCTION_PARAMETERS";
	private static final String FUNCTION_REQUIRED_PARAMETERS_DATA_TESTID = "function-form-input-FUNCTION_REQUIRED_PARAMETERS";
	private static final String FUNCTION_NAME_DATA_TESTID = "function-form-input-FUNCTION_NAME";
	private static final String FUNCTION_DESCRIPTION_DATA_TESTID = "function-form-input-FUNCTION_DESCRIPTION";
	private static final String FUNCTION_TYPE_DATA_TESTID = "function-form-input-FUNCTION_TYPE";
	private static final String HTTP_METHOD_TYPE_TESTID = "function-form-option-HTTP_METHOD-{method}";
	private static final String POST_MESSAGE_BODY_TYPE_TESTID = "function-form-option-CONTENT_TYPE-json";
	private static final String URL_DATA_TESTID = "function-form-input-URL";
	private static final String PYTHON_FILE_INPUT_TESTID = "function-form-input-PYTHON_FILE_NAME";
	public static final String CONNECT_BUTTON_DATA_TESTID = "function-form-submit";
	private static final String SERVICE_ACCOUNT_FILE_LABEL = "Upload Service Account File";
	private static final String TEST_DATA_DIR = "src/test/resources/data";

	
	public static void selectFunction(Page page, String functionType) {
		page.getByText(functionType).first().isVisible();
		page.getByText(functionType).first().click();
	}
	
	
	public static void enterCatalogName(Page page, String catalogName, String timestamp) {
		catalogName = catalogName.replace("{Timestamp}", " " + timestamp);
		page.getByTestId(CATALOG_NAME_DATA_TESTID).click();
		page.getByTestId(CATALOG_NAME_DATA_TESTID).fill(catalogName);
	}
	
	public static void enterPythonFileName(Page page, String fileName) {
		page.getByTestId(PYTHON_FILE_INPUT_TESTID).click();
		page.getByTestId(PYTHON_FILE_INPUT_TESTID).fill(fileName);
	}

	public static void enterUrl(Page page, String url) {
		page.getByTestId(URL_DATA_TESTID).click();
		page.getByTestId(URL_DATA_TESTID).fill(url);
	}

	public static void selectHttpMethod(Page page, String httpMethod) {
		page.getByTestId(HTTP_METHOD_DATA_TESTID).isVisible();
		page.getByTestId(HTTP_METHOD_DATA_TESTID).click();
		page.getByTestId(HTTP_METHOD_TYPE_TESTID.replace("{method}", httpMethod)).isVisible();
		page.getByTestId(HTTP_METHOD_TYPE_TESTID.replace("{method}", httpMethod)).click();
	}

	public static void selectPostBodyMessage(Page page, String postBodyMessage) {
		page.getByTestId(POST_BODY_MESSAGE_DATA_TESTID).isVisible();
		page.getByTestId(POST_BODY_MESSAGE_DATA_TESTID).click();
		page.getByTestId(POST_MESSAGE_BODY_TYPE_TESTID.replace("{type}", postBodyMessage)).isVisible();
		page.getByTestId(POST_MESSAGE_BODY_TYPE_TESTID.replace("{type}", postBodyMessage)).click();
	}

	public static void enterHeaders(Page page, String headers) {
		page.getByTestId(HEADERS_DATA_TESTID).click();
		page.getByTestId(HEADERS_DATA_TESTID).fill(headers);
	}
	
	public static void enterFunctionParameters(Page page, List<Map<String, String>> functionParameters) {
		for (int i = 0; i < functionParameters.size(); i++) {
			Map<String, String> parameter = functionParameters.get(i);
//		for (Map<String, String> parameter : functionParameters) {
			String paramName = parameter.get("parameterName");
			String paramType = parameter.get("parameterType");
			String paramDesc = parameter.get("parameterDescription");
			
			Locator addParamButton = page.getByTestId("function-form-add-FUNCTION_PARAMETERS");
			waitAndClick(addParamButton);

			Locator addparamNameInput = page.getByTestId("function-form-input-FUNCTION_PARAMETERS-name-{index}".replace("{index}", "" + i));
			waitAndFill(addparamNameInput, paramName);
			
			// TODO the param type select element does not have an id or label to grab and is not attached to the button so difficult to grab and click an option
//			Locator addParamTypeButton = page.getByTestId("function-form-input-FUNCTION_PARAMETERS-type-{index}".replace("{index}", "" + i));
//			waitAndClick(addParamTypeButton);
////			addParamTypeButton.selectOption(paramType.toLowerCase());
//			Locator hiddenSelect = addParamTypeButton.locator("xpath=following-sibling::select");
//			hiddenSelect.selectOption(new SelectOption().setValue(paramType.toLowerCase()));
			
//			page.getByTestId(HTTP_METHOD_TYPE_TESTID.replace("{method}", httpMethod)).isVisible();
//			page.getByTestId(HTTP_METHOD_TYPE_TESTID.replace("{method}", httpMethod)).click();
			
			Locator addParamDescInput = page.getByTestId("function-form-input-FUNCTION_PARAMETERS-desc-{index}".replace("{index}", "" + i));
			waitAndFill(addParamDescInput, paramDesc);
		}
	}
	
	public static void enterFunctionRequiredParameters(Page page, List<String> requiredFunctionParameters) {
		for (int i = 0; i < requiredFunctionParameters.size(); i++) {
			String paramName = requiredFunctionParameters.get(i);
			
			Locator addParamButton = page.getByTestId("function-form-add-FUNCTION_REQUIRED_PARAMETERS");
			waitAndClick(addParamButton);

			Locator addparamNameInput = page.getByTestId("function-form-input-FUNCTION_REQUIRED_PARAMETERS-{index}".replace("{index}", "" + i));
			waitAndFill(addparamNameInput, paramName);
		}
	}

	public static void enterFunctionParameters(Page page, String functionParameters) {
		page.getByTestId(FUNCTION_PARAMETERS_DATA_TESTID).click();
		page.getByTestId(FUNCTION_PARAMETERS_DATA_TESTID).fill(functionParameters);
	}

	public static void enterFunctionName(Page page, String functionName) {
		page.getByTestId(FUNCTION_NAME_DATA_TESTID).click();
		page.getByTestId(FUNCTION_NAME_DATA_TESTID).fill(functionName);
	}

	public static void enterFunctionDescription(Page page, String functionDescription) {
		page.getByTestId(FUNCTION_DESCRIPTION_DATA_TESTID).click();
		page.getByTestId(FUNCTION_DESCRIPTION_DATA_TESTID).fill(functionDescription);
	}

	public static void selectFunctionType(Page page, String functionType) {
		page.getByTestId(FUNCTION_TYPE_DATA_TESTID).isVisible();
		page.getByTestId(FUNCTION_TYPE_DATA_TESTID).click();
		page.getByTestId(FUNCTION_TYPE_DATA_TESTID).fill(functionType);
	}

	public static boolean verifyCreateFunctionButtonDisabled(Page page) {
		return page.getByTestId(CONNECT_BUTTON_DATA_TESTID).isDisabled();
	}

	public static void enterFunctionRequiredParameters(Page page, String functionRequiredParameters) {
		page.getByTestId(FUNCTION_REQUIRED_PARAMETERS_DATA_TESTID).click();
		page.getByTestId(FUNCTION_REQUIRED_PARAMETERS_DATA_TESTID).fill(functionRequiredParameters);
	}

	public static void checkCreateFunctionButton(Page page) {
		page.getByTestId(CONNECT_BUTTON_DATA_TESTID).isVisible();
	}

	public static boolean validateConnectButtonEnabled(Page page) {
		Locator connectButton = page.getByTestId(CONNECT_BUTTON_DATA_TESTID);
		connectButton.scrollIntoViewIfNeeded();
		return connectButton.isEnabled();
	}

	public static void clickOnConnectButton(Page page) {
		Locator connectButton = page.getByTestId(CONNECT_BUTTON_DATA_TESTID);
		connectButton.scrollIntoViewIfNeeded();
		connectButton.click();
	}

	
	public static boolean fieldUnderSection(Page page, String section, String field) {
		return CatalogImportFormUtils.isFieldUnderSection(page, section, field);
	}

	public static boolean isFieldMandatory(Page page, String field) {
		return CatalogImportFormUtils.isFieldMandatory(page, field);
	}

	public static void fillFunctionCreationForm(Page page, String fieldName, String fieldValue, String timestamp) {
		if (fieldName.contains("Catalog Name")) {
			fieldValue = fieldValue + timestamp;
		}
		CatalogImportFormUtils.fillField(page, fieldName, fieldValue);
	}
	
	/** Chooses a test resource file (path under src/test/resources/data) in "Upload Service Account File" */
	public static String uploadServiceAccountFile(Page page, String fileName) {
		return CatalogImportFormUtils.uploadFileToField(page, SERVICE_ACCOUNT_FILE_LABEL,
				Paths.get(TEST_DATA_DIR, fileName));
	}

	public static boolean verifyMissingInputField(Page page) {
		Locator missingFieldParent = page.getByTestId(URL_DATA_TESTID).locator("..");
		missingFieldParent.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		String missingFieldClass = missingFieldParent.getAttribute("class");
		return missingFieldClass.contains("Mui-focused");
	}
}
