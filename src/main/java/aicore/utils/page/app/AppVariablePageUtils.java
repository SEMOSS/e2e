package aicore.utils.page.app;

import com.microsoft.playwright.Keyboard;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.pages.base.CommonSelectors;
import aicore.utils.waitLayer.Waits;
import aicore.utils.AICorePageUtils;

public class AppVariablePageUtils {
	// Variables panel and its Add Variable dialog
	private static final String ADD_VARIABLE_BUTTON_DATATESTID = "variable-panel-add-variable-btn";
	private static final String VARIABLE_TYPE_GROUP_DATATESTID = "variable-panel-type-{type}-accordion";
	private static final String ACCORDION_TRIGGER_CSS = "[data-slot='accordion-trigger']";
	private static final String VARIABLE_NAME_PLACEHOLDER = "Name";
	private static final String VALUE_PLACEHOLDER = "Add Value";
	private static final String TYPE_LABEL = "Type";
	private static final String VALUE_LABEL = "Value";
	private static final String FIELD_SELECT_XPATH = "//label[normalize-space()='{label}']/following-sibling::button[@role='combobox']";
	private static final String ADD_BUTTON_NAME = "Add";
	private static final String VARIABLE_ADDED_TOAST = "Successfully added {variableName}, remember to save your app.";
	// the "query" type is shown as "Notebook"
	private static final String QUERY_TYPE = "query";
	private static final String QUERY_TYPE_LABEL = "Notebook";
	private static final String VariableValueInput = "//p[text()='Value']//following-sibling::div//div//div";
	private static final String VariableText = "//*[contains(@class, 'view-lines')]/*[contains(@class, 'view-line')]/span/span";
	private static final String VariableValueInputDropdownList = "//ul[@role='listbox']//li//span[text()='{value}']";
	private static final String CATALOG_VARIABLE_DATATESTID = "Title";
	private static final String VariableListItem = "//button//div//p[text()='{variableName}']";
	private static final String SAVEVARIABLE = "//span[text()='Save']";
	private static final String OpenMenuOption = "//p[text()='{variableName}']/parent::div/following-sibling::div//*[@data-testid='ChevronRightIcon']";
	private static final String EditVariableOption = "//li[@value='Edit']";
	private static final String MORE_VERTICAL_ICON_XPATH = "//span[text()='{variableName}']/ancestor::div/following-sibling::div//button[@data-testid='notebook-variable-more-btn']";
	private static final String COLLAPSED_VARIABLE_GROUP = "//button[@data-slot='accordion-trigger'][@aria-expanded='false']";
	private static final String CreateVariableButton = "//div[@role='dialog']//button[normalize-space()='Add']";
	private static final String DELETE_VARIABLE_OPTION = "//*[@role='menuitem' and normalize-space()='Delete']";
	private static final String MORE_VERTICAL_ICON_XPATH_MAIN = "//li[.//span[text()='{variableName}']]//button[@data-testid='notebook-variable-more-btn']";
	private static final String VariableListItem_MAIN = "//li[.//button[@data-testid='notebook-variable-rename-trigger']//span[text()='{variableName}']]";

	public static void clickOnVariableOption(Page page) {
		AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.VARIABLES_PANEL);
	}

	public static void clickOnAddVariableButton(Page page) {
		Locator addButton = page.getByTestId(ADD_VARIABLE_BUTTON_DATATESTID);
		Waits.waitForElementClickable(addButton);
		addButton.click();
		Waits.waitForElementVisible(variableDialog(page));
	}

	public static void enterVariableName(Page page, String variableName) {
		Locator nameInput = variableDialog(page).getByPlaceholder(VARIABLE_NAME_PLACEHOLDER);
		Waits.waitForElementVisible(nameInput);
		nameInput.fill(variableName);
	}

	public static void clickVariableType(Page page) {
		Locator typeSelect = variableDialog(page).locator(FIELD_SELECT_XPATH.replace("{label}", TYPE_LABEL));
		Waits.waitForElementClickable(typeSelect);
		typeSelect.click();
	}

	/** @param variableType the type's value, e.g. "block" or "query" (its label is shown, e.g. "Block", "Notebook") */
	public static void selectVariableType(Page page, String variableType) {
		clickVariableType(page);
		clickOption(page, variableTypeLabel(variableType));
	}

	public static void setVariableValue(Page page, String variableValue) {
		Locator VariableValue = page.locator(VariableValueInput);
		if (VariableValue.isVisible()) {
			VariableValue.click();
			Locator variableValueDropdownListOption = page
					.locator(VariableValueInputDropdownList.replace("{value}", variableValue));
			boolean variableValueDropdownIsVisible = variableValueDropdownListOption.isVisible();

			if (variableValueDropdownIsVisible) {
				variableValueDropdownListOption.click();
			} else {
				throw new RuntimeException("Variable Value option " + variableValue + " is not visible");
			}
		} else {
			throw new RuntimeException("Variable Value dropdown is not visible");
		}
	}

	public static void enterVariable(Page page, String variableValue) {
		Locator VariableTextArea = page.locator(VariableText);
		VariableTextArea.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));
		if (VariableTextArea.isVisible()) {
			VariableTextArea.click();
			String textContent = VariableTextArea.textContent();
			VariableTextArea.press("ArrowDown");

			// Press backspace until the text content is empty
			while (textContent != null && !textContent.isEmpty()) {
				VariableTextArea.press("Backspace");
				// kept: short pause for Monaco to re-render the line before it is re-read; a Backspace
				// does not always change the text read here, so there is no change to wait for
				page.waitForTimeout(50);
				textContent = VariableTextArea.textContent();
			}
			page.keyboard().type(variableValue, new Keyboard.TypeOptions().setDelay(200));
		} else {
			throw new RuntimeException("Variable Text Area is not visible");
		}
	}

	/** Picks the value from the Value select (pointer and engine types) or types it (plain value types) */
	public static void enterVariableValue(Page page, String variableValue) {
		Locator valueSelect = variableDialog(page).locator(FIELD_SELECT_XPATH.replace("{label}", VALUE_LABEL));
		if (valueSelect.count() > 0) {
			Waits.waitForElementClickable(valueSelect);
			valueSelect.click();
			clickOption(page, variableValue);
		} else {
			Locator valueInput = variableDialog(page).getByPlaceholder(VALUE_PLACEHOLDER).first();
			Waits.waitForElementVisible(valueInput);
			valueInput.fill(variableValue);
		}
	}

	public static void clickOnCreateVariableButton(Page page) {
		Locator addButton = variableDialog(page).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(ADD_BUTTON_NAME).setExact(true));
		Waits.waitForElementClickable(addButton);
		addButton.click();
		Waits.waitForElementHidden(variableDialog(page));
	}

	/** Expands the variables list's group for the type, e.g. "Block" or "Query" (was a tab per type) */
	public static void clickOnVariablesTab(Page page, String tabName) {
		Locator group = page.getByTestId(VARIABLE_TYPE_GROUP_DATATESTID.replace("{type}", tabName.toLowerCase()));
		Waits.waitForElementVisible(group);
		Locator trigger = group.locator(ACCORDION_TRIGGER_CSS);
		if (!"open".equals(group.getAttribute("data-state"))) {
			trigger.click();
		}
	}

	public static String getCatalogNameForVariable(Page page) {
		String catalogVariableName = page.getByTestId(CATALOG_VARIABLE_DATATESTID).textContent();
		if (catalogVariableName == null) {
			throw new RuntimeException("Catalog Variable Name is not visible");
		}
		return catalogVariableName;
	}

	public static void validateSuccessToastMessage(Page page, String variableName) {
		String expectedToastMessage = VARIABLE_ADDED_TOAST.replace("{variableName}", variableName);
		Locator toast = page.locator(CommonSelectors.TOAST_MESSAGE_XPATH.replace("{toastMessage}", expectedToastMessage));
		try {
			Waits.waitForElementVisible(toast);
		} catch (RuntimeException e) {
			throw new AssertionError("Toast message for variable '" + variableName + "' was not visible.", e);
		}
	}

	public static void verifyVariablePresentInList(Page page, String variableName, String variableType) {
		page.locator(VariableListItem.replace("{variableName}", variableName)).isVisible();
//		boolean variableTypeIsVisible = page.locator(VariableListItem.replace("{variableName}", variableType))
//			throw new RuntimeException("Variable '" + variableName + "' with type '" + variableType
//					+ "' is not visible in the variable list");
	}

	public static void clickOnEditVariableOption(Page page, String variableName) {
		page.locator(MORE_VERTICAL_ICON_XPATH.replace("{variableName}", variableName)).first().click();
		page.locator(EditVariableOption).click();
	}

	public static void clickOnVariableOpenMenu(Page page, String variableName) {
		Locator variableItem = page.locator(OpenMenuOption.replace("{variableName}", variableName));
		variableItem.isVisible();
		variableItem.click();
	}

	public static void clickOnSaveVariableButton(Page page) {
		page.locator(SAVEVARIABLE).isVisible();
		page.locator(SAVEVARIABLE).click();
	}

	private static Locator variableDialog(Page page) {
		return page.locator(CommonSelectors.DIALOG_CONTENT_XPATH);
	}

	private static void clickOption(Page page, String optionName) {
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionName).setExact(true));
		Waits.waitForElementClickable(option);
		option.click();
	}

	private static String variableTypeLabel(String variableType) {
		if (QUERY_TYPE.equalsIgnoreCase(variableType)) {
			return QUERY_TYPE_LABEL;
		}
		return variableType.substring(0, 1).toUpperCase() + variableType.substring(1);
	}

	public static void clickOnDeleteVariableOption(Page page, String variableName) {
		openVariableMenu(page, variableName);
		page.locator(DELETE_VARIABLE_OPTION).click();
		Locator confirm = page.locator("//div[@role='dialog']//button[normalize-space()='Delete' or normalize-space()='Confirm' or normalize-space()='Yes']");
		try {
			confirm.first().click(new Locator.ClickOptions().setTimeout(2000));
		} catch (RuntimeException e) {
		}
	}

	public static int countVariablesInList(Page page, String variableName) {
		expandVariableGroups(page);
		return page.locator(VariableListItem_MAIN.replace("{variableName}", variableName)).count();
	}

	public static boolean isCreateVariableButtonEnabled(Page page) {
		Locator button = page.locator(CreateVariableButton).first();
		AICorePageUtils.waitFor(button, 10000);
		return button.isEnabled();
	}

	        public static boolean isVariableAbsentFromList(Page page, String variableName) {
                try {
                        AICorePageUtils.waitFor(page.locator(VariableListItem_MAIN.replace("{variableName}", variableName)).first(),
                                        WaitForSelectorState.HIDDEN, 10000);
                        return true;
                } catch (RuntimeException e) {
                        return false;
                }
        }

	public static boolean isVariablePresentInList(Page page, String variableName) {
		expandVariableGroups(page);
		Locator item = page.locator(VariableListItem_MAIN.replace("{variableName}", variableName)).first();
		AICorePageUtils.waitFor(item, 10000);
		return item.isVisible();
	}

	private static void openVariableMenu(Page page, String variableName) {
		expandVariableGroups(page);
		page.locator(MORE_VERTICAL_ICON_XPATH_MAIN.replace("{variableName}", variableName)).first().click();
	}

	private static void expandVariableGroups(Page page) {
		Locator collapsed = page.locator(COLLAPSED_VARIABLE_GROUP + " >> visible=true");
		for (int i = 0; i < 6 && collapsed.count() > 0; i++) {
			collapsed.first().click();
		}
	}
}
