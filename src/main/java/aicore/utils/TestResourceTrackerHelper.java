package aicore.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What the running test created (catalog ids by type, app name, team name), for its teardown to delete. Kept per
 * test thread: a test class runs on one thread while classes run in parallel. {@link #reset()} clears it, which the
 * Playwright extension does at the start of every test class so one class never sees another's resources.
 */
public final class TestResourceTrackerHelper {

	private static final ThreadLocal<TestResourceTrackerHelper> instance = ThreadLocal
			.withInitial(TestResourceTrackerHelper::new);

	public static TestResourceTrackerHelper getInstance() {
		return instance.get();
	}

	private final Map<String, String> testCatalogResources = new HashMap<>();

	private String appName;
	private String teamName;

	public static final String CATALOG_TYPE_DATABASE = "Database";
	public static final String CATALOG_TYPE_MODEL = "Model";
	public static final String CATALOG_TYPE_VECTOR = "Vector";
	public static final String CATALOG_TYPE_FUNCTION = "Function";
	public static final String CATALOG_TYPE_STORAGE = "Storage";
	public static final String CATALOG_TYPE_GUARDRAIL = "Guardrail";
	public static final String CATALOG_TYPE_APP = "App";

	public static final List<String> CATALOG_TYPES = List.of(CATALOG_TYPE_DATABASE, CATALOG_TYPE_MODEL,
			CATALOG_TYPE_VECTOR, CATALOG_TYPE_FUNCTION, CATALOG_TYPE_STORAGE);

	public void setCatalogId(String type, String id) {
		testCatalogResources.put(type, id);
	}

	public String getCatalogId(String type) {
		return testCatalogResources.get(type);
	}

	public void clearCatalogResources() {
		testCatalogResources.clear();
	}

	/** Forgets everything tracked on this thread */
	public static void reset() {
		instance.remove();
	}

	public Map<String, String> getCatalogType() {
		return new HashMap<>(testCatalogResources);
	}

	public void setAppName(String appName) {
		this.appName = appName;
	}

	public String getAppName() {
		return appName;
	}

	public void setTeamName(String teamName) {
		this.teamName = teamName;
	}

	public String getTeamName() {
		return teamName;
	}

}
