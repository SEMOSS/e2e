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
		Path filePath = Paths.get(
			    System.getProperty("user.dir"),
			    "src", "test", "resources", "data", fileName
			);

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
}