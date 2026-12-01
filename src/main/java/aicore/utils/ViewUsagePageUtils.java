package aicore.utils;

import java.util.ArrayList;
import java.util.List;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

/*
 * Usage tab of a catalog item: "API & SDK Usage" shows one tab per channel (Pixel, Python, Java...),
 * each with its full heading (e.g. "How to use in Pixel") above its markdown.
 */
public class ViewUsagePageUtils {

	private static final String USAGE_TAB_XPATH = "//button[text()='Usage']";
	private static final String USAGE_TAB_BY_NAME_XPATH = "//button[text()='{UsageTab}']";
	private static final String CHANNEL_TABS_XPATH = "//h4[normalize-space()='API & SDK Usage']/following::div[@role='tablist'][1]//button[@role='tab']";
	private static final String ACTIVE_SECTION_HEADING_XPATH = "//div[@role='tabpanel'][@data-state='active']//h2";
	private static final String SECTION_HEADING_XPATH = "//div[@role='tabpanel']//h2[normalize-space()='{heading}']";
	private static final String SECTION_CODE_XPATH = SECTION_HEADING_XPATH + "/following-sibling::*[@data-slot='markdown']";

	public static void clickOnUsageTab(Page page) {
		page.locator(USAGE_TAB_XPATH).isVisible();
		page.locator(USAGE_TAB_XPATH).click();
	}

	/** Clicks the tab with the given name, e.g. "Usage" */
	public static void clickUsageTab(Page page, String usageTab) {
		page.locator(USAGE_TAB_BY_NAME_XPATH.replace("{UsageTab}", usageTab)).isVisible();
		page.locator(USAGE_TAB_BY_NAME_XPATH.replace("{UsageTab}", usageTab)).click();
	}

	/** Whether one of the usage channels is headed with the example's title */
	public static boolean verifyExample(Page page, String example) {
		return openSection(page, example);
	}

	/** Text of the usage section headed with the given title, e.g. "How to use in Pixel" */
	public static String getSectionCode(Page page, String heading) {
		if (!openSection(page, heading)) {
			throw new AssertionError("Usage section not found: " + heading + " (sections: " + getSectionHeadings(page) + ")");
		}
		return page.locator(SECTION_CODE_XPATH.replace("{heading}", heading)).first().textContent().trim();
	}

	/** Headings of every usage channel, opening each tab in turn */
	public static List<String> getSectionHeadings(Page page) {
		Locator tabs = page.locator(CHANNEL_TABS_XPATH);
		AICorePageUtils.waitFor(tabs.first());
		Locator activeHeading = page.locator(ACTIVE_SECTION_HEADING_XPATH);
		List<String> headings = new ArrayList<>();
		for (int i = 0; i < tabs.count(); i++) {
			Locator tab = tabs.nth(i);
			tab.click();
			PlaywrightAssertions.assertThat(tab).hasAttribute("data-state", "active");
			AICorePageUtils.waitFor(activeHeading.first());
			headings.add(activeHeading.first().innerText().trim());
		}
		return headings;
	}

	/** Opens the channel tab whose section has the given heading */
	private static boolean openSection(Page page, String heading) {
		Locator tabs = page.locator(CHANNEL_TABS_XPATH);
		AICorePageUtils.waitFor(tabs.first());
		Locator activeHeading = page.locator(ACTIVE_SECTION_HEADING_XPATH);
		for (int i = 0; i < tabs.count(); i++) {
			Locator tab = tabs.nth(i);
			tab.click();
			PlaywrightAssertions.assertThat(tab).hasAttribute("data-state", "active");
			AICorePageUtils.waitFor(activeHeading.first());
			if (heading.equals(activeHeading.first().innerText().trim())) {
				return true;
			}
		}
		return false;
	}
}
