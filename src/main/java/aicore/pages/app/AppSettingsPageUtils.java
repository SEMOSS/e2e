package aicore.pages.app;

import java.nio.file.Paths;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import aicore.pages.base.CommonSelectors;
import aicore.utils.AICorePageUtils;
import aicore.utils.page.app.AppWorkbenchUtils;
import aicore.utils.waitLayer.Waits;
import io.qameta.allure.Step;

/**
 * The Settings tab of an app's settings panel in the app editor: a left menu of sections
 * (Description, Image, Import and Export, Portal, Python and Reactors, Tags, Dangerous), each
 * shown as cards.
 */
public class AppSettingsPageUtils {

	private static final Logger logger = LogManager.getLogger(AppSettingsPageUtils.class);

	/** Section button of the settings menu; replace {section} with the section path */
	private static final String SECTION_BUTTON_TEST_ID = "project-settings-panel--{section}-btn";
	/** Title of a settings card; replace {title} */
	private static final String CARD_TITLE_XPATH = "//div[@data-slot='card-title' and normalize-space()='{title}']";
	private static final String PUBLISH_PORTAL_BUTTON_TEST_ID = "appPortal-publish-btn";
	private static final String COMPILE_AND_DEPLOY_REACTORS_BUTTON_TEST_ID = "appReactors-deploy-btn";
	private static final String UPDATE_APP_BUTTON_TEST_ID = "appImportExport-update-btn";
	private static final String UPDATE_APP_FILE_INPUT_XPATH = CARD_TITLE_XPATH.replace("{title}", "Update App")
			+ "/ancestor::div[@data-slot='card']//input[@type='file']";
	private static final String TEST_DATA_DIR = "src/test/resources/data/";

	// section paths
	public static final String PORTAL_SECTION = "portal";
	public static final String REACTORS_SECTION = "python";
	public static final String IMPORT_EXPORT_SECTION = "import-export";
	public static final String DANGEROUS_SECTION = "dangerous";

	private static final String DELETE_APP_BUTTON_TEST_ID = "deleteResourceCard-delete-btn";
	private static final String DELETE_APP_CONFIRM_BUTTON_TEST_ID = "deleteResourceCard-confirm-btn";
	private static final String DELETE_SUCCESS_TOAST_TEXT = "Successfully deleted";

	public static void clickOnAccessControlButton(Page page) {
		AICorePageUtils.clickOnTabButton(page, "Access Control");
	}

	/** Opens the Settings tab of the app settings panel at a section, e.g. {@link #PORTAL_SECTION}. */
	@Step("Open app settings section {section}")
	public static void openSection(Page page, String section) {
		Locator sectionButton = page.getByTestId(SECTION_BUTTON_TEST_ID.replace("{section}", section));
		if (!sectionButton.isVisible()) {
			AppWorkbenchUtils.openProjectSettingsTab(page, "Settings");
		}
		Waits.waitForElementClickable(sectionButton);
		sectionButton.click();
	}

	public static boolean isCardVisible(Page page, String cardTitle) {
		Locator title = page.locator(CARD_TITLE_XPATH.replace("{title}", cardTitle)).first();
		Waits.waitForElementVisible(title);
		return title.isVisible();
	}

	/** Portal card: publishes the app's portal; fails when the button does not become enabled. */
	@Step("Publish the portal")
	public static boolean clickOnPublishPortalButton(Page page) {
		Locator publish = page.getByTestId(PUBLISH_PORTAL_BUTTON_TEST_ID);
		Waits.waitForElementVisible(publish);
		PlaywrightAssertions.assertThat(publish).isEnabled();
		publish.click();
		return true;
	}

	/** Reactors card: compiles the app's reactors and deploys them to every server. */
	@Step("Compile and deploy the reactors")
	public static void clickOnCompileAndDeployReactors(Page page) {
		Locator deploy = page.getByTestId(COMPILE_AND_DEPLOY_REACTORS_BUTTON_TEST_ID);
		Waits.waitForElementClickable(deploy);
		deploy.click();
	}

	/**
	 * Update App card: selects the file to replace the app's files with.
	 *
	 * @param fileName path relative to src/test/resources/data/
	 */
	@Step("Select file {fileName} to update the app")
	public static void selectFileToUpdateApp(Page page, String fileName) {
		page.locator(UPDATE_APP_FILE_INPUT_XPATH).first().setInputFiles(Paths.get(TEST_DATA_DIR + fileName));
		logger.info("Selected {} to update the app", fileName);
	}

	/** Update App card: whether the Update button is enabled (a file has been selected). */
	public static boolean isUpdateAppButtonEnabled(Page page) {
		Locator update = page.getByTestId(UPDATE_APP_BUTTON_TEST_ID);
		Waits.waitForElementVisible(update);
		PlaywrightAssertions.assertThat(update).isEnabled();
		return true;
	}

	/** Dangerous section: deletes the app (Delete App, then confirm). */
	@Step("Delete the app from its settings")
	public static void deleteApp(Page page) {
		Locator delete = page.getByTestId(DELETE_APP_BUTTON_TEST_ID);
		Waits.waitForElementClickable(delete);
		delete.click();
		Locator confirm = page.getByTestId(DELETE_APP_CONFIRM_BUTTON_TEST_ID);
		Waits.waitForElementClickable(confirm);
		confirm.click();
	}

	/** Whether the "Successfully deleted ..." toast is shown after deleting the app. */
	public static boolean isAppDeleteSuccessful(Page page) {
		Locator toast = page.locator(CommonSelectors.SUCCESS_TOAST_XPATH)
				.filter(new Locator.FilterOptions().setHasText(DELETE_SUCCESS_TOAST_TEXT)).first();
		Waits.waitForElementVisible(toast);
		return toast.isVisible();
	}

	/** Copy button of an MCP tab usage section's code sample; replace {section} */
	private static final String MCP_SECTION_COPY_BUTTON_XPATH = "//h4[@data-testid='mcp-usage-title-{section}']"
			+ "/ancestor::div[contains(@class,'rounded-2xl')][1]//button[starts-with(@aria-label,'Copy ')]";
	private static final String COPIED_LABEL = "Copied";

	/** MCP tab: copies the code sample of a usage section, e.g. "Python (requests)". */
	@Step("Copy the MCP code sample of {section}")
	public static void clickOnMcpCopyButton(Page page, String section) {
		Locator copy = page.locator(MCP_SECTION_COPY_BUTTON_XPATH.replace("{section}", section)).first();
		copy.scrollIntoViewIfNeeded();
		Waits.waitForElementClickable(copy);
		copy.click();
	}

	/** MCP tab: whether the section's copy button confirms the copy ("Copied"). */
	public static boolean isMcpCodeCopied(Page page, String section) {
		Locator copy = page.locator(MCP_SECTION_COPY_BUTTON_XPATH.replace("{section}", section)).first();
		Locator copied = copy.getByText(COPIED_LABEL, new Locator.GetByTextOptions().setExact(true));
		Waits.waitForElementVisible(copied);
		return copied.isVisible();
	}

	/**
	 * Whether the current user can delete the app: the Settings tab offers the Dangerous section
	 * (owners only) with an enabled Delete button.
	 */
	public static boolean canSeeDeleteApp(Page page) {
		AppWorkbenchUtils.openProjectSettingsTab(page, "Settings");
		// anchor: the Description section is shown to everyone who can open Settings, and its nav button is
		// rendered in the same pass as Dangerous (owners only). Once it is there Dangerous is shown or never will be
		Waits.waitForElementVisible(page.getByTestId(SECTION_BUTTON_TEST_ID.replace("{section}", "description")));
		Locator dangerous = page.getByTestId(SECTION_BUTTON_TEST_ID.replace("{section}", DANGEROUS_SECTION));
		if (!dangerous.isVisible()) {
			return false;
		}
		dangerous.click();
		Locator delete = page.getByTestId(DELETE_APP_BUTTON_TEST_ID);
		Waits.waitForElementVisible(delete);
		return delete.isEnabled();
	}
}
