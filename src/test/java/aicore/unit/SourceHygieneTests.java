package aicore.unit;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.SelectPackages;

import aicore.suite.AppGroupSuite;
import aicore.suite.CatalogGroupSuite;
import aicore.suite.DocumentationGroupSuite;
import aicore.suite.PlatformGroupSuite;

/**
 * Checks on the test sources themselves (no browser or server needed), for mistakes that otherwise only show up as
 * hung or flaky runs.
 */
public class SourceHygieneTests {

	/** page.pause() opens the Playwright inspector and blocks a headed run until someone resumes it */
	private static final Pattern PAGE_PAUSE = Pattern.compile("^(?!\\s*(//|/?\\*)).*\\.pause\\(\\)", Pattern.MULTILINE);

	@Test
	void noPagePauseLeftInSources() throws IOException {
		List<String> offenders = new ArrayList<>();
		for (String root : List.of("src/main/java", "src/test/java")) {
			try (Stream<Path> files = Files.walk(Paths.get(root))) {
				for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
					if (PAGE_PAUSE.matcher(Files.readString(file, StandardCharsets.UTF_8)).find()) {
						offenders.add(file.toString());
					}
				}
			}
		}
		assertTrue(offenders.isEmpty(), "Remove the Playwright inspector pause calls from: " + offenders);
	}

	/**
	 * Playwright runs a Pattern given to assertThat(...).hasText/containsText etc. as a JavaScript regex, which has no
	 * \Q...\E: Pattern.quote there never matches (use CommonUtils.escapeForJsRegex). Flags statements that pass a
	 * Pattern.quote(...) pattern to a Playwright text matcher.
	 */
	@Test
	void noPatternQuoteInPlaywrightPatterns() throws IOException {
		Pattern playwrightMatcher = Pattern.compile(
				"\\.(hasText|containsText|hasValue|hasAttribute|hasURL|hasTitle|hasAccessibleName)\\(|\\.set(HasText|HasNotText|Name)\\(");
		Pattern comments = Pattern.compile("(?s)/\\*.*?\\*/|//[^\\n]*");
		List<String> offenders = new ArrayList<>();
		for (String root : List.of("src/main/java", "src/test/java")) {
			try (Stream<Path> files = Files.walk(Paths.get(root))) {
				for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
					String code = comments.matcher(Files.readString(file, StandardCharsets.UTF_8)).replaceAll("");
					for (String statement : code.split(";")) {
						if (statement.contains("Pattern.quote(") && playwrightMatcher.matcher(statement).find()) {
							offenders.add(file.toString());
							break;
						}
					}
				}
			}
		}
		assertTrue(offenders.isEmpty(), "Use CommonUtils.escapeForJsRegex instead of Pattern.quote in: " + offenders);
	}

	/**
	 * Fixed sleeps make tests slow and flaky; the few that are genuinely time-based (poll intervals, drag steps,
	 * screenshot settling) must say why in a comment on the same line or the line above
	 */
	@Test
	void everyFixedSleepIsExplained() throws IOException {
		Pattern sleep = Pattern.compile("\\.waitForTimeout\\(|Thread\\.sleep\\(");
		List<String> offenders = new ArrayList<>();
		for (String root : List.of("src/main/java", "src/test/java")) {
			try (Stream<Path> files = Files.walk(Paths.get(root))) {
				for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
					List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
					for (int i = 0; i < lines.size(); i++) {
						String line = lines.get(i);
						String code = line.replaceAll("//.*", "");
						if (!sleep.matcher(code).find() || code.trim().startsWith("*")) {
							continue;
						}
						boolean explained = line.contains("//") || (i > 0 && lines.get(i - 1).trim().startsWith("//"));
						if (!explained) {
							offenders.add(file + ":" + (i + 1));
						}
					}
				}
			}
		}
		assertTrue(offenders.isEmpty(), "Wait for a condition instead, or comment why the sleep is needed: " + offenders);
	}

	/**
	 * The test zips carry fixed engine ids, so two tests uploading the same zip at once delete each other's engine.
	 * Every test in a class that uploads one must hold its @ResourceUploadLock (test classes run in parallel).
	 */
	@Test
	void sharedZipUploadsAreLocked() throws IOException {
		Pattern upload = Pattern.compile(
				"(?:uploadDatabaseZip|uploadModelZip|uploadCatalogZip|uploadEngineZip)\\s*\\([^;]*?(TestResources\\.\\w+_ZIP)",
				Pattern.DOTALL);
		Pattern testMethod = Pattern.compile(
				"((?:@[\\w.]+(?:\\((?:[^()]|\\([^()]*\\))*\\))?\\s*)+)(?:public\\s+)?void\\s+(\\w+)\\s*\\(");
		List<String> offenders = new ArrayList<>();
		try (Stream<Path> files = Files.walk(Paths.get("src/test/java/aicore/unit"))) {
			for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
				String source = Files.readString(file, StandardCharsets.UTF_8);
				Set<String> zips = new HashSet<>();
				Matcher u = upload.matcher(source);
				while (u.find()) {
					zips.add(u.group(1));
				}
				if (zips.isEmpty()) {
					continue;
				}
				Matcher t = testMethod.matcher(source);
				while (t.find()) {
					String annotations = t.group(1);
					if (!annotations.matches("(?s).*@(Test|ParameterizedTest|RepeatedTest)\\b.*")) {
						continue;
					}
					for (String zip : zips) {
						if (!annotations.contains("@ResourceUploadLock(" + zip + ")")) {
							offenders.add(file.getFileName() + "#" + t.group(2) + " needs @ResourceUploadLock(" + zip + ")");
						}
					}
				}
			}
		}
		assertTrue(offenders.isEmpty(), "Tests uploading a shared zip without its lock: " + offenders);
	}

	/** One page-object layer: static ...Utils classes. Instance page classes were folded into them */
	@Test
	void noInstancePageClasses() throws IOException {
		Set<String> allowed = Set.of("CommonSelectors.java", "AbstractBasePage.java");
		List<String> offenders = new ArrayList<>();
		try (Stream<Path> files = Files.walk(Paths.get("src/main/java/aicore/pages"))) {
			files.filter(p -> p.toString().endsWith(".java"))
					.filter(p -> !p.getFileName().toString().endsWith("Utils.java"))
					.filter(p -> !allowed.contains(p.getFileName().toString()))
					.forEach(p -> offenders.add(p.toString()));
		}
		assertTrue(offenders.isEmpty(), "Put page helpers in static ...Utils classes, not page objects: " + offenders);
	}

	/** `mvn test` runs only the *GroupSuite classes, so a test package none of them selects would silently not run */
	@Test
	void everyTestPackageRunsInAGroupSuite() throws IOException {
		Set<String> selected = new HashSet<>();
		for (Class<?> suite : List.of(CatalogGroupSuite.class, AppGroupSuite.class, PlatformGroupSuite.class,
				DocumentationGroupSuite.class)) {
			// without it a suite only runs classes named *Test/*Tests/Test*, silently skipping e.g. CreateDragAndDropBarChart
			IncludeClassNamePatterns names = suite.getAnnotation(IncludeClassNamePatterns.class);
			assertTrue(names != null && Arrays.asList(names.value()).contains(".*"),
					suite.getSimpleName() + " needs @IncludeClassNamePatterns(\".*\")");
			SelectPackages packages = suite.getAnnotation(SelectPackages.class);
			if (packages != null) {
				selected.addAll(Arrays.asList(packages.value()));
			}
			SelectClasses classes = suite.getAnnotation(SelectClasses.class);
			if (classes != null) {
				Arrays.stream(classes.value()).map(Class::getName).forEach(selected::add);
			}
		}
		Path root = Paths.get("src/test/java/aicore/unit");
		List<String> missing = new ArrayList<>();
		try (Stream<Path> entries = Files.list(root)) {
			for (Path entry : (Iterable<Path>) entries::iterator) {
				String name = entry.getFileName().toString();
				String selector = Files.isDirectory(entry) ? "aicore.unit." + name
						: "aicore.unit." + name.replaceFirst("\\.java$", "");
				if (!selected.contains(selector)) {
					missing.add(selector);
				}
			}
		}
		assertTrue(missing.isEmpty(), "Add these to a *GroupSuite in aicore.suite: " + missing);
	}
}
