package aicore.utils.extensions;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;

import aicore.utils.LastCreatedUser;
import aicore.utils.LoginPageUtils;
import aicore.utils.TestResourceTrackerHelper;
import aicore.utils.reporting.TestLogCapture;
import org.junit.jupiter.api.extension.DynamicTestInvocationContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Browser.NewContextOptions;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.Tracing.StartOptions;

import aicore.base.ServerReadiness;
import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.framework.HttpLogger;
import aicore.framework.UrlUtils;
import aicore.framework.SemossApi;
import aicore.framework.UiCoverage;
import aicore.utils.annotations.PWPage;

/*
 * This is a JUnit extension that tests can use to instantiate a set of playwright, browser, browsercontext, and page objects
 * for each test class. This is necessary for parallel execution of test classes.
 * 
 *  Injects the reference to page and PlaywrightExtension class instance to methods that declare a parameter type
 *  for these objects.
 *  
 *  Methods that require a reference to the Page object must also use th 'PWPage' tag:
 *  
 *  void exampleMethod(@PWPage page){...}
 *  
 *  for this class to inject the page.
 *  
 *  If a test method uses a MethodSource to inject more parameters, the objects injected by this class must be last
 *  parameter(s) declared in the test method signature to ensure proper parameter resolution.
 */
public class PlaywrightExtension implements BeforeAllCallback, AfterAllCallback, BeforeEachCallback, AfterEachCallback,
		ParameterResolver, TestExecutionExceptionHandler, LifecycleMethodExecutionExceptionHandler, InvocationInterceptor {
	private static final Logger logger = LogManager.getLogger(PlaywrightExtension.class);

	/** Guards the one-time setup (base URL, server wait) that every test class needs before it starts */
	private static final Object INIT_LOCK = new Object();
	private static volatile boolean initialized;
	/** Why the one-time setup failed, so classes that start later fail with the same reason instead of retrying */
	private static volatile String initFailure;
	private Playwright playwright;
	private Browser browser;

// Key names for the ExtensionContext.Store
	private static final String BROWSER_KEY = "BROWSER";
	private static final String CONTEXT_KEY = "CONTEXT";
	private static final String PAGE_KEY = "PAGE";
	private static final String SCREENSHOT_TAKEN_KEY = "SCREENSHOT_TAKEN";
	/** Set on a @TestFactory's store when one of its dynamic tests failed (the factory itself does not fail) */
	private static final String DYNAMIC_TEST_FAILED_KEY = "DYNAMIC_TEST_FAILED";

	private static final Path SCREENSHOT_DIR = Paths.get("target", "test-artifacts", "screenshots");
	private static final Path TRACE_DIR = Paths.get("target", "test-artifacts", "traces");

	private static boolean useVideo = false;
	private static boolean useTrace = false;

	String adminUser;
	String adminPassword;

	String adminUser2;
	String adminPassword2;

	String authorUser;
	String authorPassword;

	String editorUser;
	String editorPassword;

	String readUser;
	String readPassword;
	/** The user logged in on the current test's page, or null */
	UserType loggedInAs;

	public static enum UserType {
		NATIVE, ADMIN, AUTHOR, EDITOR, READER
	}
	
	/**
	 * Runs doInit once per JVM. Classes run in parallel, so the others block here until it has finished (the base URL
	 * is set and the server answers) instead of starting with an empty base URL
	 */
	private static void initOnce() throws IOException {
		if (initialized) {
			return;
		}
		synchronized (INIT_LOCK) {
			if (initFailure != null) {
				throw new IOException("Init failed earlier: " + initFailure);
			}
			if (initialized) {
				return;
			}
			try {
				doInit();
				initialized = true;
			} catch (IOException | RuntimeException e) {
				initFailure = String.valueOf(e.getMessage());
				throw e;
			}
		}
	}

	@Override
	public void beforeAll(ExtensionContext context) {
		// state the page utils keep per test thread: start each test class without another class's leftovers
		TestResourceTrackerHelper.reset();
		LastCreatedUser.clear();
		try {
			initOnce();
		} catch (IOException e) {
			fail("Init failed: " + e.getMessage());
		}

		// set up once and that's it
		adminUser = ConfigUtils.getValue(AICoreTestConstants.NATIVE_USERNAME);
		adminPassword = ConfigUtils.getValue(AICoreTestConstants.NATIVE_PASSWORD);

		adminUser2 = ConfigUtils.getValue(AICoreTestConstants.ADMIN_USERNAME);
		adminPassword2 = ConfigUtils.getValue(AICoreTestConstants.ADMIN_PASSWORD);

		authorUser = ConfigUtils.getValue(AICoreTestConstants.AUTHOR_USERNAME);
		authorPassword = ConfigUtils.getValue(AICoreTestConstants.AUTHOR_PASSWORD);

		editorUser = ConfigUtils.getValue(AICoreTestConstants.EDITOR_USERNAME);
		editorPassword = ConfigUtils.getValue(AICoreTestConstants.EDITOR_PASSWORD);

		readUser = ConfigUtils.getValue(AICoreTestConstants.READ_USERNAME);
		readPassword = ConfigUtils.getValue(AICoreTestConstants.READ_PASSWORD);
		loggedInAs = null;

		playwright = Playwright.create();
		browser = playwright.chromium().launch(getLaunchOptions());
	}
	
	public static void doInit() throws IOException {
		logCheck();
		loadUrl();
		useVideo = Boolean.parseBoolean(ConfigUtils.getValue(AICoreTestConstants.USE_VIDEO));
		useTrace = Boolean.parseBoolean(ConfigUtils.getValue(AICoreTestConstants.USE_TRACE));
		logger.info("videos: {}, traces: {}", useVideo, useTrace);

		// shouldn't matter if this is docker or not, should still just ping server
		// you're trying
		// to connect to
		ServerReadiness.waitForServer();

		if (useVideo) {
			Path p = Paths.get("videos");
			logger.info("Videos will be saved to: {}", p.toString());
			if (Files.isDirectory(p)) {
				logger.info("Cleaning directory: {}", p.toString());
				FileUtils.deleteDirectory(p.toFile());
				Files.createDirectory(p);
			}
		}

		if (useTrace) {
			Path trace = Paths.get("traces");
			logger.info("Traces will be saved to: {}", trace);
			if (Files.isDirectory(trace)) {
				logger.info("Cleaning directory: {}", trace.toString());
				FileUtils.cleanDirectory(trace.toFile());
			}
		}		
	}

	@Override
	public void afterAll(ExtensionContext context) {
		if (browser    != null) browser.close();
		if (playwright != null) playwright.close();
	}

	@Override
	public void beforeEach(ExtensionContext context) {
		// every test gets a fresh browser context, so nobody is logged in yet (a failed
		// test may have skipped its logout, which must not make the next login a no-op)
		loggedInAs = null;
		Browser.NewContextOptions newContextOptions = getContextOptions().setViewportSize(1280, 720)
				.setDeviceScaleFactor(1).setPermissions(Arrays.asList("clipboard-read", "clipboard-write"))
				.setTimezoneId("America/New_York"); // ensures DPI/zoom consistency;
		BrowserContext browserContext = browser.newContext(newContextOptions);
		browserContext.grantPermissions(Arrays.asList("clipboard-read", "clipboard-write"));
		UiCoverage.install(browserContext);

		if (useTrace) {
			browserContext.tracing().start(getStartOptions());
		}
		TestLogCapture.start();

		Page page = browserContext.newPage();
		page.setDefaultTimeout(Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT)));
		setupLoggers(page);

		ExtensionContext.Store store = context.getStore(ExtensionContext.Namespace.create(getClass(), context));
		store.put(CONTEXT_KEY, browserContext);
		store.put(PAGE_KEY, page);
	}
	
	public static LaunchOptions getLaunchOptions() {
		LaunchOptions lp = new LaunchOptions();
		lp.setChannel(ConfigUtils.getValue(AICoreTestConstants.BROWSER_TYPE));
		lp.setHeadless(Boolean.parseBoolean(ConfigUtils.getValue(AICoreTestConstants.HEADLESS)));
		lp.setSlowMo(Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.SLOMO)));
		lp.setTimeout(Double.parseDouble(ConfigUtils.getValue(AICoreTestConstants.TIMEOUT)));
		return lp;
	}

	public static NewContextOptions getContextOptions() {
		NewContextOptions co = new Browser.NewContextOptions();
		if (Boolean.parseBoolean(ConfigUtils.getValue(AICoreTestConstants.USE_VIDEO))) {
			co.setRecordVideoDir(Paths.get("videos"));
			co.setRecordVideoSize(1920, 1080);
			co.setViewportSize(1920, 1080);
		}

		if (Boolean.parseBoolean(ConfigUtils.getValue(AICoreTestConstants.USE_STATE))) {
			co.setStorageStatePath(Paths.get("state.json"));
		}
		return co;
	}

	public static StartOptions getStartOptions() {
		StartOptions so = new Tracing.StartOptions();
		so.setScreenshots(true);
		so.setSnapshots(true);
		so.setSources(true);
		return so;
	}

	public static void setupLoggers(Page page) {
		// request handling
		page.onRequest(HttpLogger::logRequest);

		// response handling
		page.onResponse(HttpLogger::logResponse);
	}

	@Override
	public void afterEach(ExtensionContext context) {
		ExtensionContext.Store store = context.getStore(ExtensionContext.Namespace.create(getClass(), context));
		Page page = store.remove(PAGE_KEY, Page.class);
		BrowserContext ctx = store.remove(CONTEXT_KEY, BrowserContext.class);
		Browser browser = store.remove(BROWSER_KEY, Browser.class);

		boolean dynamicTestFailed = store.remove(DYNAMIC_TEST_FAILED_KEY, Boolean.class) != null;
		boolean failed = context.getExecutionException().isPresent() || dynamicTestFailed;
		String testName = getTestName(context);

		// a screenshot taken at the failure itself is more useful than one after @AfterEach cleanup
		boolean alreadyCaptured = store.remove(SCREENSHOT_TAKEN_KEY, Boolean.class) != null || dynamicTestFailed;
		if (failed && page != null && !alreadyCaptured) {
			captureScreenshot(page, testName);
		}

		if (useTrace && ctx != null) {
			captureTrace(ctx, testName, failed);
		}

		String logs = TestLogCapture.stop();
		if (failed && logs != null && !logs.isBlank()) {
			Allure.addAttachment("Test Logs - " + testName, "text/plain", logs, ".log");
		}

		if (ctx != null) {
			// tabs the test opened stay in the context; save their UI coverage before they close
			ctx.pages().forEach(UiCoverage::save);
		}
		if (page != null)
			page.close();
		if (ctx != null)
			ctx.close();
		if (browser != null)
			browser.close();
	}

	@Override
	public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
		captureScreenshotAtFailure(context);
		throw throwable;
	}

	@Override
	public void handleBeforeEachMethodExecutionException(ExtensionContext context, Throwable throwable)
			throws Throwable {
		captureScreenshotAtFailure(context);
		throw throwable;
	}

	/** Dynamic tests do not reach the exception handlers, so catch their failures here */
	@Override
	public void interceptDynamicTest(Invocation<Void> invocation, DynamicTestInvocationContext invocationContext,
			ExtensionContext extensionContext) throws Throwable {
		try {
			invocation.proceed();
		} catch (Throwable t) {
			captureScreenshotAtFailure(extensionContext);
			throw t;
		}
	}

	private void captureScreenshotAtFailure(ExtensionContext context) {
		ExtensionContext.Store store = context.getStore(ExtensionContext.Namespace.create(getClass(), context));
		Page page = store.get(PAGE_KEY, Page.class);
		if (page != null) {
			if (store.get(SCREENSHOT_TAKEN_KEY) == null) {
				captureScreenshot(page, getTestName(context));
				store.put(SCREENSHOT_TAKEN_KEY, Boolean.TRUE);
			}
			return;
		}
		// a dynamic test of a @TestFactory: the page belongs to the factory, an ancestor context
		for (ExtensionContext owner = context.getParent().orElse(null); owner != null; owner = owner.getParent()
				.orElse(null)) {
			ExtensionContext.Store ownerStore = owner.getStore(ExtensionContext.Namespace.create(getClass(), owner));
			Page ownerPage = ownerStore.get(PAGE_KEY, Page.class);
			if (ownerPage != null) {
				captureScreenshot(ownerPage, sanitize(getTestName(owner) + "_" + context.getDisplayName()));
				// keep the factory's trace and logs, which are otherwise only kept when the factory itself fails
				ownerStore.put(DYNAMIC_TEST_FAILED_KEY, Boolean.TRUE);
				return;
			}
		}
	}

	private static String getTestName(ExtensionContext context) {
		return sanitize(context.getRequiredTestClass().getSimpleName() + "_" + context.getDisplayName());
	}

	private static String sanitize(String raw) {
		return raw.replaceAll("[^a-zA-Z0-9-_]", "_");
	}

	private static void captureScreenshot(Page page, String testName) {
		try {
			Files.createDirectories(SCREENSHOT_DIR);
			Path path = SCREENSHOT_DIR.resolve(testName + ".png");
			byte[] png = page.screenshot(new Page.ScreenshotOptions().setPath(path).setFullPage(true));
			Allure.addAttachment("Screenshot - " + testName, "image/png", new ByteArrayInputStream(png), ".png");
			logger.error("Screenshot saved to: {}", path.toAbsolutePath());
		} catch (Exception e) {
			logger.warn("Failed to capture screenshot for {}: {}", testName, e.getMessage());
		}
	}

	private static void captureTrace(BrowserContext ctx, String testName, boolean failed) {
		try {
			Files.createDirectories(TRACE_DIR);
			Path path = TRACE_DIR.resolve(testName + ".zip");
			ctx.tracing().stop(new Tracing.StopOptions().setPath(path));
			if (failed) {
				Allure.addAttachment("Trace - " + testName, "application/zip", Files.newInputStream(path), ".zip");
				logger.error("Trace saved to: {}", path.toAbsolutePath());
			} else {
				Files.deleteIfExists(path);
			}
		} catch (Exception e) {
			logger.warn("Failed to stop/save trace for {}: {}", testName, e.getMessage());
		}
	}

// ParameterResolver: support injection of Page, BrowserContext, Browser
	@Override
	public boolean supportsParameter(ParameterContext paramCtx, ExtensionContext extCtx) {
		Class<?> type = paramCtx.getParameter().getType();
		if (paramCtx.isAnnotated(PWPage.class) && type == Page.class) {
			return true;
		} 
		if (type == PlaywrightExtension.class) {
			return true;
		}
		return false;
	}

	@Override
	public Object resolveParameter(ParameterContext paramCtx, ExtensionContext extCtx) {
		Class<?> type = paramCtx.getParameter().getType();
		ExtensionContext.Store store = extCtx.getStore(ExtensionContext.Namespace.create(getClass(), extCtx));
		if (type == Page.class) {
			return store.get(PAGE_KEY, Page.class);
		}
		 if (type == PlaywrightExtension.class) {
		      return this;
		    }
		throw new ParameterResolutionException("Unsupported parameter type: " + type);
	}

	public static void logCheck() {
		logger.info("Log check");
		logger.info("INFO");
		logger.debug("DEBUG");
		logger.warn("WARN");
		logger.error("ERROR");
		logger.fatal("FATAL");
		logger.info("Log check end");
	}
	
	private static void loadUrl() {
		UrlUtils.initFromConfig();
		logger.info("Server under test: {}", UrlUtils.getBaseUrl());
	}

	@Step("Login as user type: {1}")
	public void login(Page page, UserType userType) {
		if (userType == loggedInAs) {
			logger.debug("Already logged in as {}", userType);
			return;
		}
		if (loggedInAs != null) {
			// another user is logged in (e.g. a test that failed half-way through a user switch): end that session
			logger.info("Switching user from {} to {}", loggedInAs, userType);
			logout(page);
		}
		logger.info("Logging in as: " + userType);
		switch (userType) {
		case NATIVE:
			login(page, adminUser, adminPassword);
			break;
		case ADMIN:
			login(page, adminUser2, adminPassword2);
			break;
		case AUTHOR:
			login(page, authorUser, authorPassword);
			break;
		case EDITOR:
			login(page, editorUser, editorPassword);
			break;
		case READER:
			login(page, readUser, readPassword);
			break;
		default:
			throw new AssertionError(
					"Could not login in user type. Needs to be one of Native, Admin, Author, Editor, or Reader");
		}
		loggedInAs = userType;
	}
	
	public String login(Page page, String user, String password) {
		LoginPageUtils.loginThroughApi(page, user, password);
		return "Login Successful";
	}

	@Step("Logout current user")
	public void logout(Page page) {
		if (loggedInAs != null) {
			try {
				// each test gets its own browser context, so ending the session through the API is enough; the
				// logout UI itself is covered by tests that call MainMenuUtils.logout
				SemossApi.logout(page);
			} finally {
				// each test gets a fresh page, so a failed logout (e.g. a dialog left open by a
				// failed test) must not keep the next test from logging in
				loggedInAs = null;
			}
		} else {
			logger.warn("Tried to logout while not logged in. Unsuccessful attempt");
		}
	}

}
