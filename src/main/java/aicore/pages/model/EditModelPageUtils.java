package aicore.pages.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.utils.PageScoped;
import aicore.pages.base.CommonSelectors;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;

public class EditModelPageUtils {

//	private static final String SEARCHED_MODEL_XPATH = "//p[text()='{modelName}']";
	private static final String SEARCHED_MODEL_XPATH = "//p[@title='{modelName}']";
	private static final String EDIT_BUTTON_XPATH = "//button[contains(@class, 'MuiButtonBase-root MuiButton-root MuiButton-contained MuiButton-containedPrimary MuiButton-sizeMedium MuiButton-containedSizeMedium ')]";
	private static final String TAG_TEXTBOX = "Tag";
	private static final String SUBMIT_BUTTON_XPATH = "//span[text()='Submit']";
	private static final String EDIT_SUCCESS_TOAST_MESSAGE = EditMetadataPageUtils.METADATA_SAVED_TOAST;

	// Overview tab: a model shows its description and a "Details" markdown write-up; other engines
	// show the details markdown beside a panel of label/value fields
	private static final String OVERVIEW_TAB_DATATESTID = "engineLayout-Overview-tab";
	private static final String OVERVIEW_DESCRIPTION_XPATH = CommonSelectors.OVERVIEW_DESCRIPTION_XPATH
			+ " | //div[contains(@class,'space-y-6')]/div/p[contains(@class,'text-lg')]";
	private static final String OVERVIEW_DETAILS_MARKDOWN_XPATH = "//div[@data-slot='field'][not(./*[@data-slot='field-label'])]//*[@data-slot='markdown']"
			+ " | //h3[text()='Details']/following-sibling::*[@data-slot='markdown']";
	private static final String MODEL_CARD_XPATH = "//p[contains(text(),'{modelName}')]";
	private static final String MODEL_CARD_EXACT_XPATH = "//p[normalize-space(text())='{modelName}']";
	/** Catalog index card (list row or grid card); the name is the card's p[@title] */
	private static final String CATALOG_CARD_XPATH = "//a[starts-with(@data-testid,'catalogGridItem-')]";

	/** Global/private toggle on a catalog card, labelled with the current status */
	private static final String ENGINE_ACCESS_STATUS_ICON_XPATH = CATALOG_CARD_XPATH
			+ "//button[@aria-label='Private' or @aria-label='Global']";
	private static final String CATALOG_ID_ON_CARD_XPATH = CATALOG_CARD_XPATH + "//span[text()='{modelId}']";
	private static final String CATALOG_ID_XPATH = "//span[contains(@data-testid,'engineHeader')]";
	private static final String TAGS_DISPLAYED_ON_CARD_XPATH = CATALOG_CARD_XPATH + "//span[@data-slot='badge'][@title]";
	/** Created date in a catalog card's hover details */
	private static final String CARD_CREATED_DATE_XPATH = "//span[text()='Created:']/following-sibling::span";
	private static final String CARD_ACTIONS_MENU_BUTTON_XPATH = CATALOG_CARD_XPATH + "//button[starts-with(@aria-label,'Actions for ')]";
	private static final String CARD_BOOKMARK_BUTTON_XPATH = CATALOG_CARD_XPATH + "//button[starts-with(@aria-label,'Bookmark ') or starts-with(@aria-label,'Unbookmark ')]";
	/** Card actions menu item for deleting; was the "Delete Engine" icon button */
	private static final String CARD_DELETE_MENU_ITEM = "Delete";
	private static final String OLD_CARD_DELETE_OPTION = "Delete Engine";
	private static final String ACCESS_STATUS_TOOLTIP_XPATH = "//div[@data-slot='tooltip-content']";
	/** Catalog id read by getCatalogID, per test page */
	private static final PageScoped<String> CATALOG_ID = new PageScoped<>();
	private static final String DELETE_CONFIRMATION_MESSAGE_XPATH = "//div[@role='dialog']//*[@data-slot='dialog-description']";
	private static final String DELETE_CONFIRMATION_POPUP_ENAGINE_NAME_XAPTH = "//div[@role='dialog']//span[text()='Name:']/following-sibling::span[1]";
	private static final String DELETE_CONFIRMATION_POPUP_ENAGINE_ID_XAPTH = "//div[@role='dialog']//span[text()='ID:']/following-sibling::span[1]";
	private static final String VIEW_INPUT_PARAMETERS_XPATH = "//code[text()='{parameters}']";
	private static final String VIEW_INPUT_PARAMETER_XPATH = "//h4[text()='{toolName}']/ancestor::div/following::summary[contains(text(),'View input parameters')]";
	private static final String GENRATE_MCP_CONFIRAMTION_BUTTON_XPATH = "//button[text()='Yes']";
	private static final String VIEW_AVAILABLE_TOOL_XPATH = "//div//h4[text()='Available Tools']/following::div//h4[text()='{toolName}']";
	private static final String REQUEST_ACCESS_BUTTON = "//button[text()='Request Access']";

	public static void searchModelCatalog(Page page, String modelName) {
		Locator searchInput = page.getByTestId("search-bar");
		AICorePageUtils.waitFor(searchInput);
		searchInput.click();
		// waits for the list request with this search (the box is debounced)
		CatalogPageUtils.fillCatalogSearch(page, searchInput, modelName);
	}

	public static void selectModelFromSearchOptions(Page page, String modelName) {
		Locator modelCard = page.locator(MODEL_CARD_XPATH.replace("{modelName}", modelName)).first();
		AICorePageUtils.waitFor(modelCard);
		// prefer the card named exactly so: tests running in parallel create names that contain each other
		// (e.g. "Model19173512" and "GPT Model19173512" in the same second)
		Locator exactCard = page.locator(MODEL_CARD_EXACT_XPATH.replace("{modelName}", modelName));
		(exactCard.count() > 0 ? exactCard.first() : modelCard).click();
	}

	public static void addedModelCard(Page page, String modelName) {
		page.locator(MODEL_CARD_XPATH.replace("{modelName}", modelName)).isVisible();
		page.locator(MODEL_CARD_XPATH.replace("{modelName}", modelName)).click();
	}

	public static boolean verifyModelIsDisplayedOnCatalogPage(Page page, String modelName) {
		Locator modelCard = page.locator(MODEL_CARD_XPATH.replace("{modelName}", modelName));
		try {
			AICorePageUtils.waitFor(modelCard);
		} catch (RuntimeException e) {
			System.out.println("FAIL: Model card not found for '" + modelName + "' | current URL: " + page.url()
					+ " | matching elements count: " + modelCard.count());
			throw e;
		}
		PlaywrightAssertions.assertThat(modelCard.first()).isVisible();
		return true;
	}
	
	public static boolean checkIfModelIsDisplayedOnCatalogPage(Page page, String modelName) {
		// the card can only show once the list has loaded (it then shows items or "No results found")
		CatalogPageUtils.waitForCatalogListShown(page);
		Locator modelCard = page.locator(SEARCHED_MODEL_XPATH.replace("{modelName}", modelName));
		return modelCard.isVisible();
	}

	public static void clickOnEditButton(Page page) {
		page.click(EDIT_BUTTON_XPATH);
	}

	public static void enterTagName(Page page, String tagName) {
		page.getByLabel(TAG_TEXTBOX).click();
		page.getByLabel(TAG_TEXTBOX).fill(tagName);
		page.getByLabel(TAG_TEXTBOX).press("Enter");
	}

	public static void clickOnSubmit(Page page) {
		page.click(SUBMIT_BUTTON_XPATH);
	}

	public static String verifyEditSuccessfullToastMessage(Page page) {
		Locator toastMessage = page.getByRole(AriaRole.ALERT)
				.filter(new Locator.FilterOptions().setHasText(EDIT_SUCCESS_TOAST_MESSAGE));
		return toastMessage.textContent().trim();
	}

	public static void waitForEditSuccessToastMessageToDisappear(Page page) {
		page.locator(EDIT_SUCCESS_TOAST_MESSAGE)
				.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
	}

	/** Description shown on the Overview tab */
	public static String verifyDescriptionText(Page page) {
		openOverview(page);
		Locator description = page.locator(OVERVIEW_DESCRIPTION_XPATH).first();
		AICorePageUtils.waitFor(description);
		return description.innerText().trim();
	}

	/** Saved tags (shown on the Settings tab -> Tags section) */
	public static List<String> verifyTagNames(Page page) {
		return EditMetadataPageUtils.getSavedTags(page);
	}

	/** Details (About markdown) shown on the Overview tab */
	public static String verifyDetailsTextUnderOverview(Page page) {
		openOverview(page);
		Locator details = page.locator(OVERVIEW_DETAILS_MARKDOWN_XPATH).first();
		AICorePageUtils.waitFor(details);
		return details.innerText().trim();
	}

	// the Overview no longer lists tags, domains or data classification/restrictions; they are
	// read back from the Settings tab -> Tags section
	public static List<String> verifyTagNamesUnderOverview(Page page) {
		return EditMetadataPageUtils.getSavedTags(page);
	}

	public static List<String> verifyDomainValuesUnderOverview(Page page) {
		return EditMetadataPageUtils.getSavedDomains(page);
	}

	public static List<String> verifyDataClassificationOptionsUnderOverview(Page page) {
		return EditMetadataPageUtils.getSavedDataClassifications(page);
	}

	public static List<String> verifyDataRestrictionOptionsUnderOverview(Page page) {
		return EditMetadataPageUtils.getSavedDataRestrictions(page);
	}

	private static void openOverview(Page page) {
		Locator overviewTab = page.getByTestId(OVERVIEW_TAB_DATATESTID);
		AICorePageUtils.waitFor(overviewTab);
		overviewTab.click();
	}

	public static void mouseHoverOnEngineAccessStatusIcon(Page page) {
		Locator lockIcon = page.locator(ENGINE_ACCESS_STATUS_ICON_XPATH).first();
		AICorePageUtils.waitFor(lockIcon);
		lockIcon.hover(new Locator.HoverOptions().setForce(true));
	}

	public static String getEngineAccessStatusTooltipText(Page page, String status) {
		// Added evaluate method because getting tooltip text twice(due to hidden span)
		return page.locator(ACCESS_STATUS_TOOLTIP_XPATH).evaluate("el => el.childNodes[0].textContent.trim()")
				.toString();
	}

	public static String getCatalogID(Page page) {
		Locator id = page.locator(CATALOG_ID_XPATH);
		id.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));
		String catalogID = id.innerText();
		CATALOG_ID.set(page, catalogID);
		return catalogID;
	}

	public static boolean validateIDisDisplayedOnCatalogCard(Page page) {
		return validateIDisDisplayedOnCatalogCard(page, CATALOG_ID.get(page));
	}

	public static boolean validateIDisDisplayedOnCatalogCard(Page page, String catalogId) {
		Locator modelID = page.locator(CATALOG_ID_ON_CARD_XPATH.replace("{modelId}", catalogId)).first();
		AICorePageUtils.waitFor(modelID);
		return modelID.isVisible();
	}

	/** Tags on the (first) catalog card shown, e.g. after searching for it */
	public static List<String> verifyTagNamesDisplayedOnCard(Page page, String catalog) {
		Locator tagsText = page.locator(TAGS_DISPLAYED_ON_CARD_XPATH);
		AICorePageUtils.waitFor(tagsText.first());
		List<String> tags = new ArrayList<String>();
		for (Object tag : (List<?>) tagsText.evaluateAll("els => els.map(e => e.getAttribute('title'))")) {
			tags.add(String.valueOf(tag).trim());
		}
		return tags;
	}

	/**
	 * Whether the (first) catalog card shows today as its created date: the card itself shows a
	 * relative date, the full "Created:" date is in the card's hover details ("Nov 4, 2026 at ...")
	 */
	public static boolean isCreatedDateVisibleOnCard(Page page) {
		String today = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH));
		Locator card = page.locator(CATALOG_CARD_XPATH).first();
		AICorePageUtils.waitFor(card);
		card.hover();
		Locator createdDate = page.locator(CARD_CREATED_DATE_XPATH);
		AICorePageUtils.waitFor(createdDate);
		PlaywrightAssertions.assertThat(createdDate).hasText(Pattern.compile("^\\s*" + CommonUtils.escapeForJsRegex(today)),
				new LocatorAssertions.HasTextOptions().setUseInnerText(true));
		return true;
	}

	public static boolean isIconVisibleOnCatalogCard(Page page, String iconName) {
		Locator iconLocator;
		switch (iconName.toLowerCase()) {
		case "lock":
			iconLocator = page.locator(ENGINE_ACCESS_STATUS_ICON_XPATH).first();
			break;
		case "bookmark":
			iconLocator = page.locator(CARD_BOOKMARK_BUTTON_XPATH).first();
			break;
		case "delete":
			// delete moved from an icon into the card's actions menu
			openCardActionsMenu(page);
			iconLocator = page.getByRole(AriaRole.MENUITEM,
					new Page.GetByRoleOptions().setName(CARD_DELETE_MENU_ITEM).setExact(true));
			AICorePageUtils.waitFor(iconLocator);
			boolean visible = iconLocator.isVisible();
			page.keyboard().press("Escape");
			return visible;
		default:
			// "view logs dashboard" was removed from the catalog cards
			throw new IllegalArgumentException("Invalid icon name: " + iconName);
		}
		AICorePageUtils.waitFor(iconLocator);
		return iconLocator.isVisible();
	}

	private static void openCardActionsMenu(Page page) {
		Locator menuButton = page.locator(CARD_ACTIONS_MENU_BUTTON_XPATH).first();
		AICorePageUtils.waitFor(menuButton);
		menuButton.click();
	}

	/**
	 * Clicks an option of the (first) catalog card's actions menu, e.g. "Delete" (the old "Delete
	 * Engine" icon button is accepted as an alias)
	 */
	public static void clickOnCatalogCardOption(Page page, String option) {
		String menuItem = OLD_CARD_DELETE_OPTION.equals(option) ? CARD_DELETE_MENU_ITEM : option;
		openCardActionsMenu(page);
		Locator optionLocator = page.getByRole(AriaRole.MENUITEM,
				new Page.GetByRoleOptions().setName(menuItem).setExact(true));
		AICorePageUtils.waitFor(optionLocator);
		optionLocator.click();
	}

	public static String getDeleteConfirmationMessage(Page page) {
		Locator deleteConfirmationMessage = page.locator(DELETE_CONFIRMATION_MESSAGE_XPATH);
		AICorePageUtils.waitFor(deleteConfirmationMessage);
		return deleteConfirmationMessage.textContent().trim();
	}

	public static String getDeleteConfirmationEngineName(Page page) {
		Locator deleteConfirmationEngineName = page.locator(DELETE_CONFIRMATION_POPUP_ENAGINE_NAME_XAPTH).first();
		return deleteConfirmationEngineName.textContent().trim();
	}

	public static boolean isEngineIdVisibleOnDeleteConfirmation(Page page) {
		Locator engineId = page.locator(DELETE_CONFIRMATION_POPUP_ENAGINE_ID_XAPTH);
		PlaywrightAssertions.assertThat(engineId).isVisible();
		PlaywrightAssertions.assertThat(engineId).hasText(CATALOG_ID.get(page));
		return true;
	}

	public static boolean isButtonVisibleOnDeleteConfirmation(Page page, String buttonName) {
		Locator buttonLocator = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(buttonName));
		PlaywrightAssertions.assertThat(buttonLocator).isVisible();
		return true;
	}

	public static void clickOnGenerateMCPButtonFromMCPUsageTab(Page page) {
		Locator generateMCPButton = page.getByRole(AriaRole.BUTTON,
				new Page.GetByRoleOptions().setName("Generate MCP"));
		generateMCPButton.click();
		page.locator(GENRATE_MCP_CONFIRAMTION_BUTTON_XPATH).click();
	}

	public static boolean verifyToolsInGeneratedMCP(Page page, String toolName) {
		Locator toolLocator = page.locator(VIEW_AVAILABLE_TOOL_XPATH.replace("{toolName}", toolName));
		AICorePageUtils.waitFor(toolLocator);
		if (!toolLocator.isVisible()) {
			return false;
		}
		return true;
	}

	public static boolean verifyInputParameters(Page page, String toolName, List<String> viewInputParameters) {
		// Click specific tool first
		Locator toolLocator = page.locator(VIEW_AVAILABLE_TOOL_XPATH.replace("{toolName}", toolName));
		AICorePageUtils.waitFor(toolLocator);
		toolLocator.isVisible();
		// Open parameter section
		Locator viewInputParameterLocator = page.locator(VIEW_INPUT_PARAMETER_XPATH.replace("{toolName}", toolName))
				.first();
		viewInputParameterLocator.click();
		for (String inputParameter : viewInputParameters) {
			Locator parameterLocator = page.locator(VIEW_INPUT_PARAMETERS_XPATH.replace("{parameters}", inputParameter))
					.first();

			PlaywrightAssertions.assertThat(parameterLocator).isVisible();
		}
		return true;
	}

	public static void clickOnRequestAccessButtonOfDiscoverableCatalog(Page page) {
		page.locator(REQUEST_ACCESS_BUTTON).click();
	}

}
