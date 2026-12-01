package aicore.pages.base;

import java.nio.file.Path;


import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

import io.qameta.allure.Step;

/**
 * The "connect to ..." forms of the add-catalog pages (storage, function, vector, guardrail...).
 * They group their fields into category sections (General, Credentials, Settings...) and render
 * each field as a labelled Field; required fields carry a "*" in their label. Fields are located
 * by their visible label, so callers use the wording shown in the UI.
 */
public final class CatalogImportFormUtils {

	/** Fields of a category section; replace {sectionName} */
	private static final String SECTION_FIELDS_XPATH = "//h4[contains(@data-testid,'-importForm-category-title')][normalize-space()='{sectionName}']/../following-sibling::div";
	/** A form field by its label (the label text before the required "*"); replace {fieldLabel} */
	private static final String FIELD_XPATH = "//*[@data-slot='field'][label[@data-slot='field-label'][normalize-space(text()[1])='{fieldLabel}']]";
	private static final String MANDATORY_MARK_XPATH = "xpath=label[@data-slot='field-label']/span[normalize-space()='*']";
	private static final String TEXT_INPUT_XPATH = "xpath=.//input[not(@type='file')] | .//textarea";
	private static final String SELECT_TRIGGER_XPATH = "xpath=.//button[@role='combobox']";
	private static final String FILE_INPUT_CSS = "input[type='file']";
	/** name of a file chosen in a file dropzone field */
	private static final String CHOSEN_FILE_NAME_CSS = "span.truncate";
	private static final String RADIO_OPTION_XPATH = "xpath=.//*[@role='radio'][following-sibling::label[normalize-space()='{fieldValue}'] or @value='{fieldValue}']";

	private CatalogImportFormUtils() {
	}

	private static Locator getField(Page page, String fieldLabel) {
		return page.locator(FIELD_XPATH.replace("{fieldLabel}", fieldLabel.trim())).first();
	}

	/** Whether a field with this label is shown in the given category section */
	@Step("Verify field {fieldLabel} is under section {sectionName}")
	public static boolean isFieldUnderSection(Page page, String sectionName, String fieldLabel) {
		Locator field = page.locator(SECTION_FIELDS_XPATH.replace("{sectionName}", sectionName.trim()))
				.locator("xpath=." + FIELD_XPATH.replace("{fieldLabel}", fieldLabel.trim()));
		PlaywrightAssertions.assertThat(field.first()).isVisible();
		field.first().scrollIntoViewIfNeeded();
		return true;
	}

	/** Whether the field's label carries the required "*" */
	@Step("Verify field {fieldLabel} is mandatory")
	public static boolean isFieldMandatory(Page page, String fieldLabel) {
		Locator field = getField(page, fieldLabel);
		PlaywrightAssertions.assertThat(field).isVisible();
		field.scrollIntoViewIfNeeded();
		PlaywrightAssertions.assertThat(field.locator(MANDATORY_MARK_XPATH)).isVisible();
		return true;
	}

	/** Fills a text field, picks a select option or checks a radio option, by the field's label */
	@Step("Fill field {fieldLabel} with {fieldValue}")
	public static void fillField(Page page, String fieldLabel, String fieldValue) {
		Locator field = getField(page, fieldLabel);
		field.scrollIntoViewIfNeeded();
		Locator selectTrigger = field.locator(SELECT_TRIGGER_XPATH);
		Locator radioOption = field.locator(RADIO_OPTION_XPATH.replace("{fieldValue}", fieldValue));
		if (selectTrigger.count() > 0) {
			selectTrigger.first().click();
			page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(fieldValue).setExact(true)).click();
		} else if (radioOption.count() > 0) {
			radioOption.first().click();
		} else {
			field.locator(TEXT_INPUT_XPATH).first().fill(fieldValue);
		}
	}

	/**
	 * Chooses a file in a file dropzone field (e.g. "Upload Service Account File")
	 *
	 * @return the file name the field shows afterwards
	 */
	@Step("Upload file {filePath} into field {fieldLabel}")
	public static String uploadFileToField(Page page, String fieldLabel, Path filePath) {
		Locator field = getField(page, fieldLabel);
		field.scrollIntoViewIfNeeded();
		field.locator(FILE_INPUT_CSS).setInputFiles(filePath);
		Locator chosenFile = field.locator(CHOSEN_FILE_NAME_CSS).first();
		chosenFile.waitFor();
		return chosenFile.innerText().trim();
	}
}
