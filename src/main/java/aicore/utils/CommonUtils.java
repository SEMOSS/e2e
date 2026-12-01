package aicore.utils;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.github.romankh3.image.comparison.ImageComparison;
import com.github.romankh3.image.comparison.model.ImageComparisonResult;
import com.microsoft.playwright.JSHandle;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.BoundingBox;

import aicore.framework.AICoreTestConstants;
import aicore.framework.ConfigUtils;
import aicore.framework.SemossApi;
import aicore.framework.UrlUtils;
import aicore.pages.base.CommonSelectors;
import aicore.pages.base.EditMetadataPageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.settings.SettingsPageUtils;
import aicore.utils.settings.TeamPermissionsSettingsUtils;

public class CommonUtils {
	private static final Logger logger = LogManager.getLogger(CommonUtils.class);
	private static final String NAME_TIMESTAMP_FORMAT = "ddHHmmss";
	private static final String CLICK_ON_CATALOG_XPATH = CommonSelectors.CARD_XPATH;
	private static final String DELETE_BUTTON_XPATH = CommonSelectors.DELETE_BUTTON_XPATH;
	private static final String CONFIRMATION_POPUP_DELETE_BUTTON_XPATH = CommonSelectors.CONFIRM_DELETE_BUTTON_XPATH;
	private static final String DELETE_TOAST_MESSAGE_XPATH = "//div[contains(text(),'Successfully deleted')]";


	private static String lastTimeStampName = "";

	/**
	 * A timestamp for unique test names (same format as always). Distinct on every call in this JVM: test classes run
	 * in parallel, and two names made in the same second (e.g. "Model19173512" / "GPT Model19173512") can match each
	 * other's searches, so a repeat waits for the next second.
	 */
	public static synchronized String getTimeStampName() {
		String name = new SimpleDateFormat(NAME_TIMESTAMP_FORMAT).format(new Date());
		while (name.equals(lastTimeStampName)) {
			try {
				Thread.sleep(50); // until the next second
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
			name = new SimpleDateFormat(NAME_TIMESTAMP_FORMAT).format(new Date());
		}
		lastTimeStampName = name;
		return name;
	}

	public static void removeTargetAttribute(Locator anchor) {
		anchor.evaluate("element => element.setAttribute('target', '')");
	}

	public static String splitTrimValue(String keyValueString, String key) {
		String actualName = null;
		if (keyValueString != null && !keyValueString.isEmpty()) {
			keyValueString = keyValueString.replaceAll("\\u00A0", " ");
			// Now split the text on "NAME" and get the second part (after NAME)
			if (keyValueString.contains(key)) {

				String[] parts = keyValueString.split(key + "\\s+");
				if (parts.length > 1) {
					actualName = parts[1].trim();
				}
			}
		}
		return actualName;
	}


	public static void extractOverviewSectionValues(List<String> keys, List<String> keyText) {
		for (String text : keyText) {
			String[] splitTags = text.split("[," + System.lineSeparator() + "]+");
			for (String tag : splitTags) {
				if (!tag.trim().isEmpty()) {
					keys.add(tag.trim());
				}
			}
		}

	}

	/**
	 * Escapes text for a Pattern given to Playwright (assertThat(...).hasText(pattern) etc.), which runs it as a
	 * JavaScript regex: JavaScript has no \Q...\E, so Pattern.quote can't be used there
	 */
	public static String escapeForJsRegex(String literal) {
		return literal.replaceAll("[\\\\^$.|?*+()\\[\\]{}/-]", "\\\\$0");
	}

	public static int countIdOccurances(String section, String id) {
		String pattern = "\\b" + Pattern.quote(id) + "\\b";
		Pattern regex = Pattern.compile(pattern);
		Matcher matcher = regex.matcher(section);
		int count = 0;
		while (matcher.find()) {
			count++;
		}
		return count;
	}

	public static List<String> getAppliedStyles(Locator element) {
		List<String> appliedStyles = new ArrayList<>();

		// Font Weight - Bold
		String fontWeight = element.evaluate("el => el.style.fontWeight || getComputedStyle(el).fontWeight").toString();
		String numericPart = fontWeight.replaceAll("[^0-9]", "");

		if (!numericPart.isEmpty()) {
			int numericWeight = Integer.parseInt(numericPart);
			if (numericWeight >= 600) {
				appliedStyles.add("Bold");
			}
		} else if (fontWeight.equalsIgnoreCase("bold")) {
			appliedStyles.add("Bold");
		}

		// Font Style - Italic
		String fontStyle = element.evaluate("el => el.style.fontStyle || getComputedStyle(el).fontStyle").toString();
		if (fontStyle.equalsIgnoreCase("italic")) {
			appliedStyles.add("Italic");
		}

		// Text Decoration - Underline
		String textDecoration = element
				.evaluate("el => el.style.textDecorationLine || getComputedStyle(el).textDecorationLine").toString();
		if (textDecoration.toLowerCase().contains("underline")) {
			appliedStyles.add("Underlined");
		}
		return appliedStyles;
	}

	public static String hexToRGBConversion(String hex) {
		hex = hex.replace("#", "");

		int r = Integer.parseInt(hex.substring(0, 2), 16);
		int g = Integer.parseInt(hex.substring(2, 4), 16);
		int b = Integer.parseInt(hex.substring(4, 6), 16);

		return r + ", " + g + ", " + b;
	}

	public static String[] splitStringBySpace(String input, int index) {
		if (input != null && !input.isEmpty()) {
			return input.trim().split("\\s+"); // Split by one or more spaces
		}
		return new String[index]; // Return an empty array if the string is null or empty
	}

	public static boolean deleteCatalog(Page page, String accessControlXpath, String deleteButtonXpath,
			String confirmationPopupXpath, String deleteToastMessageXpath) {
		Locator accessLocator = page.locator(accessControlXpath);
		AICorePageUtils.waitFor(accessLocator);
		accessLocator.click();
		page.locator(deleteButtonXpath).click();
		page.locator(confirmationPopupXpath).click();
		return page.locator(deleteToastMessageXpath).isVisible();
	}

	public static boolean isIconValid(String iconUrl) {
		try {
			if (iconUrl == null || iconUrl.isEmpty()) {
				return false;
			}
			if (iconUrl.startsWith("data:image")) {
				String base64Data = iconUrl.substring(iconUrl.indexOf(",") + 1);
				byte[] imageBytes = null;
				try {
					imageBytes = Base64.getDecoder().decode(base64Data);
				} catch (IllegalArgumentException e) {
					return false; // invalid base64
				}
				if (!iconUrl.startsWith("data:image/svg+xml")) {
					// PNG, JPEG, etc.
					if (imageBytes != null) {
						BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
						return (image != null);
					}
					return false;
				} else {
					// SVG image
					return true;
				}
			}
			// Handle traditional image URLs (http, https, file)
			HttpClient client = HttpClient.newHttpClient();
			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(iconUrl))
					.method("GET", HttpRequest.BodyPublishers.noBody()).build();
			HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
			return (response.statusCode() == HttpURLConnection.HTTP_OK);
		} catch (Exception e) {
			logger.error("icon validation failed", e);
			return false;
		}
	}

	public static boolean compareImages(String actualImagePath, String expectedImagePath, String diffImagePath)
			throws Exception {
		File actualFile = new File(actualImagePath);
		File expectedFile = new File(expectedImagePath);
		File diffFile = new File(diffImagePath);
		diffFile.getParentFile().mkdirs();
		if (!expectedFile.exists()) {
			throw new IllegalStateException("Expected image not found at: " + expectedImagePath);
		}
		BufferedImage expected = ImageIO.read(expectedFile);
		BufferedImage actual = ImageIO.read(actualFile);
		if (expected.getWidth() != actual.getWidth() || expected.getHeight() != actual.getHeight()) {
			logger.info("Resizing actual image to match expected dimensions...");
			actual = resizeImage(actual, expected.getWidth(), expected.getHeight());
		}
		expected = applyBlur(expected);
		actual = applyBlur(actual);
		ImageComparison imageComparison = new ImageComparison(expected, actual);
		ImageComparisonResult result = imageComparison.compareImages();
		double diffPercent = result.getDifferencePercent();
		logger.info(String.format("Image comparison completed. Difference: %.3f%%", diffPercent));
		double threshold = 1.5;
		boolean areSimilar = diffPercent <= threshold;
		if (!areSimilar) {
			logger.warn("Images differ beyond acceptable threshold. Creating diff image...");
			imageComparison.setDestination(diffFile);
			imageComparison.compareImages();
		}
		return areSimilar;
	}

	private static BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
		int imageType = originalImage.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB
				: BufferedImage.TYPE_INT_RGB;
		BufferedImage resized = new BufferedImage(targetWidth, targetHeight, imageType);
		Graphics2D g2d = resized.createGraphics();
		// Consistent cross-platform rendering settings
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
		g2d.dispose();
		return resized;
	}

	private static BufferedImage applyBlur(BufferedImage image) {
		float[] kernel = { 1f / 9f, 1f / 9f, 1f / 9f, 1f / 9f, 1f / 9f, 1f / 9f, 1f / 9f, 1f / 9f, 1f / 9f };
		BufferedImageOp op = new ConvolveOp(new Kernel(3, 3, kernel));
		return op.filter(image, null);
	}

	public static void moveMouseToCenter(Page page, Locator locator, int steps) {
		BoundingBox box = locator.boundingBox();
		page.mouse().move(box.x + (box.width / 2), (box.y + box.height / 2), new Mouse.MoveOptions().setSteps(steps));
	}

	public static void moveMouseToCenterWithMargin(Page page, Locator locator, int margin, int steps) {
		BoundingBox box = locator.boundingBox();
		page.mouse().move(box.x + (box.width / 2), (box.y + box.height + margin),
				new Mouse.MoveOptions().setSteps(steps));
	}

	public static String readCopiedTextFromClipboard(Page page) {
		JSHandle handle = page.evaluateHandle("async () => await navigator.clipboard.readText()");
		try {
			return handle.jsonValue().toString();
		} catch (PlaywrightException e) {
			throw new RuntimeException("Failed to read text from clipboard", e);
		}
	}

	public static boolean getVersion(Page page) {
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnUserAccountButton(page);
		String version = CaptureScreenShotUtils.versionCapture(page);
		logger.info("Version obtained: {}", version);
		logger.info("Current version: {}", ConfigUtils.getValue(AICoreTestConstants.CURRENT_VERSION));
		if (version.equals(ConfigUtils.getValue(AICoreTestConstants.CURRENT_VERSION))) {
			logger.info("Version match: {}", version);
			return true;
		} else {
			logger.error("Version mismatch: expected {}, got {}",
					ConfigUtils.getValue(AICoreTestConstants.CURRENT_VERSION), version);
			return false;
		}
	}

	public static boolean navigateAndDeleteCatalog(Page page, String catalogType, String catalogId) {
		try {
			page.navigate(UrlUtils.getUrl("#/"));
			MainMenuUtils.openMainMenu(page);
			switch (catalogType) {
			case TestResourceTrackerHelper.CATALOG_TYPE_DATABASE -> MainMenuUtils.clickOnOpenDatabase(page);
			case TestResourceTrackerHelper.CATALOG_TYPE_MODEL -> MainMenuUtils.clickOnOpenModel(page);
			case TestResourceTrackerHelper.CATALOG_TYPE_VECTOR -> MainMenuUtils.clickOnOpenVector(page);
			case TestResourceTrackerHelper.CATALOG_TYPE_FUNCTION -> MainMenuUtils.clickOnOpenFunction(page);
			case TestResourceTrackerHelper.CATALOG_TYPE_STORAGE -> MainMenuUtils.clickOnOpenStorage(page);
			case TestResourceTrackerHelper.CATALOG_TYPE_GUARDRAIL -> MainMenuUtils.clickOnGuardrail(page);
			default -> throw new IllegalArgumentException("Invalid catalog type: " + catalogType);
			}
			page.getByTestId(AddDatabasePageUtils.DATABASE_CATALOG_SEARCH_TEXTBOX_DATATESTID).click();
			page.getByTestId(AddDatabasePageUtils.DATABASE_CATALOG_SEARCH_TEXTBOX_DATATESTID).fill(catalogId);
			// the click below waits for the filtered catalog card with this id
			page.locator(CLICK_ON_CATALOG_XPATH).filter(new Locator.FilterOptions().setHasText(catalogId)).first().click();
			EditMetadataPageUtils.openDangerousSection(page);
			page.locator(DELETE_BUTTON_XPATH).click();
			page.locator(CONFIRMATION_POPUP_DELETE_BUTTON_XPATH).click();
			Locator deleteToast = page.locator(DELETE_TOAST_MESSAGE_XPATH).first();
			AICorePageUtils.waitFor(deleteToast);
			return deleteToast.isVisible();
		} catch (Exception e) {
			logger.warn("Catalog deletion through the UI failed, deleting it through the API", e);
			return SemossApi.deleteEngine(page, catalogId);
		}
	}

	/**
	 * Test cleanup: deletes the engine (by id, or by exact name) through the API with the logged-in user's session.
	 * Teardown should use this
	 * rather than {@link #navigateAndDeleteCatalog}: it works whatever page a failed test left open, and leftover
	 * engines with the fixed ids of the test zips would otherwise block the next upload.
	 */
	public static boolean deleteCatalogForCleanup(Page page, String catalogId) {
		return SemossApi.deleteEngine(page, catalogId);
	}

	
	/**
	 * Teardown: deletes an app (by id, or every app of the logged-in user with this exact name) through the API, so
	 * cleanup doesn't depend on the UI the test may have left in any state. Tests of deleting an app use
	 * {@link #navigateAndDeleteApp}.
	 */
	public static boolean deleteAppForCleanup(Page page, String appIdOrName) {
		return SemossApi.deleteApp(page, appIdOrName);
	}

	public static boolean navigateAndDeleteApp(Page page, String appName) {
		try {
			page.navigate(UrlUtils.getUrl("#/"));
			// close any dialog/sheet a failed test left open (navigating the hash keeps it)
			page.keyboard().press("Escape");
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenAppLibrary(page);
			return AppPageUtils.deleteAppFromCatalog(page, appName);
		} catch (Exception e) {
			logger.warn("App deletion failed due to an exception", e);
			// close a menu or dialog the failed deletion left open
			page.keyboard().press("Escape");
			return false;
		}
	}



	public static String getCurrentUtcTime() {
		return LocalDateTime.now(ZoneOffset.UTC).withNano(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
	}

	/**
	 * Teardown: deletes a team through the admin API (the logged-in user must be an admin). A team left behind keeps
	 * its access grants, and the server then refuses to upload an engine with an id the team was given access to.
	 */
	public static boolean deleteTeamForCleanup(Page page, String teamName) {
		return SemossApi.deleteTeam(page, teamName);
	}

	public static boolean navigateAndDeleteTeam(Page page, String teamName) {
		try {
			page.navigate(UrlUtils.getUrl("#/"));
			MainMenuUtils.openMainMenu(page);
			MainMenuUtils.clickOnOpenSettings(page);
			SettingsPageUtils.clickOnCard(page, "Team Permissions");
			TeamPermissionsSettingsUtils.deleteTeam(page, teamName);
			return true;
		} catch (Exception | Error e) {
			logger.warn("Team deletion failed due to an exception", e);
			return false;
		}
	}
}
