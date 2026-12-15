package aicore.utils.page.app;

import com.microsoft.playwright.Page;

/** App library sections: bookmarks, My Apps, discoverable and system apps. */
public final class AppLibrarySectionsPageUtils {

	private AppLibrarySectionsPageUtils() {
	}

	// bookmarksection
	public static void clickBookmarkIcon(Page page, String appName) {
		AppPageUtils.clickOnBookmarkIcon(page, appName);
	}

	/** Bookmarked apps are now a "Bookmarked" section on the My Apps tab (no separate tab). */
	public static void clickOnBookmarkedAppTab(Page page) {
		AppPageUtils.clickOnMyAppsTab(page);
	}

	public static void clickOnMyAppsTab(Page page) {
		AppPageUtils.clickOnMyAppsTab(page);
	}

	public static boolean isBookmarkAppDisplayedInBookmarkSection(Page page, String appName) {
		return AppPageUtils.isAppInBookmarkedSection(page, appName);
	}

	public static void clickOnUnbookmarkforApp(Page page, String appName) {
		AppPageUtils.clickOnUnbookmarkIcon(page, appName);
	}

	// created app display in all apps section
	public static boolean isAppDisplayedInAllAppsSection(Page page, String appName) {
		return AppPageUtils.isAppInAllAppsSection(page, appName);
	}

	public static void clickOnDiscovrableApps(Page page) {
		AppPageUtils.clickOnDiscoverableAppsButton(page);
	}

	public static boolean createdAppDisplayInDiscoverableApp(Page page, String appName) {
		return AppPageUtils.isAppDisplayedOnPage(page, appName, "");
	}

	public static void clickOnSystemApps(Page page) {
		AppPageUtils.clickOnSystemAppsTab(page);
	}

	public static boolean isAppDisplayedInSystemAppsSection(Page page, String appName) {
		return AppPageUtils.isAppDisplayedOnPage(page, appName, "");
	}
}
