package aicore.pages.base;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import aicore.utils.AICorePageUtils;
import io.qameta.allure.Step;

/*
 * Edits a catalog item's metadata on its Settings tab. Description/details live in the
 * "Description" section and tags, domains and data classification/restrictions in the "Tags"
 * section; each section has its own Save button, so switching sections saves pending edits first.
 */
public class EditMetadataPageUtils {
	private static final Logger logger = LogManager.getLogger(EditMetadataPageUtils.class);

	/** Toast shown after saving the Tags section (what clickOnSubmit saves last) */
	public static final String METADATA_SAVED_TOAST = "Successfully updated tags";
	public static final String DESCRIPTION_SAVED_TOAST = "Successfully updated description";

	// navigation
	private static final String SETTINGS_TAB_DATATESTID = "engineLayout-Settings-tab";
	private static final String SETTINGS_SECTION_LINK_DATATESTID = "engine-settings-layout--{section}-link";
	private static final String DESCRIPTION_SECTION = "description";
	private static final String TAGS_SECTION = "tags";
	private static final String DANGEROUS_SECTION = "dangerous";
	private static final String EXPORT_SECTION = "export";

	// description section
	private static final String DESCRIPTION_PREFIX = "engine-description-settings";
	private static final String DESCRIPTION_TEXTBOX_DATATESTID = "{prefix}--description";
	private static final String DETAILS_EDITOR_DATATESTID = "{prefix}--markdown";
	private static final String DETAILS_EDITOR_LINES_CSS = ".view-lines";
	private static final String DETAILS_EDITOR_INPUT_CSS = "textarea.inputarea";

	// tags section: every field is a tag input keyed by its metakey
	private static final String TAGS_PREFIX = "engine-tags-settings";
	private static final String TAG_FIELD_DATATESTID = "{prefix}--{metakey}";
	// an app's settings panel in the app editor uses "project-" test ids instead of "engine-"
	private static final String PROJECT_SETTINGS_SECTION_BUTTON_DATATESTID = "project-settings-panel--{section}-btn";
	private static final String PROJECT_SETTINGS_TAB_DATATESTID = "appDetail-Settings-tab";
	private static final String PROJECT_SETTINGS_PANEL_CSS = "[data-testid^='project-settings-panel--']";
	private static final String ENGINE_PREFIX = "engine-";
	private static final String PROJECT_PREFIX = "project-";
	private static final String TAG_METAKEY = "tag";
	private static final String DOMAIN_METAKEY = "domain";
	private static final String DATA_CLASSIFICATION_METAKEY = "data classification";
	private static final String DATA_RESTRICTIONS_METAKEY = "data restrictions";
	/** Values already added to a tag input, shown as chips before the input */
	private static final String TAG_FIELD_VALUES_XPATH = "//input[@data-testid='" + TAG_FIELD_DATATESTID + "']/preceding-sibling::span";

	// per-section buttons
	private static final String SAVE_BUTTON_DATATESTID = "{prefix}--save-btn";
	private static final String DISCARD_BUTTON_DATATESTID = "{prefix}--cancel-btn";

	/**
	 * Sections (by prefix) edited on a page and not saved yet. A section's Save button renders a moment after the edit,
	 * so a one-time visibility check right after typing can miss it; knowing an edit was made lets us wait for it.
	 * Weak keys: a test's page drops out when the test closes it
	 */
	private static final Map<Page, Set<String>> UNSAVED_SECTIONS = Collections.synchronizedMap(new WeakHashMap<>());

	/** Opens the Settings tab at its Tags section (was the Edit button of the old details modal) */
	@Step("Open metadata settings")
	public static void clickEditIcon(Page page) {
		logger.info("Open metadata settings");
		openSection(page, TAGS_SECTION);
	}


	@Step("Enter details: {detailsText}")
	public static void enterDetails(Page page, String detailsText) {
		logger.info("Enter details: " + detailsText);
		openSection(page, DESCRIPTION_SECTION);
		Locator detailsEditor = page.getByTestId(testId(page, DETAILS_EDITOR_DATATESTID, DESCRIPTION_PREFIX));
		AICorePageUtils.waitFor(detailsEditor.locator(DETAILS_EDITOR_LINES_CSS));
		// focus the editor's input instead of clicking it: with long existing markdown the click
		// point can be covered by the page header
		detailsEditor.locator(DETAILS_EDITOR_INPUT_CSS).focus();
		// replace any existing About markdown (some engines come with default documentation)
		page.keyboard().press("ControlOrMeta+A");
		page.keyboard().type(detailsText);
		markUnsaved(page, DESCRIPTION_PREFIX);
	}

	@Step("Enter description: {descriptionText}")
	public static void enterDescription(Page page, String descriptionText) {
		logger.info("Starting: Enter description: " + descriptionText);
		openSection(page, DESCRIPTION_SECTION);
		Locator description = page.getByTestId(testId(page, DESCRIPTION_TEXTBOX_DATATESTID, DESCRIPTION_PREFIX));
		AICorePageUtils.waitFor(description);
		description.fill(descriptionText);
		markUnsaved(page, DESCRIPTION_PREFIX);
		logger.info("Completed : Enter description: ");
	}

	@Step("Enter tag name: {tagName}")
	public static void enterTagName(Page page, String tagName) {
		logger.info("Enter tag: " + tagName);
		addTagValue(page, TAG_METAKEY, tagName);
	}

	@Step("Enter domain name: {domainName}")
	public static void enterDomainName(Page page, String domainName) {
		logger.info("Enter domain name: " + domainName);
		addTagValue(page, DOMAIN_METAKEY, domainName);
	}

	@Step("Select data classification: {option}")
	public static void selectDataClassificationOption(Page page, String option) {
		logger.info("Select data classification: " + option);
		addTagValue(page, DATA_CLASSIFICATION_METAKEY, option);
	}

	@Step("Select data restriction: {option}")
	public static void selectDataRestrictionsOption(Page page, String option) {
		logger.info("Select data restrictions: " + option);
		addTagValue(page, DATA_RESTRICTIONS_METAKEY, option);
	}

	/** Saves the open section */
	@Step("Click on Submit button")
	public static void clickOnSubmit(Page page) {
		logger.info("Click on Submit Button");
		Locator tagsSave = page.getByTestId(testId(page, SAVE_BUTTON_DATATESTID, TAGS_PREFIX));
		Locator descriptionSave = page.getByTestId(testId(page, SAVE_BUTTON_DATATESTID, DESCRIPTION_PREFIX));
		// the Save button appears once the section has a change, which can be a moment after the edit
		Locator save = tagsSave.or(descriptionSave).first();
		AICorePageUtils.waitFor(save);
		String savedPrefix = tagsSave.isVisible() ? TAGS_PREFIX : DESCRIPTION_PREFIX;
		save.click();
		clearUnsaved(page, savedPrefix);
	}

	/** Discards unsaved changes in the open section */
	@Step("Click on Close button")
	public static void clickOnClose(Page page) {
		logger.info("Click on Close Button");
		Locator discard = visibleButton(page, DISCARD_BUTTON_DATATESTID);
		if (discard != null) {
			discard.click();
		}
		clearUnsaved(page, TAGS_PREFIX);
		clearUnsaved(page, DESCRIPTION_PREFIX);
	}

	/** Saved tags, read back from the Tags section after a reload */
	public static List<String> getSavedTags(Page page) {
		return getSavedTagValues(page, TAG_METAKEY);
	}

	public static List<String> getSavedDomains(Page page) {
		return getSavedTagValues(page, DOMAIN_METAKEY);
	}

	public static List<String> getSavedDataClassifications(Page page) {
		return getSavedTagValues(page, DATA_CLASSIFICATION_METAKEY);
	}

	public static List<String> getSavedDataRestrictions(Page page) {
		return getSavedTagValues(page, DATA_RESTRICTIONS_METAKEY);
	}

	/**
	 * Reloads the item so only persisted values show, then reads a Tags section field's values
	 * (the model Overview no longer lists tags; they are shown on the Settings tab)
	 */
	private static List<String> getSavedTagValues(Page page, String metakey) {
		page.reload();
		// a reload drops unsaved edits
		clearUnsaved(page, TAGS_PREFIX);
		clearUnsaved(page, DESCRIPTION_PREFIX);
		openSection(page, TAGS_SECTION);
		Locator field = page.getByTestId(testId(page, TAG_FIELD_DATATESTID, TAGS_PREFIX).replace("{metakey}", metakey));
		AICorePageUtils.waitFor(field);
		Locator values = page.locator(testId(page, TAG_FIELD_VALUES_XPATH, TAGS_PREFIX).replace("{metakey}", metakey));
		List<String> saved = new ArrayList<String>();
		for (String value : values.allInnerTexts()) {
			if (!value.trim().isEmpty()) {
				saved.add(value.trim());
			}
		}
		return saved;
	}

	private static void addTagValue(Page page, String metakey, String value) {
		openSection(page, TAGS_SECTION);
		Locator field = page.getByTestId(testId(page, TAG_FIELD_DATATESTID, TAGS_PREFIX).replace("{metakey}", metakey));
		AICorePageUtils.waitFor(field);
		field.scrollIntoViewIfNeeded();
		field.fill(value);
		field.press("Enter");
		markUnsaved(page, TAGS_PREFIX);
	}

	/**
	 * Opens a Settings section. Unsaved edits in the section being left are saved first, since
	 * the old details modal saved description and tags together.
	 */
	private static void openSection(Page page, String section) {
		String sectionPrefix = DESCRIPTION_SECTION.equals(section) ? DESCRIPTION_PREFIX : TAGS_PREFIX;
		String otherPrefix = DESCRIPTION_SECTION.equals(section) ? TAGS_PREFIX : DESCRIPTION_PREFIX;
		if (isSectionOpen(page, sectionPrefix)) {
			return;
		}
		Locator pendingSave = page.getByTestId(testId(page, SAVE_BUTTON_DATATESTID, otherPrefix));
		boolean edited = isUnsaved(page, otherPrefix) && isSectionOpen(page, otherPrefix);
		if (edited || pendingSave.isVisible()) {
			// an edit was made there: wait for its Save button, which renders a moment after the edit
			AICorePageUtils.waitFor(pendingSave);
			pendingSave.click();
			clearUnsaved(page, otherPrefix);
			AICorePageUtils.waitFor(page.getByText(
					DESCRIPTION_PREFIX.equals(otherPrefix) ? DESCRIPTION_SAVED_TOAST : METADATA_SAVED_TOAST).first());
		}
		Locator projectSectionButton = page
				.getByTestId(PROJECT_SETTINGS_SECTION_BUTTON_DATATESTID.replace("{section}", section));
		Locator projectSettingsTab = page.getByTestId(PROJECT_SETTINGS_TAB_DATATESTID);
		if (!projectSectionButton.isVisible() && projectSettingsTab.isVisible()) {
			// an app's settings panel goes back to its Overview tab after a save
			projectSettingsTab.click();
			AICorePageUtils.waitFor(projectSectionButton);
		}
		if (projectSectionButton.isVisible()) {
			projectSectionButton.click();
			return;
		}
		Locator sectionLink = page.getByTestId(SETTINGS_SECTION_LINK_DATATESTID.replace("{section}", section));
		if (!sectionLink.isVisible()) {
			Locator settingsTab = page.getByTestId(SETTINGS_TAB_DATATESTID);
			AICorePageUtils.waitFor(settingsTab);
			settingsTab.click();
		}
		AICorePageUtils.waitFor(sectionLink);
		sectionLink.click();
		// wait for the section itself: the previously shown section can linger for a moment
		AICorePageUtils.waitFor(page.getByTestId(testId(page, DESCRIPTION_PREFIX.equals(sectionPrefix)
				? DESCRIPTION_TEXTBOX_DATATESTID
				: TAG_FIELD_DATATESTID.replace("{metakey}", TAG_METAKEY), sectionPrefix)));
	}

	/**
	 * Opens the Settings tab -> Dangerous section of the open catalog item (its delete card; was
	 * the Delete tile of the Access Control tab)
	 */
	@Step("Open Dangerous settings")
	public static void openDangerousSection(Page page) {
		logger.info("Open Dangerous settings");
		Locator sectionLink = page.getByTestId(SETTINGS_SECTION_LINK_DATATESTID.replace("{section}", DANGEROUS_SECTION));
		if (!sectionLink.isVisible()) {
			Locator settingsTab = page.getByTestId(SETTINGS_TAB_DATATESTID);
			AICorePageUtils.waitFor(settingsTab);
			settingsTab.click();
		}
		AICorePageUtils.waitFor(sectionLink);
		sectionLink.click();
	}

	/** Opens the Settings tab -> Export section of the open catalog item (was the header Export button) */
	@Step("Open Export settings")
	public static void openExportSection(Page page) {
		logger.info("Open Export settings");
		Locator sectionLink = page.getByTestId(SETTINGS_SECTION_LINK_DATATESTID.replace("{section}", EXPORT_SECTION));
		if (!sectionLink.isVisible()) {
			Locator settingsTab = page.getByTestId(SETTINGS_TAB_DATATESTID);
			AICorePageUtils.waitFor(settingsTab);
			settingsTab.click();
		}
		AICorePageUtils.waitFor(sectionLink);
		sectionLink.click();
	}

	/** Whether the Settings tab offers the Dangerous (delete) section; only owners get it */
	public static boolean isDangerousSectionAvailable(Page page) {
		Locator settingsTab = page.getByTestId(SETTINGS_TAB_DATATESTID);
		AICorePageUtils.waitFor(settingsTab);
		settingsTab.click();
		// the Tags section is offered to everyone who can open Settings, so wait for it first
		AICorePageUtils.waitFor(page.getByTestId(SETTINGS_SECTION_LINK_DATATESTID.replace("{section}", TAGS_SECTION)));
		return page.getByTestId(SETTINGS_SECTION_LINK_DATATESTID.replace("{section}", DANGEROUS_SECTION)).isVisible();
	}

	private static boolean isSectionOpen(Page page, String prefix) {
		String field = DESCRIPTION_PREFIX.equals(prefix) ? DESCRIPTION_TEXTBOX_DATATESTID
				: TAG_FIELD_DATATESTID.replace("{metakey}", TAG_METAKEY);
		return page.getByTestId(testId(page, field, prefix)).isVisible();
	}

	private static void markUnsaved(Page page, String prefix) {
		UNSAVED_SECTIONS.computeIfAbsent(page, p -> Collections.synchronizedSet(new HashSet<>())).add(prefix);
	}

	private static void clearUnsaved(Page page, String prefix) {
		Set<String> unsaved = UNSAVED_SECTIONS.get(page);
		if (unsaved != null) {
			unsaved.remove(prefix);
		}
	}

	private static boolean isUnsaved(Page page, String prefix) {
		Set<String> unsaved = UNSAVED_SECTIONS.get(page);
		return unsaved != null && unsaved.contains(prefix);
	}

	private static Locator visibleButton(Page page, String testIdTemplate) {
		for (String prefix : new String[] { TAGS_PREFIX, DESCRIPTION_PREFIX }) {
			Locator button = page.getByTestId(testId(page, testIdTemplate, prefix));
			if (button.isVisible()) {
				return button;
			}
		}
		return null;
	}

	/**
	 * Fills {prefix} of a test id template with the section prefix, as "engine-..." on a catalog
	 * item's Settings tab or "project-..." in an app's settings panel.
	 */
	private static String testId(Page page, String template, String enginePrefix) {
		String prefix = isProjectSettings(page) ? enginePrefix.replaceFirst(ENGINE_PREFIX, PROJECT_PREFIX)
				: enginePrefix;
		return template.replace("{prefix}", prefix);
	}

	private static boolean isProjectSettings(Page page) {
		return page.locator(PROJECT_SETTINGS_PANEL_CSS).count() > 0
				|| page.getByTestId(PROJECT_SETTINGS_TAB_DATATESTID).count() > 0;
	}
}
