package aicore.unit.home;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

import aicore.framework.UrlUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AICorePageUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;

public class MainMenuTests extends AbstractPlaywrightTestBase {

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		MainMenuUtils.openMainMenu(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logout(page);
	}

	@Test
	public void testAppLibrary(@PWPage Page page) {
		MainMenuUtils.clickOnOpenAppLibrary(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/app");
		assertEquals(expectedUrl, url);
	}

	@Test
	public void testModel(@PWPage Page page) {
		MainMenuUtils.clickOnOpenModel(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/model");
		assertEquals(expectedUrl, url);
	}

	@Test
	public void testDatabaseLibrary(@PWPage Page page) {
		MainMenuUtils.clickOnOpenDatabase(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/database");
		assertEquals(expectedUrl, url);
	}

	@Test
	public void testVectorLibrary(@PWPage Page page) {
		MainMenuUtils.clickOnOpenVector(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/vector");
		assertEquals(expectedUrl, url);
	}

	@Test
	public void testFunction(@PWPage Page page) {
		MainMenuUtils.clickOnOpenFunction(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/function");
		assertEquals(expectedUrl, url);
	}

	@Test
	public void testStorage(@PWPage Page page) {
		MainMenuUtils.clickOnOpenStorage(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/storage");
		assertEquals(expectedUrl, url);
	}

	@Test
	public void testGuardrail(@PWPage Page page) {
		MainMenuUtils.clickOnGuardrail(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/guardrail");
		assertEquals(expectedUrl, url);
	}

	@Test
	public void testSettings(@PWPage Page page) {
		MainMenuUtils.clickOnOpenSettings(page);
		// validate
		String url = AICorePageUtils.getPageUrl(page);
		String expectedUrl = UrlUtils.getUrl("#/settings");
		assertEquals(expectedUrl, url);
	}

}
