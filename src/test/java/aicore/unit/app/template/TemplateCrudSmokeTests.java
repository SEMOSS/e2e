package aicore.unit.app.template;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.TestEnvironment;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.AppTemplatePageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class TemplateCrudSmokeTests extends AbstractPlaywrightTestBase {

        private static final String EDITED_SUFFIX = " - Edited";

        private String appName = "";
        private boolean appDeleted = false;

        @BeforeEach
        void setup(@PWPage Page page) {
                loginNativeAdmin(page);
        }

        @AfterEach
        void tearDown(@PWPage Page page) {
                if (!appName.isEmpty() && !appDeleted) {
                        CommonUtils.navigateAndDeleteApp(page, appName);
                }
                logout(page);
        }

        private void createAppFromTemplate(Page page, String templateName) {
                TestEnvironment.assumeTemplateAvailable(page, templateName);
                appName = TemplateCreationUtils.createAppFromTemplate(page, templateName);
                Assertions.assertEquals(appName, CreateAppPopupUtils.userFetchAppName(page),
                                "Created app name does not match the entered name");
        }

        private void reopenApp(Page page) {
                HomePageUtils.navigateToHomePage(page);
                MainMenuUtils.openMainMenu(page);
                MainMenuUtils.clickOnOpenAppLibrary(page);
                AppPageUtils.searchApp(page, appName, "");
                AppPageUtils.clickOnAppCard(page, appName, "");
        }

        private void deleteApp(Page page) {
                Assertions.assertTrue(CommonUtils.navigateAndDeleteApp(page, appName),
                                "App was not deleted");
                appDeleted = true;
        }

        private void editQuestionBlockTitleAndReopen(Page page, String title) {
                AppTemplatePageUtils.verifyPageWithTitle(title, page);
                AppTemplatePageUtils.clickOnQuestionBlock(page, "title");
                AppTemplatePageUtils.changeAppPageTitle(title, title + EDITED_SUFFIX, page);
                DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

                reopenApp(page);
                AppTemplatePageUtils.verifyPageWithTitle(title + EDITED_SUFFIX, page);
        }

        private void editHeadingTitleAndReopen(Page page, String title) {
                AppTemplatePageUtils.verifyAppPageTitle(title, page);
                AppTemplatePageUtils.clickOnAppPageTitle(title, page);
                BlockSettingsUtils.clickOnBlockSettingsOption(page);
                AppTemplatePageUtils.changeAppPageTitle(title, title + EDITED_SUFFIX, page);
                DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

                reopenApp(page);
                AppTemplatePageUtils.verifyAppPageTitle(title + EDITED_SUFFIX, page);
        }

        @Test
        @DisplayName("TC02_Verify create, edit and delete of Ask LLM App")
        void testAskLlmAppCrud(@PWPage Page page) {
                createAppFromTemplate(page, "Ask LLM");
                editQuestionBlockTitleAndReopen(page, "Ask LLM");
                deleteApp(page);
        }

        @Test
        @DisplayName("TC04_Verify create, edit and delete of Custom Frame to Visualization App")
        void testCustomFrameToVisualizationAppCrud(@PWPage Page page) {
                createAppFromTemplate(page, "Custom Frame to Visualization");
                editHeadingTitleAndReopen(page, "Create Pandas Frame Help Guide");
                deleteApp(page);
        }

        @Test
        @DisplayName("TC06_Verify create, edit and delete of Gmail App")
        void testGmailAppCrud(@PWPage Page page) {
                createAppFromTemplate(page, "Gmail");
                editHeadingTitleAndReopen(page, "Gmail");
                deleteApp(page);
        }
}
