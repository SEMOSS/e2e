package aicore.base;

import java.net.HttpURLConnection;
import java.net.URI;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import aicore.framework.UrlUtils;

/**
 * Waits until the SEMOSS server under test answers {@code <api>/config} before tests start, for a server that is
 * still starting.
 */
public final class ServerReadiness {
	private static final Logger logger = LogManager.getLogger(ServerReadiness.class);

	private static final int ATTEMPTS = 120;
	private static final int RETRY_DELAY_MS = 5000;

	private ServerReadiness() {
	}

	/** Pings the server under test until it answers 200, for up to ~10 minutes; throws if it never does */
	public static void waitForServer() {
		String configUrl = UrlUtils.getApi("api/config");
		logger.info("Waiting for the server: {}", configUrl);
		for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
			try {
				HttpURLConnection conn = (HttpURLConnection) URI.create(configUrl).toURL().openConnection();
				conn.setRequestMethod("GET");
				conn.setConnectTimeout(1000);
				// a starting Tomcat can accept the connection and not answer yet: give up on this attempt and retry
				conn.setReadTimeout(10_000);
				int status;
				try {
					status = conn.getResponseCode();
				} finally {
					conn.disconnect();
				}
				if (status == 200) {
					logger.info("Server is up");
					return;
				}
				logger.warn("Server not ready yet ({}), attempt {}/{}", status, attempt, ATTEMPTS);
			} catch (Exception e) {
				logger.warn("Server not reachable yet ({}), attempt {}/{}", e.getMessage(), attempt, ATTEMPTS);
			}
			try {
				Thread.sleep(RETRY_DELAY_MS); // retry back-off while the server starts
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IllegalStateException("Interrupted while waiting for the server", e);
			}
		}
		throw new IllegalStateException("Cannot connect to the server at " + configUrl);
	}
}
