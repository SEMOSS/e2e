package aicore.unit.app.DragAndDrop.charts;
import aicore.utils.page.app.ChartToolsPageUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.microsoft.playwright.Page;
import aicore.pages.home.HomePageUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.DatabaseTestUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.BlockSettingsUtils;
import aicore.utils.page.app.ChartDataUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.NotebookPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;
import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.TestResources; 


public class CreateDragAndDropBarChart extends AbstractPlaywrightTestBase {
	private String frameId;
	private String X_AxisValues = "Show Axis Title=true, Set Axis Title=Bar chart, Edit Axis Title Font Size=12, Axis Gap=25, Show XAxis Labels=true, Edit Label Font Size=12, Rotate X-Axis Values=36, Show XAxis Line Ticks=true, Show / Hide X-Axis Zoom=true";	
	private String Y_AxisValues = "Show Axis Title=true, Set Axis Title=Bar chart, Edit Axis Title Font Size=12, Axis Gap=25, Show YAxis Labels=true, Edit Label Font Size=12, Rotate Y-Axis Values=36, Show YAxis Line Ticks=true, Show / Hide Y-Axis Zoom=true";
	private String ValueLabelValues = "Position=top, Rotate Label=90, Select Alignment=center, Select Font=serif, Select Font Size =8, Select Font Weight=bold, Select Colour=black";
	private String BarStyleValues = "Bar Width= 13, Select Colour= blue";
	private String ResizingValues = "Height=250, Width=350";
	private String ChartTitleValues = "Show Title=true, Title Name=Bar Graph, Select Alignment=left, Text Size= 14, Select Font Weight=bold, Select Font Family=Calibri, Select Colour=black";
	private String appName;
	private String databaseId;

	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
		verifyAppCreated(page);
		verifyWelcomePage(page);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);

		databaseId = DatabaseTestUtils.uploadDatabaseZip(
		        page,
		        TestResources.TEST_DATABASE_NAME, 
		        TestResources.TEST_DATABASE_ZIP);   

		Assertions.assertNotNull(databaseId);
		Assertions.assertFalse(databaseId.isBlank());
		verifyCatalogTitle(page, TestResources.TEST_DATABASE_NAME);
		AddDatabasePageUtils.clickOnMetadataTab(page);
        HomePageUtils.navigateToHomePage(page);
        MainMenuUtils.openMainMenu(page);
        MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.searchApp(page, appName, "");
		AppPageUtils.clickOnAppCard(page, appName, "");
		DragAndDropBlocksPageUtils.clickOnEditButton(page);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Query Builder");
		NotebookPageUtils.selectDatabaseFromDropdown(page, "TestDatabase");

		verifyFieldsColumnNames(page, TestResources.TEST_DATABASE_COLUMNS);
		
		NotebookPageUtils.selectAllColumns(page);
		NotebookPageUtils.clickOnImportButton(page);
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.enterDataLimit(page, "20");		
		NotebookPageUtils.clickOnRunCellButton(page);
		frameId = fetchFrameId(page);
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
	}
	
	@AfterEach
	void tearDown(@PWPage Page page) {
		CommonUtils.deleteAppForCleanup(page, appName);
		if (databaseId != null && !databaseId.isBlank()) {
        	CommonUtils.deleteCatalogForCleanup(page, databaseId); // failures are logged; a test's result isn't replaced by its cleanup's
    }
	    logout(page);
	}
	
	
	private void verifyWelcomePage(Page page) {
	    Assertions.assertTrue(
	            DragAndDropBlocksPageUtils.verifyPage1IsVisible(page),
	            "Page is not visible");

	    Assertions.assertTrue(
	            DragAndDropBlocksPageUtils.verifyWelcomeTextboxIsVisible(page),
	            "Welcome text box is not visible");

	    Assertions.assertEquals(
	            "Welcome to the UI Builder! Drag and drop blocks to use in your app.",
	            DragAndDropBlocksPageUtils.verifyWelcomeText(page),
	            "Mismatch between the expected and actual welcome message");
	}
	
	private void verifyAppCreated(Page page) {
	    String appName = CreateAppPopupUtils.userFetchAppName(page);
	    Assertions.assertFalse(appName.isEmpty(), "Fetched App Name is Empty");
	}
	
	private void verifyCatalogTitle(Page page, String expectedDatabaseName) {
	    Assertions.assertTrue(
	            AddDatabasePageUtils.verifyDatabaseTitle(page, expectedDatabaseName),
	            "Database title is not visible");
	}
	
	private void verifyFieldsColumnNames(Page page, List<String> expectedColumns) {
	    List<String> actualColumns = NotebookPageUtils.checkColumnNamesOnUI(page);

	    Assertions.assertEquals(
	            NotebookPageUtils.sortedColumnNames(expectedColumns),
	            actualColumns,
	            "Columns are not matching");
	}
	
	private String fetchFrameId(Page page) {
	    String frameID = NotebookPageUtils.getFrameID(page);

	    Assertions.assertNotNull(frameID, "Frame ID was not fetched");
	    Assertions.assertFalse(frameID.isBlank(), "Frame ID is empty");

	    return frameID;
	}
	

	private void dragColumnToField(Page page, String columnName, String fieldName) {

	    BlockSettingsUtils.dragColumnToTargetField(page, columnName, fieldName);

	    Assertions.assertTrue(
	            BlockSettingsUtils.verifyColumnDroppedInCorrectField(page, columnName, fieldName),
	            String.format("Column '%s' was not dropped into field '%s'.",
	                    columnName, fieldName));
	}
	
	private void verifyConditional(Page page, boolean... values) {

	    for (boolean expected : values) {

	        ChartToolsPageUtils.applyConditional(page, String.valueOf(expected));

	        boolean isVisible = ChartToolsPageUtils.isBarChartVisible(page);

	        if (expected) {
	            Assertions.assertTrue(
	                    isVisible,
	                    "Chart should be visible when conditional = true");
	        } else {
	            Assertions.assertFalse(
	                    isVisible,
	                    "Chart should NOT be visible when conditional = false");
	        }
	    }
	}
	
	
	private void verifyColorPalette(Page page, String action) {

	    switch (action.toLowerCase()) {

	        case "add color":
	            Assertions.assertTrue(
	                    ChartToolsPageUtils.performAddColor(page),
	                    "Failed to add color from palette.");
	            break;

	        case "change color":
	            ChartToolsPageUtils.performCheckColor(page);
	            break;

	        default:
	            Assertions.fail("Invalid color palette action: " + action);
	    }
	}
	
	
	/**
	 * Checks what the chart actually rendered (its ECharts option) rather than comparing screenshots, so a failure
	 * names the setting that didn't apply.
	 */
	private void verifyChart(Page page, String tool, Map<String, String> expected) {
		DragAndDropBlocksPageUtils.closeBlocksOption(page);
		ChartDataUtils.assertOption(page, tool + " (Bar Chart)", expected);
	}

	/** Expected option of an axis after the "Edit X/Y Axis" settings above ({@code axis} is "xAxis" or "yAxis") */
	private static Map<String, String> editedAxis(String axis) {
		Map<String, String> expected = new LinkedHashMap<>();
		expected.put(axis + ".0.name", "Bar chart");
		expected.put(axis + ".0.nameTextStyle.fontSize", "12");
		expected.put(axis + ".0.nameGap", "25");
		expected.put(axis + ".0.axisLabel.show", "true");
		expected.put(axis + ".0.axisLabel.fontSize", "12");
		expected.put(axis + ".0.axisLabel.rotate", "36");
		expected.put(axis + ".0.axisTick.show", "true");
		return expected;
	}

	private void dragAndSelectBlock(Page page, String blockName) {
	    DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, blockName);
	    DragAndDropBlocksPageUtils.blockDropPosition(page, blockName);
	    DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, blockName);
	}
	
	@Test
	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
    public void DragAndDropDataBarChart_test(@PWPage Page page) {
		dragAndSelectBlock(page, "Bar Chart");
		BlockSettingsUtils.clickOnBlockSettingsOption(page);
		BlockSettingsUtils.clickOnDataTab(page);
		BlockSettingsUtils.selectFrame(page, frameId);
		dragColumnToField(page, "Age", "Select X Axis");
		dragColumnToField(page, "Glucose", "Select Y Axis");
		ChartDataUtils.assertOption(page, "Data (Bar Chart)", Map.of("series.0.type", "bar", "series.0.name", "Glucose",
				"xAxis.0.type", "category"));
		ChartToolsPageUtils.clickOnToolTab(page);
		ChartToolsPageUtils.clickOnToolOption(page, "Conditional");
		verifyConditional(page, false, true);		
		ChartToolsPageUtils.clickOnToolOption(page, "Color Palette");
		verifyColorPalette(page, "Add Color");
		verifyColorPalette(page, "Change Color");
		verifyChart(page, "Color Palette", Map.of("color.0", "#d30d11", "color.1", "#0d14d3"));
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Bar Chart");
		ChartToolsPageUtils.clickOnToolTab(page);
		ChartToolsPageUtils.clickOnEditXAxisOption(page, "X Axis");
		ChartToolsPageUtils.updateToolSettings(page, "X Axis", X_AxisValues);
		verifyChart(page, "Edit X Axis", editedAxis("xAxis"));
		ChartDataUtils.assertZoomShownFor(page, "Edit X Axis (Bar Chart)", "xAxisIndex");
		DragAndDropBlocksPageUtils.clickOnDroppedBlock(page, "Bar Chart");
		ChartToolsPageUtils.clickOnToolTab(page);
		ChartToolsPageUtils.clickOnEditXAxisOption(page, "Y Axis");
		ChartToolsPageUtils.updateToolSettings(page, "Y Axis", Y_AxisValues);
		verifyChart(page, "Edit Y Axis", editedAxis("yAxis"));
		ChartDataUtils.assertZoomShownFor(page, "Edit Y Axis (Bar Chart)", "yAxisIndex");
		ChartToolsPageUtils.clickOnToolOption(page, "Value Label");
		ChartToolsPageUtils.turnOnValueLabelToggle(page);
		ChartToolsPageUtils.updateValueLabelSettings(page, ValueLabelValues);
		verifyChart(page, "Value Label", Map.of("series.0.label.show", "true", "series.0.label.position", "top",
				"series.0.label.rotate", "90", "series.0.label.align", "center", "series.0.label.fontFamily", "serif",
				"series.0.label.fontSize", "8", "series.0.label.fontWeight", "bold",
				"series.0.label.color", ChartToolsPageUtils.toolColourHex("black")));
		ChartToolsPageUtils.clickOnToolOption(page, "Bar Style");
		ChartToolsPageUtils.updateBarStyle(page, BarStyleValues);
		verifyChart(page, "Bar Style", Map.of("series.0.barWidth", "13", "series.0.itemStyle.color",
				ChartToolsPageUtils.toolColourHex("blue")));
		ChartToolsPageUtils.clickOnToolOption(page, "Chart Title");
		ChartToolsPageUtils.updateToolSettings(page, "Chart_Title_Tool", ChartTitleValues);
		verifyChart(page, "Chart Title", Map.of("title.0.show", "true", "title.0.text", "Bar Graph", "title.0.left", "left",
				"title.0.textStyle.fontSize", "14", "title.0.textStyle.fontWeight", "bold",
				"title.0.textStyle.fontFamily", "Calibri",
				"title.0.textStyle.color", ChartToolsPageUtils.toolColourHex("black")));
		ChartToolsPageUtils.clickOnToolOption(page, "Resizing");
		ChartToolsPageUtils.updateToolSettings(page, "Resizing", ResizingValues);
		ChartDataUtils.assertChartSize(page, "Resizing (Bar Chart)", 350, 250);
		ChartToolsPageUtils.clickOnLegendOptionAndTurnOnTheToggle(page);
		verifyChart(page, "Legend", Map.of("legend.0.show", "true"));
	}

}
