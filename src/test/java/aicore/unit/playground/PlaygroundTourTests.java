package aicore.unit.playground;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

import aicore.pages.home.HomePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.PlaygroundPageUtils;
import aicore.utils.annotations.PWPage;

public class PlaygroundTourTests extends AbstractPlaywrightTestBase {

	@AfterEach
	void tearDown(@PWPage Page page) {
		// the playground is a separate app: log out from the main app
		HomePageUtils.navigateToHomePage(page);
		logout(page);
	}

    @Test
    void testPlaygroundTour(@PWPage Page page) {
		//post login, navigate to playground app and verify the tour steps using next button
        loginNativeAdmin(page);
        HomePageUtils.navigateToHomePage(page);
//		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		int totalSteps = PlaygroundPageUtils.getTotalSteps(page);
		Assertions.assertTrue(totalSteps > 0, "Total steps in the tour should be greater than 0.");
		for (int i = 1; i < totalSteps; i++) {
			// the tour card shows step i before clicking Next
			PlaywrightAssertions.assertThat(page.getByRole(AriaRole.DIALOG)
					.getByText(i + " / " + totalSteps, new Locator.GetByTextOptions().setExact(true))).isVisible();
			PlaygroundPageUtils.nextTourButton(page);
		}
		//navigate to playground app and verify the tour steps using skip button
		HomePageUtils.navigateToHomePage(page);
//		HomePageUtils.clickOnBuildButton(page);
		PlaygroundPageUtils.clickOnPlaygroundAppButton(page);
		// launchTour waits for the user menu to be visible
		PlaygroundPageUtils.openSideBar(page);
		PlaygroundPageUtils.launchTour(page);
		int totalStep = PlaygroundPageUtils.getTotalSteps(page);
		Assertions.assertTrue(totalStep > 0, "Total steps in the tour should be greater than 0.");
		PlaygroundPageUtils.skipTourButton(page);
    }

}