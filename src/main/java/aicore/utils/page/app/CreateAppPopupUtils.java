package aicore.utils.page.app;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import aicore.pages.base.CommonSelectors;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.UploadCatalogUtils;
import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;
import aicore.utils.AICorePageUtils;

public class CreateAppPopupUtils {
	private static final Logger logger = LogManager.getLogger(CreateAppPopupUtils.class);

	/** Names of the apps this test thread created (test classes run in parallel) */
	private static final ThreadLocal<List<String>> CREATED_APP_NAMES = ThreadLocal.withInitial(ArrayList::new);

	public static List<String> createdAppNames() {
		return CREATED_APP_NAMES.get();
	}

	
    // App Type Cards - Get Started buttons
	private static final String DRAG_AND_DROP_GET_STARTED_XPATH = "//div[@data-slot='card' and .//div[@data-slot='card-title' and normalize-space(.)='Drag and drop blocks']]//button[normalize-space(.)='Get Started']";
	private static final String AGENT_BUILDER_GET_STARTED_XPATH = "//div[@data-slot='card' and .//div[@data-slot='card-title' and normalize-space(.)='Construct an agent']]//button[normalize-space(.)='Get Started']";
	private static final String CODE_APP_GET_STARTED_BUTTON_XPATH = "//div[@data-slot='card' and .//div[@data-slot='card-title' and normalize-space(.)='Develop in code']]//button[normalize-space(.)='Get Started']";

    // New App Modal fields
    public static final String NAME_TEXTBOX_DATATESTID = "newAppModal-textField-name";
    private static final String DESCRIPTION_TEXTBOX_DATATESTID = "newAppModal-description-txt";
    private static final String TAG_TEXTBOX_DATATESTID = "newAppModal-tag-txt";
    private static final String FILE_INPUT_DATATESTID = "newAppModal-file-txt";
    private static final String CREATE_BUTTON_DATATESTID = "newAppModal-create-btn";
    private static final String CANCEL_BUTTON_DATATESTID = "newAppModal-cancel-btn";
    
    // Share App dialog: its "Embed" tab holds the iframe code (was the IFrame button)
    private static final String SHARE_DIALOG_EMBED_TAB_NAME = "Embed";
    
    // App selection and navigation
    private static final String USER_FETCH_APP_NAME_XPATH = "//nav[@aria-label='breadcrumb']//a[contains(@href,'#/app/')]";
    private static final String BREADCRUMB_LINK_XPATH = "//nav[@aria-label='breadcrumb']//a[normalize-space()='{appName}']";
    private static final String UPLOAD_BUTTON_DATATESTID = "createAppSection-upload-btn";
    private static final String UPLOAD_DIALOG_SUBMIT_XPATH = "//div[@data-slot='dialog-footer']//button[normalize-space()='Upload']";
    private static final String TEST_DATA_DIR = "src/test/resources/data/";
    private static final String CREATE_NEW_APP_BTN_DATATESTID = AppPageUtils.CREATE_NEW_APP_DATA_TEST_ID;
    
    
    // ==================== ACTIONS - Get Started ====================
	
	@Step("Click on Get Started button for app type: {appType}")
	public static void clickOnGetStartedButton(Page page, String appType) {
	    logger.info("Attempting to click on 'Get Started' button for app type: {}", appType);
	    Waits.waitForPageLoad(page);
		if (appType.toLowerCase().contains("agent")) {
			page.locator(AGENT_BUILDER_GET_STARTED_XPATH).click();
		} else if (appType.toLowerCase().contains("drag and drop")) {
			page.locator(DRAG_AND_DROP_GET_STARTED_XPATH).click();
		} else {
			page.locator(CODE_APP_GET_STARTED_BUTTON_XPATH).click();
		}
        logger.info("Successfully clicked on 'Get Started' button for app type: {}", appType);
	}
	
  // ==================== ACTIONS - Modal Fields ====================
    
    @Step("Enter app name: {appName}")
    public static void enterAppName(Page page, String appName) {
        logger.info("Entering app name: {}", appName);
        Locator nameField = page.getByTestId(NAME_TEXTBOX_DATATESTID);
        Waits.waitForElementVisible(nameField);
        nameField.fill(appName);
        logger.info("App name entered: {}", appName);
    }
    
    @Step("Enter app description: {appDescription}")
    public static void enterAppDescription(Page page, String appDescription) {
        logger.info("Entering app description");
        Locator descriptionField = page.getByTestId(DESCRIPTION_TEXTBOX_DATATESTID);
        Waits.waitForElementVisible(descriptionField);
        descriptionField.fill(appDescription);
        logger.info("App description entered");
    }
    
    @Step("Enter tags: {tags}")
    public static void enterTags(Page page, String tags) {
        logger.info("Entering tags: {}", tags);
        if (tags == null || tags.isEmpty()) {
            logger.warn("No tags provided");
            return;
        }
        
        String[] tagsArray = tags.split(", ");
        for (String tag : tagsArray) {
            enterTag(page, tag.trim());
        }
        logger.info("All tags entered successfully");
    }
    
    @Step("Enter tag: {tag}")
    public static void enterTag(Page page, String tag) {
        logger.info("Entering tag: {}", tag);
        Locator tagField = page.getByTestId(TAG_TEXTBOX_DATATESTID);
        Waits.waitForElementVisible(tagField);
        tagField.fill(tag);
        page.keyboard().press("Enter");
        // Enter adds the tag and clears the field
        PlaywrightAssertions.assertThat(tagField).hasValue("");
        logger.info("Tag entered: {}", tag);
    }
    
    @Step("Upload image for app")
    public static void uploadImage(Page page, Path imagePath) {
        logger.info("Uploading image: {}", imagePath);
        Locator fileInput = page.getByTestId(FILE_INPUT_DATATESTID);
        Waits.waitForElementAttached(fileInput);
        fileInput.setInputFiles(imagePath);
        logger.info("Image uploaded: {}", imagePath);
    }
    
    // ==================== ACTIONS - Modal Buttons ====================
    
    @Step("Click on Create button")
    public static void clickOnCreateButton(Page page) {
        logger.info("Clicking on Create button");
        Locator createButton = page.getByTestId(CREATE_BUTTON_DATATESTID);
        Waits.waitForElementClickable(createButton);
        createButton.click();
        Waits.waitForElementHidden(createButton);
        logger.info("Create button clicked successfully");
    }
    
    @Step("Click on Cancel button")
    public static void clickOnCancelButton(Page page) {
        logger.info("Clicking on Cancel button");
        Locator cancelButton = page.getByTestId(CANCEL_BUTTON_DATATESTID);
        Waits.waitForElementClickable(cancelButton);
        cancelButton.click();
        logger.info("Cancel button clicked");
    }
    
    // ==================== ACTIONS - Share & IFrame ====================
    
    @Step("Click on Share App button")
    public static void clickOnShareAppButton(Page page) {
        logger.info("Clicking on Share App button");
        UploadCatalogUtils.clickOnShareAppLink(page);
        Waits.waitForElementVisible(page.locator(CommonSelectors.DIALOG_CONTENT_XPATH));
        logger.info("Share button clicked");
    }
    
    @Step("Click on IFrame button")
    public static void clickOnIframeButton(Page page) {
        logger.info("Clicking on IFrame button");
        Locator embedTab = page.locator(CommonSelectors.DIALOG_CONTENT_XPATH).getByRole(AriaRole.TAB,
                new Locator.GetByRoleOptions().setName(SHARE_DIALOG_EMBED_TAB_NAME).setExact(true));
        Waits.waitForElementClickable(embedTab);
        embedTab.click();
        logger.info("IFrame button clicked");
    }
    
    @Step("Click on Close button")
    public static void clickOnCloseButton(Page page) {
        logger.info("Clicking on Close button");
        // the share dialog has no close button of its own; Escape closes it
        Locator dialog = page.locator(CommonSelectors.DIALOG_CONTENT_XPATH);
        page.keyboard().press("Escape");
        Waits.waitForElementHidden(dialog);
        logger.info("Close button clicked");
    }
    
    @Step("Click on Upload button")
    public static void clickOnUploadButton(Page page) {
        logger.info("Clicking on Upload button");
        Locator uploadButton = page.getByTestId(UPLOAD_BUTTON_DATATESTID);
        Waits.waitForElementClickable(uploadButton);
        uploadButton.click();
        logger.info("Upload button clicked");
    }
    
    /**
     * In the "Upload app" dialog (opened by {@link #clickOnUploadButton}): selects the zip file and
     * clicks Upload. Folder type stays at its default, "App Zip".
     *
     * @param fileName path relative to src/test/resources/data/
     */
    @Step("Upload app zip {fileName}")
    public static void uploadAppZip(Page page, String fileName) {
        logger.info("Uploading app zip: {}", fileName);
        Locator dialog = page.locator(CommonSelectors.DIALOG_CONTENT_XPATH);
        Waits.waitForElementVisible(dialog);
        dialog.locator("input[type='file']").setInputFiles(Paths.get(TEST_DATA_DIR + fileName));
        Locator uploadButton = dialog.locator(UPLOAD_DIALOG_SUBMIT_XPATH);
        Waits.waitForElementClickable(uploadButton);
        uploadButton.click();
        Waits.waitForElementHidden(dialog);
        logger.info("App zip uploaded: {}", fileName);
    }

    // ==================== ACTIONS - App Selection & Navigation ====================
    
    /** Opens an app from the Settings -> App, Agent, & Skill Settings list (was a project dropdown) */
    @Step("Select app from settings list: {appName}")
    public static void selectApp(Page page, String appName, String timestamp) {
        logger.info("Selecting app: {} with timestamp: {}", appName, timestamp);
        String appNameWithTimestamp = appName + " " + timestamp;
        AppPageUtils.searchApp(page, appNameWithTimestamp, "");
        Locator appItem = AppPageUtils.getAppCard(page, appNameWithTimestamp);
        Waits.waitForElementVisible(appItem);
        appItem.click();
        logger.info("App selected: {}", appNameWithTimestamp);
    }
    
    @Step("Click on breadcrumb link: {appName}")
    public static void userClickOnBreadcrumbLink(Page page, String appName, String timestamp) {
        logger.info("Clicking on breadcrumb link for app: {}", appName);
        String fullAppName = (timestamp != null && !timestamp.isEmpty()) 
            ? appName + " " + timestamp 
            : appName;
            
        Locator breadcrumbLink = page.locator(BREADCRUMB_LINK_XPATH.replace("{appName}", fullAppName)).first();
        Waits.waitForElementClickable(breadcrumbLink);
        breadcrumbLink.click();
        logger.info("Breadcrumb link clicked: {}", fullAppName);
    }
    
    // ==================== ACTIONS - Bulk Operations ====================
    
    //**Move to TemplateCreationUtils class  **//
    @Step("Create multiple apps")
    public static void createMultipleApps(Page page, String appType, String appName, 
                                         String appDescription, String appTags) {
        logger.info("Creating multiple apps - Starting with: {}", appName);
        MainMenuUtils.openMainMenu(page);
        MainMenuUtils.clickOnOpenAppLibrary(page);
        Locator createNewAppBtn = page.getByTestId(CREATE_NEW_APP_BTN_DATATESTID);
        Waits.waitForElementClickable(createNewAppBtn);
        createNewAppBtn.click();
        clickOnGetStartedButton(page, appType);
        enterAppName(page, appName);
        enterAppDescription(page, appDescription);
        enterTags(page, appTags);
        clickOnCreateButton(page);
        CREATED_APP_NAMES.get().add(appName);
        logger.info("App created and added to list: {}", appName);
    }
    
    // ==================== HELPER METHODS ====================
    
    
    @Step("Fetch app name from page")
    public static String userFetchAppName(Page page) {
        logger.info("Fetching app name from page");
        Locator appNameLocator = page.locator(USER_FETCH_APP_NAME_XPATH);
        Waits.waitForElementVisible(appNameLocator);
        // the breadcrumb shows the app's display name (or its name) once the app is loaded
        PlaywrightAssertions.assertThat(appNameLocator).hasText(Pattern.compile("\\S"));
        
        String actualAppName = appNameLocator.textContent().trim();
        TestResourceTrackerHelper.getInstance().setAppName(actualAppName);
        
        logger.info("Fetched app name: {}", actualAppName);
        return actualAppName;
    }
    
    
    public static void deleteCreatedApps(Page page) {
        logger.info("Deleting all created apps: {}", CREATED_APP_NAMES.get());
        for (String appName : CREATED_APP_NAMES.get()) {
            if (appName != null && !appName.isBlank()) {
                CommonUtils.navigateAndDeleteApp(page, appName);
                logger.info("Deleted app: {}", appName);
            }
        }
        CREATED_APP_NAMES.get().clear();
        logger.info("All created apps deleted successfully");
    }

	    public static boolean isCreateButtonEnabled(Page page) {
        Locator createButton = page.getByTestId(CREATE_BUTTON_DATATESTID);
        AICorePageUtils.waitFor(createButton);
        return createButton.isEnabled();
    }
}
