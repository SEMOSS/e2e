package aicore.pages.model.settings;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import aicore.pages.base.CommonSelectors;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.utils.AICorePageUtils;

public class ModelAccessSettingsUtils {
	private static final String MAKE_PUBLIC_SECTION_TEXT_MESSAGE_XPATH = "//p[text()='Private']/following-sibling::p";
	private static final String MAKE_PUBLIC_TOGGLE_BUTTON_DATA_TESTID = "settingsTiles-make-Model-public-private-switch";
	private static final String MAKE_DISCOVERABLE_SECTION_TEXT_MESSAGE_XPATH = "//p[text()='Non Discoverable']/following-sibling::p";
	private static final String MAKE_DISCOVERABLE_TOGGLE_BUTTON_DATA_TESTID = "settingsTiles-Model-makeDiscoverable-switch";
	private static final String TILE_SECTION_TITLE_XPATH = "//p[text()='{title}']";

	// delete card: Settings tab -> Dangerous section (was a tile on the Access Control tab)
	private static final String DELETE_SECTION_TITLE = "Delete Model";
	private static final String DELETE_SECTION_TITLE_XPATH = "//div[@data-slot='card-title'][normalize-space(.)='{title}']";
	private static final String DELETE_SECTION_TEXT_MESSAGE_XPATH = "//div[@data-slot='card-description']";
	private static final String DELETE_BUTTON_DATA_TESTID = "deleteResourceCard-delete-btn";
	private static final String DELETE_CATALOG_BUTTON_XPATH = CommonSelectors.DELETE_BUTTON_XPATH;
	private static final String CONFIRMATION_POPUP_DELETE_BUTTON_XPATH = CommonSelectors.CONFIRM_DELETE_BUTTON_XPATH;

	public static boolean verifyDeleteButtonIsVisible(Page page) {
		openDeleteSection(page);
		Locator deleteButton = page.getByTestId(DELETE_BUTTON_DATA_TESTID);
		AICorePageUtils.waitFor(deleteButton);
		return deleteButton.isVisible();
	}

	public static String verifyMakeDiscoverableSectionTextMessage(Page page) {
		String actualTextMessage = page.textContent(MAKE_DISCOVERABLE_SECTION_TEXT_MESSAGE_XPATH);
		return actualTextMessage;
	}

	public static boolean verifyMakeDiscoverableToggleButtonIsVisible(Page page) {
		PlaywrightAssertions.assertThat(page.getByTestId(MAKE_DISCOVERABLE_TOGGLE_BUTTON_DATA_TESTID)).isVisible();
		return true;
	}

	public static String verifyMakePublicSectionTextMessage(Page page) {
		String actualTextMessage = page.textContent(MAKE_PUBLIC_SECTION_TEXT_MESSAGE_XPATH);
		return actualTextMessage;
	}

	public static boolean verifyMakePublicToggleButtonIsVisible(Page page) {
		PlaywrightAssertions.assertThat(page.getByTestId(MAKE_PUBLIC_TOGGLE_BUTTON_DATA_TESTID)).isVisible();
		return true;
	}

	public static boolean verifyMakePublicSectionIsVisible(Page page, String title) {
		Locator tileTitle = page.locator(TILE_SECTION_TITLE_XPATH.replace("{title}", title));
		AICorePageUtils.waitFor(tileTitle);
		return tileTitle.isVisible();
	}


	public static boolean verifyDeleteSectionIsVisible(Page page, String title) {
		openDeleteSection(page);
		Locator section = page.locator(DELETE_SECTION_TITLE_XPATH.replace("{title}", title));
		AICorePageUtils.waitFor(section);
		return section.isVisible();
	}

	public static String verifyDeleteSectionTextMessage(Page page) {
		openDeleteSection(page);
		Locator message = page.locator(DELETE_SECTION_TEXT_MESSAGE_XPATH);
		AICorePageUtils.waitFor(message);
		return message.textContent().trim();
	}

	/** Opens Settings -> Dangerous unless the delete card is already shown */
	private static void openDeleteSection(Page page) {
		if (!page.locator(DELETE_SECTION_TITLE_XPATH.replace("{title}", DELETE_SECTION_TITLE)).isVisible()) {
			EditMetadataPageUtils.openDangerousSection(page);
		}
	}

	public static void clickOnDeleteButton(Page page) {
		openDeleteSection(page);
		Locator deleteButton = page.locator(DELETE_CATALOG_BUTTON_XPATH);
		deleteButton.click();
		page.locator(CONFIRMATION_POPUP_DELETE_BUTTON_XPATH).click();
	}
}
