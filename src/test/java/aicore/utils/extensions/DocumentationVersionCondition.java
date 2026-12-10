package aicore.utils.extensions;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.framework.UrlUtils;

/**
 * Documentation tests only take screenshots for a server version other than {@code current_version}. This reads the
 * server's version once per run from {@code api/config} (no login needed) and disables documentation classes up front
 * when it matches, instead of every test logging in only to skip itself. If the version cannot be read, the classes
 * run and their own per-test version check decides.
 */
public class DocumentationVersionCondition implements ExecutionCondition {
	private static final Logger logger = LogManager.getLogger(DocumentationVersionCondition.class);
	private static final String CONFIG_PATH = "api/config";

	/** The server version, read once; empty when it could not be read */
	private static volatile String serverVersion;

	@Override
	public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
		String expected = ConfigUtils.getValue(AICoreTestConstants.CURRENT_VERSION);
		String version = serverVersion();
		if (!version.isEmpty() && version.equals(expected)) {
			return ConditionEvaluationResult.disabled(
					"Documentation is only captured for a new version; the server is at current_version " + expected);
		}
		return ConditionEvaluationResult.enabled("Server version " + (version.isEmpty() ? "unknown" : version)
				+ " differs from current_version " + expected);
	}

	private static String serverVersion() {
		String version = serverVersion;
		if (version == null) {
			synchronized (DocumentationVersionCondition.class) {
				if (serverVersion == null) {
					serverVersion = readServerVersion();
				}
				version = serverVersion;
			}
		}
		return version;
	}

	private static String readServerVersion() {
		try {
			// conditions run before PlaywrightExtension has set up the server URL
			if (UrlUtils.getBaseUrl().isEmpty()) {
				UrlUtils.initFromConfig();
			}
			HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
			HttpRequest request = HttpRequest.newBuilder(URI.create(UrlUtils.getApi(CONFIG_PATH)))
					.timeout(Duration.ofSeconds(30)).GET().build();
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() != 200) {
				logger.warn("Could not read the server version: {} returned {}", CONFIG_PATH, response.statusCode());
				return "";
			}
			JsonObject config = JsonParser.parseString(response.body()).getAsJsonObject();
			String version = config.getAsJsonObject("version").get("version").getAsString().trim();
			logger.info("Server version: {}", version);
			return version;
		} catch (Exception e) {
			if (e instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			logger.warn("Could not read the server version from {}", CONFIG_PATH, e);
			return "";
		}
	}
}
