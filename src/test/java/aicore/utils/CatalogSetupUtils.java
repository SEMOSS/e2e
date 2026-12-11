package aicore.utils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Locale;
import java.util.regex.Pattern;

import com.microsoft.playwright.Page;

import aicore.framework.SemossApi;
import aicore.framework.UrlUtils;

/**
 * Test setup that creates catalogs through the API instead of the UI. Use it where a catalog is a precondition; tests
 * of the import pages themselves should still go through the UI.
 */
public final class CatalogSetupUtils {

	private CatalogSetupUtils() {
	}

	/**
	 * Uploads a catalog zip (path under src/test/resources/data/) as the logged-in user, registers it for teardown and
	 * opens its page. The test zips carry a fixed engine id, so a catalog left by an earlier run is deleted first.
	 *
	 * @param catalogType one of the TestResourceTrackerHelper.CATALOG_TYPE_* values, e.g. "Model"
	 * @return the new catalog's id
	 */
	public static String uploadCatalogZip(Page page, String catalogType, String catalogName, String zipFileName) {
		String id = SemossApi.uploadEngineZip(page, zipFileName, catalogType.toUpperCase(Locale.ROOT));
		// registered for teardown, as copying the id on the page does
		TestResourceTrackerHelper.getInstance().setCatalogId(catalogType, id);
		try {
			// the UI's catalog routes are #/<type>/<id>, e.g. #/model/<id>
			String url = UrlUtils.getUrl("#/" + catalogType.toLowerCase(Locale.ROOT) + "/" + id);
			boolean alreadyInApp = page.url().contains("#/");
			page.navigate(url);
			if (alreadyInApp) {
				// only the hash changed, and the catalog page keeps showing the previous catalog: load it fresh
				page.reload();
			}
			assertThat(page.getByTestId("Title"))
					.containsText(Pattern.compile(CommonUtils.escapeForJsRegex(catalogName), Pattern.CASE_INSENSITIVE));
		} catch (RuntimeException | AssertionError e) {
			// the caller never gets the id, so its teardown can't delete the catalog: do it here
			SemossApi.deleteEngine(page, id);
			throw e;
		}
		return id;
	}

	/**
	 * Opens a catalog's page by its URL (loaded fresh) and waits for its title. Merged tests use it to start each
	 * section from the catalog page, whatever the previous section left open.
	 *
	 * @param catalogType one of the TestResourceTrackerHelper.CATALOG_TYPE_* values, e.g. "Database"
	 */
	public static void openCatalogPage(Page page, String catalogType, String catalogId, String catalogName) {
		String url = UrlUtils.getUrl("#/" + catalogType.toLowerCase(Locale.ROOT) + "/" + catalogId);
		boolean alreadyInApp = page.url().contains("#/");
		page.navigate(url);
		if (alreadyInApp) {
			// only the hash changed, and the catalog page keeps showing the previous catalog: load it fresh
			page.reload();
		}
		assertThat(page.getByTestId("Title"))
				.containsText(Pattern.compile(CommonUtils.escapeForJsRegex(catalogName), Pattern.CASE_INSENSITIVE));
	}
}
