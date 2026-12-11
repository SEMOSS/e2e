package aicore.utils;

import org.junit.jupiter.api.Assumptions;

import com.google.gson.JsonElement;
import com.microsoft.playwright.Page;

import aicore.framework.SemossApi;

/**
 * Checks for things a server may or may not have (they vary between deployments). Tests that need one skip with a
 * clear reason, through a JUnit assumption, instead of failing or being disabled for every server.
 */
public final class TestEnvironment {

	private TestEnvironment() {
	}

	/** Whether the Template Catalog offers an app template with exactly this name to the logged-in user */
	public static boolean isTemplateAvailable(Page page, String templateName) {
		JsonElement templates = SemossApi.runPixel(page,
				"MyProjects(filterWord=[\"" + templateName + "\"], onlyTemplates=[true]);");
		for (JsonElement template : templates.getAsJsonArray()) {
			// the catalog shows the display name when there is one
			for (String key : new String[] { "project_display_name", "project_name" }) {
				JsonElement name = template.getAsJsonObject().get(key);
				if (name != null && !name.isJsonNull() && templateName.equals(name.getAsString())) {
					return true;
				}
			}
		}
		return false;
	}

	/** Skips the current test when the server has no such app template (dev builds ship none) */
	public static void assumeTemplateAvailable(Page page, String templateName) {
		Assumptions.assumeTrue(isTemplateAvailable(page, templateName),
				"App template '" + templateName + "' is not in this server's Template Catalog");
	}
}
