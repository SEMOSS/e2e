package aicore.utils.reporting;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestPlan;

public class AllureReportListener implements TestExecutionListener {
	private static final Logger logger = LogManager.getLogger(AllureReportListener.class);

	private static final Path RESULTS_DIR = Paths.get("target", "allure-results");
	private static final Path REPORT_DIR = Paths.get("target", "site", "allure-report");

	@Override
	public void testPlanExecutionStarted(TestPlan testPlan) {
		// keep local disk usage bounded before each run
		ArtifactCleanup.cleanOlderThan(Paths.get("target", "test-artifacts"), 1);
		// the report must only contain the current run
		ArtifactCleanup.cleanOlderThan(RESULTS_DIR, 0);
		ArtifactCleanup.cleanOlderThan(REPORT_DIR, 1);
	}

	@Override
	public void testPlanExecutionFinished(TestPlan testPlan) {
		if (!java.nio.file.Files.isDirectory(RESULTS_DIR)) {
			logger.info("No allure-results found at {}, skipping report generation", RESULTS_DIR);
			return;
		}
		if (!generateReport()) {
			return;
		}
		if (isRunningInCi()) {
			logger.info("CI environment detected - skipping browser auto-open. Report available at {}",
					REPORT_DIR.toAbsolutePath());
			return;
		}
		if (alreadyOpenedThisRun()) {
			logger.info("Allure report regenerated; refresh the open report tab to see these results");
			return;
		}
		openReport();
	}

	/**
	 * `mvn test` runs each group suite in its own JVM, and each one regenerates the report from all results so far.
	 * Only the first opens it in the browser: surefire passes the same allure.runId to every JVM of one mvn run.
	 */
	private static boolean alreadyOpenedThisRun() {
		String runId = System.getProperty("allure.runId");
		if (runId == null || runId.isBlank()) {
			return false;
		}
		Path marker = Paths.get("target", "allure-opened-run");
		try {
			if (java.nio.file.Files.isRegularFile(marker)
					&& runId.equals(java.nio.file.Files.readString(marker).strip())) {
				return true;
			}
			java.nio.file.Files.writeString(marker, runId);
		} catch (IOException e) {
			logger.debug("Could not read or write {}: {}", marker, e.getMessage());
		}
		return false;
	}

	/**
	 * Retries a couple of times on failure: this repo lives in a OneDrive-
	 * synced folder, and OneDrive can transiently lock a just-written
	 * allure-results JSON file at the exact moment "generate" runs right
	 * after the test finishes, causing a spurious non-zero exit code even
	 * though the same command succeeds a moment later.
	 */
	private static boolean generateReport() {
		final int maxAttempts = 3;
		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			try {
				ProcessBuilder pb = new ProcessBuilder(allureCommand(), "generate", "--clean", "-o",
						REPORT_DIR.toString(), RESULTS_DIR.toString());
				pb.redirectErrorStream(true);
				fixJavaHome(pb);
				Process process = pb.start();
				String output = new String(process.getInputStream().readAllBytes());
				boolean finished = process.waitFor(60, TimeUnit.SECONDS);
				if (!finished) {
					process.destroyForcibly();
					logger.warn("Allure report generation timed out after 60s");
					return false;
				}
				if (process.exitValue() == 0) {
					logger.info("Allure report generated at {}", REPORT_DIR.toAbsolutePath());
					return true;
				}
				logger.warn("Allure report generation exited with code {} (attempt {}/{}): {}",
						process.exitValue(), attempt, maxAttempts, output.strip());
			} catch (IOException e) {
				logger.warn("Allure CLI not found on PATH ({}). Skipping auto report generation. "
						+ "Install locally with `npm install -g allure-commandline`, or run `mvn allure:report`/`mvnw allure:report` instead.",
						e.getMessage());
				return false;
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				logger.warn("Allure report generation interrupted: {}", e.getMessage());
				return false;
			}
			if (attempt < maxAttempts) {
				sleepQuietly(750);
			}
		}
		logger.warn("Allure report generation failed after {} attempts", maxAttempts);
		return false;
	}

	private static void sleepQuietly(long millis) {
		try {
			Thread.sleep(millis); // retry back-off
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/**
	 * Fire-and-forget: "allure open" starts its own local web server and
	 * launches the default browser, then keeps serving in the background so
	 * the tab keeps working. We deliberately don't waitFor() it - it isn't
	 * meant to exit on its own.
	 */
	private static void openReport() {
		try {
			String reportDir = REPORT_DIR.toAbsolutePath().toString();
			stopPreviousReportServers(reportDir);
			ProcessBuilder pb = new ProcessBuilder(allureCommand(), "open", reportDir);
			pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
			pb.redirectError(ProcessBuilder.Redirect.DISCARD);
			fixJavaHome(pb);
			pb.start();
			logger.info("Opening Allure report in the default browser...");
		} catch (IOException e) {
			logger.warn("Could not auto-open Allure report: {}", e.getMessage());
		}
	}

	/** Each "allure open" keeps running, so stop the ones left by earlier runs of this project. */
	private static void stopPreviousReportServers(String reportDir) {
		ProcessHandle.allProcesses()
				.filter(p -> p.info().commandLine()
						.map(c -> c.contains("io.qameta.allure.CommandLine open") && c.contains(reportDir))
						.orElse(false))
				.forEach(ProcessHandle::destroy);
	}

	private static boolean isRunningInCi() {
		return System.getenv("CI") != null || System.getenv("GITHUB_ACTIONS") != null;
	}

	/**
	 * The bundled "allure.cmd"/"allure" script shells out to whatever
	 * JAVA_HOME is set in the *inherited process environment*, not
	 * necessarily the JDK actually running these tests. On dev machines that
	 * env var can be stale (pointing at an uninstalled/rotated JDK version),
	 * which makes the Allure CLI fail with "JAVA_HOME is set to an invalid
	 * directory" even though a perfectly valid JDK is right here running
	 * this JVM. Always override the child process's JAVA_HOME with
	 * `java.home` from the current JVM - it is guaranteed to exist since
	 * we're actively executing on it - so report generation/opening never
	 * depends on the ambient environment being correctly configured.
	 */
	private static void fixJavaHome(ProcessBuilder pb) {
		String currentJavaHome = System.getProperty("java.home");
		if (currentJavaHome != null && java.nio.file.Files.isDirectory(Paths.get(currentJavaHome))) {
			pb.environment().put("JAVA_HOME", currentJavaHome);
		}
	}

	/**
	 * Resolves the allure executable without relying on the current
	 * process's PATH being up to date. IDEs (Eclipse/IntelliJ) started
	 * before "allure" was added to PATH keep their original environment for
	 * the whole session, so a bare "allure"/"allure.cmd" lookup would fail
	 * until the IDE is restarted. Instead, check well-known npm global
	 * install locations directly first, and only fall back to a PATH-based
	 * lookup (works for terminals/CI that already have it on PATH).
	 */
	private static String allureCommand() {
		boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
		String exeName = windows ? "allure.cmd" : "allure";

		String appData = System.getenv("APPDATA");
		if (windows && appData != null) {
			Path npmGlobalWin = Paths.get(appData, "npm", exeName);
			if (java.nio.file.Files.isRegularFile(npmGlobalWin)) {
				return npmGlobalWin.toString();
			}
		}
		String home = System.getProperty("user.home");
		if (home != null) {
			Path npmGlobalUnix = Paths.get(home, ".npm-global", "bin", exeName);
			if (java.nio.file.Files.isRegularFile(npmGlobalUnix)) {
				return npmGlobalUnix.toString();
			}
			Path nvmDefault = Paths.get(home, "AppData", "Roaming", "npm", exeName);
			if (java.nio.file.Files.isRegularFile(nvmDefault)) {
				return nvmDefault.toString();
			}
		}
		// fall back to PATH lookup
		return exeName;
	}
}
