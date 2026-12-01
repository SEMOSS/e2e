package aicore.pages.storage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import aicore.pages.base.CatalogImportFormUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.StoragePageUtils;

public class AddStorageFormUtils {
	
	private static final String CATALOG_NAME_DATA_TESTID = "storage-form-input-CATALOG_NAME";
	private static final String REGION_TEXTBOX_DATA_TESTID = "storage-form-input-S3_REGION";
	private static final String BUCKET_TEXTBOX_DATA_TESTID = "storage-form-input-S3_BUCKET";
	private static final String ACCESS_KEY_TEXTBOX_DATA_TESTID = "storage-form-input-S3_ACCESS_KEY";
	private static final String SECRET_KEY_TEXTBOX_DATA_TESTID = "storage-form-input-S3_SECRET_KEY";
	

	public static void selectStorage(Page page, String storageName) {
		Locator locator = page.getByText(storageName).first();
		locator.click();
		page.waitForLoadState();
	}
	
	public static void enterCatalogName(Page page, String catalogName) {
		page.getByTestId(CATALOG_NAME_DATA_TESTID).fill(catalogName);
	}

	public static void enterRegionName(Page page, String regionName) {
		page.getByTestId(REGION_TEXTBOX_DATA_TESTID).fill(regionName);
	}

	public static void enterBucket(Page page, String bucket) {
		page.getByTestId(BUCKET_TEXTBOX_DATA_TESTID).fill(bucket);
	}

	public static void enterAccessKey(Page page, String accessKey) {
		page.getByTestId(ACCESS_KEY_TEXTBOX_DATA_TESTID).fill(accessKey);
	}

	public static void enterSecretKey(Page page, String secreteKey) {
		page.getByTestId(SECRET_KEY_TEXTBOX_DATA_TESTID).fill(secreteKey);
	}
	
	public static boolean verifyFieldIsVisible(Page page, String fieldName) {
		Locator fieldLocator = null;
		switch (fieldName) {
		case "Catalog Name":
			fieldLocator = page.getByTestId(CATALOG_NAME_DATA_TESTID);
			break;
		case "Region":
			fieldLocator = page.getByTestId(REGION_TEXTBOX_DATA_TESTID);
			break;
		case "Bucket":
			fieldLocator = page.getByTestId(BUCKET_TEXTBOX_DATA_TESTID);
			break;
		case "Access key":
			fieldLocator = page.getByTestId(ACCESS_KEY_TEXTBOX_DATA_TESTID);
			break;
		case "Secret key":
			fieldLocator = page.getByTestId(SECRET_KEY_TEXTBOX_DATA_TESTID);
			break;
		default:
			System.out.println("Invalid Field name" + fieldName);
			return false;
		}
		fieldLocator.scrollIntoViewIfNeeded();
		PlaywrightAssertions.assertThat(fieldLocator).isVisible();
		return true;
	}

	public static void enterValuesInField(Page page, String fieldName, String fieldValue, String timestamp) {
		Locator fieldLocator = null;
		switch (fieldName) {
		case "Catalog Name":
			fieldLocator = page.getByTestId(CATALOG_NAME_DATA_TESTID);
			if (fieldValue != null && !fieldValue.trim().isEmpty()) {
				fieldValue = fieldValue + "" + timestamp;
			}
			break;
		case "Region":
			fieldLocator = page.getByTestId(REGION_TEXTBOX_DATA_TESTID);
			break;
		case "Bucket":
			fieldLocator = page.getByTestId(BUCKET_TEXTBOX_DATA_TESTID);
			break;
		case "Access key":
			fieldLocator = page.getByTestId(ACCESS_KEY_TEXTBOX_DATA_TESTID);
			break;
		case "Secret key":
			fieldLocator = page.getByTestId(SECRET_KEY_TEXTBOX_DATA_TESTID);
			break;
		default:
			System.out.println("Invalid Field name" + fieldName);
		}
		fieldLocator.fill(fieldValue);
	}
	
	/**
	 * @param storageType kept for the callers' table format; fields are located by their label
	 */
	public static boolean fieldUnderSection(Page page, String storageType, String section, String field) {
		return CatalogImportFormUtils.isFieldUnderSection(page, section, field);
	}

	public static void fillCatalogCreationForm(Page page, String storageType, String field, String fieldValue,
			String timestamp) {
		if (field.contains("Catalog Name")) {
			fieldValue = fieldValue + timestamp;
		}
		CatalogImportFormUtils.fillField(page, field, fieldValue);
	}

	public static boolean isFieldMandatory(Page page, String storageType, String field) {
		return CatalogImportFormUtils.isFieldMandatory(page, field);
	}

	public static void createStorage(Page page, String storageType, String catalogName, String region, String bucket) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		selectStorage(page, storageType);
		enterCatalogName(page, catalogName);
		enterRegionName(page, region);
		enterBucket(page, bucket);
		StoragePageUtils.clickOnConnectButton(page);
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
}
}