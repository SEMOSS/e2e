package aicore.unit.function;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;

import com.microsoft.playwright.Page;

import aicore.pages.function.AddFunctionFormUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.FunctionTestUtils;
import aicore.utils.Steps;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.TestResources;
import aicore.utils.annotations.PWPage;

/**
 * The add function page: its options, the form of every function type, and creating a REST function
 */
public class AddAllFunctionTypesTests extends AbstractPlaywrightTestBase {

	private static final Function<Arguments, String> FUNCTION_TYPE = args -> String.valueOf(args.get()[0]);

	/** Ids of the functions created, deleted in teardown in case the test stopped before deleting them */
	private final List<String> createdFunctionIds = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}
	@AfterEach
	void tearDown(@PWPage Page page) {
		for (String id : createdFunctionIds) {
			CommonUtils.deleteCatalogForCleanup(page, id); // failures are logged
		}
		createdFunctionIds.clear();
		logout(page);
	}

	/**
	 * One login for the add function page. Replaced ViewAddFunctionOptionsTests, the parameterized
	 * testValidateFunctions (6 types), testValidateFunctionsRequiringParameterSelection (2) and
	 * testValidateFunctionsRequiringUpload (2), and AddFunctionTests (a REST function with missing fields, and one
	 * created with all required fields). The first failing section or function type ends the test.
	 */
	@Test
	@SuppressWarnings("unchecked") // the rows' list arguments
	@DisplayName("Add function page options, the form of every function type, and create a REST function")
	void testAddFunctionPageFormsAndCreate(@PWPage Page page) {
		Steps.run(
				Steps.step("Options on add function page", () -> testVerifyOptionsOnAddFunctionPage(page)),
				Steps.step("Form of each function type", () -> Steps.forEachCase(provideFormInputsForTestValidateFunctions(), FUNCTION_TYPE,
						args -> {
							Object[] a = args.get();
							testValidateFunctions(
									(String) a[0], (String) a[1], (String) a[2], (String) a[3],
									(String) a[4], (String) a[5], (String) a[6], (String) a[7],
									(String) a[8], page);
						})),
				Steps.step("Form requiring parameter selection", () -> Steps.forEachCase(provideFormInputsForFunctionsRequiringParameterSelection(), FUNCTION_TYPE,
						args -> {
							Object[] a = args.get();
							testValidateFunctionsRequiringParameterSelection(
									(String) a[0], (String) a[1], (String) a[2], (String) a[3],
									(String) a[4], (String) a[5], (String) a[6], (String) a[7],
									(String) a[8], (String) a[9], (String) a[10], (String) a[11],
									(String) a[12], (String) a[13], (String) a[14], (String) a[15],
									(List<Map<String, String>>) a[16], (List<String>) a[17], (String) a[18], (String) a[19], page);
						})),
				Steps.step("Form requiring upload", () -> Steps.forEachCase(provideFormInputsForTestValidateFunctionsRequiringUpload(), FUNCTION_TYPE,
						args -> {
							Object[] a = args.get();
							testValidateFunctionsRequiringUpload(
									(String) a[0], (String) a[1], (String) a[2], (String) a[3],
									(String) a[4], (String) a[5], (String) a[6], (String) a[7],
									(String) a[8], page);
						})),
				Steps.step("REST function with missing fields", () -> Steps.forEachCase(provideIncompleteInputsForTestValidateFunctions(), FUNCTION_TYPE,
						args -> {
							Object[] a = args.get();
							testCreateFunctionWithMissingFields(
									(String) a[0], (String) a[1], (String) a[2], (String) a[3],
									(String) a[4], (List<Map<String, String>>) a[5], (List<String>) a[6], (String) a[7],
									(String) a[8], (String) a[9], (String) a[10], (String) a[11],
									(String) a[12], page);
						})),
				Steps.step("Create REST function with all required fields", () -> Steps.forEachCase(provideFormInputsForCreateFunction(), FUNCTION_TYPE,
						args -> {
							Object[] a = args.get();
							testCreateFunctionWithAllRequiredFields(
									(String) a[0], (String) a[1], (String) a[2], (String) a[3],
									(String) a[4], (String) a[5], (List<Map<String, String>>) a[6], (List<String>) a[7],
									(String) a[8], (String) a[9], (String) a[10], (String) a[11],
									(String) a[12], (String) a[13], page);
						})));
	}

	/** Was ViewAddFunctionOptionsTests */
	private void testVerifyOptionsOnAddFunctionPage(Page page) {
		String functionOptions = "AWS Image Text Extraction, AWS Polly, AWS Transcribe, AWS Comprehend, Azure Document Intelligence, Azure Speech To Text, Google Speech To Text, Google OCR, REST";
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		FunctionTestUtils.validateSearchBar(page);
		FunctionTestUtils.verifyOptionsWithIconsOnConnectToFunctionPage(page, functionOptions);
	}

	private static List<Arguments> provideFormInputsForTestValidateFunctions() {
	    return List.of(
	    		Arguments.of( "AWS Image Text Extraction", "General","Function Type, Catalog Name","Credentials","Access Key, Secret Key","Settings","Region, S3 Bucket Engine Id","Function Type, Catalog Name, Access Key, Secret Key, Region, S3 Bucket Engine Id","Function Type=AWS REKOGNITION, Catalog Name=AWS-Image-Text-Extraction, Access Key=Test123, Secret Key=Test@123, Region=Asia, S3 Bucket Engine Id=s3"),
	    		Arguments.of("AWS Polly","General","Catalog Name","Credentials","Access Key, Secret Key","Settings","Region","Catalog Name, Access Key, Secret Key, Region","Catalog Name=AWS-Polly, Access Key=Test123, Secret Key=Test@123, Region=Asia" ),
	    		Arguments.of("AWS Transcribe","General","Catalog Name","Credentials","Access Key, Secret Key","Settings","Region, S3 Bucket Engine Id","Catalog Name, Access Key, Secret Key, Region, S3 Bucket Engine Id","Catalog Name=AWS-Transcribe , Access Key=Test123, Secret Key=Test@123, Region=Asia, S3 Bucket Engine Id=s3"),
	    		Arguments.of("AWS Comprehend","General","Catalog Name","Credentials","Access Key, Secret Key","Settings","Region","Catalog Name, Access Key, Secret Key, Region","Catalog Name=AWS-Comprehend, Access Key=Test123, Secret Key=Test@123, Region=Asia"),
	    		Arguments.of("Azure Document Intelligence","General","Catalog Name","Credentials","API Key, URL","        ","   ","Catalog Name, URL, API Key","Catalog Name=Azure-Document-Intelligence, URL=https://www.google.com, API Key=Test123"),
	    		Arguments.of("Azure Speech To Text","General","Catalog Name","Credentials","Speech Key","Settings","Speech region","Catalog Name, Speech Key, Speech region","Catalog Name=Azure-Speech-To-Text, Speech Key=Test@123, Speech region=Asia")
				);
	}
	private void testValidateFunctions(String functionName, String s1Name, String s1Fields, String s2Name, String s2Fields, String s3Name, String s3Fields, String mandatoryFields, String formFields, Page page) {
		// set up test parameters
		List<Map<String, String>> fields = List.of(
					Map.of("SECTION_NAME", s1Name, "FIELDS", s1Fields),
					Map.of("SECTION_NAME", s2Name, "FIELDS", s2Fields),
					Map.of("SECTION_NAME", s3Name, "FIELDS", s3Fields));    		  
				
		String timestamp = CommonUtils.getTimeStampName();
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page); 
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, functionName);

		FunctionTestUtils.verifyFunctionCreationFormWithSelectFields(page, fields);
		FunctionTestUtils.verifyFunctionCreationFormWithMandatoryFields(page, mandatoryFields);
		FunctionTestUtils.verifyUserFilledFunctionCreationFormFields(page, formFields, timestamp);
		boolean isButtonEnabled = AddFunctionFormUtils.validateConnectButtonEnabled(page);
		Assertions.assertTrue(isButtonEnabled, "'Connect' button is not enabled");
	}
	private static List<Arguments> provideFormInputsForFunctionsRequiringParameterSelection() {
	    return List.of(
	    		Arguments.of("REST", 
						"General",  "Catalog Name", 
						"Credentials", "URL, Http Method",
						"Settings", "POST Message Body Type, Http Headers",
						"Function Metadata", "Function Name, Function Description, Function Parameters, Function Required Parameters",
						"Catalog Name, URL, Http Method, POST Message Body Type, Function Name, Function Description",
						// start args to populate form
						"TestFunction{Timestamp}", 
						"", // file name not needed
						"https://api.api-ninjas.com/v1/weather", 
						"GET", 
						"json",
						"{\"X-Api-Key\": \"myKey\"}",
						List.of(Map.of("parameterName", "lat", "parameterType", "String", "parameterDescription",
								"The lat of the location"),
								Map.of("parameterName", "lon", "parameterType", "String", "parameterDescription",
										"lon of the location")),
						List.of("lat", "lon"), 
						"WeatherFunction", 
						"a function to call weather based on lat and long"
	    				),
	    		Arguments.of("Local Python Function", 
						"General",  "Catalog Name", 
						" ", " ", // no credentials section
						"Settings", "Python File Name",
						"Function Metadata", "Function Name, Function Description, Function Parameters, Function Required Parameters",
						"Catalog Name, Python File Name, Function Name, Function Description",
						// start args to populate form
						"TestFunction{Timestamp}", 
						"python_file.py", // the file name must end with .py
						"", // url not needed
						"", // post method not needed
						"", // httpMethod not needed
						"", // headers not needed
						List.of(Map.of("parameterName", "lat", "parameterType", "String", "parameterDescription",
								"The lat of the location"),
								Map.of("parameterName", "lon", "parameterType", "String", "parameterDescription",
										"lon of the location")),
						List.of("lat", "lon"), 
						"WeatherFunction", 
						"a function to call weather based on lat and long"
	    				)
	    		);
	}
	private void testValidateFunctionsRequiringParameterSelection(String functionType, 
			String s1Name, String s1Fields,
			String s2Name, String s2Fields, 
			String s3Name, String s3Fields, 
			String s4Name, String s4Fields, 
			String mandatoryFields,//String formFields,
			String catalogName, 
			String fileName,
			String url, 
			String httpMethod, 
			String postBodyMessage, 
			String headers, 
			List<Map<String, String>> functionParameters, 
			List<String> functionRequiredParameters, 
			String functionName, 
			String functionDescription,
			Page page) {
		// consolidate fields into their sections for validation
		List<Map<String, String>> fields = List.of(
				Map.of("SECTION_NAME", s1Name, "FIELDS", s1Fields),
				Map.of("SECTION_NAME", s2Name, "FIELDS", s2Fields),
				Map.of("SECTION_NAME", s3Name, "FIELDS", s3Fields),
				Map.of("SECTION_NAME", s4Name, "FIELDS", s4Fields)); 
		
		
		String timestamp = CommonUtils.getTimeStampName();
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page); 
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, functionType);
		// verify sections and mandatory fields
		FunctionTestUtils.verifyFunctionCreationFormWithSelectFields(page, fields);
		FunctionTestUtils.verifyFunctionCreationFormWithMandatoryFields(page, mandatoryFields);
		// populate form
		AddFunctionFormUtils.enterCatalogName(page, catalogName, timestamp);
		if (!fileName.isBlank()) AddFunctionFormUtils.enterPythonFileName(page, fileName);
		if (!url.isBlank()) AddFunctionFormUtils.enterUrl(page, url);
		if (!httpMethod.isBlank()) AddFunctionFormUtils.selectHttpMethod(page, httpMethod);
		if (!postBodyMessage.isBlank()) AddFunctionFormUtils.selectPostBodyMessage(page, postBodyMessage);
		if (!headers.isBlank()) AddFunctionFormUtils.enterHeaders(page, headers);
		AddFunctionFormUtils.enterFunctionName(page, functionName);
		AddFunctionFormUtils.enterFunctionDescription(page, functionDescription);
		AddFunctionFormUtils.enterFunctionParameters(page, functionParameters);
		AddFunctionFormUtils.enterFunctionRequiredParameters(page, functionRequiredParameters);
		// validate connect button
		boolean isButtonEnabled = AddFunctionFormUtils.validateConnectButtonEnabled(page);
		Assertions.assertTrue(isButtonEnabled, "'Connect' button is not enabled");
	}
	private static List<Arguments> provideFormInputsForTestValidateFunctionsRequiringUpload() {
	    return List.of(
	    		Arguments.of("Google Speech To Text",
	    				"General","Catalog Name",
	    				"Credentials","Google Bucket Engine Id",
	    				"Settings","Upload Service Account File",
	    				"Catalog Name, Google Bucket Engine Id, Upload Service Account File",
	    				"Catalog Name=AWS-Image-Text-Extraction, Google Bucket Engine Id=G10"),
	    		Arguments.of("Google OCR",
	    				"General","Catalog Name",
	    				"Credentials","Project Id",
	    				"Settings","Processor Id, Region, Upload Service Account File, Google Bucket Engine Id",
	    				"Catalog Name, Project Id, Processor Id, Region, Google Bucket Engine Id",
	    				"Catalog Name=Google-OCR, Project Id=01, Processor Id=1.1, Region=Asia, Google Bucket Engine Id=G10")
	    		);
	}
	private void testValidateFunctionsRequiringUpload(String functionName, String s1Name, String s1Fields, String s2Name, String s2Fields, String s3Name, String s3Fields, String mandatoryFields, String formFields, Page page) {
		// set up test parameters
		List<Map<String, String>> fields = List.of(
				Map.of("SECTION_NAME", s1Name, "FIELDS", s1Fields),
				Map.of("SECTION_NAME", s2Name, "FIELDS", s2Fields), 
				Map.of("SECTION_NAME", s3Name, "FIELDS", s3Fields));

		String timestamp = CommonUtils.getTimeStampName();
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page);
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, functionName);
		FunctionTestUtils.verifyFunctionCreationFormWithSelectFields(page, fields);
		FunctionTestUtils.verifyFunctionCreationFormWithMandatoryFields(page, mandatoryFields);
		FunctionTestUtils.verifyUserFilledFunctionCreationFormFields(page, formFields, timestamp);
		FunctionTestUtils.verifyUploadedFunctionFile(page, TestResources.WEATHER_FUNC_ZIP);
		boolean isButtonEnabled = AddFunctionFormUtils.validateConnectButtonEnabled(page);
		Assertions.assertTrue(isButtonEnabled, "'Connect' button is not enabled");
	}
	private static List<Arguments> provideIncompleteInputsForTestValidateFunctions() {
	    return List.of(
				Arguments.of("REST", "TestFunction{Timestamp}", "GET", "json", "{\"X-Api-Key\": \"myKey\"}",
						List.of(Map.of("parameterName", "lat", "parameterType", "String", "parameterDescription",
								"The lat of the location"),
								Map.of("parameterName", "lon", "parameterType", "String", "parameterDescription",
										"lon of the location")),
						List.of("lat", "lon"), "WeatherFunction", "a function to call weather based on lat and long",
						"catalog_name", "Create function", "Successfully added function database to catalog",
						"Catalog Name,URL,Http Method,POST Message Body Type,Function Name,Function Description")	    		);
	}
	private void testCreateFunctionWithMissingFields(String functionType, String catalogName, String httpMethod, String postBodyMessage, String headers, List<Map<String, String>> functionParameters, List<String> functionRequiredParameters, String functionName, String functionDescription, String functionTitle, String createFunction, String toastMessage, String requiredFields, Page page) {		
		String timestamp = CommonUtils.getTimeStampName();
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page); 
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, functionType);
		FunctionTestUtils.verifyAsteriskOnRequiredFields(page, requiredFields);
		AddFunctionFormUtils.enterCatalogName(page, catalogName, timestamp);
		AddFunctionFormUtils.selectHttpMethod(page, httpMethod);
		AddFunctionFormUtils.selectPostBodyMessage(page, postBodyMessage);
		AddFunctionFormUtils.enterHeaders(page, headers);
		AddFunctionFormUtils.enterFunctionName(page, functionName);
		AddFunctionFormUtils.enterFunctionDescription(page, functionDescription);
		AddFunctionFormUtils.enterFunctionParameters(page, functionParameters);
		AddFunctionFormUtils.enterFunctionRequiredParameters(page, functionRequiredParameters);

		boolean isButtonEnabled = AddFunctionFormUtils.validateConnectButtonEnabled(page);
		Assertions.assertFalse(isButtonEnabled, "'Connect' button is enabled");
	}
	private static List<Arguments> provideFormInputsForCreateFunction() {
	    return List.of(
				Arguments.of("REST", "TestFunction{Timestamp}", "https://api.api-ninjas.com/v1/weather", "GET", "json",
						"{\"X-Api-Key\": \"myKey\"}",
						List.of(Map.of("parameterName", "lat", "parameterType", "String", "parameterDescription",
								"The lat of the location"),
								Map.of("parameterName", "lon", "parameterType", "String", "parameterDescription",
										"lon of the location")),
						List.of("lat", "lon"), "WeatherFunction", "a function to call weather based on lat and long",
						"catalog_name", "Create function", "Successfully added function database to catalog",
						"Catalog Name,URL,Http Method,POST Message Body Type,Function Name,Function Description")	    		);
	}
	private void testCreateFunctionWithAllRequiredFields(String functionType, String catalogName, String url, String httpMethod, String postBodyMessage, String headers, List<Map<String, String>> functionParameters, List<String> functionRequiredParameters, String functionName, String functionDescription, String functionTitle, String createFunction, String toastMessage, String requiredFields, Page page) {		
		String timestamp = CommonUtils.getTimeStampName();
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenFunction(page); 
		AddFunctionPageUtils.clickOnAddFunctionButton(page);
		AddFunctionFormUtils.selectFunction(page, functionType);
		FunctionTestUtils.verifyAsteriskOnRequiredFields(page, requiredFields);
		AddFunctionFormUtils.enterCatalogName(page, catalogName, timestamp);
		AddFunctionFormUtils.enterUrl(page, url);
		AddFunctionFormUtils.selectHttpMethod(page, httpMethod);
		AddFunctionFormUtils.selectPostBodyMessage(page, postBodyMessage);
		AddFunctionFormUtils.enterHeaders(page, headers);
		AddFunctionFormUtils.enterFunctionParameters(page, functionParameters);
		AddFunctionFormUtils.enterFunctionRequiredParameters(page, functionRequiredParameters);
		AddFunctionFormUtils.enterFunctionName(page, functionName);
		AddFunctionFormUtils.enterFunctionDescription(page, functionDescription);
		AddFunctionFormUtils.checkCreateFunctionButton(page);
		AddFunctionFormUtils.clickOnConnectButton(page);
		createdFunctionIds.add(CatalogAccessPageUtility.getCatalogAndCopyId(page));
		FunctionTestUtils.verifyUserSeesSuccessToastMessage(page, toastMessage);
		// delete db
		CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION, catalogName.replace("{Timestamp}", " " + timestamp));
	}}
