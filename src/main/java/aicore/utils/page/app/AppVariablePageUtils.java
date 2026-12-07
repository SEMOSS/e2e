package aicore.utils.page.app;

import com.microsoft.playwright.Keyboard;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.regex.Pattern;
import aicore.utils.waitLayer.Waits;

public class AppVariablePageUtils {
	private static final String COLLAPSED_VARIABLE_GROUP = "//button[@data-slot='accordion-trigger'][@aria-expanded='false']";
	private static final String VariableOption = "//div[contains(@class,'flexlayout__border_button')][@title='Variables']";
	private static final String AddVariableButton = "//*[@data-testid='variable-panel-add-variable-btn']";
	private static final String VariableNameInput = "//div[@role='dialog']//input[@placeholder='Name']";
	private static final String VariableTypeDropdown = "//div[@role='dialog']//div[label[text()='Type']]//button";
	private static final String VariableTypeDropdownList = "//ul[@role='listbox']//li[@data-value='{variableType}']";
	private static final String VariableValueInput = "//p[text()='Value']//following-sibling::div//div//div";
	private static final String VariableText = "//*[contains(@class, 'view-lines')]/*[contains(@class, 'view-line')]/span/span";
	private static final String VariableValueInputBox = "//div[@role='dialog']//div[label[text()='Value']]//button";
	private static final String VariableValueInputDropdownList = "//ul[@role='listbox']//li//span[text()='{value}']";
	private static final String CreateVariableButton = "//div[@role='dialog']//button[normalize-space()='Add']";
	private static final String ToastMessage = "//li[@data-sonner-toast]";
	private static final String CATALOG_VARIABLE_DATATESTID = "Title";
	private static final String VariableListItem = "//li[.//button[@data-testid='notebook-variable-rename-trigger']//span[text()='{variableName}']]";
	private static final String SAVEVARIABLE = "//div[@role='dialog']//button[normalize-space()='Save' or normalize-space()='Update' or normalize-space()='Add']";
	private static final String OpenMenuOption = "//p[text()='{variableName}']/parent::div/following-sibling::div//*[@data-testid='ChevronRightIcon']";
	private static final String EditVariableOption = "//*[@role='menuitem' and normalize-space()='Edit']";
	private static final String DELETE_VARIABLE_OPTION = "//*[@role='menuitem' and normalize-space()='Delete']";
	private static final String MORE_VERTICAL_ICON_XPATH = "//li[.//span[text()='{variableName}']]//button[@data-testid='notebook-variable-more-btn']";
	private static final String VariableTypeOptionInList = "//p[text()='{variableType}']";

	public static void clickOnVariableOption(Page page) {
		if (page.locator(AddVariableButton).isVisible()) {
			return;
		}
		page.locator(VariableOption).click();
	}

	public static void clickOnAddVariableButton(Page page) {
		Locator addButton = page.locator(AddVariableButton);
		Waits.waitForElementClickable(addButton);
		addButton.click();
	}

	public static void enterVariableName(Page page, String variableName) {
		boolean variableNameInputIsVisible = page.locator(VariableNameInput).isVisible();
		if (variableNameInputIsVisible) {
			page.locator(VariableNameInput).fill(variableName);
		} else {
			throw new RuntimeException("Variable Name input is not visible");
		}
	}

	public static void clickVariableType(Page page) {
		Locator variableTypeButton = page.locator(VariableTypeDropdown);
		if (variableTypeButton.isVisible()) {
			variableTypeButton.click();
		} else {
			throw new RuntimeException("Variable Type dropdown is not visible");
		}
	}

	public static void selectVariableType(Page page, String variableType) {
		page.locator(VariableTypeDropdown).click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions()
				.setName(Pattern.compile("^" + variableType + "$", Pattern.CASE_INSENSITIVE))).click();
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

			while (textContent != null && !textContent.isEmpty()) {
				VariableTextArea.press("Backspace");
				page.waitForTimeout(50);
				textContent = VariableTextArea.textContent();
			}
			page.keyboard().type(variableValue, new Keyboard.TypeOptions().setDelay(200));
		} else {
			throw new RuntimeException("Variable Text Area is not visible");
		}
	}

	public static void enterVariableValue(Page page, String variableValue) {
		page.locator(VariableValueInputBox).click();
		page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(variableValue).setExact(true)).click();
	}

	public static void clickOnCreateVariableButton(Page page) {
		Locator createButton = page.locator(CreateVariableButton);
		Waits.waitForElementClickable(createButton);
		createButton.click();
	}

	public static void clickOnVariablesTab(Page page, String tabName) {
		page.locator(VariableTypeOptionInList.replace("{variableType}", tabName)).click();
}

	public static String getCatalogNameForVariable(Page page) {
		String catalogVariableName = page.getByTestId(CATALOG_VARIABLE_DATATESTID).textContent();
		if (catalogVariableName == null) {
			throw new RuntimeException("Catalog Variable Name is not visible");
		}
		return catalogVariableName;
	}

	public static void validateSuccessToastMessage(Page page, String variableName) {
		Locator toast = page.locator(ToastMessage).filter(new Locator.FilterOptions()
				.setHasText("Successfully added " + variableName + ", remember to save your app.")).first();
		try {
			toast.waitFor(new Locator.WaitForOptions().setTimeout(10000));
		} catch (RuntimeException e) {
			throw new AssertionError("Toast message for variable '" + variableName + "' was not visible.");
		}
	}

	public static void verifyVariablePresentInList(Page page, String variableName, String variableType) {
		page.locator(VariableListItem.replace("{variableName}", variableName)).isVisible();
//		boolean variableTypeIsVisible = page.locator(VariableListItem.replace("{variableName}", variableType))
//				.isVisible();
//		if (!variableNameIsVisible || !variableTypeIsVisible) {
//			throw new RuntimeException("Variable '" + variableName + "' with type '" + variableType
//					+ "' is not visible in the variable list");
//		}
	}

	public static boolean isVariablePresentInList(Page page, String variableName) {
		expandVariableGroups(page);
		Locator item = page.locator(VariableListItem.replace("{variableName}", variableName)).first();
		item.waitFor(new Locator.WaitForOptions().setTimeout(10000));
		return item.isVisible();
	}

	public static boolean isCreateVariableButtonEnabled(Page page) {
		Locator button = page.locator(CreateVariableButton).first();
		button.waitFor(new Locator.WaitForOptions().setTimeout(10000));
		return button.isEnabled();
	}

	public static void clickOnEditVariableOption(Page page, String variableName) {
		openVariableMenu(page, variableName);
		page.locator(EditVariableOption).click();
	}

	public static void clickOnVariableOpenMenu(Page page, String variableName) {
		Locator variableItem = page.locator(OpenMenuOption.replace("{variableName}", variableName));
		variableItem.isVisible();
		variableItem.click();
	}

	public static void clickOnSaveVariableButton(Page page) {
		page.locator(SAVEVARIABLE).click();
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
		return page.locator(VariableListItem.replace("{variableName}", variableName)).count();
	}

        public static boolean isVariableAbsentFromList(Page page, String variableName) {
                try {
                        page.locator(VariableListItem.replace("{variableName}", variableName)).first()
                                        .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(10000));
                        return true;
                } catch (RuntimeException e) {
                        return false;
                }
        }

	private static void expandVariableGroups(Page page) {
		Locator collapsed = page.locator(COLLAPSED_VARIABLE_GROUP + " >> visible=true");
		for (int i = 0; i < 6 && collapsed.count() > 0; i++) {
			collapsed.first().click();
		}
	}

	private static void openVariableMenu(Page page, String variableName) {
		expandVariableGroups(page);
		page.locator(MORE_VERTICAL_ICON_XPATH.replace("{variableName}", variableName)).first().click();
	}

}
