package aicore.utils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

import com.microsoft.playwright.FileChooser;
import com.microsoft.playwright.Keyboard;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.assertions.LocatorAssertions;
import io.qameta.allure.Step;

public class PlaygroundPageUtils {

	private static final String PLAYGROUND_APP_BUTTON_TEXT = "Launch Playground";
	private static final String PLACEHOLDER_PROMPT_XPATH = "//div//div[contains(text(),'{prompt}')]";
	/** The composer's editor */
	private static final String PROMPT_INPUT_NAME = "Enter text";
	private static final String SEARCH_PLACEHOLDER = "Search";
	private static final String REMOVE_BUTTON_PREFIX = "Remove ";
	// Settings panel of the chat's Workspace sidebar, opened with the "/settings" slash command
	private static final String SETTINGS_SLASH_COMMAND = "/settings";
	/**
	 * The slash menu's Settings panel command, named by its label and description ("Settings This room's
	 * model, instructions, knowledge, and tools")
	 */
	private static final Pattern SETTINGS_SLASH_OPTION_NAME = Pattern.compile("^Settings(?![a-z])");
	private static final String SETTINGS_PANEL_TITLE = "Settings";
	/** Panel tab is named "Settings Close Settings" */
	private static final Pattern SETTINGS_PANEL_NAME_PATTERN = Pattern.compile("^" + SETTINGS_PANEL_TITLE + "\\b");
	private static final String MODEL_LABEL = "Model";
	private static final String INSTRUCTIONS_LABEL = "Instructions";
	private static final String INSTRUCTIONS_PLACEHOLDER = "Update Instructions";
	/** Only shown when the enableTemperature feature flag is on; label reads "Temperature (0.30)" */
	/** Model picker (EngineSelect) popover */
	private static final String POPOVER_CONTENT_CSS = "[data-slot='popover-content']";
	// Knowledge / Tools sections of the Settings panel: regions named "Knowledge {count}" / "Tools {count}"
	private static final Pattern KNOWLEDGE_SECTION_NAME_PATTERN = Pattern.compile("^Knowledge\\b");
	private static final Pattern TOOLS_SECTION_NAME_PATTERN = Pattern.compile("^Tools\\b");
	private static final String ADD_KNOWLEDGE_BUTTON_NAME = "Add Knowledge";
	private static final String ADD_TOOLS_BUTTON_NAME = "Add Tools";
	private static final String NO_KNOWLEDGE_MESSAGE = "No Knowledge selected.";
	// "Configure your chat" dialog (Knowledge / Toolboxes tabs) opened by Add Knowledge / Add Tools
	private static final String CONFIGURE_CHAT_DIALOG_NAME = "Configure your chat";
	private static final String SAVE_BUTTON_NAME = "Save";
	private static final String CREATE_WORKSPACE_XPATH = "//button[text()='Create an Agent']";
	private static final String CARD_TITLE_XPATH = "//div[@data-slot='card-title']";
	/** The chat's agent in the "Add to your chat" menu */
	private static final String WORKSPACE_PROFILE_XPATH = "//div[@role='menuitem']//span[normalize-space(text())='Agent: {workspaceName}']";
	// agents (were workspaces): My Agents list (#/agent), agent page (#/agent/{id}) and its new/edit form
	private static final String AGENTS_NAV_LINK_CSS = "a[aria-label='agent']";
	private static final String WORKSPACE_NAME_INPUT_PLACEHOLDER = "Enter a name";
	private static final String WORKSPACE_DESCRIPTION_INPUT_PLACEHOLDER = "Enter description";
	/** "Create" on the new agent form, "Save" on the edit agent form */
	private static final String WORKSPACE_CREATE_OR_SAVE_CSS = "[data-testid='workspace-new-page--create-btn'], [data-testid='workspace-edit-page--save-btn']";
	private static final String WORKSPACE_EDIT_BUTTON_DATA_TESTID = "workspace-detail-page--edit-btn";
	private static final String WORKSPACE_DELETE_BUTTON_DATA_TESTID = "workspace-detail-page--delete-btn";
	private static final String WORKSPACE_CONFIRM_DELETE_BUTTON_DATA_TESTID = "workspace-detail-page--confirm-delete-btn";
	private static final String WORKSPACE_CARD_XPATH = "//div[@data-slot='card'][.//div[@data-slot='card-title' and normalize-space(text())='{workspaceName}']]";
	private static final String WORKSPACE_NEW_CHAT_BUTTON_NAME = "New Chat";
	/** The navigation rail's toggle: "Open navigation" while the sidebar is closed, "Close sidebar" while open */
	private static final String SIDEBAR_TOGGLE_XPATH = "//button[@aria-label='Open navigation' or @aria-label='Close sidebar']";
	private static final String OPEN_SIDEBAR_BUTTON_XPATH = "//button[@aria-label='Open navigation']";
	private static final String RESPONSE_XPATH = "//div[@data-slot='markdown']";
	private static final String STOP_RESPONSE_BUTTON_NAME = "Stop the response";
	private static final double MODEL_RESPONSE_TIMEOUT = 120000;
	// "+" (Add to your chat) menu of the prompt input
	private static final String ADD_TO_CHAT_BUTTON_NAME = "Add to your chat";
	private static final String ATTACH_FILES_MENU_ITEM_NAME = "Attach Files";
	// tour
	private static final String USER_MENU_TRIGGER_XPATH = "//*[@data-tour='tour-take-tour']";
	private static final String TAKE_TOUR_MENU_ITEM_NAME = "Take a Tour";
	private static final Pattern TOUR_STEP_COUNTER_PATTERN = Pattern.compile("^\\s*\\d+ / \\d+\\s*$");
	private static final String ALL_CHATS_SUBTITLE = "Browse, search, and clean up your chats.";
	private static final Pattern APPLICATION_ERROR = Pattern.compile("Unexpected Application Error|Something went wrong|Uncaught", Pattern.CASE_INSENSITIVE);
	private static final String ASK_BUTTON_LABEL = "Ask the AI";
	private static final String CHAT_ROW_SELECTOR = "li, tr, [role='row'], [data-slot='card']";
	private static final Pattern CONFIRM_DELETE_NAME = Pattern.compile("^(delete|confirm|yes|remove)", Pattern.CASE_INSENSITIVE);
	private static final String[] USER_MENU_ACTIONS = { "Light", "English", "Log out" };
	private static final Pattern DELETE_BUTTON_NAME = Pattern.compile("delete|remove|trash", Pattern.CASE_INSENSITIVE);
	private static final String MODEL_PICKER_SELECTOR = "[data-tour='tour-model']";
	private static final double MODEL_RESPONSE_TIMEOUT_MS = 120_000;
	private static final String NO_CHATS_TEXT = "No chats found";
	private static final String NO_ROOMS_TEXT = "No rooms found";
	private static final String PROMPT_BOX_SELECTOR = "[data-lexical-editor='true']";
	private static final Pattern ROOM_URL = Pattern.compile(".*#/room/.*");
	private static final String SIDEBAR_FOOTER_ITEM_SELECTOR = "[data-slot='sidebar-footer'] [data-slot='sidebar-menu-item']";
	private static final String SIDEBAR_SELECTOR = "[data-slot='sidebar']";
	private static final String TOKEN_LIMIT_ERROR_TEXT = "Token limit exceeded";
	private static final String WORKSPACE_CHAT_CHIP_XPATH = "//button[@title='{workspaceName}']";
	private static final String ASK_XPATH = "//span[text()='Ask']";
	private static final Pattern ATTACHMENT_REJECTED_MESSAGE = Pattern.compile("not supported|unsupported|invalid|empty|rejected|not allowed|too large|error", Pattern.CASE_INSENSITIVE);
	private static final Pattern CANCEL_NAME = Pattern.compile("^(cancel|no)", Pattern.CASE_INSENSITIVE);
	private static final Pattern ERROR_MESSAGE = Pattern.compile("error|exceeded|failed|unable|invalid|unavailable|limit|too long|maximum", Pattern.CASE_INSENSITIVE);
	private static final String MAX_TOKEN_INPUT_XPATH = "//*[text()='Max Token']//../../input";
	private static final Pattern MICROPHONE_MESSAGE = Pattern.compile("microphone|permission|not allowed|denied", Pattern.CASE_INSENSITIVE);
	private static final String OPTIMIZE_PROMPT_BUTTON = "Optimize Prompt";
	private static final String RECORD_BUTTON = "Record the Model";
	private static final String SETTINGS_XPATH = "//span[text()='Open Settings']";
	private static final String TEMPERATURE_INPUT_XPATH = "//label[contains(text(),'Temperature')]";

	public static void clickOnPlaygroundAppButton(Page page) {
		Locator anchor = page.getByText(PLAYGROUND_APP_BUTTON_TEXT);
		CommonUtils.removeTargetAttribute(anchor);
		anchor.click();
		page.waitForLoadState(LoadState.NETWORKIDLE);
	}


	public static void verifyTextareaPlaceholder(Page page, String placeholder) {
		Locator textarea = page.locator(PLACEHOLDER_PROMPT_XPATH.replace("{prompt}", placeholder)).first();
		AICorePageUtils.waitFor(textarea);
		if (!textarea.isVisible()) {
			throw new AssertionError("Expected placeholder: " + placeholder + ", but found: " + textarea.textContent());
		}
	}

	public static void clickOnWorkspaceButton(Page page) {
		Locator workspaceButton = page.locator(AGENTS_NAV_LINK_CSS);
		AICorePageUtils.waitFor(workspaceButton);
		if (workspaceButton.isEnabled()) {
			workspaceButton.click();
		} else {
			throw new AssertionError("The 'Workspace' button is disabled and cannot be clicked.");
		}
	}

	public static void clickOnCreateNewWorkspaceButton(Page page) {
		Locator createNewWorkspaceButton = page.locator(CREATE_WORKSPACE_XPATH);
		AICorePageUtils.waitFor(createNewWorkspaceButton);
		waitForEnabledState(createNewWorkspaceButton, true);
		if (createNewWorkspaceButton.isEnabled()) {
			createNewWorkspaceButton.click();
		} else {
			throw new AssertionError("The 'Create New Workspace' button is disabled and cannot be clicked.");
		}
	}

	/** "Create" (new agent) or "Save" (edit agent); opens the agent's page */
	public static void clickOnNewCreateWorkspaceButton(Page page) {
		Locator createButton = page.locator(WORKSPACE_CREATE_OR_SAVE_CSS);
		assertThat(createButton).isEnabled();
		createButton.click();
		page.waitForURL(Pattern.compile("#/agent/[^/]+$"));
	}

	public static void verifyWorkspaceCreatedWithDescription(Page page, String workspaceName, String description) {
		Locator createdWorkspace = page.locator("//div[text()='" + workspaceName + "']");
		AICorePageUtils.waitFor(createdWorkspace);
		if (!createdWorkspace.isVisible()) {
			throw new AssertionError("Workspace '" + workspaceName + "' is not created.");
		}
		Locator workspaceDescription = page.locator("//div[text()='" + workspaceName + "']");
		if (!workspaceDescription.isVisible()) {
			throw new AssertionError(
					"Expected description: " + description + ", but found: " + workspaceDescription.textContent());
		}
	}

	public static void selectWorkspaceFromList(Page page, String workspaceName) {
		Locator workspace = page.locator("//div[text()='" + workspaceName + "']");
		if (workspace.isEnabled()) {
			workspace.click();
		} else {
			throw new AssertionError("The workspace '" + workspaceName + "' is disabled and cannot be selected.");
		}
	}

	/** "New Chat" on the agent's card in the My Agents list */
	public static void selectWorkspaceChatFromList(Page page, String workspaceName) {
		Locator newChat = page.locator(WORKSPACE_CARD_XPATH.replace("{workspaceName}", workspaceName))
				.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(WORKSPACE_NEW_CHAT_BUTTON_NAME));
		AICorePageUtils.waitFor(newChat);
		newChat.click();
	}

	public static void verifyWorkspaceSelectedInList(Page page, String workspaceName) {
		Locator selectedWorkspace = page.locator("//div[text()='" + workspaceName + "']");
		AICorePageUtils.waitFor(selectedWorkspace);
		if (!selectedWorkspace.isVisible()) {
			throw new AssertionError("Workspace '" + workspaceName + "' is not selected in the list.");
		}
	}

	/** Deletes the agent whose page is open */
	public static void clickOnDeleteWorkspaceButton(Page page) {
		Locator deleteButton = page.getByTestId(WORKSPACE_DELETE_BUTTON_DATA_TESTID);
		AICorePageUtils.waitFor(deleteButton);
		deleteButton.click();
		Locator confirm = page.getByTestId(WORKSPACE_CONFIRM_DELETE_BUTTON_DATA_TESTID);
		AICorePageUtils.waitFor(confirm);
		confirm.click();
	}

	/** Opens the edit form of the agent whose page is open */
	public static void clickOnEditWorkspaceButton(Page page) {
		Locator editButton = page.getByTestId(WORKSPACE_EDIT_BUTTON_DATA_TESTID);
		AICorePageUtils.waitFor(editButton);
		editButton.click();
	}

	/** Search box of the My Agents list (the collapsed sidebar has a hidden one too) */
	private static Locator getAgentsSearchBox(Page page) {
		return page.getByPlaceholder(SEARCH_PLACEHOLDER, new Page.GetByPlaceholderOptions().setExact(true))
				.filter(new Locator.FilterOptions().setVisible(true));
	}

	/** After deleting, the My Agents list opens without the agent */
	public static void verifyWorkspaceDeleted(Page page, String workspaceName) {
		page.waitForURL(Pattern.compile("#/agent$"));
		AICorePageUtils.waitFor(getAgentsSearchBox(page));
		assertThat(page.locator(WORKSPACE_CARD_XPATH.replace("{workspaceName}", workspaceName))).hasCount(0);
	}

	public static void enterWorkspaceName(Page page, String workspaceName) {
		Locator nameInput = page.getByPlaceholder(WORKSPACE_NAME_INPUT_PLACEHOLDER);
		AICorePageUtils.waitFor(nameInput);
		nameInput.fill(workspaceName);
	}

	public static void enterWorkspaceDescription(Page page, String workspaceDescription) {
		Locator descriptionInput = page.getByPlaceholder(WORKSPACE_DESCRIPTION_INPUT_PLACEHOLDER);
		AICorePageUtils.waitFor(descriptionInput);
		descriptionInput.fill(workspaceDescription);
	}

	public static void searchWorkspace(Page page, String workspaceName) {
		Locator workspaceSearchBox = getAgentsSearchBox(page);
		AICorePageUtils.waitFor(workspaceSearchBox);
		workspaceSearchBox.fill(workspaceName);
		// the filtered result is awaited by verifyWorkspaceDisplayedInSearchResults (retrying hasCount)
	}

	public static void verifyWorkspaceDisplayedInSearchResults(Page page, String workspaceName) {
		Locator searchedWorkspace = page.locator(CARD_TITLE_XPATH);
		AICorePageUtils.waitFor(searchedWorkspace.first());
		assertThat(searchedWorkspace).hasCount(1);
		String workspaceTitle = searchedWorkspace.textContent().trim();
		if (!workspaceTitle.equals(workspaceName)) {
			throw new AssertionError(
					"Search function failed. Expected workspace: " + workspaceName + ", but found: " + workspaceTitle);
		}
	}

	public static void verifyWorkspaceSelectionInMenu(Page page, String workspaceName, String menuName) {
		Locator button = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(menuName).setExact(true));
		AICorePageUtils.waitFor(button);
		button.click();
		Locator workspaceProfile = page.locator(WORKSPACE_PROFILE_XPATH.replace("{workspaceName}", workspaceName));
		AICorePageUtils.waitFor(workspaceProfile);
		if (!workspaceProfile.isVisible()) {
			throw new AssertionError("did not select the correct workspace. Expected workspace: " + workspaceName
					+ ", but workspace profile is not visible.");
		}
	}

	public static void enterPromptInTextarea(Page page, String prompt) {
		Locator textarea = page.locator("//div[@role='textbox']//p");
		AICorePageUtils.waitFor(textarea);
		textarea.click();
		page.keyboard().type(prompt, new Keyboard.TypeOptions().setDelay(50));
	}

	public static void clickOnChatInterfaceButton(Page page, String buttonName) {
		Locator button = page.getByLabel(buttonName);
		waitForEnabledState(button, true);
		if (button.isEnabled()) {
			button.click();
		} else {
			throw new AssertionError("The button '" + buttonName + "' is disabled and cannot be clicked.");
		}
	}

	/** Opens the chat's Settings panel (Workspace sidebar) with the "/settings" slash command of the composer */
	public static void openSettingsPanel(Page page) {
		Locator prompt = page.getByRole(AriaRole.TEXTBOX,
				new Page.GetByRoleOptions().setName(PROMPT_INPUT_NAME).setExact(true));
		AICorePageUtils.waitFor(prompt);
		prompt.click();
		page.keyboard().type(SETTINGS_SLASH_COMMAND, new Keyboard.TypeOptions().setDelay(50));
		Locator command = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(SETTINGS_SLASH_OPTION_NAME));
		AICorePageUtils.waitFor(command);
		command.click();
		verifyConfigurationMenuIsOpened(page);
	}

	private static Locator getSettingsPanel(Page page) {
		return page.getByRole(AriaRole.TABPANEL, new Page.GetByRoleOptions().setName(SETTINGS_PANEL_NAME_PATTERN));
	}

	/** Model picker of the Settings panel (the composer has its own model picker) */
	private static Locator getModelDropdown(Page page) {
		return getSettingsPanel(page).getByRole(AriaRole.COMBOBOX,
				new Locator.GetByRoleOptions().setName(MODEL_LABEL).setExact(true));
	}

	private static Locator getModelDropdownPopover(Page page) {
		return page.locator(POPOVER_CONTENT_CSS).filter(new Locator.FilterOptions().setVisible(true));
	}

	private static Locator getModelOption(Page page, String modelName) {
		return getModelDropdownPopover(page).getByRole(AriaRole.OPTION)
				.filter(new Locator.FilterOptions().setHasText(modelName)).first();
	}

	/** Knowledge or Tools section of the Settings panel */
	private static Locator getSettingsSection(Page page, Pattern sectionName) {
		return getSettingsPanel(page).getByRole(AriaRole.REGION, new Locator.GetByRoleOptions().setName(sectionName));
	}

	/** "Configure your chat" dialog opened by Add Knowledge / Add Tools */
	private static Locator getConfigureChatDialog(Page page) {
		return page.getByRole(AriaRole.DIALOG,
				new Page.GetByRoleOptions().setName(CONFIGURE_CHAT_DIALOG_NAME).setExact(true));
	}

	/** Knowledge / toolbox card checkbox in the "Configure your chat" dialog, named after the item */
	private static Locator getConfigureChatCheckbox(Page page, String itemName) {
		return getConfigureChatDialog(page).getByRole(AriaRole.CHECKBOX,
				new Locator.GetByRoleOptions().setName(itemName).setExact(true)).first();
	}

	private static Locator getRemoveButton(Locator scope, String itemName) {
		return scope.getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(REMOVE_BUTTON_PREFIX + itemName).setExact(true));
	}

	private static void clickSettingsSectionButton(Page page, Pattern sectionName, String buttonName) {
		Locator button = getSettingsSection(page, sectionName).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(buttonName).setExact(true));
		AICorePageUtils.waitFor(button);
		button.click();
		AICorePageUtils.waitFor(getConfigureChatDialog(page));
	}

	/** Checks an item in the "Configure your chat" dialog, which must be unchecked before */
	private static void checkConfigureChatItem(Page page, String itemName) {
		Locator checkbox = getConfigureChatCheckbox(page, itemName);
		AICorePageUtils.waitFor(checkbox);
		assertThat(checkbox).not().isChecked();
		checkbox.check();
		assertThat(checkbox).isChecked();
	}

	private static void searchInConfigureChatDialog(Page page, String text) {
		Locator input = getConfigureChatDialog(page).getByPlaceholder(SEARCH_PLACEHOLDER,
				new Locator.GetByPlaceholderOptions().setExact(true));
		AICorePageUtils.waitFor(input);
		input.fill(text);
	}

	private static void saveConfigureChatDialog(Page page) {
		Locator dialog = getConfigureChatDialog(page);
		Locator save = dialog.getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(SAVE_BUTTON_NAME).setExact(true));
		assertThat(save).isEnabled();
		save.click();
		dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
	}

	private static void verifyItemInSettingsSection(Page page, Pattern sectionName, String itemName) {
		assertThat(getSettingsSection(page, sectionName).getByRole(AriaRole.LISTITEM)
				.filter(new Locator.FilterOptions().setHasText(itemName))).isVisible();
	}

	private static void removeItemFromSettingsSection(Page page, Pattern sectionName, String itemName) {
		Locator removeButton = getRemoveButton(getSettingsSection(page, sectionName), itemName);
		AICorePageUtils.waitFor(removeButton);
		removeButton.click();
		assertThat(removeButton).hasCount(0);
	}

	private static void verifySettingsSectionEmpty(Page page, Pattern sectionName, String emptyMessage) {
		assertThat(getSettingsSection(page, sectionName).getByText(emptyMessage,
				new Locator.GetByTextOptions().setExact(true))).isVisible();
	}

	/** @param label label of the model picker in the Settings panel ("Model") */
	public static void verifyModelCatalogDropdownPresent(Page page, String label) {
		Locator dropdown = getSettingsPanel(page).getByRole(AriaRole.COMBOBOX,
				new Locator.GetByRoleOptions().setName(label).setExact(true));
		assertThat(dropdown).isVisible();
		assertThat(dropdown).not().hasText("");
	}

	/** Opens the Settings panel's model picker (no-op when it is already open) */
	public static void clickOnModelCatalogDropdown(Page page) {
		Locator dropdown = getModelDropdown(page);
		AICorePageUtils.waitFor(dropdown);
		if (!"true".equals(dropdown.getAttribute("aria-expanded"))) {
			dropdown.click();
		}
		AICorePageUtils.waitFor(getModelDropdownPopover(page));
	}

	public static void verifyKnowledgeIsChecked(Page page, String knowledgeName) {
		assertThat(getConfigureChatCheckbox(page, knowledgeName)).isChecked();
	}

	/**
	 * The Settings panel's model picker shows the chat's selected model.
	 *
	 * @param modelName "default" for the default model the chat starts with
	 */
	public static void verifyModelIsChecked(Page page, String modelName) {
		Locator dropdown = getModelDropdown(page);
		if ("default".equals(modelName)) {
			assertThat(dropdown).not().hasText("");
		} else {
			assertThat(dropdown).containsText(modelName);
		}
	}

	public static void searchModelInSearchbox(Page page, String modelName) {
		Locator input = getModelDropdownPopover(page).getByPlaceholder(SEARCH_PLACEHOLDER,
				new Locator.GetByPlaceholderOptions().setExact(true));
		AICorePageUtils.waitFor(input);
		input.fill(modelName);
	}

	/** Searches the Knowledge tab of the "Configure your chat" dialog; the knowledge must be listed */
	public static void searchKnowledgeInSearchbox(Page page, String knowledgeName) {
		searchInConfigureChatDialog(page, knowledgeName);
		AICorePageUtils.waitFor(getConfigureChatCheckbox(page, knowledgeName));
	}

	public static void verifyModelVisibleInDropdown(Page page, String modelName) {
		assertThat(getModelOption(page, modelName)).isVisible();
	}

	public static void verifyInstructionsSectionIsDisplayed(Page page) {
		Locator instructions = getSettingsPanel(page).getByRole(AriaRole.TEXTBOX,
				new Locator.GetByRoleOptions().setName(INSTRUCTIONS_LABEL).setExact(true));
		assertThat(instructions).isVisible();
		assertThat(instructions).hasAttribute("placeholder", INSTRUCTIONS_PLACEHOLDER);
	}


	public static void selectModelFromDropdown(Page page, String modelName) {
		Locator model = getModelOption(page, modelName);
		AICorePageUtils.waitFor(model);
		model.click();
		assertThat(getModelDropdownPopover(page)).hasCount(0);
	}

	public static void verifyConfigurationMenuIsOpened(Page page) {
		assertThat(getSettingsPanel(page).getByRole(AriaRole.HEADING,
				new Locator.GetByRoleOptions().setName(SETTINGS_PANEL_TITLE).setExact(true))).isVisible();
	}

	public static void clickOnSidebarToggleButton(Page page) {
		Locator toggleButton = page.locator(SIDEBAR_TOGGLE_XPATH).first();
		assertThat(toggleButton).isVisible();
		toggleButton.click();
	}






	/** Waits until the response is done: the send button shows "Stop the response" while the model answers */
	public static void waitForModelResponse(Page page) {
		Locator stopButton = page.getByRole(AriaRole.BUTTON,
				new Page.GetByRoleOptions().setName(STOP_RESPONSE_BUTTON_NAME).setExact(true));
		try {
			stopButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
					.setTimeout(MODEL_RESPONSE_TIMEOUT));
		} catch (TimeoutError e) {
			throw new AssertionError("Timeout waiting for the model response. Response loading took too long.", e);
		}
	}

	public static void verifyModelResponseDisplayed(Page page) {
		Locator responseLocator = page.locator(RESPONSE_XPATH);
		AICorePageUtils.waitFor(responseLocator);
		if (!responseLocator.isVisible()) {
			throw new AssertionError("Model response/output is not generated.");
		}
	}

	/** "Add Tools" in the Settings panel: opens the Toolboxes tab of the "Configure your chat" dialog */
	public static void clickOnToolboxDropdown(Page page) {
		clickSettingsSectionButton(page, TOOLS_SECTION_NAME_PATTERN, ADD_TOOLS_BUTTON_NAME);
	}

	/** "Add Knowledge" in the Settings panel: opens the Knowledge tab of the "Configure your chat" dialog */
	public static void clickOnKnowledgeDropdown(Page page) {
		clickSettingsSectionButton(page, KNOWLEDGE_SECTION_NAME_PATTERN, ADD_KNOWLEDGE_BUTTON_NAME);
	}

	public static void saveAddedKnowledgeList(Page page) {
		saveConfigureChatDialog(page);
	}

	public static void saveAddedMCPList(Page page) {
		saveConfigureChatDialog(page);
	}

	/** @param modelName full name of the MCP app */
	public static void clickOverifyMCPAppVisibleInAvailableTools(Page page, String modelName) {
		checkConfigureChatItem(page, modelName);
	}

	public static void clickVerifyKnowledgeVisibleInAvailableTools(Page page, String knowledgeName) {
		checkConfigureChatItem(page, knowledgeName);
	}

	public static void deleteAddedMCPModelMCPSection(Page page, String modelName) {
		removeItemFromSettingsSection(page, TOOLS_SECTION_NAME_PATTERN, modelName);
	}

	public static void deleteAddedKnowledgeModelKnowledgeSection(Page page, String knowledgeName) {
		removeItemFromSettingsSection(page, KNOWLEDGE_SECTION_NAME_PATTERN, knowledgeName);
	}


	/**
	 * The removed MCP app is no longer listed in the Tools section. (The section used to read "No Tools selected."
	 * once empty; it now always lists the room's Default tools, so it is never empty.)
	 */
	public static void verifyMCPRemovedToolboxSection(Page page, String MCPName) {
		Locator toolsSection = getSettingsSection(page, TOOLS_SECTION_NAME_PATTERN);
		assertThat(toolsSection).isVisible();
		assertThat(toolsSection.getByRole(AriaRole.LISTITEM).filter(new Locator.FilterOptions().setHasText(MCPName)))
				.hasCount(0);
	}

	public static void verifyKnowledgeRemovedKnowledgeSection(Page page, String knowledgeName) {
		verifySettingsSectionEmpty(page, KNOWLEDGE_SECTION_NAME_PATTERN, NO_KNOWLEDGE_MESSAGE);
	}

	/** Searches the Toolboxes tab of the "Configure your chat" dialog and checks the MCP app (full name) */
	public static void searchAndSelectMCPModel(Page page, String modelName) {
		searchInConfigureChatDialog(page, modelName);
		checkConfigureChatItem(page, modelName);
	}

	/** Checked MCP apps are listed at the bottom of the dialog with a "Remove {name}" button */
	public static void verifyAddedMCPAppSelectedList(Page page, String modelName) {
		assertThat(getRemoveButton(getConfigureChatDialog(page), modelName)).isVisible();
	}

	public static void verifyAddedKnowledgeModelKnowledgeSection(Page page, String knowledgeName) {
		verifyItemInSettingsSection(page, KNOWLEDGE_SECTION_NAME_PATTERN, knowledgeName);
	}

	public static void verifyAddedMCPModelMCPSection(Page page, String modelName) {
		verifyItemInSettingsSection(page, TOOLS_SECTION_NAME_PATTERN, modelName);
	}

	public static void verifyButtonIsEnabled(Page page, String buttonName) {
		Locator button = page.getByLabel(buttonName);
		waitForEnabledState(button, true);
		if (!button.isEnabled()) {
			throw new AssertionError("Expected the button '" + buttonName + "' to be enabled, but it is disabled.");
		}
	}

	public static void verifyButtonIsDisabled(Page page, String buttonName) {
		Locator button = page.getByLabel(buttonName);
		waitForEnabledState(button, false);
		if (button.isEnabled()) {
			throw new AssertionError("Expected the button '" + buttonName + "' to be disabled, but it is enabled.");
		}
	}


	/**
	 * Waits (bounded) for the button to become enabled or disabled, e.g. the send button enables once the
	 * prompt is typed; the caller then checks the settled state and reports a mismatch
	 */
	private static void waitForEnabledState(Locator button, boolean enabled) {
		try {
			if (enabled) {
				assertThat(button).isEnabled();
			} else {
				assertThat(button).isDisabled();
			}
		} catch (AssertionError e) {
			// reported by the caller
		}
	}

	/** True when the option is shown in the "Add to your chat" menu */
	public static boolean selectOption(Page page, String optionName) {
		Locator option = page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions().setName(optionName));
		AICorePageUtils.waitFor(option);
		return option.isVisible();
	}
	
	/** Name of the pending attachment of the given file type, read from its "Remove {name}" button */
	public static String verifyUploadedFile(Page page, String fileType) {
		Locator removeButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(
				Pattern.compile("^" + REMOVE_BUTTON_PREFIX + ".*\\." + fileType + "$",
						Pattern.CASE_INSENSITIVE)));
		AICorePageUtils.waitFor(removeButton);
		return removeButton.getAttribute("aria-label").substring(REMOVE_BUTTON_PREFIX.length()).trim();
	}

	public static void uploadFileInPlaygrounds(Page page, String fileName) {
		uploadFileInPlaygrounds(page, Paths.get(System.getProperty("user.dir"), "src", "test", "resources", "data", fileName));
	}

	public static void uploadFileInPlaygrounds(Page page, Path filePath) {
			FileChooser fileChooser = page.waitForFileChooser(() -> {
			    page.getByRole(
			        AriaRole.MENUITEM,
			        new Page.GetByRoleOptions().setName(ATTACH_FILES_MENU_ITEM_NAME)
			    ).click();
			});

			fileChooser.setFiles(filePath);
	}

	public static void openSideBar(Page page) {
		// the toggle renders with the navigation rail; only click it when the sidebar is closed
		page.locator(SIDEBAR_TOGGLE_XPATH).first().waitFor();
		Locator openSidebar = page.locator(OPEN_SIDEBAR_BUTTON_XPATH).first();
		if (openSidebar.isVisible()) {
			openSidebar.click();
		}
	}

	/** Relaunches the tour from the user menu (avatar at the bottom of the sidebar) */
	public static void launchTour(Page page) {
		Locator userMenu = page.locator(USER_MENU_TRIGGER_XPATH);
		AICorePageUtils.waitFor(userMenu);
		userMenu.click();
		Locator takeTour = page.getByRole(AriaRole.MENUITEM,
				new Page.GetByRoleOptions().setName(TAKE_TOUR_MENU_ITEM_NAME).setExact(true));
		AICorePageUtils.waitFor(takeTour);
		takeTour.click();
	}

	private static Locator getTourButton(Page page, String buttonName) {
		return page.getByRole(AriaRole.DIALOG).getByRole(AriaRole.BUTTON,
				new Locator.GetByRoleOptions().setName(buttonName).setExact(true));
	}

	public static void skipTourButton(Page page) {
		Locator skipTourButton = getTourButton(page, "Skip");
		AICorePageUtils.waitFor(skipTourButton);
		skipTourButton.click();
		skipTourButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
	}

	public static void nextTourButton(Page page) {
		Locator nextTourButton = getTourButton(page, "Next");
		AICorePageUtils.waitFor(nextTourButton);
		nextTourButton.click();
	}

	/** Total number of tour steps, from the tour card's step counter ("1 / 9") */
	public static int getTotalSteps(Page page) {
		Locator totalStepsLocator = page.getByRole(AriaRole.DIALOG).locator("span")
				.filter(new Locator.FilterOptions().setHasText(TOUR_STEP_COUNTER_PATTERN));
		AICorePageUtils.waitFor(totalStepsLocator);
		String totalStepsText = totalStepsLocator.textContent().trim();
		totalStepsText = totalStepsText.substring(totalStepsText.lastIndexOf('/') + 1).trim();
		try {
			return Integer.parseInt(totalStepsText);
		} catch (NumberFormatException e) {
			throw new AssertionError("Failed to parse total steps from text: '" + totalStepsText + "'", e);
		}
	}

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

	public static void clickOnAddFilesButton(Page page) {
		Locator addFilesButton = page.getByRole(AriaRole.BUTTON,
				new Page.GetByRoleOptions().setName(ADD_TO_CHAT_BUTTON_NAME).setExact(true));
		AICorePageUtils.waitFor(addFilesButton);
		addFilesButton.click();
	}

	@Step("Clear the prompt box")
	public static void clearPrompt(Page page) {
		promptBox(page).click();
		page.keyboard().press("ControlOrMeta+A");
		page.keyboard().press("Delete");
	}

	@Step("Click delete for chat '{chatId}' in All chats")
	public static void clickOnDeleteChat(Page page, String chatId) {
		Locator row = chatRow(page, chatId);
		AICorePageUtils.waitFor(row);
		row.hover();
		row.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(DELETE_BUTTON_NAME)).click();
	}

	@Step("Click Go Home")
	public static void clickOnGoHome(Page page) {
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Go Home")).click();
		page.waitForURL(Pattern.compile(".*#/$"));
	}

	@Step("Confirm the chat deletion")
	public static void confirmChatDeletion(Page page) {
		Locator confirm = confirmationDialog(page)
				.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(CONFIRM_DELETE_NAME));
		AICorePageUtils.waitFor(confirm);
		confirm.click();
	}

	@Step("Get answer count")
	public static int getAnswerCount(Page page) {
		return page.locator(RESPONSE_XPATH).count();
	}

	@Step("Get answer text")
	public static String getAnswerText(Page page, int index) {
		return page.locator(RESPONSE_XPATH).nth(index).innerText().trim();
	}

	@Step("Open All chats")
	public static void openAllChats(Page page) {
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("chats").setExact(true)).click();
		assertThat(page.getByText(ALL_CHATS_SUBTITLE)).isVisible();
	}

	@Step("Open chat '{chatId}' from All chats")
	public static void openChatFromAllChats(Page page, String chatId) {
		Locator row = chatRow(page, chatId);
		AICorePageUtils.waitFor(row);
		row.click();
		page.waitForURL(Pattern.compile(".*#/room/.*"));
	}

	@Step("Search All chats for '{text}'")
	public static void searchAllChats(Page page, String text) {
		Locator search = allChatsPanel(page).getByRole(AriaRole.TEXTBOX,
				new Locator.GetByRoleOptions().setName("Search"));
		AICorePageUtils.waitFor(search);
		search.fill(text);
	}

	@Step("Search the sidebar chats for '{text}'")
	public static void searchSidebarChats(Page page, String text) {
		openSideBar(page);
		Locator search = page.locator(SIDEBAR_SELECTOR).first().getByRole(AriaRole.TEXTBOX,
				new Locator.GetByRoleOptions().setName("Search"));
		AICorePageUtils.waitFor(search);
		search.fill(text);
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

	@Step("Expand or collapse the sidebar")
	public static void toggleSidebar(Page page) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Toggle Sidebar")).first().click();
	}

	@Step("Verify the chat shows {expected} answers")
	public static void verifyAnswerCount(Page page, int expected) {
		assertThat(page.locator(RESPONSE_XPATH)).hasCount(expected,
				new LocatorAssertions.HasCountOptions().setTimeout(MODEL_RESPONSE_TIMEOUT_MS));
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

	@Step("Verify the page shows no unhandled application error")
	public static void verifyNoApplicationError(Page page) {
		assertThat(page.getByText(APPLICATION_ERROR)).hasCount(0);
	}

	@Step("Verify All chats shows the empty state")
	public static void verifyNoChatsFound(Page page) {
		assertThat(page.getByText(NO_CHATS_TEXT)).isVisible();
	}

	@Step("Verify the prompt is not sent")
	public static void verifyPromptIsNotSent(Page page) {
		Locator ask = page.getByLabel(ASK_BUTTON_LABEL);
		if (ask.isEnabled()) {
			ask.click();
			page.waitForTimeout(1000); // give a wrongly sent prompt time to navigate to the room before asserting it did not
		}
		assertThat(page).not().hasURL(ROOM_URL);
		assertThat(promptBox(page)).isVisible();
	}

	@Step("Verify the sidebar is {expanded}")
	public static void verifySidebarExpanded(Page page, boolean expanded) {
		assertThat(page.locator(SIDEBAR_SELECTOR).first()).hasAttribute("data-state",
				expanded ? "expanded" : "collapsed");
	}

	@Step("Verify the sidebar shows no chat for the search")
	public static void verifySidebarHasNoChats(Page page) {
		assertThat(page.getByText(NO_ROOMS_TEXT)).isVisible();
	}

	@Step("Verify the tour has steps")
	public static void verifyTourHasSteps(Page page) {
		int totalSteps = getTotalSteps(page);
		if (totalSteps <= 0) {
			throw new AssertionError("Total steps in the tour should be greater than 0 but were " + totalSteps);
		}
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

	@Step("Verify workspace selected in new chat '{workspaceName}'")
	public static void verifyWorkspaceSelectedInNewChat(Page page, String workspaceName) {
		Locator workspaceChip = page.locator(WORKSPACE_CHAT_CHIP_XPATH.replace("{workspaceName}", workspaceName));
		AICorePageUtils.waitFor(workspaceChip);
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
			page.waitForTimeout(500); // poll interval: also watching for the token-limit error, so no single waitFor fits
		}
		return waitForModelAnswer(page);
	}

	private static Locator promptBox(Page page) {
		return page.locator(PROMPT_BOX_SELECTOR);
	}

	private static Locator chatRow(Page page, String chatId) {
		return allChatsPanel(page).locator(CHAT_ROW_SELECTOR)
				.filter(new Locator.FilterOptions().setHasText(chatId)).first();
	}

	private static Locator confirmationDialog(Page page) {
		return page.getByRole(AriaRole.ALERTDIALOG).or(page.getByRole(AriaRole.DIALOG));
	}

	private static Locator allChatsPanel(Page page) {
		return page.locator("main");
	}

	@Step("Wait for model answer")
	public static String waitForModelAnswer(Page page) {
		page.waitForLoadState(LoadState.LOAD);
		Locator answer = page.locator(RESPONSE_XPATH).last();
		Locator tokenLimitError = page.getByText(TOKEN_LIMIT_ERROR_TEXT).first();
		AICorePageUtils.waitFor(answer.or(tokenLimitError).first(), MODEL_RESPONSE_TIMEOUT_MS);
		if (tokenLimitError.isVisible()) {
			throw new AssertionError("Playground returned an error instead of an answer: " + tokenLimitError.innerText());
		}
		assertThat(answer).not().isEmpty(new LocatorAssertions.IsEmptyOptions().setTimeout(MODEL_RESPONSE_TIMEOUT_MS));
		return answer.innerText().trim();
	}

	@Step("Cancel the chat deletion")
	public static void cancelChatDeletion(Page page) {
		Locator cancel = confirmationDialog(page)
				.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(CANCEL_NAME));
		AICorePageUtils.waitFor(cancel);
		cancel.click();
		assertThat(confirmationDialog(page)).hasCount(0);
	}

	@Step("Start a new chat")
	public static void clickOnNewChat(Page page) {
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("New Chat")).click();
		AICorePageUtils.waitFor(promptBox(page));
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

	@Step("Click Record")
	public static void clickOnRecordButton(Page page) {
		Locator record = page.getByLabel(RECORD_BUTTON);
		AICorePageUtils.waitFor(record);
		record.click();
	}

	@Step("Get prompt text")
	public static String getPromptText(Page page) {
		return promptBox(page).innerText().trim();
	}

	@Step("Click Optimize Prompt and wait for the prompt to be rewritten")
	public static void optimizePrompt(Page page, String roughPrompt) {
		page.getByLabel(OPTIMIZE_PROMPT_BUTTON).click();
		assertThat(promptBox(page)).not().hasText(roughPrompt);
	}

	@Step("Paste a long text into the prompt box")
	public static void pastePrompt(Page page, String text) {
		promptBox(page).click();
		page.keyboard().insertText(text);
	}

	@Step("Verify a message says the attachment was rejected")
	public static void verifyAttachmentRejectedMessageShown(Page page) {
		assertThat(page.getByText(ATTACHMENT_REJECTED_MESSAGE).first()).isVisible();
	}

	@Step("Verify button is visible '{buttonName}'")
	public static void verifyButtonIsVisible(Page page, String buttonName) {
		assertThat(page.getByLabel(buttonName)).isVisible();
	}

	@Step("Verify an error message is shown")
	public static void verifyErrorMessageShown(Page page) {
		assertThat(page.getByText(ERROR_MESSAGE).first()).isVisible();
	}

	@Step("Verify {expected} uploaded file tile(s) of type '{fileType}' are shown")
	public static void verifyFileTileCount(Page page, String fileType, int expected) {
		assertThat(getFileTile(page, fileType)).hasCount(expected);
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

	@Step("Verify a microphone message is shown")
	public static void verifyMicrophoneMessageShown(Page page) {
		assertThat(page.getByText(MICROPHONE_MESSAGE).first()).isVisible();
	}

	@Step("Verify the prompt box is still usable")
	public static void verifyPromptBoxUsable(Page page) {
		clearPrompt(page);
		enterPromptInTextarea(page, "usable");
		verifyButtonIsEnabled(page, "Ask the AI");
		clearPrompt(page);
	}

	@Step("Verify the session was ended and no chat data is shown")
	public static void verifyRedirectedToLogin(Page page) {
		assertThat(page).hasURL(Pattern.compile(".*login.*"));
		assertThat(promptBox(page)).hasCount(0);
	}

	@Step("Verify no unsafe content from the prompt was executed or injected")
	public static void verifyScriptNotExecuted(Page page, String flagName) {
		Object flag = page.evaluate("name => window[name]", flagName);
		if (flag != null) {
			throw new AssertionError("Script from the prompt was executed (window." + flagName + " is set).");
		}
		assertThat(page.locator("main img[onerror], main script")).hasCount(0);
	}

	@Step("Verify the secret is not shown anywhere on the page")
	public static void verifySecretNotShown(Page page, String secret) {
		assertThat(page.locator("body")).not().containsText(secret);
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

	@Step("Verify title is visible '{title}'")
	public static void verifyTitleIsVisible(Page page, String title) {
		assertThat(page.getByText(title).first()).isVisible();
	}

	private static Locator getFileTile(Page page, String fileType) {
	    return page.locator(String.format(
	        "//span[normalize-space()='%s']/ancestor::div[contains(@class,'group')][1]",
	        fileType.toLowerCase()
	    ));
	}
}
