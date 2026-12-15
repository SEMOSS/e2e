package aicore.unit.app.DragAndDrop;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.Steps;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class BlocksTests extends AbstractPlaywrightTestBase {
	private static final Logger logger = LogManager.getLogger(BlocksTests.class);
    SoftAssertions softAssert = new SoftAssertions();
	private final List<String> appNames = new ArrayList<>();

	@BeforeEach
	void setup(@PWPage Page page) {
		loginAdmin(page);
	}

	/**
	 * A new app, opened from the App Library in edit mode with the Blocks panel showing (was the per-test setup).
	 * Every block gets an app of its own: once a block is on the page, the next drop doesn't select its block.
	 */
	private void createAppAndOpenBlocks(Page page) {
		logger.info("creating App");
		String appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
		appNames.add(appName);

		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyPage1IsVisible(page), "Page is not visible");
		Assertions.assertTrue(DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page),
				"Welcome text box not visible");
		Assertions.assertEquals("Welcome to the UI Builder! Drag and drop blocks to use in your app.",
				DragAndDropBlocksPageUtils.verifyWelcomeText(page), "Mismatch between the expected and actual message");

		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnAppCard(page, appName, "");

		DragAndDropBlocksPageUtils.clickOnEditButton(page);

		BlockSettingsUtils.clickOnBlockSettingsOption(page);

		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
	}

	@AfterEach
	void tearDown(@PWPage Page page) {
		logger.info("After ALL: deleting Apps");
		for (String appName : appNames) {
			CommonUtils.deleteAppForCleanup(page, appName);
		}
		logout(page);
	}

	/** One row of the text-section styling check (was a @ParameterizedTest row each) */
	private record TextSectionBlock(String blockName, String destination, String text, String styles,
			String expectedStyles, String font, String hexColor, String textAlignment) {
	}

	// headings and links no longer get bold / underline from the UI's default styles, so only the
	// applied styles are expected for them
	private static final List<TextSectionBlock> TEXT_SECTION_BLOCKS = List.of(
			new TextSectionBlock("Text (h1)", "", "Heading 1 block", "Italic, Underlined", "Italic, Underlined",
					"Times New Roman", "#ff6666", "Center"),
			new TextSectionBlock("Text (h2)", "", "Heading 2 block", "Italic, Underlined", "Italic, Underlined",
					"Arial", "#ff9900", "Left"),
			new TextSectionBlock("Text (h3)", "", "Heading 3 block", "Italic, Underlined", "Italic, Underlined",
					"Roboto", "#ffcc00", "Right"),
			new TextSectionBlock("Text (h4)", "", "Heading 4 block", "Italic, Underlined", "Italic, Underlined",
					"Times New Roman", "#ff5733", "Justify"),
			new TextSectionBlock("Text (h5)", "", "Heading 5 block", "Italic, Underlined", "Italic, Underlined",
					"Helvetica", "#ff007f", "Center"),
			new TextSectionBlock("Text (h6)", "", "Heading 6 block", "Italic, Underlined", "Italic, Underlined",
					"Georgia", "#ff5733", "Center"),
			new TextSectionBlock("Text", "", "Text block", "Bold, Italic, Underlined", "Bold, Italic, Underlined",
					"Arial", "#ffcc00", "Right"),
			new TextSectionBlock("Markdown", "", "**Markdown** block", "Bold, Italic", "Bold, Italic",
					"Times New Roman", "#ffcc00", "Left"));

	// last: following its destination leaves the editor (it navigates back)
	private static final TextSectionBlock LINK_BLOCK = new TextSectionBlock("Link", "https://playwright.dev/",
			"Test App Link", "Bold, Italic", "Bold, Italic", "Times New Roman", "#ff5733", "Center");

	/**
	 * Every block check after a single login, each in a new app. Replaces eleven tests that each logged in: TC01
	 * (Heading 1 block), the nine rows of TC02 (text section blocks: styling and link destination) and TC03 (Logs
	 * block). The blocks are checked in order; the first failure ends the test.
	 */
	@Test
	@DisplayName("TC01-TC03_Drag and Drop blocks: Text section blocks (h1-h6, Text, Markdown, Link) with styling and "
			+ "destination, a Heading 1 block, a Logs block")
	void testDragAndDropBlocks(@PWPage Page page) {
		List<Steps.Step> checks = new ArrayList<>();
		for (TextSectionBlock block : TEXT_SECTION_BLOCKS) {
			checks.add(inNewApp(page, "TC02 " + block.blockName(), () -> dragAndDropTextSectionBlock(page, block)));
		}
		checks.add(inNewApp(page, "TC01 Heading 1 block", () -> dragAndDropHeading1Block(page)));
		checks.add(inNewApp(page, "TC03 Logs block", () -> dragAndDropLogsBlock(page)));
		checks.add(inNewApp(page, "TC02 " + LINK_BLOCK.blockName(), () -> dragAndDropTextSectionBlock(page, LINK_BLOCK)));
		Steps.run(checks);
	}

	/** A step that runs the check in a new app */
	private Steps.Step inNewApp(Page page, String name, Executable check) {
		return Steps.step(name, () -> {
			createAppAndOpenBlocks(page);
			check.execute();
		});
	}

	private void dragAndDropHeading1Block(Page page) {
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, "Text (h1)");
		DragAndDropBlocksPageUtils.blockDropPosition(page, "Text (h1)");

		String actualHeadingBlockTextMessage = DragAndDropBlocksPageUtils.verifyHeadingBlockTextMessage(page);
		Assertions.assertEquals("Hello world", actualHeadingBlockTextMessage,
				"Mismatch between the expected and actual heading block text");
	}

	private void dragAndDropTextSectionBlock(Page page, TextSectionBlock block) {
		String blockName = block.blockName();
		String destination = block.destination();
		String text = block.text();
		String font = block.font();
		String hexColor = block.hexColor();
		String textAlignment = block.textAlignment();

		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, blockName);
		DragAndDropBlocksPageUtils.blockDropPosition(page, blockName);
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, blockName);
		BlockSettingsUtils.clickOnBlockSettingsOption(page);

		if (!destination.trim().isEmpty()) {
			BlockSettingsUtils.enterDestination(page, destination);
		}

		if ("Markdown".equals(blockName)) {
			BlockSettingsUtils.enterMarkdown(page, text);
		} else {
			BlockSettingsUtils.enterText(page, text);
		}

		BlockSettingsUtils.userSelectsTheAppearanceTab(page);
		BlockSettingsUtils.selectTextStyle(page, block.styles());
		BlockSettingsUtils.selectTextFont(page, font);
		BlockSettingsUtils.selectTextColor(page, hexColor.trim());
		BlockSettingsUtils.selectTextAlign(page, textAlignment);
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		String blockText = "Markdown".equals(blockName) ? text.replaceAll("\\*\\*(.*?)\\*\\*", "$1") : text;

		String actualText = DragAndDropBlocksPageUtils.getBlockText(page, blockName, blockText);
		Assertions.assertEquals(blockText, actualText, "Mismatch between the expected and actual text");

		Locator textBlockLocator = DragAndDropBlocksPageUtils.textSectionDragAndDroppedBlockLocator(page, blockName,
				blockText);
		List<String> appliedTextStyles = Arrays.asList(block.expectedStyles().split(", "));
		List<String> actualAppliedTextStyles = CommonUtils.getAppliedStyles(textBlockLocator);
		Assertions.assertEquals(appliedTextStyles, actualAppliedTextStyles,
				"Mismatch between the expected and actual text styles");

		String actualTextFont = DragAndDropBlocksPageUtils.getBlockTextFont(page, blockName, blockText);
		Assertions.assertEquals(font, actualTextFont, "Mismatch between the expected and actual text font");

		String actualTextColor = DragAndDropBlocksPageUtils.getBlockTextColor(page, blockName, blockText);
		String expectedTextColor = "rgb(" + CommonUtils.hexToRGBConversion(hexColor) + ")";
		Assertions.assertEquals(expectedTextColor, actualTextColor,
				"Mismatch between the expected and actual text color");

		String actualTextAlign = DragAndDropBlocksPageUtils.getBlockTextAlign(page, blockName, blockText);
		Assertions.assertEquals(textAlignment.toLowerCase(), actualTextAlign,
				"Mismatch between the expected and actual text align");

		if (!destination.trim().isEmpty()) {
			DragAndDropBlocksPageUtils.clickOnLink(page, blockText);
			String actualUrl = DragAndDropBlocksPageUtils.getDestinationUrl(page, destination);
			Assertions.assertEquals(destination, actualUrl, "Mismatch between the expected and actual link destination");
			DragAndDropBlocksPageUtils.navigateToPreviosPage(page);
		}
	}

	private void dragAndDropLogsBlock(Page page) {
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test query");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.enterCodeInQuery(page, "print(\"Hello word\")");
		NotebookPageUtils.clickOnRunCellButton(page);

		String actualCodeOutput = NotebookPageUtils.getCodeOutput(page, "Hello word");
		Assertions.assertEquals("Hello word", actualCodeOutput, "Mismatch between the expected and actual code output");

		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");

		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, "Logs");
		DragAndDropBlocksPageUtils.blockDropPosition(page, "Logs");
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Logs");
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		BlockSettingsUtils.selectQueryFromList(page, "Test query");
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		String actualLogsText = DragAndDropBlocksPageUtils.getBlockText(page, "Logs", "Hello word");
		Assertions.assertEquals("Hello word", actualLogsText, "Mismatch between the expected and actual Logs text");
	}
}
