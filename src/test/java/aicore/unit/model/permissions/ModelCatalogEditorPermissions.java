package aicore.unit.model.permissions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.microsoft.playwright.Page;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.pages.model.EditModelPageUtils;
import aicore.pages.model.SettingsModelPageUtils;
import aicore.pages.model.settings.ModelAccessSettingsUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CatalogAccessPageUtility;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.model.ModelPageUtils;

public class ModelCatalogEditorPermissions extends AbstractPlaywrightTestBase{
	
	private String modelCatalogName;


	@BeforeEach
	void setup(@PWPage Page page) {
		
		loginAuthor(page);	
		openModelPage(page);
	    ModelPageUtils.clickAddModelButton(page);
	    AddModelFormUtils.selectModelType(page, "OpenAI");
	    AddModelFormUtils.selectModel(page, "GPT-4.1");	
		modelCatalogName = "Catalog" + CommonUtils.getTimeStampName();
		AddModelFormUtils.enterCatalogName(page, modelCatalogName);
		AddModelFormUtils.enterOpenAIKey(page, "Test@1234");
		AddModelFormUtils.clickOnCreateModelButton(page);
		ModelPageUtils.verifyModelTitle(page, modelCatalogName + "");
		ModelPageUtils.clickCopyModelId(page);
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		addMember(page, "Editor");
	    logout(page);
	    loginEditor(page);
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
		verifyModelTitle(page, modelCatalogName);
		CatalogAccessPageUtility.canViewOverview(page);  

	}
	
	@AfterEach
	void tearDown(@PWPage Page page) {
	    CommonUtils.deleteCatalogForCleanup(page, modelCatalogName);
	    logout(page);
	}
	
	

    private void addMember(Page page, String role) {
        SettingsModelPageUtils.addMember(page, role);
    }

	
	private void verifyModelTitle(Page page, String modelTitle) {
	    String actualModelTitle = ModelPageUtils.verifyModelTitle(page, modelTitle);
	    String expectedModelTitle = ModelPageUtils.getExpectedCatalogTitle(modelTitle);

	    Assertions.assertEquals(
	            expectedModelTitle,
	            actualModelTitle,
	            "Model title does not match");
	}
    

	
	private void openModelPage(Page page) {

	    HomePageUtils.navigateToHomePage(page);
	    MainMenuUtils.openMainMenu(page);
	    MainMenuUtils.clickOnOpenModel(page);
	}
	

	@Test
    public void ModelCatalogEditorViewUsage_test(@PWPage Page page){
		
		CatalogAccessPageUtility.canViewUsage(page);
		logout(page);
		loginAuthor(page);	
		
	}

	@Test
    public void ModelCatalogEditorSmsDeltails_test(@PWPage Page page){
		
		CatalogAccessPageUtility.canViewSMSSDetails(page);
	    logout(page);
		loginAuthor(page);	
		
	}
		
	
	@Test
    public void ModelCatalogEditorAccessControl_test(@PWPage Page page){
		
		CatalogAccessPageUtility.canViewAccessControl(page);
	    logout(page);
		loginAuthor(page);	
		
	}
	

	@Test
    public void ModelCatalogEditorMemberSetting_test(@PWPage Page page){
		
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.isAddMemberButtonVisible(page);
	    logout(page);
		loginAuthor(page);	
	}
	

	@Test
    public void ModelCatalogEditorAddRead_test(@PWPage Page page){
		
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		addMember(page, "Read");
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
	    logout(page);
		loginAuthor(page);
	}
	

	@Test
    public void ModelCatalogEditorDeleteReadMember_test(@PWPage Page page){
		
		SettingsModelPageUtils.clickOnAccessControl(page);
		SettingsModelPageUtils.clickOnAddMembersButton(page);
		addMember(page, "Read");
		CatalogAccessPageUtility.searchUserBasedOnRole(page, "Read");
		SettingsModelPageUtils.deleteAddedMember(page, "Read");
	    logout(page);
		loginAuthor(page);
	}
	

	@Test
    public void ModelCatalogEditorDeleteModelAsAuthor_test(@PWPage Page page){
		openModelPage(page);
		logout(page);
		loginAuthor(page);
		openModelPage(page);
		EditModelPageUtils.searchModelCatalog(page, modelCatalogName);
		EditModelPageUtils.selectModelFromSearchOptions(page, modelCatalogName);
		SettingsModelPageUtils.clickOnAccessControl(page);
		ModelAccessSettingsUtils.clickOnDeleteButton(page);
	}
		
		
}
