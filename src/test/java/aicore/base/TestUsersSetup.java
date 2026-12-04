package aicore.base;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.framework.SemossApi;
import aicore.framework.UrlUtils;
import aicore.utils.extensions.PlaywrightExtension;

/**
 * Creates the test users from the config (native admin, second admin, author, editor, read) on a fresh server: sets
 * the initial admin, registers each user that can't log in yet (first name = username, last name "lastname"), and
 * makes the second admin an admin. Users that already exist are left alone, so it is safe to run again.
 *
 * Run: {@code ./mvnw test-compile exec:java -Dexec.mainClass=aicore.base.TestUsersSetup -Dexec.classpathScope=test}
 */
public final class TestUsersSetup {
	private static final Logger logger = LogManager.getLogger(TestUsersSetup.class);

	private TestUsersSetup() {
	}

	public static void main(String[] args) throws IOException {
		UrlUtils.initFromConfig();
		ServerReadiness.waitForServer();
		try (Playwright playwright = Playwright.create();
				Browser browser = playwright.chromium().launch(PlaywrightExtension.getLaunchOptions())) {
			Page page = browser.newContext().newPage();
			page.setDefaultTimeout(Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT)));
			logger.info("Creating users");
			createUsers(page);
		}
	}

	/**
	 * Registers every user, then grants the second admin; a step that fails is logged and the rest still run, and the
	 * failures are reported together at the end
	 */
	public static void createUsers(Page page) {
		String adminUser = ConfigUtils.getValue(AICoreTestConstants.NATIVE_USERNAME);
		String adminPassword = ConfigUtils.getValue(AICoreTestConstants.NATIVE_PASSWORD);
		String adminUser2 = ConfigUtils.getValue(AICoreTestConstants.ADMIN_USERNAME);
		setupInitialAdmin(page, adminUser);

		java.util.List<String> failures = new java.util.ArrayList<>();
		String[][] users = { { adminUser, adminPassword },
				{ adminUser2, ConfigUtils.getValue(AICoreTestConstants.ADMIN_PASSWORD) },
				{ ConfigUtils.getValue(AICoreTestConstants.AUTHOR_USERNAME),
						ConfigUtils.getValue(AICoreTestConstants.AUTHOR_PASSWORD) },
				{ ConfigUtils.getValue(AICoreTestConstants.EDITOR_USERNAME),
						ConfigUtils.getValue(AICoreTestConstants.EDITOR_PASSWORD) },
				{ ConfigUtils.getValue(AICoreTestConstants.READ_USERNAME),
						ConfigUtils.getValue(AICoreTestConstants.READ_PASSWORD) } };
		for (String[] user : users) {
			try {
				registerUser(page, user[0], user[1]);
			} catch (RuntimeException | AssertionError e) {
				logger.error("Registering {} failed", user[0], e);
				failures.add("register " + user[0] + ": " + e.getMessage());
			}
		}
		try {
			makeUserAdmin(adminUser, adminPassword, adminUser2);
		} catch (RuntimeException e) {
			logger.error("Making {} admin failed", adminUser2, e);
			failures.add("make " + adminUser2 + " admin: " + e.getMessage());
		}
		if (!failures.isEmpty()) {
			throw new IllegalStateException("User setup had failures:\n  " + String.join("\n  ", failures));
		}
	}

	/** On a fresh server, the setAdmin page names the first admin */
	private static void setupInitialAdmin(Page page, String userName) {
		page.navigate(UrlUtils.getApi("setAdmin/"));
		if (!page.url().equals(UrlUtils.getApi("setAdmin/"))) {
			logger.info("Initial admin already set (redirected to {}); {} must already be an admin", page.url(), userName);
			return;
		}
		page.locator("#user-id").fill(userName);
		// the page can still be served after the initial admin is set; the server then refuses with a 400
		com.microsoft.playwright.Response response = page.waitForResponse(r -> r.url().contains("setInitialAdmins"),
				() -> page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")).click());
		if (response.status() == 200) {
			logger.info("Set initial admin {}", userName);
		} else {
			logger.info("Initial admin not set (server answered {}): it is set already; {} must already be an admin",
					response.status(), userName);
		}
	}

	private static void registerUser(Page page, String userName, String password) {
		if (canLogin(userName, password)) {
			logger.info("User {} already exists, skipping registration", userName);
			return;
		}
		String url = UrlUtils.getUrl("#/login");
		page.navigate(url);
		page.waitForURL(url);
		page.reload();
		page.getByTestId("loginPage-button-registerPage").click();
		page.getByTestId("loginPage-textField-firstNameRegister").fill(userName);
		page.getByTestId("loginPage-textField-lastNameRegister").fill("lastname");
		page.getByTestId("loginPage-textField-usernameRegister").fill(userName);
		page.getByTestId("loginPage-textField-emailRegister").fill(userName + "@test.com");
		page.getByTestId("loginPage-textField-passwordRegister").fill(password);
		page.getByTestId("loginPage-textField-passwordConfirm").fill(password);
		page.getByTestId("loginPage-button-register").click();
		// a rejected registration (e.g. a password the server's rules refuse) shows its reason instead
		try {
			assertThat(page.getByText("Account registration successful. Log in below.")).isVisible();
		} catch (AssertionError e) {
			String shown = page.locator("[role=alert], .MuiAlert-message, .MuiFormHelperText-root").allInnerTexts()
					.toString();
			throw new AssertionError("Registration of " + userName + " not confirmed; the page shows: " + shown, e);
		}
		logger.info("Registered {}", userName);
	}

	/** Whether these native credentials log in; uses its own HTTP client so no browser session logs in */
	private static boolean canLogin(String userName, String password) {
		return nativeLogin(newSessionClient(), userName, password);
	}

	/** An HTTP client that keeps the server session's cookie, which the CSRF token and the login belong to */
	private static HttpClient newSessionClient() {
		return HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
	}

	/**
	 * Native login without the redirect: 200 for valid credentials, 401 for wrong ones (with the redirect, success is
	 * a 302, which a client can't tell apart from other redirects)
	 */
	private static boolean nativeLogin(HttpClient client, String userName, String password) {
		return nativeLoginStatus(client, userName, password) == 200;
	}

	private static int nativeLoginStatus(HttpClient client, String userName, String password) {
		return postForm(client, "api/auth/login", "username", userName, "password", password, "disableRedirect",
				"true");
	}

	/**
	 * Logs in as an existing admin through the API and grants admin to a native user. editUser overwrites name,
	 * email and phone with whatever it is sent, so this sends the user's current record with only admin changed
	 */
	private static void makeUserAdmin(String adminUser, String adminPassword, String userName) {
		HttpClient client = newSessionClient();
		int loginStatus = nativeLoginStatus(client, adminUser, adminPassword);
		if (loginStatus != 200) {
			throw new IllegalStateException("Could not log in as " + adminUser + " to make " + userName
					+ " admin: api/auth/login answered " + (loginStatus == -1 ? "nothing (see the warning above)"
							: "HTTP " + loginStatus + " (401: wrong user name or password)"));
		}
		JsonObject user = findNativeUser(client, userName);
		JsonElement admin = user.get("admin");
		if (admin != null && !admin.isJsonNull()
				&& (admin.getAsJsonPrimitive().isBoolean() ? admin.getAsBoolean() : admin.getAsInt() == 1)) {
			logger.info("{} is already admin", userName);
			return;
		}
		user.addProperty("admin", true);
		int status = postForm(client, "api/auth/admin/user/editUser", "user", user.toString());
		if (status != 200) {
			throw new IllegalStateException("Making " + userName + " admin failed with HTTP " + status);
		}
		logger.info("Made {} admin", userName);
	}

	/** The native user's record from the admin user list (needs an admin session on the client) */
	private static JsonObject findNativeUser(HttpClient client, String userName) {
		String path = "api/auth/admin/user/getAllUsers?filterWord=" + URLEncoder.encode(userName, StandardCharsets.UTF_8)
				+ "&limit=100&offset=0";
		HttpRequest request = HttpRequest.newBuilder(URI.create(UrlUtils.getApi(path))).GET().build();
		HttpResponse<String> response;
		try {
			response = client.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException e) {
			throw new IllegalStateException("Looking up user " + userName + " failed", e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while looking up user " + userName, e);
		}
		if (response.statusCode() == 401 || response.statusCode() == 403) {
			// the initial admin is whoever was named first on the setAdmin page, e.g. by hand when the server came up
			throw new IllegalStateException("The logged-in user is not an admin (HTTP " + response.statusCode()
					+ "): the server's initial admin may have been set to someone else before this ran. Log in as an admin, make "
					+ ConfigUtils.getValue(AICoreTestConstants.NATIVE_USERNAME) + " and " + userName
					+ " admins (Settings > Admin > Members), then run this again");
		}
		if (response.statusCode() != 200) {
			throw new IllegalStateException("Looking up user " + userName + " failed with HTTP " + response.statusCode());
		}
		for (JsonElement element : JsonParser.parseString(response.body()).getAsJsonArray()) {
			JsonObject candidate = element.getAsJsonObject();
			if (userName.equals(candidate.get("id").getAsString())
					&& "NATIVE".equals(candidate.get("type").getAsString())) {
				return candidate;
			}
		}
		throw new IllegalStateException("Native user " + userName + " not found in the admin user list");
	}

	/**
	 * POSTs url-encoded name/value pairs to a Monolith API path, with the session's CSRF token when the server has CSRF
	 * protection on (it answers a POST without one with HTTP 403); returns the HTTP status (-1 on error)
	 */
	private static int postForm(HttpClient client, String apiPath, String... nameValues) {
		StringBuilder form = new StringBuilder();
		for (int i = 0; i < nameValues.length; i += 2) {
			if (i > 0) {
				form.append('&');
			}
			form.append(nameValues[i]).append('=').append(URLEncoder.encode(nameValues[i + 1], StandardCharsets.UTF_8));
		}
		HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(UrlUtils.getApi(apiPath)))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(form.toString()));
		try {
			csrfToken(client).ifPresent(token -> builder.header(SemossApi.CSRF_HEADER, token));
			HttpRequest request = builder.build();
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() >= 400) {
				logger.info("POST to {} answered HTTP {}: {}", apiPath, response.statusCode(), response.body());
			}
			return response.statusCode();
		} catch (IOException e) {
			logger.warn("POST to {} failed", apiPath, e);
			return -1;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return -1;
		}
	}

	/** The CSRF token of the client's server session, fetched as the UI does; empty when CSRF protection is off */
	private static java.util.Optional<String> csrfToken(HttpClient client) throws IOException, InterruptedException {
		HttpRequest fetch = HttpRequest.newBuilder(URI.create(UrlUtils.getApi(SemossApi.CSRF_FETCH_PATH)))
				.header(SemossApi.CSRF_HEADER, "Fetch").GET().build();
		return client.send(fetch, HttpResponse.BodyHandlers.discarding()).headers().firstValue(SemossApi.CSRF_HEADER)
				.filter(token -> !token.isBlank());
	}
}
