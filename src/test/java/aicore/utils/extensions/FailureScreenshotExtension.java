package aicore.utils.extensions;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractE2ETest;

/**
 * Attaches a screenshot to the Allure report when a test or its @BeforeEach /
 * @AfterEach fails. Runs before the remaining @AfterEach methods, so the page
 * still shows the state at the time of the failure.
 */
public class FailureScreenshotExtension
		implements TestExecutionExceptionHandler, LifecycleMethodExecutionExceptionHandler {

	@Override
	public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
		attachScreenshot(context);
		throw throwable;
	}

	@Override
	public void handleBeforeEachMethodExecutionException(ExtensionContext context, Throwable throwable)
			throws Throwable {
		attachScreenshot(context);
		throw throwable;
	}

	@Override
	public void handleAfterEachMethodExecutionException(ExtensionContext context, Throwable throwable)
			throws Throwable {
		attachScreenshot(context);
		throw throwable;
	}

	private static void attachScreenshot(ExtensionContext context) {
		context.getTestInstance().filter(AbstractE2ETest.class::isInstance).map(AbstractE2ETest.class::cast)
				.ifPresent(test -> AICorePageUtils.attachScreenshot(test.getPage(),
						"FAILED - " + context.getDisplayName()));
	}
}
