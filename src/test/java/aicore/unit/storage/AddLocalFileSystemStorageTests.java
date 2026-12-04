package aicore.unit.storage;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.storage.AddStorageFormUtils;
import aicore.utils.AddCatalogPageBaseUtils;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.StoragePageUtils;

import com.microsoft.playwright.Page;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import aicore.utils.TestResourceTrackerHelper;

public class AddLocalFileSystemStorageTests extends AbstractPlaywrightTestBase {

	private static final String storageName = "Local File System";
	private String timestamp = CommonUtils.getTimeStampName();
	private String catalogName = "Local File System Storage" + timestamp;
	private static final String pathPrefix = "local_storage";
	private static final String toastMessageAdd = "Successfully added new storage to catalog";
	
	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
	}	
	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	@Test
	public void addLocalFileSystemStorage_test(@PWPage Page page) throws Exception {

		HomePageUtils.navigateToHomePage(page);
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenStorage(page);
		StoragePageUtils.clickOnAddStorageButton(page);
		AddStorageFormUtils.selectStorage(page, storageName);
		
		AddStorageFormUtils.enterCatalogName(page, catalogName);
		
		StoragePageUtils.enterLocalPathPrefix(page, pathPrefix);
		StoragePageUtils.clickOnConnectButton(page);

		String actualMessage = StoragePageUtils.verifyStorageCreatedToastMessage(page, toastMessageAdd);

		String expectedMessage = toastMessageAdd;
		Assertions.assertEquals(actualMessage, expectedMessage, "Storage creation is failed");
		
		CatalogAccessPageUtility.getCatalogAndCopyId(page);
		
		AddCatalogPageBaseUtils.verifyCatalogName(page, catalogName);

		assertTrue(CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_STORAGE, catalogName));
		
	}

}
