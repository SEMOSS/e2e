package aicore.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import aicore.catalog.impl.AbstractEngineCatalogPage;
import aicore.pages.base.CommonSelectors;
import aicore.pages.base.EditMetadataPageUtils;

public class GuardrailPageUtils {
	private static final String GUARDRAIL_TOAST_MESSAGE_XPATH = CommonSelectors.TOAST_MESSAGE_XPATH;
	private static final String SELECT_GUARDRAIL_CATALOG_XPATH = "//p[text()='{catalogName}']";

	/** On the guardrail catalog page: deletes the guardrail with this name if there is one */
	public static void deleteGuardrailIfExists(Page page, String guardrailName) {
		AbstractEngineCatalogPage.deleteCatalogIfExists(page, AbstractEngineCatalogPage.CATALOG_TYPE.GUARDRAIL,
				guardrailName);
	}

	public static void clickOnAddGuardrailButton(Page page) {
		CatalogPageUtils.clickAddCatalogButton(page, "Guardrail");
	}

	public static String verifyGuardrailTitle(Page page, String guardrailTitle) {
		Locator actualGuardrailTitle = page.getByRole(AriaRole.HEADING,
				new Page.GetByRoleOptions().setName(guardrailTitle));
		AICorePageUtils.waitFor(actualGuardrailTitle);
		return actualGuardrailTitle.textContent().trim();
	}

	public static String verifyToastMessage(Page page, String toastMessage) {
		Locator toast = page.locator(GUARDRAIL_TOAST_MESSAGE_XPATH.replace("{toastMessage}", toastMessage));
		return AICorePageUtils.verifySuccessToastMessage(page, toast);
	}

	public static Path downloadCatalog(Page page) {
		EditMetadataPageUtils.openExportSection(page);
		Download download = page.waitForDownload(() -> {
			page.getByTestId(CommonSelectors.ENGINE_EXPORT_BUTTON_TEST_ID).click();
		});
		Path downloadPath = Paths.get("downloads", download.suggestedFilename());
		try {
			Files.createDirectories(downloadPath.getParent());
			download.saveAs(downloadPath);
		} catch (IOException e) {
			throw new RuntimeException("Failed to save downloaded file", e);
		}
		return downloadPath;
	}

	public static void searchGuardrailCatalog(Page page, String searchText) {
		Locator searchBox = page.getByTestId("search-bar");
		searchBox.click();
		// waits for the list request with this search (the box is debounced)
		CatalogPageUtils.fillCatalogSearch(page, searchBox, searchText);
	}

	public static boolean verifySearchedGuardrailCatalogTitle(Page page, String guardrailTitle) {
		Locator searchBox = page.locator(SELECT_GUARDRAIL_CATALOG_XPATH.replace("{catalogName}", guardrailTitle));
		return searchBox.isVisible();
	}

	public static void selectTheGuardrailCatalog(Page page, String catalogName) {
		Locator searchBox = page.locator(SELECT_GUARDRAIL_CATALOG_XPATH.replace("{catalogName}", catalogName));
		searchBox.click();
	}

}
