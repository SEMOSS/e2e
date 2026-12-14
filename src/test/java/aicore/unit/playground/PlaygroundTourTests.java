package aicore.unit.playground;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractE2ETest;
import aicore.utils.PlaygroundPageUtils;
import io.qameta.allure.Step;

public class PlaygroundTourTests extends AbstractE2ETest {

    private static final Logger logger = LogManager.getLogger(PlaygroundTourTests.class);

    @BeforeEach
    void loginBeforeTest() {
        login(page, UserType.NATIVE);
    }

    @Test
    void testPlaygroundTour() {
        openPlayground();
        verifyTourWithNextButton();
        openPlayground();
        verifyTourWithSkipButton();
    }

    @Step("Open the Playground app")
    private void openPlayground() {
        logger.info("Opening Playground");
        HomePageUtils.navigateToHomePage(page);
        PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
    }

    @Step("Walk through every tour step with 'Next'")
    private void verifyTourWithNextButton() {
        logger.info("Closing the tour that opens automatically");
        PlaygroundPageUtils.closeTourButton(page);
        logger.info("Opening the tour with the 'Take a Tour' button");
        PlaygroundPageUtils.launchTour(page);
        int totalSteps = PlaygroundPageUtils.getTotalSteps(page);
        Assertions.assertTrue(totalSteps > 0, "Total steps in the tour should be greater than 0.");
        PlaygroundPageUtils.assertTourStep(page, 1, totalSteps);
        for (int i = 1; i < totalSteps; i++) {
            logger.info("Clicking next tour button, step {} of {}", i, totalSteps);
            PlaygroundPageUtils.nextTourButton(page);
            PlaygroundPageUtils.assertTourStep(page, i + 1, totalSteps);
        }
    }

    @Step("Open the tour from the sidebar and skip it")
    private void verifyTourWithSkipButton() {
        logger.info("Opening sidebar");
        PlaygroundPageUtils.openSideBar(page);
        logger.info("Launching tour");
        PlaygroundPageUtils.launchTour(page);
        int totalSteps = PlaygroundPageUtils.getTotalSteps(page);
        Assertions.assertTrue(totalSteps > 0, "Total steps in the tour should be greater than 0.");
        logger.info("Skipping tour");
        PlaygroundPageUtils.skipTourButton(page);
    }

    @AfterEach
    void logoutAfterTest() {
        HomePageUtils.navigateToHomePage(page);
        logout(page);
    }

}
