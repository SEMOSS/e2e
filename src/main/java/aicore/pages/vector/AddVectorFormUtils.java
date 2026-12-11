package aicore.pages.vector;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;

public class AddVectorFormUtils {
	private static final String CATALOG_NAME_TEXTBOX_ID = "//input[@data-testid='vector-form-input-CATALOG_NAME']";
	private static final String VECTOR_TAGS_FIELD_DATA_TESTID = "vector-form-input-TAGS";

	// credentials
	private static final String HOST_NAME_ID = "//*[@data-testid='vector-form-input-HOSTNAME']//input";

	// setting options
	// engine picker: a combobox (id = field key) opening a searchable list of engines
	private static final String EMBEDDER_DROPDOWN_CSS = "button#EMBEDDER_ENGINE_ID[role='combobox']";
	private static final String ENGINE_PICKER_SEARCH_PLACEHOLDER = "Search";
	private static final String CHUNKING_STRATEGY_DROPDOWN_DATATESTID = "vector-form-input-CHUNKING_STRATEGY";
	private static final String CONTENT_LENGTH_ID = "//input[@data-testid='vector-form-input-CONTENT_LENGTH']";
	private static final String CONTENT_OVERLAP_ID = "//input[@data-testid='vector-form-input-CONTENT_OVERLAP']";

	private static final String CREATE_VECTOR_BUTTON_XPATH = "//button[@type='submit']";

	public static void selectConnections(Page page, String connectionName) {
		Locator locator = page.locator("p", new Page.LocatorOptions().setHasText(connectionName));
		locator.click();
	}

	public static void enterVectorCatalogName(Page page, String vCatalogName) {
		page.fill(CATALOG_NAME_TEXTBOX_ID, vCatalogName);
	}

	public static void enterVectorTag(Page page, String vTag) {
		Locator tagInput = page.getByTestId(VECTOR_TAGS_FIELD_DATA_TESTID);
		tagInput.fill(vTag);
		tagInput.press("Enter");
	}

	///////////////////////// Credentials
	public static void enterHostName(Page page) {
		String hostName = ConfigUtils.getValue(AICoreTestConstants.PINECONE_HOST_NAME);
		page.locator(HOST_NAME_ID).isVisible();
		page.locator(HOST_NAME_ID).fill(hostName);
	}



	/////////////////////////// Settings
	public static void selectModelfromEmbedderDropdown(Page page, String modelName) {
		page.locator(EMBEDDER_DROPDOWN_CSS).click();
		page.getByPlaceholder(ENGINE_PICKER_SEARCH_PLACEHOLDER, new Page.GetByPlaceholderOptions().setExact(true))
				.last().fill(modelName);
		// options show the engine name and id
		page.getByRole(AriaRole.OPTION).filter(new Locator.FilterOptions().setHasText(modelName)).first().click();
	}

	public static void selectStrategyfromChunkingStrategyDropdown(Page page, String strategyName) {
		page.getByTestId(CHUNKING_STRATEGY_DROPDOWN_DATATESTID).click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(strategyName)).click();
	}

	public static void enterContentLength(Page page, String contentLengthValue) {
		Locator contentLength = page.locator(CONTENT_LENGTH_ID);
		if (contentLength.isVisible()) {
			contentLength.fill("");
			contentLength.fill(contentLengthValue);
		}
	}

	public static void enterContentOverlap(Page page, String contentOverlap) {
		page.fill(CONTENT_OVERLAP_ID, contentOverlap);
	}

	public static void clickOnCreateVectorButton(Page page) {
		page.locator(CREATE_VECTOR_BUTTON_XPATH).scrollIntoViewIfNeeded();
		page.locator(CREATE_VECTOR_BUTTON_XPATH).click();
	}
}
