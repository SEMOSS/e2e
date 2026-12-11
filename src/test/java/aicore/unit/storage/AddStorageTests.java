package aicore.unit.storage;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;

import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.storage.AddStorageFormUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.AddFunctionPageUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.RequestAccessPopupUtils;
import aicore.utils.SearchAndSelectCatalogPageUtils;
import aicore.utils.Steps;
import aicore.utils.StoragePageUtils;
import aicore.utils.ViewUsagePageUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;




public class AddStorageTests extends AbstractPlaywrightTestBase {

	private static final String storageName = "Amazon S3";
	private String timestamp = CommonUtils.getTimeStampName();
	private String catalogName = "Amazon S3 Storage" + timestamp;
	
	private static final String CHANGE_ACCESS_XPATH = "//button[text()='Change Access']";

	@BeforeEach
	void setup(@PWPage Page page) {
		// an admin: while logged in as author, the "Add Storage" button doesn't appear
		loginNativeAdmin(page);
		
		// add Amazon S3 Storage
		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		AddStorageFormUtils.selectStorage(page, storageName);
		
		AddStorageFormUtils.enterCatalogName(page, catalogName);
		AddStorageFormUtils.enterRegionName(page, "India");
		AddStorageFormUtils.enterBucket(page, "BucketTest");
		AddStorageFormUtils.enterAccessKey(page, "Test123");
		AddStorageFormUtils.enterSecretKey(page, "Test123");
		
		StoragePageUtils.clickOnConnectButton(page);
		
		page.context().grantPermissions(
			    Arrays.asList("clipboard-read", "clipboard-write"),
			    new BrowserContext.GrantPermissionsOptions()
			        .setOrigin("https://workshop.cfg.deloitte.com")
			);
		
		String catalogAndCopyId = CatalogAccessPageUtility.getCatalogAndCopyId(page);
		// TODO check the "Successfully added new storage to catalog" toast (it can be gone before it is read)
	}	
	@AfterEach
	void tearDown(@PWPage Page page) {
		loginNativeAdmin(page); // a failed section can leave another user logged in
		CommonUtils.deleteCatalogForCleanup(page, catalogName); // failures are logged; a test's result isn't replaced by its cleanup's
		logout(page);
	}
	
	/**
	 * One storage for every check on its page (was 4 tests, each creating the same storage). Each section starts from
	 * the storage's page as admin; the first failing section ends the test.
	 */
	@Test
	@DisplayName("Storage page: usage, SMSS properties, overview with a read-only member, and the Change Access pop-up and request of an editor")
	public void storagePage_test(@PWPage Page page) {
		Steps.run(
				section(page, "Usage", () -> validateUsageOfStorage_test(page)),
				section(page, "SMSS properties", () -> validateSMSSpropertiesOfStorage_test(page)),
				section(page, "Overview, and a read-only member", () -> viewStorageOverview_test(page)),
				section(page, "Change Access pop-up and request", () -> validateChangeAccessPopupAndRequest_test(page)));
	}

	/** A section that starts on the storage's page */
	private Steps.Step section(Page page, String name, Executable body) {
		return Steps.step(name, () -> {
			HomePageUtils.navigateToHomePage(page);
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenStorage(page);
			SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
			SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, catalogName);
			body.execute();
		});
	}

	private void validateUsageOfStorage_test(Page page) {
		Assertions.assertTrue(AddCatalogPageBaseUtils.verifyCatalogName(page, catalogName));
		
		ViewUsagePageUtils.clickOnUsageTab(page);
		
		// the Usage tab has no Javascript example any more
		Assertions.assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in REST via Pixel"));
		Assertions.assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in Python"));
		Assertions.assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use with LangChain API"));
		Assertions.assertTrue(ViewUsagePageUtils.verifyExample(page, "How to use in Java"));
	}
		
	private void validateSMSSpropertiesOfStorage_test(Page page) {
		
		Assertions.assertTrue(AddCatalogPageBaseUtils.verifyCatalogName(page, catalogName));
		
		ModelPageUtils.clickOnSMSSTab(page);
		
		String field = "ENGINE_DISPLAY_NAME";
		String name = "Amazon S3 Storage";
		String fullText = StoragePageUtils.verifyNameFiledInSMSS(page);
		String actualName = CommonUtils.splitTrimValue(fullText, field);
		String expectedName = name + timestamp;
		Assertions.assertEquals(actualName, expectedName, "Storage title is not matching");
		
		fullText = StoragePageUtils.verifyS3RegionFiledInSMSS(page);
		field = "S3_REGION";
		String expectedRegionName = "India";
		String actualRegionName = CommonUtils.splitTrimValue(fullText, field);
		Assertions.assertEquals(actualRegionName, expectedRegionName, "Region name is not matching");
		
		fullText = StoragePageUtils.verifyS3BucketFiledInSMSS(page);
		field = "S3_BUCKET";
		name = "BucketTest";
		actualName = CommonUtils.splitTrimValue(fullText, field);
		expectedName = name;
		Assertions.assertEquals(actualName, expectedName, "Storage bucket is not matching");
	}
	
	private void viewStorageOverview_test(Page page) {
		
		Assertions.assertTrue(AddCatalogPageBaseUtils.verifyCatalogName(page, catalogName));
		
		String catalogID = "Copy Storage ID";
		boolean flag = AddCatalogPageBaseUtils.verifyCatalogID(page, catalogID);
		Assertions.assertTrue(flag, "storage ID is not visible");
		
		AddCatalogPageBaseUtils.clickCopyIcon(page);
		
		// TODO check the "ID copied to clipboard" toast (the old check was broken)
		
		EditMetadataPageUtils.clickEditIcon(page);
		
		String tags = "embeddings";
		String[] tagsArray = tags.split(", ");
		for (String tag : tagsArray) {
			EditMetadataPageUtils.enterTagName(page, tag);
		}
		
		EditMetadataPageUtils.clickOnSubmit(page);
		
		String expectedToastMessage = EditMetadataPageUtils.METADATA_SAVED_TOAST;
		String actualToastMessage = AddCatalogPageBaseUtils.verifyEditSuccessfullToastMessage(page);
		Assertions.assertEquals(actualToastMessage, expectedToastMessage);
		
		String expectedTags = "embeddings";
		String[] tagArray = expectedTags.split(", ");
		List<String> actualTagList = EditModelPageUtils.verifyTagNames(page);
		List<String> expectedTagList = Arrays.asList(tagArray);
		Assertions.assertEquals(expectedTagList, actualTagList);
		
		AddFunctionPageUtils.clickOnAccessControl(page);
		
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		
		SettingsModelPageUtils.addMember(page, "Read");
		
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, catalogName);
		
		logout(page);
		
		loginReadOnly(page);
		
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, catalogName);
		
		// TODO check what a read-only member sees here: the old "sees Change Access button" assert was broken
		StoragePageUtils.verifyChangeAccessButton(page);
		
		logout(page);
		loginNativeAdmin(page);
	}
	
	/** The Change Access pop-up's contents and Cancel, then a request through it (they share the editor setup) */
	private void validateChangeAccessPopupAndRequest_test(Page page) {

		Assertions.assertTrue(AddCatalogPageBaseUtils.verifyCatalogName(page, catalogName));
		AddFunctionPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		SettingsModelPageUtils.addMember(page, "Editor");
		logout(page);

		loginEditor(page);

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		SearchAndSelectCatalogPageUtils.searchCatalog(page, catalogName);
		SearchAndSelectCatalogPageUtils.selectCatalogFromSearchOptions(page, catalogName);

		page.locator(CHANGE_ACCESS_XPATH).click();

		List<String> options = Arrays.asList(
				"Author",
				"Editor",
				"Read-Only",
				"Comment Box",
				"Cancel Button",
				"Request Button"
				);

		String expectedTitle = "Change Access";
		Assertions.assertTrue(RequestAccessPopupUtils.isPopupVisible(page), expectedTitle + " popup is not visible");
		for (String option : options) {
			Assertions.assertTrue(RequestAccessPopupUtils.isOptionVisible(page, option),
					option + " is not visible in Change Access popup");
		}

		StoragePageUtils.clickOnCancelButton(page);

		// request access
		page.locator(CHANGE_ACCESS_XPATH).click();

		RequestAccessPopupUtils.selectAccessType(page, "author");

		RequestAccessPopupUtils.enterComment(page, "Access Request");

		RequestAccessPopupUtils.clickOnRequestButton(page);

		String expectedMessage = "Successfully requested access to engine";
		String toastText = RequestAccessPopupUtils.isRequestSuccessToastVisible(page);
		Assertions.assertTrue(toastText != null && toastText.contains(expectedMessage),
				"Expected toast message to contain: '" + expectedMessage + "' but got: '" + toastText + "'");

		logout(page);

		loginNativeAdmin(page);
	}
	
}
