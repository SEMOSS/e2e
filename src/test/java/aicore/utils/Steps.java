package aicore.utils;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.function.ThrowingConsumer;
import org.opentest4j.AssertionFailedError;
import org.opentest4j.TestAbortedException;

import io.qameta.allure.Allure;

/**
 * Runs the named sections of a merged test (one setup, several former tests) in order. The first failing section
 * ends the test: the later sections don't run, and the failure message starts with the section's name, so it says
 * which former test broke. Each section is an Allure step.
 */
public final class Steps {

	private Steps() {
	}

	/** One named section of a merged test */
	public record Step(String name, Executable body) {
	}

	public static Step step(String name, Executable body) {
		return new Step(name, body);
	}

	/** Runs the steps in order; stops at the first failure */
	public static void run(Step... steps) {
		run(List.of(steps));
	}

	public static void run(Collection<Step> steps) {
		for (Step step : steps) {
			run(step.name(), step.body());
		}
	}

	/** Runs the same check for every case (the former rows of a parameterized test); stops at the first failure */
	public static <T> void forEachCase(Collection<T> cases, Function<T, String> caseName, ThrowingConsumer<T> check) {
		for (T c : cases) {
			run(caseName.apply(c), () -> check.accept(c));
		}
	}

	/** Runs one named section; a failure is rethrown with the section's name in front of its message */
	public static void run(String name, Executable body) {
		try {
			Allure.step(name, () -> body.execute());
		} catch (TestAbortedException e) {
			// a skip (Assumptions) skips the whole test
			throw e;
		} catch (Exception | AssertionError e) {
			throw new AssertionFailedError(name + ": " + e.getMessage(), e);
		}
	}
}
