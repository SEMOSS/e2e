package aicore.framework;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.FormData;
import com.microsoft.playwright.options.RequestOptions;

/**
 * Calls the SEMOSS API with the session of the user logged in on the page (page.request() shares the browser
 * context's cookies). For test setup and cleanup, where clicking through the UI is slow and a failure leaves
 * resources behind; tests that exercise a feature should still drive the UI.
 */
public final class SemossApi {
	private static final Logger logger = LogManager.getLogger(SemossApi.class);

	/** Folder that holds the test resource files, e.g. "Database/TestDatabase.zip" */
	public static final String TEST_DATA_DIR = "src/test/resources/data/";
	private static final Pattern ENGINE_ID = Pattern
			.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
	private static final Pattern SMSS_ENGINE_ID = Pattern.compile("(?m)^ENGINE\\s+(\\S+)\\s*$");

	private SemossApi() {
	}

	/** Runs a pixel in a new insight and returns the first pixel's output; throws when the pixel errors */
	public static JsonElement runPixel(Page page, String pixel) {
		return runPixel(page, pixel, "new");
	}

	private static JsonElement runPixel(Page page, String pixel, String insightId) {
		JsonObject first = runPixelReturn(page, pixel, insightId).get(0).getAsJsonObject();
		JsonArray operationType = first.getAsJsonArray("operationType");
		if (operationType != null && operationType.toString().contains("\"ERROR\"")) {
			throw new IllegalStateException("Pixel failed: " + pixel + " -> " + first.get("output"));
		}
		return first.get("output");
	}

	private static JsonArray runPixelReturn(Page page, String pixel, String insightId) {
		return post(page, "api/engine/runPixel",
				RequestOptions.create().setForm(FormData.create().set("expression", pixel).set("insightId", insightId)))
				.getAsJsonObject().getAsJsonArray("pixelReturn");
	}

	/**
	 * Logs a native user in through the API: the session cookie lands in the page's browser context, so the UI is
	 * logged in on its next load. Much faster than the login form, which tests of the login page still use
	 */
	public static void login(Page page, String user, String password) {
		APIResponse response = page.request().post(UrlUtils.getApi("api/auth/login"), withCsrfToken(page,
				RequestOptions.create().setForm(FormData.create().set("username", user).set("password", password)
						.set("disableRedirect", "true"))));
		if (response.status() != 200) {
			throw new IllegalStateException("Login as " + user + " failed with HTTP " + response.status());
		}
	}

	/** Ends the server session and clears the browser context's cookies, so the next login starts clean */
	public static void logout(Page page) {
		try {
			APIResponse response = page.request().get(UrlUtils.getApi("api/auth/logout/all?disableRedirect=true"));
			if (!response.ok()) {
				logger.warn("Logout returned HTTP {}", response.status());
			}
		} finally {
			page.context().clearCookies();
		}
	}

	/**
	 * Deletes an engine (database, model, vector, function, storage, guardrail) by id, or by exact name when given
	 * something that is not an id (every engine of the user with that name); false when nothing was deleted
	 */
	public static boolean deleteEngine(Page page, String engineIdOrName) {
		if (engineIdOrName == null || engineIdOrName.isBlank()) {
			logger.warn("No engine id or name given to delete");
			return false;
		}
		List<String> ids = ENGINE_ID.matcher(engineIdOrName).matches() ? List.of(engineIdOrName)
				: engineIdsByName(page, engineIdOrName);
		if (ids.isEmpty()) {
			logger.warn("No engine named {} to delete", engineIdOrName);
			return false;
		}
		boolean deleted = true;
		for (String id : ids) {
			try {
				deleteEngineById(page, id);
			} catch (RuntimeException e) {
				logger.warn("Could not delete engine {}: {}", id, e.getMessage());
				deleted = false;
			}
		}
		return deleted;
	}

	/**
	 * Deletes an app (project) by id, or by exact name when given something that is not an id (every app of the user
	 * with that name); false when nothing was deleted
	 */
	public static boolean deleteApp(Page page, String appIdOrName) {
		if (appIdOrName == null || appIdOrName.isBlank()) {
			logger.warn("No app id or name given to delete");
			return false;
		}
		List<String> ids = ENGINE_ID.matcher(appIdOrName).matches() ? List.of(appIdOrName)
				: appIdsByName(page, appIdOrName);
		if (ids.isEmpty()) {
			logger.warn("No app named {} to delete", appIdOrName);
			return false;
		}
		boolean deleted = true;
		for (String id : ids) {
			try {
				runPixel(page, "DeleteProject(project=[" + quote(id) + "]);");
			} catch (RuntimeException e) {
				logger.warn("Could not delete app {}: {}", id, e.getMessage());
				deleted = false;
			}
		}
		return deleted;
	}

	/** Sets the tags of an engine (its "tag" metadata) as the logged-in user, who must be able to edit it */
	public static void setEngineTags(Page page, String engineId, List<String> tags) {
		StringBuilder tagList = new StringBuilder();
		for (String tag : tags) {
			tagList.append(tagList.length() == 0 ? "" : ",").append(quote(tag));
		}
		runPixel(page, "SetDatabaseMetadata(database=[" + quote(engineId) + "], meta=[{\"tag\":[" + tagList + "]}]);");
	}

	/** Ids of the logged-in user's apps named exactly {@code name} */
	public static List<String> appIdsByName(Page page, String name) {
		List<String> ids = new ArrayList<>();
		for (JsonElement app : runPixel(page, "MyProjects(filterWord=[" + quote(name) + "]);").getAsJsonArray()) {
			JsonObject a = app.getAsJsonObject();
			if (name.equals(a.get("project_name").getAsString())) {
				ids.add(a.get("project_id").getAsString());
			}
		}
		return ids;
	}

	/**
	 * Deletes an engine as its owner, or else through the admin delete (when the user is an admin): an engine whose
	 * owner record is gone, e.g. after a run stopped half-way through a permission change, can only be removed that
	 * way, and until it is, uploading a zip with its id fails with "Engine id already exists". Throws when neither
	 * works (no such engine, or not allowed).
	 */
	private static void deleteEngineById(Page page, String id) {
		try {
			runPixel(page, "DeleteEngine(engine=[" + quote(id) + "]);");
		} catch (RuntimeException notOwner) {
			try {
				runPixel(page, "AdminDeleteEngine(engine=[" + quote(id) + "]);");
				logger.info("Deleted engine {} through the admin delete ({})", id, notOwner.getMessage());
			} catch (RuntimeException notAdmin) {
				throw notOwner;
			}
		}
	}

	/**
	 * Deletes a custom team (group) through the admin API, which also removes the team's access to engines, apps and
	 * insights. The logged-in user must be an admin. Returns false (and logs) when the team could not be deleted.
	 */
	public static boolean deleteTeam(Page page, String teamName) {
		if (teamName == null || teamName.isBlank()) {
			return false;
		}
		APIResponse response = page.request().post(UrlUtils.getApi("api/auth/admin/group/deleteGroup"), withCsrfToken(page,
				RequestOptions.create().setForm(FormData.create().set("groupId", teamName).set("type", "CUSTOM"))));
		if (!response.ok()) {
			logger.warn("Could not delete team {}: HTTP {} {}", teamName, response.status(), response.text());
			return false;
		}
		return true;
	}

	/** Ids of the logged-in user's engines named exactly {@code name} */
	public static List<String> engineIdsByName(Page page, String name) {
		List<String> ids = new ArrayList<>();
		for (JsonElement engine : runPixel(page, "MyEngines(filterWord=[" + quote(name) + "]);").getAsJsonArray()) {
			JsonObject e = engine.getAsJsonObject();
			if (name.equals(e.get("engine_name").getAsString())) {
				ids.add(e.get("engine_id").getAsString());
			}
		}
		return ids;
	}

	/**
	 * Deletes the engine a test zip creates (its id is fixed in the zip) if an earlier run left it behind, as the
	 * logged-in user: as its owner, or through the admin delete when the user is an admin. Nothing happens when there
	 * is no such engine, or when the user may not delete it (the upload then reports the clash).
	 */
	public static void deleteEngineLeftFromZip(Page page, String zipFileName) {
		engineIdInZip(Paths.get(TEST_DATA_DIR + zipFileName)).ifPresent(id -> {
			try {
				deleteEngineById(page, id);
				logger.info("Deleted engine {} left by an earlier run before uploading {}", id, zipFileName);
			} catch (RuntimeException e) {
				// usual case: nothing left over
				logger.debug("No engine {} deleted before upload: {}", id, e.getMessage());
			}
		});
	}

	/**
	 * Uploads an engine zip (path under {@link #TEST_DATA_DIR}) as the logged-in user and returns the new engine id.
	 * The test zips carry a fixed engine id, so an engine left by an earlier run is deleted first.
	 */
	/** Deletes the engine a zip would create, in a separate session of the native admin (the page stays as is) */
	private static void deleteEngineLeftFromZipAsAdmin(Page page, String zipFileName) {
		try (BrowserContext adminContext = page.context().browser().newContext()) {
			Page adminPage = adminContext.newPage();
			login(adminPage, ConfigUtils.getValue(AICoreTestConstants.NATIVE_USERNAME),
					ConfigUtils.getValue(AICoreTestConstants.NATIVE_PASSWORD));
			deleteEngineLeftFromZip(adminPage, zipFileName);
		}
	}

	public static String uploadEngineZip(Page page, String zipFileName, String engineType) {
		Path zip = Paths.get(TEST_DATA_DIR + zipFileName);
		deleteEngineLeftFromZip(page, zipFileName);
		// files are uploaded into an insight's space, then imported from there
		String insightId = post(page, "api/engine/runPixel",
				RequestOptions.create().setForm(FormData.create().set("expression", "1+1;").set("insightId", "new")))
				.getAsJsonObject().get("insightID").getAsString();
		String fileLocation = post(page, "api/uploadFile/baseUpload?insightId=" + insightId,
				RequestOptions.create().setMultipart(FormData.create().set("file", zip)))
				.getAsJsonArray().get(0).getAsJsonObject().get("fileLocation").getAsString();
		String upload = "UploadEngine(filePath=[" + quote(fileLocation) + "], engineTypes=[" + quote(engineType) + "]);";
		JsonElement output;
		try {
			output = runPixel(page, upload, insightId);
		} catch (IllegalStateException e) {
			if (!e.getMessage().contains("Engine id already exists")) {
				throw e;
			}
			// an earlier run left the engine under another owner, which this user can't delete
			deleteEngineLeftFromZipAsAdmin(page, zipFileName);
			output = runPixel(page, upload, insightId);
		}
		String engineId = output.getAsJsonObject().get("engine_id").getAsString();
		logger.info("Uploaded {} as {} engine {}", zipFileName, engineType, engineId);
		return engineId;
	}

	/**
	 * Creates an H2 database from a delimited file (path under {@link #TEST_DATA_DIR}) with one table, as the logged-in
	 * user, through the same RdbmsUploadTableData pixel the "file uploads" import page runs. Returns the new id.
	 *
	 * @param dataTypes the column types as a JSON object, e.g. {"Age":"INT","BMI":"DOUBLE"}
	 */
	public static String uploadDelimitedFileAsDatabase(Page page, String databaseName, String fileName, String delimiter,
			String dataTypes, String tableName) {
		String insightId = post(page, "api/engine/runPixel",
				RequestOptions.create().setForm(FormData.create().set("expression", "1+1;").set("insightId", "new")))
				.getAsJsonObject().get("insightID").getAsString();
		String fileLocation = post(page, "api/uploadFile/baseUpload?insightId=" + insightId,
				RequestOptions.create().setMultipart(FormData.create().set("file", Paths.get(TEST_DATA_DIR + fileName))))
				.getAsJsonArray().get(0).getAsJsonObject().get("fileLocation").getAsString();
		JsonElement output = runPixel(page, "RdbmsUploadTableData(database=[" + quote(databaseName) + "], filePath=["
				+ quote(fileLocation) + "], delimiter=[" + quote(delimiter) + "], dataTypeMap=[" + dataTypes
				+ "], existing=[false], table=[" + quote(tableName) + "]);", insightId);
		String id = findEngineId(output);
		if (id == null) {
			throw new IllegalStateException("No database id in the upload result: " + output);
		}
		logger.info("Created database {} ({}) from {}", databaseName, id, fileName);
		return id;
	}

	/** The first engine id (a UUID value) in a pixel output */
	private static String findEngineId(JsonElement element) {
		if (element == null || element.isJsonNull()) {
			return null;
		}
		if (element.isJsonPrimitive()) {
			String value = element.getAsString();
			return ENGINE_ID.matcher(value).matches() ? value : null;
		}
		if (element.isJsonArray()) {
			for (JsonElement e : element.getAsJsonArray()) {
				String id = findEngineId(e);
				if (id != null) {
					return id;
				}
			}
			return null;
		}
		JsonObject object = element.getAsJsonObject();
		for (String key : new String[] { "database_id", "engine_id", "app_id" }) {
			if (object.has(key)) {
				String id = findEngineId(object.get(key));
				if (id != null) {
					return id;
				}
			}
		}
		for (String key : object.keySet()) {
			String id = findEngineId(object.get(key));
			if (id != null) {
				return id;
			}
		}
		return null;
	}

	/** The engine id written in the zip's smss file, if any */
	public static Optional<String> engineIdInZip(Path zip) {
		try (ZipFile zipFile = new ZipFile(zip.toFile())) {
			for (ZipEntry entry : java.util.Collections.list(zipFile.entries())) {
				if (entry.getName().endsWith(".smss")) {
					String smss = new String(zipFile.getInputStream(entry).readAllBytes(), StandardCharsets.UTF_8);
					Matcher m = SMSS_ENGINE_ID.matcher(smss);
					if (m.find()) {
						return Optional.of(m.group(1));
					}
				}
			}
			return Optional.empty();
		} catch (IOException e) {
			throw new UncheckedIOException("Could not read " + zip, e);
		}
	}

	private static JsonElement post(Page page, String path, RequestOptions options) {
		APIResponse response = page.request().post(UrlUtils.getApi(path), withCsrfToken(page, options));
		String body = response.text();
		if (!response.ok()) {
			throw new IllegalStateException("POST " + path + " returned HTTP " + response.status() + ": " + body);
		}
		return JsonParser.parseString(body);
	}

	/** Header the server's CSRF protection (Tomcat's RestCsrfPreventionFilter) reads the token from */
	public static final String CSRF_HEADER = "X-CSRF-Token";
	/** Answers a GET sent with the {@link #CSRF_HEADER} "Fetch" with the session's token, as the UI does */
	public static final String CSRF_FETCH_PATH = "api/config/fetchCsrf";

	/**
	 * Adds the session's CSRF token to a request. With CSRF protection on, the server answers every POST without the
	 * token with HTTP 403; with it off, there is no token and the request is left as it is. The token belongs to the
	 * browser context's session, which page.request() shares, so it is fetched for each request (the session changes
	 * on login and logout).
	 */
	private static RequestOptions withCsrfToken(Page page, RequestOptions options) {
		APIResponse response = page.request().get(UrlUtils.getApi(CSRF_FETCH_PATH),
				RequestOptions.create().setHeader(CSRF_HEADER, "Fetch"));
		String token = response.headers().get(CSRF_HEADER.toLowerCase());
		if (token != null && !token.isBlank()) {
			options.setHeader(CSRF_HEADER, token);
		}
		return options;
	}

	/**
	 * Pixel string literal, written the way the UI writes it: the values used here (ids, server file paths such as
	 * "\TestDatabase.zip") are passed as-is and must not contain quotes
	 */
	private static String quote(String value) {
		if (value.contains("\"")) {
			throw new IllegalArgumentException("Pixel value must not contain quotes: " + value);
		}
		return "\"" + value + "\"";
	}
}
