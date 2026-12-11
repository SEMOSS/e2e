package aicore.unit.storage;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.storage.AddStorageFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.StoragePageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.annotations.PWPage;

/**
 * The add storage page: its options, the form of every storage type, the Amazon S3 form's validation and creation,
 * and creating a Local File System storage
 */
public class AddAllStorageTypesTests extends AbstractPlaywrightTestBase {

	private final String timestamp = CommonUtils.getTimeStampName();

	/** Storages this test created, deleted in teardown in case the test stopped before deleting them */
	private final List<String> createdStorageIds = new ArrayList<>();

	private static final String GROUP_NAME = "GROUP";
	private static final String STORAGE_OPTIONS_NAME = "STORAGE_OPTIONS";
	private static final String catalog = "storage";
	private static final String storageOptions = "Amazon S3, CEPH, Dreamhost, Dropbox, Google Cloud, Google Drive, Local File System, Microsoft Azure Blob Storage, Microsoft OneDrive, MinIO, Network File System, SFTP";

	// table format (sections, fields and mandatory fields follow the current storage forms: CEPH now
	// also requires a Region, Google Cloud dropped Region and only requires a Bucket, Azure takes a
	// connection string / SAS URL / managed identity with only the Catalog Name mandatory):
    //    "| STORAGE                      | STORAGE_TYPE | S1_NAME | S1_FIELDS    | S2_NAME     | S2_FIELDS                      | S3_NAME  | S3_FIELDS                           | MANDATORY_FIELDS                                                                 | FORM_FIELDS                                                                                                                                   |"
	List<String> data = List.of(
	      "| Amazon S3                    | S3           | General | Catalog Name | Credentials | Access Key, Secret Key         | Settings | Region, Bucket                      | Catalog Name, Region, Bucket                                                     | Catalog Name=Amazon-S3, Access Key=Test123, Secret Key=Test@123, Region=Asia, Bucket=s3                                                       |",
	      "| CEPH                         | CEPH         | General | Catalog Name | Credentials | Access Key, Secret Key         | Settings | Endpoint, Region, Root Bucket Path  | Catalog Name, Access Key, Secret Key, Endpoint, Region                           | Catalog Name=CEPH, Access Key=Test123, Secret Key=Test@123, Endpoint=https://www.google.com, Region=Asia, Root Bucket Path=/data              |",
	      // Dropbox removed: the UI shows it as "Coming Soon" (disabled), so its form cannot be opened
	      "| Google Cloud                 | GCS          | General | Catalog Name | Credentials | Service Account File           | Settings | Project ID, Bucket                  | Catalog Name, Bucket                                                             | Catalog Name=Google-Cloud, Bucket=GCS, Service Account File=/data                                                                             |",
	      "| Local File System            | LOCAL        | General | Catalog Name |             |                                | Settings | Local Path Prefix                   | Catalog Name, Local Path Prefix                                                  | Catalog Name=Local-File-System, Local Path Prefix=/data                                                                                       |",
	      "| Microsoft Azure Blob Storage | Azure        | General | Catalog Name | Credentials | Connection String, SAS URL, Account Name |  |                           | Catalog Name                                                                     | Catalog Name=Microsoft-Azure-Blob, Account Name=Azure storage, Connection String=ABC                                                          |",
	      "| MinIO                        | MINIO        | General | Catalog Name | Credentials | Access Key, Secret Key         | Settings | Region, Endpoint, Root Bucket Path  | Catalog Name, Region, Endpoint, Access Key, Secret Key                           | Catalog Name=Minio, Region=Asia, Endpoint=https://www.google.com, Root Bucket Path=/data/test-bucket, Access Key=Test123, Secret Key=Test@123 |",
	      "| Network File System          | NFS          | General | Catalog Name | Credentials | Username, Password             | Settings | Network Domain, Network Path Prefix | Catalog Name, Network Domain, Username, Password                                 | Catalog Name=Network-File-System, Network Domain=test.local, Network Path Prefix=data, Username=user1, Password=pass@123                      |",
	      "| SFTP                         | SFTP         | General | Catalog Name | Credentials | Username, Password             | Settings | Host, Port                          | Catalog Name, Host, Port, Username                                               | Catalog Name=SFTP, Host=localhost, Port=8888, Username=user1, Password=pass@123                                                               |"
	 );
	
	List<String> format = List.of("STORAGE", "STORAGE_TYPE", "S1_NAME", "S1_FIELDS", "S2_NAME", "S2_FIELDS", "S3_NAME", "S3_FIELDS", "MANDATORY_FIELDS", "FORM_FIELDS");
	 
	record Storage(String storageName, String storageType, String s1Name, String s1Fields, String s2Name, String s2Fields, String s3Name, String s3Fields, String mandatoryFields, String formFields) {}
	
	public Storage parseRow(String row) {
		String[] rawParts = row.split("\\|");
		for(int i = 0; i < rawParts.length; i++) { // get rid of whitespace for the values
			rawParts[i] = rawParts[i].trim();
		}
		// discard rawParts[0] due to leading '|' character in the row
		Storage store = new Storage(rawParts[1], rawParts[2], rawParts[3], rawParts[4], rawParts[5], rawParts[6], rawParts[7], rawParts[8], rawParts[9], rawParts[10]);
		return store;
	}

	// Amazon S3 form validation (was ViewAndValidateStorageCreationFormTests)
	private static final String S3_STORAGE_NAME = "Amazon S3";
	private static final String fieldNames = "Catalog Name, Region, Bucket, Access key, Secret key";
	private static final String requiredFields = "Catalog Name, Region, Bucket";
			

	private List<List<String>> raw = Arrays.asList(
				Arrays.asList("FIELD_NAME", "FIELD_VALUE"),
				Arrays.asList("Catalog Name", "Amazon S3 Storage"),
				Arrays.asList("Region", "India"),
				Arrays.asList("Bucket", "BucketTest"),
				Arrays.asList("Access key", "Test123"),
				Arrays.asList("Secret key", "Test123")
			);
	
	private List<List<String>> complete = Arrays.asList(
			Arrays.asList("FIELD_NAME", "FIELD_VALUE"),
			Arrays.asList("Catalog Name", "Amazon S3 Storage"),
			Arrays.asList("Region", "India"),
			Arrays.asList("Bucket", "BucketTest")
		);
	
	private List<List<String>> missingCatalogNameValue = Arrays.asList(
			Arrays.asList("FIELD_NAME", "FIELD_VALUE"),
			Arrays.asList("Catalog Name", ""),
			Arrays.asList("Region", "India"),
			Arrays.asList("Bucket", "BucketTest")
		);
	
	private List<List<String>> missingRegionValue = Arrays.asList(
			Arrays.asList("FIELD_NAME", "FIELD_VALUE"),
			Arrays.asList("Catalog Name", "Amazon S3 Storage"),
			Arrays.asList("Region", ""),
			Arrays.asList("Bucket", "BucketTest")
		);
	
	private List<List<String>> missingBucketValue = Arrays.asList(
			Arrays.asList("FIELD_NAME", "FIELD_VALUE"),
			Arrays.asList("Catalog Name", "Amazon S3 Storage"),
			Arrays.asList("Region", "India"),
			Arrays.asList("Bucket", "")
		);
	
	// Local File System storage (was AddLocalFileSystemStorageTests)
	private static final String LOCAL_STORAGE_NAME = "Local File System";
	private final String localCatalogName = "Local File System Storage" + timestamp;
	private static final String pathPrefix = "local_storage";
	private static final String toastMessageAdd = "Successfully added new storage to catalog";
	
	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		for (String id : createdStorageIds) {
			CommonUtils.deleteCatalogForCleanup(page, id); // failures are logged
		}
		createdStorageIds.clear();
		logout(page);
	}

	/**
	 * One login for the add storage page. Replaced ViewAddStorageOptionsTests, ViewAndValidateStorageCreationFormTests
	 * and AddLocalFileSystemStorageTests, which each logged in to open the same page. The first failing section or storage
	 * type ends the test.
	 */
	@Test
	@DisplayName("Add storage page options, the form of every storage type, Amazon S3 form validation and creation, and create a Local File System storage")
	public void addAllStorageTypes_test(@PWPage Page page) {
		Steps.run(
				Steps.step("Options on add storage page", () -> viewAndAddStorageOptions(page)),
				Steps.step("Form of each storage type", () -> Steps.forEachCase(
						data.stream().map(this::parseRow).toList(), Storage::storageName,
						store -> verifyStorageForm(page, store))),
				Steps.step("Amazon S3 creation form validation and creation",
						() -> viewAndValidateStorageCreationForm(page)),
				Steps.step("Add Local File System storage", () -> addLocalFileSystemStorage(page)));
	}

	/** Was ViewAddStorageOptionsTests */
	private void viewAndAddStorageOptions(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		
		boolean isSearchBarVisible = AddCatalogPageBaseUtils.isSearchBarPresent(page);
		Assertions.assertTrue(isSearchBarVisible, "Search bar not visible");
				
		List<Map<String, String>> rows = List.of(
			    Map.of(GROUP_NAME, catalog, STORAGE_OPTIONS_NAME, storageOptions)
			);
		
		validateOptionsWithIcon(catalog, GROUP_NAME, STORAGE_OPTIONS_NAME, rows, page);
	}

	private void verifyStorageForm(Page page, Storage store) {
		HomePageUtils.navigateToHomePage(page);
		
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		
		String storageName = store.storageName();
		String storageType = store.storageType();
		AddStorageFormUtils.selectStorage(page, storageName);
		
		// User can see '<STORAGE_TYPE>' storage creation form with following sections with fields:

		String sectionName = store.s1Name();
		String fieldsValue = store.s1Fields();
		checker(page, sectionName, fieldsValue, storageName, storageType);
		
		sectionName = store.s2Name();
		fieldsValue = store.s2Fields();
		checker(page, sectionName, fieldsValue, storageName, storageType);
		
		sectionName = store.s3Name();
		fieldsValue = store.s3Fields();
		checker(page, sectionName, fieldsValue, storageName, storageType);
					
		// User can see '<STORAGE_TYPE>' storage creation form with following mandatory fields
		String[] mandatoryFields = store.mandatoryFields().split(", ");
		for (String field : mandatoryFields) {
			boolean isFieldMandatory = AddStorageFormUtils.isFieldMandatory(page, storageType, field);
			Assertions.assertTrue(isFieldMandatory, field + " is not mandatory field");
		}
		
		// User fills the '<STORAGE_TYPE>' storage creation form with:
		String[] formFields = store.formFields().split(", ");
		for (String field : formFields) {
			if (!field.contains("=")) {
				continue;
			}
			String[] keyValue = field.split("=", 2);
			String fieldName = keyValue[0].trim();
			String fieldValue = keyValue[1].trim();
			AddStorageFormUtils.fillCatalogCreationForm(page, storageType, fieldName, fieldValue, timestamp);
		}
		
		// User can see 'Connect' button becomes enabled to create storage
		boolean isButtonEnabled = StoragePageUtils.validateConnectButtonEnabled(page);
		Assertions.assertTrue(isButtonEnabled, "'Connect' button is not enabled");
		
		// test doesn't actually create the storage since it doesn't click the connect button,
		// so we don't have to delete the storages in the teardown cleanup method
	}

	private void checker(Page page, String sectionName, String fieldsValue, String storageName, String storageType) {
		if (sectionName != null && !(sectionName.trim().isEmpty()) && fieldsValue != null
				&& !(fieldsValue.trim().isEmpty())) {
			String[] fields = fieldsValue.split(", ");
			for (String field : fields) {
				boolean isFieldVisible = AddStorageFormUtils.fieldUnderSection(page, storageType, sectionName, field);
				Assertions.assertTrue(isFieldVisible, field + " is not visible under " + sectionName + " section in " + storageName + " storage, " + storageType + " type.");
			}
		}
	}
	

	/** Was ViewAndValidateStorageCreationFormTests */
	private void viewAndValidateStorageCreationForm(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		
		AddStorageFormUtils.selectStorage(page, S3_STORAGE_NAME);
		
		String[] fields = fieldNames.split(", ");
		for (String field : fields) {
			boolean isFieldVisible = AddStorageFormUtils.verifyFieldIsVisible(page, field);
			Assertions.assertTrue(isFieldVisible, "Field is not visible on form: " + field);
		}
		
		String requiredFieldLabels = "Catalog Name,Region,Bucket";
//	    Examples: 
		StoragePageUtils.verifyAsteriskMarkOnFields(page, requiredFieldLabels);
		
		List<Map<String, String>> rows = convertToMaps(missingCatalogNameValue);
		for (Map<String, String> row : rows) {
			String fieldName = row.get("FIELD_NAME");
			String fieldValue = row.get("FIELD_VALUE");
			fieldValue = fieldValue != null ? fieldValue.trim() : "";
			AddStorageFormUtils.enterValuesInField(page, fieldName, fieldValue, timestamp);
		}
		boolean isButtonDisabled = StoragePageUtils.verifyConnectButtonDisabled(page);
		Assertions.assertTrue(isButtonDisabled, "Create Storage button is not disabled");
		
		rows = convertToMaps(missingRegionValue);
		for (Map<String, String> row : rows) {
			String fieldName = row.get("FIELD_NAME");
			String fieldValue = row.get("FIELD_VALUE");
			fieldValue = fieldValue != null ? fieldValue.trim() : "";
			AddStorageFormUtils.enterValuesInField(page, fieldName, fieldValue, timestamp);
		}
		isButtonDisabled = StoragePageUtils.verifyConnectButtonDisabled(page);
		Assertions.assertTrue(isButtonDisabled, "Create Storage button is not disabled");
		
		rows = convertToMaps(missingBucketValue);
		for (Map<String, String> row : rows) {
			String fieldName = row.get("FIELD_NAME");
			String fieldValue = row.get("FIELD_VALUE");
			fieldValue = fieldValue != null ? fieldValue.trim() : "";
			AddStorageFormUtils.enterValuesInField(page, fieldName, fieldValue, timestamp);
		}
		isButtonDisabled = StoragePageUtils.verifyConnectButtonDisabled(page);
		Assertions.assertTrue(isButtonDisabled, "Create Storage button is not disabled");
		
		rows = convertToMaps(complete);
		for (Map<String, String> row : rows) {
			String fieldName = row.get("FIELD_NAME");
			String fieldValue = row.get("FIELD_VALUE");
			fieldValue = fieldValue != null ? fieldValue.trim() : "";
			AddStorageFormUtils.enterValuesInField(page, fieldName, fieldValue, timestamp);
		}
		boolean isButtonEnabled = StoragePageUtils.validateConnectButtonEnabled(page);
		Assertions.assertTrue(isButtonEnabled, "'Connect' button is not enabled");
		
		
		
		rows = convertToMaps(raw);
		for (Map<String, String> row : rows) {
			String fieldName = row.get("FIELD_NAME");
			String fieldValue = row.get("FIELD_VALUE");
			fieldValue = fieldValue != null ? fieldValue.trim() : "";
			AddStorageFormUtils.enterValuesInField(page, fieldName, fieldValue, timestamp);
		}
		StoragePageUtils.clickOnConnectButton(page);
		
		String expectedMessage = "Successfully added new storage to catalog";
		String actualMessage = StoragePageUtils.verifyStorageCreatedToastMessage(page, expectedMessage);
		Assertions.assertEquals(actualMessage, expectedMessage, "Storage creation is failed");
		createdStorageIds.add(CatalogAccessPageUtility.getCatalogAndCopyId(page));
		
		String catalogName = "Amazon S3 Storage" + timestamp;
		AddCatalogPageBaseUtils.verifyCatalogName(page, catalogName);
		
		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_STORAGE, catalogName));
	}

	private static void validateOptionsWithIcon(final String catalog, final String groupName, final String supportedOptions,
			List<Map<String, String>> rows, Page page) {
		for (Map<String, String> row : rows) {
			// storage has a single group, so the add page shows its options without a group tab
			String expectedOptions = row.get(supportedOptions);
			// Verify section is visible
			String[] expectedOptionsArray = expectedOptions.split(", ");
			for (String optionName : expectedOptionsArray) {
				// Verify option is visible
				boolean isOptionVisible =  AddCatalogPageBaseUtils.verifyOptionIsVisible(page, catalog, optionName);
				Assertions.assertTrue(isOptionVisible, optionName + " option not visible");
				// Verify icon is visible
				Locator icon = AddCatalogPageBaseUtils.getIconByLabel(page, catalog, optionName);
				icon.waitFor();
				boolean isIconVisible = AddCatalogPageBaseUtils.isIconVisible(page, catalog, optionName);
				Assertions.assertTrue(isIconVisible, optionName + " icon is not visible");
				// verify icon is not broken
				String iconUrl = icon.getAttribute("src");
				// for 'Local File System' storage & 'FAISS' vector options getting broken image
				if (isIconVisible && !optionName.matches(".*(Local File System|FAISS).*")) {
					boolean isIconValid = CommonUtils.isIconValid(iconUrl);
					Assertions.assertTrue(isIconValid, optionName + " icon src is broken: " + iconUrl);
				}
			}
		}
	}

	private List<Map<String, String>> convertToMaps(List<List<String>> ls) {
		List<Map<String, String>> maps = new ArrayList<Map<String, String>>();
		String fieldName = ls.get(0).get(0);
		String fieldValue = ls.get(0).get(1);
		for(int i = 1; i < ls.size(); i++) {
			maps.add(Map.of(fieldName, ls.get(i).get(0), fieldValue, ls.get(i).get(1)));
		}
		return maps;
	}


	/** Was AddLocalFileSystemStorageTests */
	private void addLocalFileSystemStorage(Page page) {
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		AddStorageFormUtils.selectStorage(page, LOCAL_STORAGE_NAME);
		
		AddStorageFormUtils.enterCatalogName(page, localCatalogName);
		
		StoragePageUtils.enterLocalPathPrefix(page, pathPrefix);
		StoragePageUtils.clickOnConnectButton(page);

		String actualMessage = StoragePageUtils.verifyStorageCreatedToastMessage(page, toastMessageAdd);

		String expectedMessage = toastMessageAdd;
		Assertions.assertEquals(actualMessage, expectedMessage, "Storage creation is failed");
		
		createdStorageIds.add(CatalogAccessPageUtility.getCatalogAndCopyId(page));
		
		AddCatalogPageBaseUtils.verifyCatalogName(page, localCatalogName);

		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_STORAGE, localCatalogName));
	}
}
