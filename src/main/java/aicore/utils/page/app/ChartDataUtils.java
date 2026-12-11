package aicore.utils.page.app;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.BoundingBox;

/**
 * Reads what an ECharts chart actually rendered, for asserting on chart content instead of comparing screenshots.
 *
 * The charts draw on a canvas, but the React wrapper around each one (EChartsReact) exposes the ECharts instance;
 * its getOption() is the merged option ECharts drew from: series data, axis names and styles, title, colours, etc.
 */
public final class ChartDataUtils {

	private static final String CHART_SELECTOR = "[_echarts_instance_]";
	private static final long TIMEOUT_MS = 10_000;
	private static final int POLL_MS = 250;

	/** Walks up from the chart's DOM node to the EChartsReact component and returns instance.getOption() as JSON */
	private static final String READ_OPTION_JS = """
			el => {
			  const key = Object.keys(el).find(k => k.startsWith('__reactFiber$'));
			  for (let f = key ? el[key] : null, depth = 0; f && depth < 10; f = f.return, depth++) {
			    if (f.stateNode && typeof f.stateNode.getEchartsInstance === 'function') {
			      return JSON.stringify(f.stateNode.getEchartsInstance().getOption());
			    }
			  }
			  return null;
			}
			""";

	private ChartDataUtils() {
	}

	/** The rendered option of the only chart on the page */
	public static JsonObject getRenderedOption(Page page) {
		return getRenderedOption(page.locator(CHART_SELECTOR));
	}

	/** The rendered option of the chart in {@code container} (or the chart element itself) */
	public static JsonObject getRenderedOption(Locator container) {
		Locator chart = container.locator("xpath=self::*[@_echarts_instance_] | .//*[@_echarts_instance_]").first();
		Object json = chart.evaluate(READ_OPTION_JS);
		if (json == null) {
			throw new IllegalStateException("No ECharts instance found for " + container);
		}
		return JsonParser.parseString((String) json).getAsJsonObject();
	}

	/**
	 * A value from the option by a dotted path where numeric parts index arrays, e.g. "xAxis.0.name" or
	 * "series.0.itemStyle.color"; null when the path doesn't exist
	 */
	public static JsonElement get(JsonObject option, String path) {
		JsonElement current = option;
		for (String part : path.split("\\.")) {
			if (current == null || current.isJsonNull()) {
				return null;
			}
			if (current.isJsonArray()) {
				int index = Integer.parseInt(part);
				current = index < current.getAsJsonArray().size() ? current.getAsJsonArray().get(index) : null;
			} else if (current.isJsonObject()) {
				current = current.getAsJsonObject().get(part);
			} else {
				return null;
			}
		}
		return current;
	}

	/**
	 * {@link #get} as a string (numbers and booleans in their JSON form, a one-element array as its element), or
	 * null
	 */
	public static String getString(JsonObject option, String path) {
		JsonElement value = get(option, path);
		if (value != null && value.isJsonArray() && value.getAsJsonArray().size() == 1) {
			value = value.getAsJsonArray().get(0);
		}
		if (value == null || value.isJsonNull()) {
			return null;
		}
		if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
			// 12 and 12.0 are the same setting
			BigDecimal number = value.getAsBigDecimal().stripTrailingZeros();
			return number.scale() < 0 ? number.setScale(0).toPlainString() : number.toPlainString();
		}
		return value.isJsonPrimitive() ? value.getAsString() : value.toString();
	}

	/**
	 * Asserts the chart's rendered option has the expected value at each path (see {@link #get}; values compared as
	 * strings, ignoring case, so "#4A90E2" matches "#4a90e2"). Settings reach the chart after a short delay, so the
	 * option is re-read until all match or the timeout passes; the failure lists every mismatch.
	 */
	public static void assertOption(Page page, String what, Map<String, String> expected) {
		long deadline = System.currentTimeMillis() + TIMEOUT_MS;
		Map<String, String> mismatches;
		do {
			JsonObject option = getRenderedOption(page);
			mismatches = new LinkedHashMap<>();
			for (Map.Entry<String, String> e : expected.entrySet()) {
				String actual = getString(option, e.getKey());
				if (actual == null || !actual.equalsIgnoreCase(e.getValue())) {
					mismatches.put(e.getKey(), "expected <" + e.getValue() + "> but was <" + actual + ">");
				}
			}
			if (mismatches.isEmpty()) {
				return;
			}
			page.waitForTimeout(POLL_MS); // poll interval while the setting is applied
		} while (System.currentTimeMillis() < deadline);
		throw new AssertionError(what + ": the chart doesn't show these settings: " + mismatches);
	}

	/** Asserts some dataZoom of the chart is shown and controls the given axis ("xAxisIndex" or "yAxisIndex") */
	public static void assertZoomShownFor(Page page, String what, String axisIndexKey) {
		long deadline = System.currentTimeMillis() + TIMEOUT_MS;
		do {
			JsonElement zooms = getRenderedOption(page).get("dataZoom");
			if (zooms != null && zooms.isJsonArray()) {
				for (JsonElement zoom : zooms.getAsJsonArray()) {
					JsonObject z = zoom.getAsJsonObject();
					JsonElement index = z.get(axisIndexKey);
					boolean forAxis = index != null && !index.isJsonNull()
							&& (index.isJsonArray() ? index.getAsJsonArray().contains(new JsonPrimitive(0))
									: index.getAsInt() == 0);
					boolean shown = !z.has("show") || z.get("show").getAsBoolean();
					if (forAxis && shown) {
						return;
					}
				}
			}
			page.waitForTimeout(POLL_MS); // poll interval while the zoom setting is applied
		} while (System.currentTimeMillis() < deadline);
		throw new AssertionError(what + ": no zoom shown for " + axisIndexKey + " 0");
	}

	/** Asserts the chart element's rendered size in CSS pixels (within 2px) */
	public static void assertChartSize(Page page, String what, int width, int height) {
		long deadline = System.currentTimeMillis() + TIMEOUT_MS;
		BoundingBox box;
		do {
			box = page.locator(CHART_SELECTOR).first().boundingBox();
			if (box != null && Math.abs(box.width - width) <= 2 && Math.abs(box.height - height) <= 2) {
				return;
			}
			page.waitForTimeout(POLL_MS); // poll interval while the chart is resized
		} while (System.currentTimeMillis() < deadline);
		throw new AssertionError(what + ": expected chart size " + width + "x" + height + " but was "
				+ (box == null ? "not rendered" : Math.round(box.width) + "x" + Math.round(box.height)));
	}
}
