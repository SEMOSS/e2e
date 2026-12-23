package aicore.framework;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;

/**
 * Collects semoss-ui code coverage while the e2e tests run.
 *
 * Works only against a UI built with Istanbul instrumentation (see coverage/README.md), which keeps its counters in
 * {@code window.__coverage__}. Each document's counters are written as one JSON file into {@code UI_COVERAGE_DIR}
 * (default target/ui-coverage/.nyc_output), which {@code nyc report} merges into one report.
 *
 * Counters live in the page, so they are saved twice: when a document is unloaded by a full navigation (best effort,
 * through an exposed binding) and when the test's page is closed. Off unless {@code UI_COVERAGE=true}.
 */
public final class UiCoverage {

	private static final Logger logger = LogManager.getLogger(UiCoverage.class);

	private static final String BINDING = "__e2eSaveUiCoverage";

	private static final String SAVE_ON_UNLOAD_SCRIPT = "window.addEventListener('pagehide', () => {"
			+ "  if (window.__coverage__ && window." + BINDING + ") {"
			+ "    window." + BINDING + "(JSON.stringify(window.__coverage__));"
			+ "  }"
			+ "});";

	private static final String READ_COVERAGE_SCRIPT = "() => window.__coverage__ ? JSON.stringify(window.__coverage__) : null";

	private static final boolean ENABLED = Boolean.parseBoolean(ConfigUtils.getValue("UI_COVERAGE"));

	private static final Path OUTPUT_DIR = Paths.get(valueOr("UI_COVERAGE_DIR", "target/ui-coverage/.nyc_output"));

	private static boolean warnedUninstrumented;

	private UiCoverage() {
	}

	public static boolean isEnabled() {
		return ENABLED;
	}

	/** Saves each document's counters when a full navigation unloads it; call once per new browser context */
	public static void install(BrowserContext context) {
		if (!ENABLED) {
			return;
		}
		context.exposeBinding(BINDING, (source, args) -> {
			if (args.length > 0 && args[0] instanceof String json) {
				write(json);
			}
			return null;
		});
		context.addInitScript(SAVE_ON_UNLOAD_SCRIPT);
	}

	/** Saves the counters of the page's current document; call before the page is closed */
	public static void save(Page page) {
		if (!ENABLED || page == null || page.isClosed()) {
			return;
		}
		try {
			Object json = page.evaluate(READ_COVERAGE_SCRIPT);
			if (json instanceof String s) {
				write(s);
			} else if (!warnedUninstrumented) {
				warnedUninstrumented = true;
				logger.warn("UI_COVERAGE is on but the page has no window.__coverage__: is the UI built with "
						+ "SEMOSS_UI_COVERAGE=true? (see coverage/README.md)");
			}
		} catch (PlaywrightException e) {
			logger.warn("Could not read UI coverage from the page: {}", e.getMessage());
		}
	}

	private static synchronized void write(String json) {
		try {
			Files.createDirectories(OUTPUT_DIR);
			Files.writeString(OUTPUT_DIR.resolve("coverage-" + UUID.randomUUID() + ".json"), json,
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			logger.warn("Could not write UI coverage to {}: {}", OUTPUT_DIR, e.getMessage());
		}
	}

	private static String valueOr(String key, String fallback) {
		String value = ConfigUtils.getValue(key);
		return value == null || value.isBlank() ? fallback : value;
	}
}
