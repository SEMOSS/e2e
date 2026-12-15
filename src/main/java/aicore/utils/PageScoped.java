package aicore.utils;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import com.microsoft.playwright.Page;

/**
 * A value that a page util keeps between calls (e.g. the last download, an id read earlier in the test), held per
 * test page instead of in a static field, so tests running in parallel don't overwrite each other's values. Entries
 * go away with the page.
 */
public final class PageScoped<T> {
	private final Map<Page, T> values = Collections.synchronizedMap(new WeakHashMap<>());

	public void set(Page page, T value) {
		values.put(page, value);
	}

	/** The value set for this page, or null */
	public T get(Page page) {
		return values.get(page);
	}
}
