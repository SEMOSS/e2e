package aicore.utils;

public class TestResources {

	/** DATABASES */
	public static final String TEST_DATABASE_ZIP = "Database/TestDatabase.zip";
	public static final String TEST_DATABASE_NAME = "TestDatabase";
	/** Columns of the TestDatabase DIABETES table as the notebook query builder lists them */
	public static final java.util.List<String> TEST_DATABASE_COLUMNS = java.util.List.of("Age", "BloodPressure", "BMI",
			"DiabetesPedigreeFunction", "DIABETES_UNIQUE_ROW_ID", "End_Date", "Glucose", "Insulin", "Milestone", "Outcome",
			"Pregnancies", "SkinThickness", "Start_Date", "Task_Group", "Task_Name", "Tooltip");
	public static final String DIABETES_DATABASE_ZIP = "Database/diabetes.zip";
	public static final String DIABETES_DATABASE_NAME = "diabetes";
	public static final String DIABETES_CSV = "Database/diabetes.csv";

	/** MODELS */
	
	public static final String MODEL_ZIP = "Model/ModelZIP.zip";
	public static final String LLAMA3_70B_INSTRUCT_ZIP = "Model/Llama3-70B-Instruct.zip";
	public static final String LLAMA3_70B_INSTRUCT_NAME = "Llama3-70B-Instruct";
	public static final String PERPLEXITY_ZIP = "Model/Perplexity.zip";
	public static final String PERPLEXITY_NAME = "Perplexity 1";
	
	// model types
	public static final String MODEL_OPEN_AI = "OpenAI";
	public static final String MDL_OPEN_AI_GPT_4_1 = "GPT-4.1";

	/** FUNCTIONS */
	public static final String WEATHER_FUNC_ZIP = "Function/weatherFunctionTest.zip";
	public static final String WEATHER_FUNC_NAME = "WeatherFunctionTest";
	
	// function types
	public static final String FUNC_AWS_IMG_TXT_EXTRACTION = "AWS Image Text Extraction";
	public static final String FUNC_AWS_POLLY = "AWS Polly";
	public static final String FUNC_AWS_TRANSCRIBE = "AWS Transcribe";
	public static final String FUNC_AWS_COMPREHEND = "AWS Comprehend";
	public static final String FUNC_AWS_DOC_INTEL = "Azure Document Intelligence";
	public static final String FUNC_AWS_SPEECH_TO_TXT = "Azure Speech To Text";
	public static final String FUNC_REST = "REST";
	public static final String FUNC_LOCAL_PYTHON = "Local Python Function";
	public static final String FUNC_GOOGLE_SPEECH_TO_TXT = "Google Speech To Text";
	public static final String FUNC_GOOGLE_OCR = "Google OCR";

	// function catalog names (addNewFunction test cases)
	public static final String FUNC_AWS_COMPREHEND_CATALOG = "AWS-Comprehend";
	public static final String FUNC_AWS_IMG_TXT_EXTRACTION_CATALOG = "AWS-Image-Text-Extraction";
	public static final String FUNC_AWS_POLLY_CATALOG = "AWS-Polly";
	public static final String FUNC_AWS_TRANSCRIBE_CATALOG = "AWS-Transcribe";
	public static final String FUNC_AWS_DOC_INTEL_CATALOG = "Azure-Document-Intelligence";
	public static final String FUNC_AWS_SPEECH_TO_TXT_CATALOG = "Azure-Speech-To-Text";
	public static final String FUNC_GOOGLE_OCR_CATALOG = "Google-OCR";
	public static final String FUNC_GOOGLE_SPEECH_TO_TXT_CATALOG = "Google-Speech-To-Text";
	public static final String FUNC_LOCAL_PYTHON_CATALOG = "Local-Python-Function";
	public static final String FUNC_REST_CATALOG = "REST-Function";

	// function form fields (addNewFunction test cases, excludes "Catalog Name")
	public static final String FUNC_AWS_COMPREHEND_FORM_FIELDS = "Access Key=Test123, Secret Key=Test@123, Region=Asia";
	public static final String FUNC_AWS_IMG_TXT_EXTRACTION_FORM_FIELDS = "Access Key=a123456789, Secret Key=test22, Region=us-east-1, S3 Bucket Engine Id=a123456789";
	public static final String FUNC_AWS_POLLY_FORM_FIELDS = "Access Key=Test123, Secret Key=Test@123, Region=Asia";
	public static final String FUNC_AWS_TRANSCRIBE_FORM_FIELDS = "Access Key=a123456789, Secret Key=test22, Region=us-east-1, S3 Bucket Engine Id=a123456789";
	public static final String FUNC_AWS_DOC_INTEL_FORM_FIELDS = "URL=https://test.cognitiveservices.azure.com, API Key=Test123";
	public static final String FUNC_AWS_SPEECH_TO_TXT_FORM_FIELDS = "Speech Key=Test123, Speech region=Asia";
	public static final String FUNC_GOOGLE_OCR_FORM_FIELDS = "Project Id=test-project-123, Processor Id=abc123, Region=us-east-1, Google Bucket Engine Id=a123456789";
	public static final String FUNC_GOOGLE_SPEECH_TO_TXT_FORM_FIELDS = "Google Bucket Engine Id=a123456789";
	public static final String FUNC_LOCAL_PYTHON_FORM_FIELDS = "Python File Name=test_function.py, Function Name (metadata)=TestFunction, Function Description (metadata)=Test Description";
	public static final String FUNC_REST_FORM_FIELDS = "URL=https://example.com/api, Http Method=POST, POST Message Body Type=json, Function Name (metadata)=TestFunction, Function Description (metadata)=Test Description";

	/** STORAGES */
	public static final String LOCAL_MINIO_ZIP = "Storage/Localminio.zip";
	public static final String LOCAL_MINIO_NAME = "localminio";

	/** VECTORS */
	public static final String TEST_VECTOR_ZIP = "VectorDatabase/TestVector.zip";
	public static final String TEST_VECTOR_NAME = "TestVector";

	/** GUARDRAILS */
	public static final String GLINER_ZIP = "Guardrail/Gliner.zip";
	public static final String GLINER_NAME = "Gliner";

	/** PLAYGROUND FILES */
	public static final String EMPLOYEE_XLSX = "Playground/Employee.xlsx";
	public static final String IMAGE_PNG = "Playground/Image.png";
	public static final String DUMMY_PDF = "Playground/dummy.pdf";
	public static final String CUCUMBERREPORT_HTML = "Playground/cucumberreport.html";
	public static final String MCP_ZIP = "Playground/mcp.zip";
	public static final String DOCUMENT_DOCS = "Playground/Document.docs";
	public static final String TEST_TXT = "Playground/Test.txt";
	public static final String HELLO_TXT = "Playground/Hello.txt";

	/** APP FILES */
	public static final String APP_FILE = "App/CreateDiabetesRecordapp.zip";
}
