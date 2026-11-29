package aicore.utils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

import com.microsoft.playwright.FileChooser;
import com.microsoft.playwright.Keyboard;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.assertions.LocatorAssertions;

import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlaygroundPageUtils {

	private static final String PLAYGROUND_APP_BUTTON_TEXT = "Launch Playground";
	private static final String TOKEN_LIMIT_ERROR_TEXT = "Token limit exceeded";
	private static final double MODEL_RESPONSE_TIMEOUT_MS = 120_000;
	private static final String PLACEHOLDER_PROMPT_XPATH = "//div//div[contains(text(),'{prompt}')]";
	private static final String CONFIGURATION_MENU_XPATH = "//form";
	private static final String ADD_MCP_TOOL_XPATH = "//div[text()='Toolbox']/following-sibling::button";
	private static final String ADD_KNOWLEDGE_TOOL_XPATH = "//div[text()='Knowledge']/following-sibling::button";
	private static final String SAVE_BUTTON_XPATH = "//button[text()='Save']";
	private static final String MCP_TOOL_XPATH = "//div[contains(text(),'{MCP}')]";
	private static final String CREATE_WORKSPACE_XPATH = "//button[text()='Create an Agent']";
	private static final String CARD_TITLE_XPATH = "//div[@data-slot='card-title']";
	private static final String WORKSPACE_PROFILE_XPATH = "//div[@role='menuitem']//span[text()='{workspaceName}']";
	private static final String SEARCH_WORKSPACE_XPATH = "//div/div[@role='group']//input[@placeholder='Search']";
	private static final String WORKSPACE_NAME_INPUT_SELECTOR = "[data-testid='workspace-new-page--name'], [data-testid='workspace-edit-page--name']";
	private static final String WORKSPACE_DESCRIPTION_INPUT_SELECTOR = "[data-testid='workspace-new-page--description'], [data-testid='workspace-edit-page--description']";
	private static final String WORKSPACE_SUBMIT_SELECTOR = "[data-testid='workspace-new-page--create-btn'], [data-testid='workspace-edit-page--save-btn']";
	private static final String WORKSPACE_DETAIL_NEW_CHAT_BUTTON = "workspace-detail-page--new-chat-btn";
	private static final String WORKSPACE_DETAIL_EDIT_BUTTON = "workspace-detail-page--edit-btn";
	private static final String WORKSPACE_DETAIL_DELETE_BUTTON = "workspace-detail-page--delete-btn";
	private static final String WORKSPACE_DETAIL_CONFIRM_DELETE_BUTTON = "workspace-detail-page--confirm-delete-btn";
	private static final String WORKSPACE_CARD_TITLE_XPATH = "//div[@data-slot='card-title' and text()='{workspaceName}']";
	private static final String WORKSPACE_BREADCRUMB_XPATH = "//nav[@aria-label='breadcrumb']//a[text()='{workspaceName}']";
	private static final String WORKSPACE_DESCRIPTION_XPATH = "//div[text()='Description']/following-sibling::div[1]";
	private static final String WORKSPACE_CHAT_CHIP_XPATH = "//button[@title='{workspaceName}']";
	private static final String WORKSPACE_NEW_CHAT_XPATH = "//div[@data-slot='card-title' and text()='{workspaceName}']/ancestor::div[@data-slot='card']//button[.//span[text()='New Chat']]";
	private static final String NO_WORKSPACE_PRESENT_XPATH = "//*[text()='No results found']";
	private static final String SIDEBAR_TOGGLE_XPATH = "//button[@data-slot='sidebar-trigger']";
	private static final String NO_PROMPT_EXIST_XPATH = "//div[@data-slot='sidebar-content']//*[text()='No rooms found']";
	private static final String PROMPT_XPATH = "//div[@data-slot='sidebar-group']//*[text()='{prompt}']";
	private static final String PROMPT_DELETE_BUTTON_XPATH = "//div[@data-slot='sidebar-group']//*[text()='{prompt}']//following-sibling::button";
	private static final String SIDEBAR_XPATH = "//div[@data-slot='sidebar-group']";
	private static final String RESPONSE_XPATH = "//div[@data-slot='markdown']";
	private static final String SETTINGS_XPATH = "//span[text()='Open Settings']";
	private static final String ASK_XPATH = "//span[text()='Ask']";
	private static final String LOADING_SPINNER_XPATH = "//div[@role='textbox']";
	private static final String MCP_SEARCH_BAR_XPATH = "//*[text()='Edit Toolbox']//..//..//input[@placeholder='Search']";
	private static final String MCP_CHECKBOX_XPATH = "//*[contains(text(),'{MCP}')]//../../button";
	private static final String KNOWLEDGE_CHECKBOX_XPATH = "//*[contains(text(),'{KNOWLEDGE}')]//../../button";
	private static final String KNOWLEDGE_CHECKBOX_STATUS_XPATH = "//*[contains(text(),'{KNOWLEDGE}')]//../../button[@role='checkbox']//span";
	private static final String MCP_ADDED_XPATH = "//*[@data-slot='badge']//div[contains(text(),'{MCP}')]";
	private static final String KNOWLEDGE_LIST_XPATH = "//div[text()='Knowledge']//../..//div/span";
	private static final String TEMPERATURE_INPUT_XPATH = "//label[contains(text(),'Temperature')]";
	private static final String MAX_TOKEN_INPUT_XPATH = "//*[text()='Max Token']//../../input";
	private static final String INSTRUCTION_INPUT_XPATH = "//*[text()='Instructions']//../../textarea";
	private static final String KNOWLEDGE_DELETE_XPATH = "//div[text()='Knowledge']//../..//span[contains(text(),'{KNOWLEDGE}')]//following-sibling::button";
	private static final String MCP_LIST_XPATH = "//div[text()='Toolbox']//../..//span[contains(text(),'{MCP}')]";
	private static final String MCP_DELETED_LIST_XPATH = "//div[text()='Toolbox']//../..//span[contains(text(),'Play')]/..";
	private static final String KNOWLEDGE_LIST_MESSAGE_XPATH = "//div[text()='Knowledge']//../..//span";
	private static final String MCP_LIST_MESSAGE_XPATH = "//div[text()='Toolbox']//../..//span";
	private static final String MCP_DELETE_XPATH = "//div[text()='Toolbox']//../..//span[contains(text(),'{MCP}')]//following-sibling::button";
	private static final String MODEL_CATALOG_DROPDOWN = "//div//label[text()='Model']//following-sibling::button//span";
	private static final String MODEL_CATALOG_DROPDOWN_CHECKED = "//div[@role='group']//div//span[contains(text(),'{catalogName}')]/../../*[1]";
	private static final String MODEL_CATALOG_SEARCH_INPUT = "//div/div/input[@placeholder='Search']";
	private static final String KNOWLEDGE_CATALOG_SEARCH_INPUT = "//div/div/input[@placeholder='Search']";
	private static final String MODEL_ITEM_BY_NAME = "//div[@data-slot='command-group']//div//div//div//span[contains(text(),'{modelName}')]";
	private static final String OPEN_SETTING_ICON_XPATH = "//button[@aria-label='Open settings']";
	private static final String MODEL_PICKER_SELECTOR = "[data-tour='tour-model']";
	private static final String PROMPT_BOX_SELECTOR = "[data-lexical-editor='true']";
	private static final String SIDEBAR_SELECTOR = "[data-slot='sidebar']";
	private static final String SIDEBAR_FOOTER_ITEM_SELECTOR = "[data-slot='sidebar-footer'] [data-slot='sidebar-menu-item']";
	// the All chats rows were not captured while no chat could be saved, so the row container is generic
	private static final String CHAT_ROW_SELECTOR = "li, tr, [role='row'], [data-slot='card']";
	private static final String ALL_CHATS_SUBTITLE = "Browse, search, and clean up your chats.";
	private static final String NO_CHATS_TEXT = "No chats found";
	private static final String NO_ROOMS_TEXT = "No rooms found";
	private static final String OPTIMIZE_PROMPT_BUTTON = "Optimize Prompt";
	private static final String RECORD_BUTTON = "Record the Model";
	private static final String[] USER_MENU_ACTIONS = { "Light", "English", "Log out" };
	private static final Pattern DELETE_BUTTON_NAME = Pattern.compile("delete|remove|trash", Pattern.CASE_INSENSITIVE);
	private static final Pattern CONFIRM_DELETE_NAME = Pattern.compile("^(delete|confirm|yes|remove)", Pattern.CASE_INSENSITIVE);
	private static final Pattern CANCEL_NAME = Pattern.compile("^(cancel|no)", Pattern.CASE_INSENSITIVE);
	private static final Pattern MICROPHONE_MESSAGE = Pattern.compile("microphone|permission|not allowed|denied", Pattern.CASE_INSENSITIVE);
	private static final Pattern ERROR_MESSAGE = Pattern.compile("error|exceeded|failed|unable|invalid|unavailable|limit|too long|maximum", Pattern.CASE_INSENSITIVE);
	private static final Pattern ATTACHMENT_REJECTED_MESSAGE = Pattern.compile("not supported|unsupported|invalid|empty|rejected|not allowed|too large|error", Pattern.CASE_INSENSITIVE);
	private static final Pattern ROOM_URL = Pattern.compile(".*#/room/.*");
	private static final String ASK_BUTTON_LABEL = "Ask the AI";
	private static final Pattern APPLICATION_ERROR = Pattern.compile("Unexpected Application Error|Something went wrong|Uncaught", Pattern.CASE_INSENSITIVE);

	@Step("Click on playground app button")
	public static void clickOnPlaygroundAppButton(Page page) {
		Locator anchor = page.getByText(PLAYGROUND_APP_BUTTON_TEXT);
		CommonUtils.removeTargetAttribute(anchor);
		anchor.click();
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}

	@Step("Verify buttons '{buttonName}'")
	public static void verifyButtons(Page page, String buttonName) {
		page.getByLabel(buttonName).isVisible();
		page.getByLabel(buttonName).isEnabled();
	}

	@Step("Verify title is visible '{title}'")
	public static void verifyTitleIsVisible(Page page, String title) {
		assertThat(page.getByText(title).first()).isVisible();
	}

	@Step("Verify button is visible '{buttonName}'")
	public static void verifyButtonIsVisible(Page page, String buttonName) {
		assertThat(page.getByLabel(buttonName)).isVisible();
	}

	@Step("Verify textarea placeholder '{placeholder}'")
	public static void verifyTextareaPlaceholder(Page page, String placeholder) {
		Locator textarea = page.locator(PLACEHOLDER_PROMPT_XPATH.replace("{prompt}", placeholder));
		com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(textarea).isVisible();
	}

	@Step("Click on workspace button")
	public static void clickOnWorkspaceButton(Page page) {
		Locator workspaceButton = page.locator("//li//a[@aria-label ='agent']");
		if (workspaceButton.isEnabled()) {
			workspaceButton.click();
		} else {
			throw new AssertionError("The 'Workspace' button is disabled and cannot be clicked.");
		}
	}

	@Step("Click on create new workspace button")
	public static void clickOnCreateNewWorkspaceButton(Page page) {
		Locator createNewWorkspaceButton = page.locator(CREATE_WORKSPACE_XPATH);
		if (createNewWorkspaceButton.isEnabled()) {
			createNewWorkspaceButton.click();
		} else {
			throw new AssertionError("The 'Create New Workspace' button is disabled and cannot be clicked.");
		}
	}

	@Step("Click on new create workspace button")
	public static void clickOnNewCreateWorkspaceButton(Page page) {
		// 'Create' on the new agent page, 'Save' on the edit page
		Locator submitButton = page.locator(WORKSPACE_SUBMIT_SELECTOR);
		AICorePageUtils.waitFor(submitButton);
		// leaving the page before the save request finishes drops the change
		page.waitForResponse(PlaygroundPageUtils::isWorkspaceChange, submitButton::click);
	}

	@Step("Is workspace change")
	private static boolean isWorkspaceChange(Response response) {
		String body = response.request().postData();
		if (body == null) {
			return false;
		}
		String expression = URLDecoder.decode(body, StandardCharsets.UTF_8);
		return expression.contains("Workspace(") && !expression.contains("GetWorkspace(");
	}

	@Step("Verify workspace created with description '{workspaceName}' '{description}'")
	public static void verifyWorkspaceCreatedWithDescription(Page page, String workspaceName, String description) {
		Locator detailPage = page.getByTestId(WORKSPACE_DETAIL_NEW_CHAT_BUTTON);
		Locator listedWorkspace = page.locator(WORKSPACE_CARD_TITLE_XPATH.replace("{workspaceName}", workspaceName));
		AICorePageUtils.waitFor(detailPage.or(listedWorkspace));
		if (!detailPage.isVisible()) {
			listedWorkspace.click();
		}
		Locator workspaceBreadcrumb = page.locator(WORKSPACE_BREADCRUMB_XPATH.replace("{workspaceName}", workspaceName));
		AICorePageUtils.waitFor(workspaceBreadcrumb);
		Locator workspaceDescription = page.locator(WORKSPACE_DESCRIPTION_XPATH);
		AICorePageUtils.waitFor(workspaceDescription);
		assertThat(workspaceDescription).hasText(description);
	}

	@Step("Select workspace from list '{workspaceName}'")
	public static void selectWorkspaceFromList(Page page, String workspaceName) {
		Locator workspace = page.locator("//div[text()='" + workspaceName + "']");
		if (workspace.isEnabled()) {
			workspace.click();
		} else {
			throw new AssertionError("The workspace '" + workspaceName + "' is disabled and cannot be selected.");
		}
	}

	@Step("Select workspace chat from list '{workspaceName}'")
	public static void selectWorkspaceChatFromList(Page page, String workspaceName) {
		Locator workspace = page.locator(WORKSPACE_NEW_CHAT_XPATH.replace("{workspaceName}", workspaceName));
		if (workspace.isEnabled()) {
			workspace.click();
		} else {
			throw new AssertionError("The workspace '" + workspaceName + "' is disabled and cannot be selected.");
		}
	}

	@Step("Verify workspace selected in list '{workspaceName}'")
	public static void verifyWorkspaceSelectedInList(Page page, String workspaceName) {
		Locator selectedWorkspace = page.locator(WORKSPACE_BREADCRUMB_XPATH.replace("{workspaceName}", workspaceName));
		AICorePageUtils.waitFor(selectedWorkspace);
	}

	@Step("Verify workspace selected in new chat '{workspaceName}'")
	public static void verifyWorkspaceSelectedInNewChat(Page page, String workspaceName) {
		Locator workspaceChip = page.locator(WORKSPACE_CHAT_CHIP_XPATH.replace("{workspaceName}", workspaceName));
		AICorePageUtils.waitFor(workspaceChip);
	}

	@Step("Click on delete workspace button")
	public static void clickOnDeleteWorkspaceButton(Page page) {
		Locator deleteButton = page.getByTestId(WORKSPACE_DETAIL_DELETE_BUTTON);
		AICorePageUtils.waitFor(deleteButton);
		deleteButton.click();
		Locator confirmButton = page.getByTestId(WORKSPACE_DETAIL_CONFIRM_DELETE_BUTTON);
		AICorePageUtils.waitFor(confirmButton);
		confirmButton.click();
	}

	@Step("Click on edit workspace button")
	public static void clickOnEditWorkspaceButton(Page page) {
		Locator editButton = page.getByTestId(WORKSPACE_DETAIL_EDIT_BUTTON);
		AICorePageUtils.waitFor(editButton);
		editButton.click();
	}

	@Step("Verify workspace deleted")
	public static void verifyWorkspaceDeleted(Page page) {
		Locator noWorkspaceExist = page.locator(NO_WORKSPACE_PRESENT_XPATH);
		AICorePageUtils.waitFor(noWorkspaceExist);
		if (!noWorkspaceExist.isVisible()) {
			throw new AssertionError("Workspace is still present in the list.");
		}
	}

	@Step("Verify workspace deleted '{workspaceName}'")
	public static void verifyWorkspaceDeleted(Page page, String workspaceName) {
		// back on the list, where a deleted workspace must not appear
		clickOnWorkspaceButton(page);
		AICorePageUtils.waitFor(page.locator(SEARCH_WORKSPACE_XPATH));
		assertThat(page.locator(WORKSPACE_CARD_TITLE_XPATH.replace("{workspaceName}", workspaceName))).hasCount(0);
	}

	@Step("Enter workspace name '{workspaceName}'")
	public static void enterWorkspaceName(Page page, String workspaceName) {
		Locator nameInput = page.locator(WORKSPACE_NAME_INPUT_SELECTOR);
		AICorePageUtils.waitFor(nameInput);
		nameInput.fill(workspaceName);
	}

	@Step("Enter workspace description '{workspaceDescription}'")
	public static void enterWorkspaceDescription(Page page, String workspaceDescription) {
		Locator descriptionInput = page.locator(WORKSPACE_DESCRIPTION_INPUT_SELECTOR);
		AICorePageUtils.waitFor(descriptionInput);
		descriptionInput.fill(workspaceDescription);
	}

	@Step("Search workspace '{workspaceName}'")
	public static void searchWorkspace(Page page, String workspaceName) {
		Locator workspaceSearchBox = page.locator(SEARCH_WORKSPACE_XPATH);
		if (workspaceSearchBox.isEnabled()) {
			workspaceSearchBox.fill(workspaceName);
			page.waitForTimeout(500);
		} else {
			throw new AssertionError("The 'Workspace Search' input field is disabled and cannot be filled.");
		}
	}

	@Step("Verify workspace displayed in search results '{workspaceName}'")
	public static void verifyWorkspaceDisplayedInSearchResults(Page page, String workspaceName) {
		Locator searchedWorkspace = page.locator(CARD_TITLE_XPATH);
		AICorePageUtils.waitFor(searchedWorkspace);
		String workspaceTitle = searchedWorkspace.textContent();
		if (!workspaceTitle.equals(workspaceName)) {
			throw new AssertionError(
					"Search function failed. Expected workspace: " + workspaceName + ", but found: " + workspaceTitle);
		}
	}

	@Step("Verify workspace selection in menu '{workspaceName}' '{menuName}'")
	public static void verifyWorkspaceSelectionInMenu(Page page, String workspaceName, String menuName) {
		Locator button = page.getByLabel(menuName);
		if (button.isEnabled()) {
			button.click();
		}
		Locator workspaceProfile = page.locator(WORKSPACE_PROFILE_XPATH.replace("{workspaceName}", workspaceName));
		AICorePageUtils.waitFor(workspaceProfile);
		if (!workspaceProfile.isVisible()) {
			throw new AssertionError("did not select the correct workspace. Expected workspace: " + workspaceName
					+ ", but workspace profile is not visible.");
		}
	}

	@Step("Enter prompt in textarea '{prompt}'")
	public static void enterPromptInTextarea(Page page, String prompt) {
		Locator textarea = page.locator("//div[@role='textbox']//p");
		AICorePageUtils.waitFor(textarea);
		textarea.click();
		page.keyboard().type(prompt, new Keyboard.TypeOptions().setDelay(50));
	}

	@Step("Click on chat interface button '{buttonName}'")
	public static void clickOnChatInterfaceButton(Page page, String buttonName) {
		Locator button = page.getByLabel(buttonName);
		if (button.isEnabled()) {
			button.click();
		} else {
			throw new AssertionError("The button '" + buttonName + "' is disabled and cannot be clicked.");
		}
	}

	@Step("Click on open configuration menu button '{buttonName}'")
	public static void clickOnOpenConfigurationMenuButton(Page page, String buttonName) {
		Locator button = page.getByLabel(buttonName);
		Locator openSettingButton = page.locator(SETTINGS_XPATH);
		Locator askModeButton = page.locator(ASK_XPATH);
		if (button.isEnabled()) {
			button.click();
			if (openSettingButton.isVisible()) {
				openSettingButton.click();
				askModeButton.click();
			} else {
				throw new AssertionError("The 'Open Settings' button is not visible and cannot be clicked.");
			}
		} else {
			throw new AssertionError("The button '" + buttonName + "' is disabled and cannot be clicked.");
		}
	}

	@Step("Verify model catalog dropdown present '{modelName}'")
	public static void verifyModelCatalogDropdownPresent(Page page, String modelName) {
		Locator dropdown = page.locator(MODEL_CATALOG_DROPDOWN);
		AICorePageUtils.waitFor(dropdown);
		String dropdownText = dropdown.textContent();
		if (!dropdown.isVisible() && (dropdownText == null || dropdownText.isEmpty())) {
			throw new AssertionError("Model catalog text not visible");
		}
	}

	@Step("Click on model catalog dropdown")
	public static void clickOnModelCatalogDropdown(Page page) {
		Locator dropdown = page.locator(MODEL_CATALOG_DROPDOWN);
		AICorePageUtils.waitFor(dropdown);
		try {
			dropdown.click();
		} catch (Exception e) {
			dropdown.click(new Locator.ClickOptions().setForce(true));
		}
	}

	@Step("Verify knowledge is checked '{knowledgeName}'")
	public static void verifyKnowledgeIsChecked(Page page, String knowledgeName) {
		Locator checkbox = page.locator(KNOWLEDGE_CHECKBOX_STATUS_XPATH.replace("{KNOWLEDGE}", knowledgeName));
		AICorePageUtils.waitFor(checkbox);
		String checkboxState = checkbox.getAttribute("data-state");
		if (!checkboxState.equals("checked")) {
			throw new AssertionError("Knowledge with name'" + knowledgeName + "' is not checked in catalog ");
		}
	}

	@Step("Verify model is checked '{modelName}'")
	public static void verifyModelIsChecked(Page page, String modelName) {
		Locator dropdown = page.locator(MODEL_CATALOG_DROPDOWN);
		AICorePageUtils.waitFor(dropdown);
		String dropdownText = dropdown.textContent();
		if (!(modelName.equals("default")) && dropdownText.contains(modelName)) {
			Locator checkbox = page.locator(MODEL_CATALOG_DROPDOWN_CHECKED.replace("{catalogName}", modelName));
			AICorePageUtils.waitFor(checkbox);
			if (!checkbox.isVisible()) {
				throw new AssertionError("Model with partial name'" + modelName + "' is not checked in dropdown");
			}
		}
	}

	@Step("Search model in searchbox '{modelName}'")
	public static void searchModelInSearchbox(Page page, String modelName) {
		Locator input = page.locator(MODEL_CATALOG_SEARCH_INPUT);
		AICorePageUtils.waitFor(input);
		input.fill(modelName);
		page.waitForTimeout(300);
	}

	@Step("Search knowledge in searchbox '{knowledgeName}'")
	public static void searchKnowledgeInSearchbox(Page page, String knowledgeName) {
		Locator input = page.locator(KNOWLEDGE_CATALOG_SEARCH_INPUT);
		AICorePageUtils.waitFor(input);
		input.fill(knowledgeName);
		page.waitForTimeout(300);
	}

	@Step("Verify model visible in dropdown '{modelName}'")
	public static void verifyModelVisibleInDropdown(Page page, String modelName) {
		Locator model = page.locator(MODEL_ITEM_BY_NAME.replace("{modelName}", modelName));
		AICorePageUtils.waitFor(model);
		if (!model.isVisible()) {
			throw new AssertionError("Model '" + modelName + "' not visible in dropdown");
		}
	}

	@Step("Verify instructions section is displayed")
	public static void verifyInstructionsSectionIsDisplayed(Page page) {
		Locator maxTokenSection = page.locator(INSTRUCTION_INPUT_XPATH);
		AICorePageUtils.waitFor(maxTokenSection);
		String placeholder = maxTokenSection.getAttribute("placeholder");
		if (placeholder == null || placeholder.isEmpty() || !placeholder.contains("Update Instructions")) {
			throw new AssertionError("Instructions section is not visible");
		}

	}

	@Step("Verify max token section is displayed")
	public static void verifyMaxTokenSectionIsDisplayed(Page page) {
		Locator maxTokenSection = page.locator(MAX_TOKEN_INPUT_XPATH);
		AICorePageUtils.waitFor(maxTokenSection);
		String placeholder = maxTokenSection.getAttribute("placeholder");
		if (placeholder == null || placeholder.isEmpty() || !placeholder.contains("Update token length")) {
			throw new AssertionError("Max Token section is not visible");
		}

	}

	@Step("Verify temperature section is displayed '{temperature}'")
	public static void verifyTemperatureSectionIsDisplayed(Page page, String temperature) {
		Locator temperatureSection = page.locator(TEMPERATURE_INPUT_XPATH);
		AICorePageUtils.waitFor(temperatureSection);
		String textContent = temperatureSection.textContent();
		if (textContent == null || textContent.isEmpty() || !textContent.contains(temperature)) {
			throw new AssertionError("Temperature section is not visible");
		}

	}

	@Step("Select model from dropdown '{modelName}'")
	public static void selectModelFromDropdown(Page page, String modelName) {
		Locator model = page.locator(MODEL_ITEM_BY_NAME.replace("{modelName}", modelName));
		AICorePageUtils.waitFor(model);
		try {
			model.click();
		} catch (Exception e) {
			model.click(new Locator.ClickOptions().setForce(true));
		}
		page.waitForTimeout(300);
	}

	@Step("Verify configuration menu is opened")
	public static void verifyConfigurationMenuIsOpened(Page page) {
		Locator configMenu = page.locator(CONFIGURATION_MENU_XPATH);
		if (!configMenu.isVisible()) {
			throw new AssertionError("Expected the Configuration Menu to be opened, but it is not visible.");
		}
	}

	@Step("Click on sidebar toggle button")
	public static void clickOnSidebarToggleButton(Page page) {
		Locator toggleButton = page.locator(SIDEBAR_TOGGLE_XPATH);
		if (!toggleButton.isVisible()) {
			throw new AssertionError("Sidebar toggle button is not visible.");
		}
		toggleButton.click();
	}

	@Step("Verify prompt present in sidebar history '{prompt}'")
	public static void verifyPromptPresentInSidebarHistory(Page page, String prompt) {
		Locator promptLocator = page.locator("//div[@data-slot='sidebar-group']//*[text()='" + prompt + "']");
		AICorePageUtils.waitFor(promptLocator);
		if (!promptLocator.isVisible()) {
			throw new AssertionError("Prompt '" + prompt + "' is not present in the sidebar history.");
		}
	}

	@Step("Hover over sidebar history item '{prompt}'")
	public static void hoverOverSidebarHistoryItem(Page page, String prompt) {
		Locator promptLocator = page.locator(PROMPT_XPATH.replace("{prompt}", prompt));
		AICorePageUtils.waitFor(promptLocator);
		if (!promptLocator.isVisible()) {
			throw new AssertionError("Prompt '" + prompt + "' is not present in the sidebar history.");
		}
		promptLocator.hover();
	}

	@Step("Click delete icon for sidebar history item '{prompt}'")
	public static void clickDeleteIconForSidebarHistoryItem(Page page, String prompt) {
		Locator deleteIconLocator = page.locator(PROMPT_DELETE_BUTTON_XPATH.replace("{prompt}", prompt));
		AICorePageUtils.waitFor(deleteIconLocator);
		if (!deleteIconLocator.isVisible()) {
			throw new AssertionError("Delete icon for prompt '" + prompt + "' is not visible in the sidebar history.");
		}
		deleteIconLocator.click();
	}

	@Step("Verify prompt not present in sidebar history '{prompt}'")
	public static void verifyPromptNotPresentInSidebarHistory(Page page, String prompt) {
		Locator promptLocator = page.locator(NO_PROMPT_EXIST_XPATH);
		AICorePageUtils.waitFor(promptLocator);
		if (!promptLocator.isVisible()) {
			throw new AssertionError("Prompt '" + prompt + "' is still present in the sidebar history.");
		}
	}

	@Step("Verify sidebar state")
	public static void verifySidebarState(Page page, boolean state) {
		Locator sidebar = page.locator(SIDEBAR_XPATH);
		AICorePageUtils.waitFor(sidebar);
		boolean isVisible = sidebar.isVisible();
		if (state && !isVisible) {
			throw new AssertionError("Expected sidebar to be visible, but it is not.");
		} else if (!state && isVisible) {
			throw new AssertionError("Expected sidebar to be hidden, but it is visible.");
		}
	}

	@Step("Wait for model response")
	public static void waitForModelResponse(Page page) {
		Locator spinner = page.locator(LOADING_SPINNER_XPATH);
		String attributeValue = spinner.getAttribute("aria-disabled");
		if (!attributeValue.equals("true")) {
			throw new AssertionError(
					"Timeout waiting for loading spinner to disappear. Response loading took too long.");
		}
	}

	@Step("Verify model response displayed")
	public static void verifyModelResponseDisplayed(Page page) {
		page.waitForTimeout(3000);
		Locator responseLocator = page.locator(RESPONSE_XPATH);
		AICorePageUtils.waitFor(responseLocator);
		if (!responseLocator.isVisible()) {
			throw new AssertionError("Model response/output is not generated.");
		}
	}

	
	@Step("Wait for model answer")
	public static String waitForModelAnswer(Page page) {
		page.waitForLoadState(LoadState.LOAD);
		Locator answer = page.locator(RESPONSE_XPATH).last();
		Locator tokenLimitError = page.getByText(TOKEN_LIMIT_ERROR_TEXT).first();
		answer.or(tokenLimitError).first()
				.waitFor(new Locator.WaitForOptions().setTimeout(MODEL_RESPONSE_TIMEOUT_MS));
		if (tokenLimitError.isVisible()) {
			throw new AssertionError("Playground returned an error instead of an answer: " + tokenLimitError.innerText());
		}
		assertThat(answer).not().isEmpty(new LocatorAssertions.IsEmptyOptions().setTimeout(MODEL_RESPONSE_TIMEOUT_MS));
		return answer.innerText().trim();
	}

	@Step("Click on toolbox dropdown")
	public static void clickOnToolboxDropdown(Page page) {
		Locator addMcpToolLocator = page.locator(ADD_MCP_TOOL_XPATH);
		if (!addMcpToolLocator.isVisible()) {
			throw new AssertionError("Add MCP Tool button is not visible.");
		}
		addMcpToolLocator.click();
	}

	@Step("Click on knowledge dropdown")
	public static void clickOnKnowledgeDropdown(Page page) {
		Locator addKnowledgeToolLocator = page.locator(ADD_KNOWLEDGE_TOOL_XPATH);
		if (!addKnowledgeToolLocator.isVisible()) {
			throw new AssertionError("Add Knowledge Tool button is not visible.");
		}
		addKnowledgeToolLocator.click();
	}

	@Step("Save added knowledge list")
	public static void saveAddedKnowledgeList(Page page) {
		Locator SaveMcpToolLocator = page.locator(SAVE_BUTTON_XPATH);
		if (!SaveMcpToolLocator.isVisible()) {
			throw new AssertionError("Save Knowledge button is not visible.");
		}
		SaveMcpToolLocator.click();
	}

	@Step("Save added mcplist")
	public static void saveAddedMCPList(Page page) {
		Locator SaveMcpToolLocator = page.locator(SAVE_BUTTON_XPATH);
		if (!SaveMcpToolLocator.isVisible()) {
			throw new AssertionError("Save MCP button is not visible.");
		}
		SaveMcpToolLocator.click();
	}

	@Step("Click overify mcpapp visible in available tools '{modelName}'")
	public static void clickOverifyMCPAppVisibleInAvailableTools(Page page, String modelName) {
		Locator MCPToolLocator = page.locator(MCP_CHECKBOX_XPATH.replace("{MCP}", modelName)).first();
		String beforeState = MCPToolLocator.getAttribute("data-state");
		AICorePageUtils.waitFor(MCPToolLocator);
		if (!MCPToolLocator.isVisible()) {
			throw new AssertionError("MCP Tool is not visible.");
		}
		if (beforeState.equals("checked")) {
			throw new AssertionError("MCP Tool '" + modelName + "' is already selected.");
		}
		MCPToolLocator.click();
		page.waitForTimeout(600);
		String afterState = MCPToolLocator.getAttribute("data-state");
		if (!afterState.equals("checked")) {
			throw new AssertionError("MCP Tool '" + modelName + "' is not selected.");
		}
	}

	@Step("Click verify knowledge visible in available tools '{knowledgeName}'")
	public static void clickVerifyKnowledgeVisibleInAvailableTools(Page page, String knowledgeName) {
		Locator KnowledgeToolLocator = page.locator(KNOWLEDGE_CHECKBOX_XPATH.replace("{KNOWLEDGE}", knowledgeName))
				.first();
		String beforeState = KnowledgeToolLocator.getAttribute("data-state");
		AICorePageUtils.waitFor(KnowledgeToolLocator);
		if (!KnowledgeToolLocator.isVisible()) {
			throw new AssertionError("Knowledge Tool is not visible.");
		}
		if (beforeState.equals("checked")) {
			throw new AssertionError("Knowledge Tool '" + knowledgeName + "' is already selected.");
		}
		KnowledgeToolLocator.click();
		page.waitForTimeout(600);
		String afterState = KnowledgeToolLocator.getAttribute("data-state");
		if (!afterState.equals("checked")) {
			throw new AssertionError("Knowledge Tool '" + knowledgeName + "' is not selected.");
		}
	}

	@Step("Delete added mcpmodel mcpsection '{modelName}'")
	public static void deleteAddedMCPModelMCPSection(Page page, String modelName) {
		Locator MCPListToolLocator = page.locator(MCP_DELETED_LIST_XPATH.replace("{MCP}", modelName));
		Locator MCPToolLocator = page.locator(MCP_DELETE_XPATH.replace("{MCP}", modelName));
		if (MCPListToolLocator.isVisible()) {
			MCPListToolLocator.hover();
			MCPToolLocator.click();
			page.waitForTimeout(600);

		}
	}

	@Step("Delete added knowledge model knowledge section '{knowledgeName}'")
	public static void deleteAddedKnowledgeModelKnowledgeSection(Page page, String knowledgeName) {
		Locator knowledgeListToolLocator = page.locator(KNOWLEDGE_LIST_XPATH);
		Locator knowledgeToolLocator = page.locator(KNOWLEDGE_DELETE_XPATH.replace("{KNOWLEDGE}", knowledgeName));
		if (knowledgeListToolLocator.isVisible()) {
			knowledgeListToolLocator.hover();
			knowledgeToolLocator.click();
			page.waitForTimeout(600);

		}
	}

	@Step("Verify mcpmodel removed mcpsection '{modelName}'")
	public static void verifyMCPModelRemovedMCPSection(Page page, String modelName) {
		Locator MCPListToolMessage = page.locator(MCP_LIST_MESSAGE_XPATH);
		AICorePageUtils.waitFor(MCPListToolMessage);
		String expectedMessage = "No Toolbox Found";
		String actualMessage = MCPListToolMessage.textContent();
		if (!actualMessage.equals(expectedMessage)) {
			throw new AssertionError("Expected message: '" + expectedMessage + "', but found: '" + actualMessage + "'");
		}

	}

	@Step("Verify mcpremoved toolbox section '{MCPName}'")
	public static void verifyMCPRemovedToolboxSection(Page page, String MCPName) {
		Locator MCPListToolMessage = page.locator(MCP_LIST_MESSAGE_XPATH);
		AICorePageUtils.waitFor(MCPListToolMessage);
		String expectedMessage = "No Toolbox Found";
		String actualMessage = MCPListToolMessage.textContent();
		if (!actualMessage.equals(expectedMessage)) {
			throw new AssertionError("Expected message: '" + expectedMessage + "', but found: '" + actualMessage + "'");
		}

	}

	@Step("Verify knowledge removed knowledge section '{knowledgeName}'")
	public static void verifyKnowledgeRemovedKnowledgeSection(Page page, String knowledgeName) {
		Locator knowledgeListToolMessage = page.locator(KNOWLEDGE_LIST_MESSAGE_XPATH);
		AICorePageUtils.waitFor(knowledgeListToolMessage);
		String expectedMessage = "No Knowledge Found";
		String actualMessage = knowledgeListToolMessage.textContent();
		if (!actualMessage.equals(expectedMessage)) {
			throw new AssertionError("Expected message: '" + expectedMessage + "', but found: '" + actualMessage + "'");
		}

	}

	@Step("Search and select mcpmodel '{modelName}'")
	public static void searchAndSelectMCPModel(Page page, String modelName) {
		Locator MCPToolLocator = page.locator(MCP_TOOL_XPATH.replace("{MCP}", modelName)).first();
		AICorePageUtils.waitFor(MCPToolLocator);
		String MCPName = MCPToolLocator.textContent();
		Locator MCPSearchBarLocator = page.locator(MCP_SEARCH_BAR_XPATH);
		AICorePageUtils.waitFor(MCPSearchBarLocator);
		MCPSearchBarLocator.fill(MCPName);
		page.waitForTimeout(600);
		Locator newMCPToolLocator = page.locator(MCP_CHECKBOX_XPATH.replace("{MCP}", modelName)).first();
		String beforeState = newMCPToolLocator.getAttribute("data-state");
		AICorePageUtils.waitFor(newMCPToolLocator);
		if (!newMCPToolLocator.isVisible()) {
			throw new AssertionError("MCP Tool is not visible.");
		}
		if (beforeState.equals("checked")) {
			throw new AssertionError("MCP Tool '" + modelName + "' is already selected.");
		}
		newMCPToolLocator.click();
		page.waitForTimeout(600);
		String afterState = newMCPToolLocator.getAttribute("data-state");
		if (!afterState.equals("checked")) {
			throw new AssertionError("MCP Tool '" + modelName + "' is not selected.");
		}
	}

	@Step("Verify added mcpapp selected list '{modelName}'")
	public static void verifyAddedMCPAppSelectedList(Page page, String modelName) {
		Locator MCPListToolLocator = page.locator(MCP_ADDED_XPATH.replace("{MCP}", modelName)).first();
		AICorePageUtils.waitFor(MCPListToolLocator);
		if (!MCPListToolLocator.isVisible()) {
			throw new AssertionError("MCP Tool is not added/visible in the selected list.");
		}
	}

	@Step("Verify added knowledge model knowledge section '{knowledgeName}'")
	public static void verifyAddedKnowledgeModelKnowledgeSection(Page page, String knowledgeName) {
		Locator knowledgeListToolLocator = page.locator(KNOWLEDGE_LIST_XPATH);
		AICorePageUtils.waitFor(knowledgeListToolLocator);
		if (!knowledgeListToolLocator.isVisible() && !knowledgeListToolLocator.textContent().contains(knowledgeName)) {
			throw new AssertionError("Knowledge Tool is not added/visible in the side list.");
		}
	}

	@Step("Verify added mcpmodel mcpsection '{modelName}'")
	public static void verifyAddedMCPModelMCPSection(Page page, String modelName) {
		Locator MCPListToolLocator = page.locator(MCP_LIST_XPATH.replace("{MCP}", modelName)).first();
		AICorePageUtils.waitFor(MCPListToolLocator);
		if (!MCPListToolLocator.isVisible()) {
			throw new AssertionError("MCP Tool is not added/visible in the side list.");
		}
	}

	@Step("Verify button is enabled '{buttonName}'")
	public static void verifyButtonIsEnabled(Page page, String buttonName) {
		Locator button = page.getByLabel(buttonName);
		if (!button.isEnabled()) {
			throw new AssertionError("Expected the button '" + buttonName + "' to be enabled, but it is disabled.");
		}
	}

	@Step("Verify button is disabled '{buttonName}'")
	public static void verifyButtonIsDisabled(Page page, String buttonName) {
		Locator button = page.getByLabel(buttonName);
		if (button.isEnabled()) {
			throw new AssertionError("Expected the button '" + buttonName + "' to be disabled, but it is enabled.");
		}
	}

	@Step("Click on open settings option button")
	public static void clickOnOpenSettingsOptionButton(Page page) {
		page.waitForTimeout(2000);
		Locator openSettingOption = page.locator(OPEN_SETTING_ICON_XPATH);
		openSettingOption.isVisible();
		openSettingOption.click();
	}

	@Step("Select option '{optionName}'")
	public static boolean selectOption(Page page, String optionName) {
		return page.getByText(optionName).isVisible();
	}
	
	private static Locator getFileTile(Page page, String fileType) {
	    return page.locator(String.format(
	        "//span[normalize-space()='%s']/ancestor::div[contains(@class,'group')][1]",
	        fileType.toLowerCase()
	    ));
	}

	@Step("Verify uploaded file '{fileType}'")
	public static String verifyUploadedFile(Page page, String fileType) {
	    Locator fileTile = getFileTile(page, fileType);
	    AICorePageUtils.waitFor(fileTile);
	    fileTile.hover();

	    Locator tooltip = page.getByRole(AriaRole.TOOLTIP);
	    AICorePageUtils.waitFor(tooltip);
	    return tooltip.innerText().trim();
	}

	@Step("Upload file in playgrounds '{fileName}'")
	public static void uploadFileInPlaygrounds(Page page, String fileName) {
		uploadFileInPlaygrounds(page, Paths.get(System.getProperty("user.dir"), "src", "test", "resources", "data", fileName));
	}

	@Step("Upload file in playgrounds")
	public static void uploadFileInPlaygrounds(Page page, Path filePath) {
			FileChooser fileChooser = page.waitForFileChooser(() -> {
			    page.getByRole(
			        AriaRole.MENUITEM,
			        new Page.GetByRoleOptions().setName("Add Documents")
			    ).click();
			});

			fileChooser.setFiles(filePath);
	}

	@Step("Expand the sidebar if it is collapsed")
	public static void openSideBar(Page page) {
		Locator collapsedSidebar = page.locator("//div[@data-slot='sidebar'][@data-state='collapsed']");
		Locator sidebar = page.locator("//button[@data-slot='sidebar-trigger']");
		if (collapsedSidebar.count() > 0) {
			sidebar.click();
		}
	}

	@Step("Open the tour with 'Take a Tour'")
	public static void launchTour(Page page) {
		// 'Take a Tour' is hidden while the sidebar is collapsed
		openSideBar(page);
		Locator nextTourButton = page.locator("//button[@data-tour='tour-take-tour']");
		nextTourButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));
		nextTourButton.click();
	}

	@Step("Skip the tour")
	public static void skipTourButton(Page page) {
		Locator skipTourButton = page.locator("//button[text()='Skip']");
		skipTourButton.click();
		AICorePageUtils.assertWithScreenshot(page, "tour popup is closed",
				() -> assertThat(skipTourButton).hasCount(0));
	}

	@Step("Click 'Next' in the tour")
	public static void nextTourButton(Page page) {
		page.locator("//button[text()='Next']").click();
	}

	@Step("Verify tour step {step} of {total}")
	public static void assertTourStep(Page page, int step, int total) {
		AICorePageUtils.assertWithScreenshot(page, "tour step " + step + " of " + total,
				() -> assertThat(tourStepCounter(page))
						.hasText(Pattern.compile("^\\s*" + step + "\\s*/\\s*" + total + "\\s*$")));
	}

	private static Locator tourStepCounter(Page page) {
		// the tour popup shows the counter as '<current> / <total>', e.g. '1 / 9'
		return page.getByText(Pattern.compile("^\\s*\\d+\\s*/\\s*\\d+\\s*$")).first();
	}

	@Step("Read the total number of tour steps")
	public static int getTotalSteps(Page page) {
		Locator totalStepsLocator = tourStepCounter(page);
		AICorePageUtils.waitFor(totalStepsLocator);
		String totalStepsText = totalStepsLocator.textContent().split("/")[1].trim();
		try {
			return Integer.parseInt(totalStepsText);
		} catch (NumberFormatException e) {
			throw new AssertionError("Failed to parse total steps from text: '" + totalStepsText + "'", e);
		}
	}
	@Step("Close the tour if it opens automatically")
	public static void closeTourButton(Page page) {
		Locator closeTourButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close tour"));
		try {
			closeTourButton.waitFor(new Locator.WaitForOptions().setTimeout(3000));
			if (closeTourButton.isVisible()) {
				closeTourButton.click();
			}
		} catch (Exception e) {
			// Tour button may not appear — safe to ignore
		}
	}

	@Step("Click on add files button")
	public static void clickOnAddFilesButton(Page page) {
		Locator addFilesButton = page.getByRole(AriaRole.BUTTON,
				new Page.GetByRoleOptions().setName("Add files, agents, and more"));
		AICorePageUtils.waitFor(addFilesButton);
		if (addFilesButton.isVisible()) {
			addFilesButton.click();
		}
	}

	private static Locator promptBox(Page page) {
		return page.locator(PROMPT_BOX_SELECTOR);
	}

	private static Locator allChatsPanel(Page page) {
		return page.locator("main");
	}

	private static Locator chatRow(Page page, String chatId) {
		return allChatsPanel(page).locator(CHAT_ROW_SELECTOR)
				.filter(new Locator.FilterOptions().setHasText(chatId)).first();
	}

	@Step("Start a new chat")
	public static void clickOnNewChat(Page page) {
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("New Chat")).click();
		AICorePageUtils.waitFor(promptBox(page));
	}

	@Step("Open All chats")
	public static void openAllChats(Page page) {
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("chats").setExact(true)).click();
		assertThat(page.getByText(ALL_CHATS_SUBTITLE)).isVisible();
	}

	@Step("Select model '{modelName}' in the model picker")
	public static void selectChatModel(Page page, String modelName) {
		page.locator(MODEL_PICKER_SELECTOR).first().click();
		Locator search = page.getByRole(AriaRole.DIALOG).getByRole(AriaRole.COMBOBOX);
		AICorePageUtils.waitFor(search);
		search.fill(modelName);
		Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(modelName)).first();
		AICorePageUtils.waitFor(option);
		option.click();
		assertThat(page.locator(MODEL_PICKER_SELECTOR).first()).containsText(modelName);
	}

	@Step("Verify model '{modelName}' is shown in the model picker")
	public static void verifyChatModelSelected(Page page, String modelName) {
		assertThat(page.locator(MODEL_PICKER_SELECTOR).first()).containsText(modelName);
	}

	@Step("Get prompt text")
	public static String getPromptText(Page page) {
		return promptBox(page).innerText().trim();
	}

	@Step("Clear the prompt box")
	public static void clearPrompt(Page page) {
		promptBox(page).click();
		page.keyboard().press("ControlOrMeta+A");
		page.keyboard().press("Delete");
	}

	@Step("Paste a long text into the prompt box")
	public static void pastePrompt(Page page, String text) {
		promptBox(page).click();
		page.keyboard().insertText(text);
	}

	@Step("Click Optimize Prompt and wait for the prompt to be rewritten")
	public static void optimizePrompt(Page page, String roughPrompt) {
		page.getByLabel(OPTIMIZE_PROMPT_BUTTON).click();
		assertThat(promptBox(page)).not().hasText(roughPrompt);
	}

	@Step("Click Record")
	public static void clickOnRecordButton(Page page) {
		Locator record = page.getByLabel(RECORD_BUTTON);
		AICorePageUtils.waitFor(record);
		record.click();
	}

	@Step("Verify a microphone message is shown")
	public static void verifyMicrophoneMessageShown(Page page) {
		assertThat(page.getByText(MICROPHONE_MESSAGE).first()).isVisible();
	}

	@Step("Verify an error message is shown")
	public static void verifyErrorMessageShown(Page page) {
		assertThat(page.getByText(ERROR_MESSAGE).first()).isVisible();
	}

	@Step("Verify the page shows no unhandled application error")
	public static void verifyNoApplicationError(Page page) {
		assertThat(page.getByText(APPLICATION_ERROR)).hasCount(0);
	}

	@Step("Verify the prompt box is still usable")
	public static void verifyPromptBoxUsable(Page page) {
		clearPrompt(page);
		enterPromptInTextarea(page, "usable");
		verifyButtonIsEnabled(page, "Ask the AI");
		clearPrompt(page);
	}

	@Step("Get answer count")
	public static int getAnswerCount(Page page) {
		return page.locator(RESPONSE_XPATH).count();
	}

	@Step("Verify the chat shows {expected} answers")
	public static void verifyAnswerCount(Page page, int expected) {
		assertThat(page.locator(RESPONSE_XPATH)).hasCount(expected,
				new LocatorAssertions.HasCountOptions().setTimeout(MODEL_RESPONSE_TIMEOUT_MS));
	}

	/** Like {@link #waitForModelAnswer}, but ignores the answers that were already in the chat. */
	@Step("Wait for new model answer")
	public static String waitForNewModelAnswer(Page page, int previousAnswerCount) {
		Locator answers = page.locator(RESPONSE_XPATH);
		Locator tokenLimitError = page.getByText(TOKEN_LIMIT_ERROR_TEXT).first();
		long deadline = System.currentTimeMillis() + (long) MODEL_RESPONSE_TIMEOUT_MS;
		while (answers.count() <= previousAnswerCount) {
			if (tokenLimitError.isVisible()) {
				throw new AssertionError(
						"Playground returned an error instead of an answer: " + tokenLimitError.innerText());
			}
			if (System.currentTimeMillis() > deadline) {
				throw new AssertionError("No new answer was shown within " + (long) MODEL_RESPONSE_TIMEOUT_MS + " ms.");
			}
			page.waitForTimeout(500);
		}
		return waitForModelAnswer(page);
	}

	@Step("Get answer text")
	public static String getAnswerText(Page page, int index) {
		return page.locator(RESPONSE_XPATH).nth(index).innerText().trim();
	}

	@Step("Verify no unsafe content from the prompt was executed or injected")
	public static void verifyScriptNotExecuted(Page page, String flagName) {
		Object flag = page.evaluate("name => window[name]", flagName);
		if (flag != null) {
			throw new AssertionError("Script from the prompt was executed (window." + flagName + " is set).");
		}
		assertThat(page.locator("main img[onerror], main script")).hasCount(0);
	}

	@Step("Verify {expected} uploaded file tile(s) of type '{fileType}' are shown")
	public static void verifyFileTileCount(Page page, String fileType, int expected) {
		assertThat(getFileTile(page, fileType)).hasCount(expected);
	}

	@Step("Verify a message says the attachment was rejected")
	public static void verifyAttachmentRejectedMessageShown(Page page) {
		assertThat(page.getByText(ATTACHMENT_REJECTED_MESSAGE).first()).isVisible();
	}

	@Step("Verify the secret is not shown anywhere on the page")
	public static void verifySecretNotShown(Page page, String secret) {
		assertThat(page.locator("body")).not().containsText(secret);
	}

	@Step("Verify the prompt is not sent")
	public static void verifyPromptIsNotSent(Page page) {
		Locator ask = page.getByLabel(ASK_BUTTON_LABEL);
		if (ask.isEnabled()) {
			ask.click();
			page.waitForTimeout(1000);
		}
		assertThat(page).not().hasURL(ROOM_URL);
		assertThat(promptBox(page)).isVisible();
	}

	@Step("Verify the session was ended and no chat data is shown")
	public static void verifyRedirectedToLogin(Page page) {
		assertThat(page).hasURL(Pattern.compile(".*login.*"));
		assertThat(promptBox(page)).hasCount(0);
	}

	@Step("Verify the tour has steps")
	public static void verifyTourHasSteps(Page page) {
		int totalSteps = getTotalSteps(page);
		if (totalSteps <= 0) {
			throw new AssertionError("Total steps in the tour should be greater than 0 but were " + totalSteps);
		}
	}

	@Step("Expand or collapse the sidebar")
	public static void toggleSidebar(Page page) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Toggle Sidebar")).first().click();
	}

	@Step("Verify the sidebar is {expanded}")
	public static void verifySidebarExpanded(Page page, boolean expanded) {
		assertThat(page.locator(SIDEBAR_SELECTOR).first()).hasAttribute("data-state",
				expanded ? "expanded" : "collapsed");
	}

	@Step("Click Go Home")
	public static void clickOnGoHome(Page page) {
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Go Home")).click();
		page.waitForURL(Pattern.compile(".*#/$"));
	}

	@Step("Open the user menu and verify its actions")
	public static void verifyUserMenu(Page page) {
		openSideBar(page);
		Locator userItem = page.locator(SIDEBAR_FOOTER_ITEM_SELECTOR).last();
		AICorePageUtils.waitFor(userItem);
		String userName = userItem.innerText().replaceAll("\\s+", " ").trim();
		userItem.click();
		assertThat(page.getByRole(AriaRole.MENU, new Page.GetByRoleOptions().setName(userName))).isVisible();
		for (String action : USER_MENU_ACTIONS) {
			assertThat(page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions().setName(action))).isVisible();
		}
		page.keyboard().press("Escape");
	}

	@Step("Search the sidebar chats for '{text}'")
	public static void searchSidebarChats(Page page, String text) {
		openSideBar(page);
		Locator search = page.locator(SIDEBAR_SELECTOR).first().getByRole(AriaRole.TEXTBOX,
				new Locator.GetByRoleOptions().setName("Search"));
		AICorePageUtils.waitFor(search);
		search.fill(text);
	}

	@Step("Verify the sidebar shows no chat for the search")
	public static void verifySidebarHasNoChats(Page page) {
		assertThat(page.getByText(NO_ROOMS_TEXT)).isVisible();
	}

	@Step("Search All chats for '{text}'")
	public static void searchAllChats(Page page, String text) {
		Locator search = allChatsPanel(page).getByRole(AriaRole.TEXTBOX,
				new Locator.GetByRoleOptions().setName("Search"));
		AICorePageUtils.waitFor(search);
		search.fill(text);
	}

	@Step("Verify All chats shows the empty state")
	public static void verifyNoChatsFound(Page page) {
		assertThat(page.getByText(NO_CHATS_TEXT)).isVisible();
	}

	@Step("Verify chat '{chatId}' is listed in All chats")
	public static void verifyChatListed(Page page, String chatId) {
		assertThat(chatRow(page, chatId)).isVisible();
	}

	@Step("Verify chat '{chatId}' is not listed in All chats")
	public static void verifyChatNotListed(Page page, String chatId) {
		assertThat(allChatsPanel(page).getByText(chatId)).hasCount(0);
	}

	@Step("Verify chat '{olderChatId}' is listed below chat '{newerChatId}'")
	public static void verifyChatOrder(Page page, String newerChatId, String olderChatId) {
		String list = allChatsPanel(page).innerText();
		int newer = list.indexOf(newerChatId);
		int older = list.indexOf(olderChatId);
		if (newer < 0 || older < 0 || newer > older) {
			throw new AssertionError("Expected chat " + newerChatId + " before chat " + olderChatId
					+ " in All chats, but the list is: " + list);
		}
	}

	@Step("Open chat '{chatId}' from All chats")
	public static void openChatFromAllChats(Page page, String chatId) {
		Locator row = chatRow(page, chatId);
		AICorePageUtils.waitFor(row);
		row.click();
		page.waitForURL(Pattern.compile(".*#/room/.*"));
	}

	@Step("Click delete for chat '{chatId}' in All chats")
	public static void clickOnDeleteChat(Page page, String chatId) {
		Locator row = chatRow(page, chatId);
		AICorePageUtils.waitFor(row);
		row.hover();
		row.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(DELETE_BUTTON_NAME)).click();
	}

	@Step("Confirm the chat deletion")
	public static void confirmChatDeletion(Page page) {
		Locator confirm = confirmationDialog(page)
				.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(CONFIRM_DELETE_NAME));
		AICorePageUtils.waitFor(confirm);
		confirm.click();
	}

	@Step("Cancel the chat deletion")
	public static void cancelChatDeletion(Page page) {
		Locator cancel = confirmationDialog(page)
				.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(CANCEL_NAME));
		AICorePageUtils.waitFor(cancel);
		cancel.click();
		assertThat(confirmationDialog(page)).hasCount(0);
	}

	private static Locator confirmationDialog(Page page) {
		return page.getByRole(AriaRole.ALERTDIALOG).or(page.getByRole(AriaRole.DIALOG));
	}
}