package aicore.utils.page.model;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.base.CommonSelectors;
import aicore.pages.home.MainMenuUtils;
import aicore.pages.model.AddModelFormUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.page.app.AppPageUtils;

public class ModelPageUtils {

	private static final Logger logger = LogManager.getLogger(ModelPageUtils.class);

	private static final String MODEL_TOAST_MESSAGE_TESTID = CommonSelectors.TOAST_MESSAGE_XPATH;

	private static final String SUBMIT_BUTTON_DATA_TESTID = "importForm-submit-btn";
	private static final String SMSS_TAB_XPATH = "engineLayout-SMSS-tab";
	private static final String OVERVIEW_TAB_DATATESTID = "engineLayout-Overview-tab";
	/** A model Overview stat ("Context window", "Max output"): label span, then its value span */
	private static final String OVERVIEW_STAT_VALUE_XPATH = "//span[normalize-space()='{label}']/following-sibling::span[1]";

	/** Ids of the models this test thread created (test classes run in parallel); deleted by deleteCreatedModels */
	private static final ThreadLocal<List<String>> CREATED_MODEL_IDS = ThreadLocal.withInitial(ArrayList::new);

	public static List<String> createdModelIds() {
		return CREATED_MODEL_IDS.get();
	}
	private static final String SEARCH_CATALOG_DATA_TESTID = "search-bar";
	static final String STORAGE_SETTING_XPATH = "//button[text()='Settings']";
	private static final String CLICK_ON_CREATED_MODEL_XPATH = AppPageUtils.CATALOG_ITEM_XPATH;
	private static final String CREATED_MODEL_SEARCH_TEXT = "Model 2";
	private static final String COPY_MODEL_ID_BUTTON_TEST_ID = "engineHeader-copy-Model-id-btn";

	public static void clickAddModelButton(Page page) {
		CatalogPageUtils.clickAddCatalogButton(page, "Model");
	}

	public static void clickCopyModelId(Page page) {
		Locator copyId = page.getByTestId(COPY_MODEL_ID_BUTTON_TEST_ID);
		AICorePageUtils.waitFor(copyId);
		copyId.click();
	}

	/**
	 * Value of a stat on the model's Overview tab, digits only (e.g. "5,000" -> "5000"); the model's
	 * context window and max output tokens show there (they are model metadata, not SMSS properties)
	 */
	public static String getOverviewStatValue(Page page, String label) {
		Locator overviewTab = page.getByTestId(OVERVIEW_TAB_DATATESTID);
		AICorePageUtils.waitFor(overviewTab);
		overviewTab.click();
		Locator value = page.locator(OVERVIEW_STAT_VALUE_XPATH.replace("{label}", label)).first();
		AICorePageUtils.waitFor(value);
		return value.innerText().replace(",", "").trim();
	}

	public static void clickOnSMSSTab(Page page) {
		page.getByTestId(SMSS_TAB_XPATH).click();
		// the tab has loaded once the SMSS editor (the panel holding the Unlock Editor button) shows the properties
		AICorePageUtils.waitFor(page.locator("div:has([data-test-id='updateSMSS-updateSNSS-btn']) .monaco-editor .view-line").first());
	}

	public static void createModel(Page page, String modelType, String modelName, String catalogName,
			String openAIKey) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenModel(page);
		clickAddModelButton(page);
		AddModelFormUtils.selectModelType(page, modelType);
		AddModelFormUtils.selectModel(page, modelName);
		AddModelFormUtils.enterCatalogName(page, catalogName);
		AddModelFormUtils.enterOpenAIKey(page, openAIKey);
		AddModelFormUtils.clickOnCreateModelButton(page);
		clickCopyModelId(page);
		String modelId = CommonUtils.readCopiedTextFromClipboard(page);
		createdModelIds().add(modelId);
	}

	public static String modelCreationToastMessage(Page page, String toastMessage) {
		Locator alert = page.locator(MODEL_TOAST_MESSAGE_TESTID.replace("{toastMessage}", toastMessage)).first();
		return AICorePageUtils.verifySuccessToastMessage(page, alert);
	}

	public static void closeModelCreationToastMessage(Page page) {
		AICorePageUtils.closeToastMessage(page);
	}

	public static String verifyModelTitle(Page page, String modelTitle) {
		Locator actualmodelTitle = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(modelTitle));
		actualmodelTitle.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return actualmodelTitle.textContent().trim();
	}

	public static String getExpectedCatalogTitle(String expTitle) {
		return expTitle;
	}

	public static void userClickOnCreatedModel(Page page) {
		page.getByTestId(SEARCH_CATALOG_DATA_TESTID).fill(CREATED_MODEL_SEARCH_TEXT);
		// the list filters as you type
		Locator createdModel = page.locator(CLICK_ON_CREATED_MODEL_XPATH)
				.filter(new Locator.FilterOptions().setHasText(CREATED_MODEL_SEARCH_TEXT)).first();
		AICorePageUtils.waitFor(createdModel);
		createdModel.click();

	}

	// created multiple model deleted
	public static void deleteCreatedModels(Page page) {
		for (String modelId : createdModelIds()) {
			// deleting moved from Access Control to the Settings tab's Dangerous section
			if (!CommonUtils.navigateAndDeleteCatalog(page, TestResourceTrackerHelper.CATALOG_TYPE_MODEL, modelId)) {
				logger.warn("Model ID not found or already deleted: " + modelId);
			}
		}
		createdModelIds().clear();
	}

	public static boolean isSubmitButtonEnabled(Page page) {
		return page.getByTestId(SUBMIT_BUTTON_DATA_TESTID).isEnabled();
	}

}
