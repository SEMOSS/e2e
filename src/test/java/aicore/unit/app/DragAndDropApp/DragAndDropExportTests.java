package aicore.unit.app.DragAndDropApp;

import aicore.utils.annotations.ResourceUploadLock;
import aicore.utils.page.app.AppExportPageUtils;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import aicore.utils.DatabaseTestUtils;
import aicore.pages.home.MainMenuUtils;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.annotations.PWPage;
import com.microsoft.playwright.Page;
import aicore.utils.AddDatabasePageUtils;
import aicore.utils.CatalogPageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.page.app.AppPageUtils;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.TestResources;
import aicore.utils.page.app.NotebookPageUtils;

public class DragAndDropExportTests extends AbstractPlaywrightTestBase {

	private String appType = "Drag and Drop";
	private String appName = "Test app";
	private String catalog = "Database";
	private String catalogName = "TestDatabase";
	private String frameID;
	String timestamp = CommonUtils.getTimeStampName();
	/**
	 * The setup refreshes the database metadata, which rebuilds it from the physical tables, so the query builder
	 * then lists the physical (upper case) column names instead of the zip's display names
	 */
	private static final List<String> REFRESHED_METADATA_COLUMNS = TestResources.TEST_DATABASE_COLUMNS.stream()
			.map(column -> column.toUpperCase(Locale.ROOT)).toList();

	@BeforeEach
	void setupForCreateDatabaseAndAPP(@PWPage Page page) throws Exception {
		loginNativeAdmin(page);
		// TestDatabase is setup here, not under test: upload it through the API
		DatabaseTestUtils.uploadDatabaseZip(page, catalogName, TestResources.TEST_DATABASE_ZIP);
		CatalogPageUtils.clickOnMetadataTab(page);
		AddDatabasePageUtils.clickOnRefreshButton(page);
		AddDatabasePageUtils.clickApplyDatabaseButton(page);
		AddDatabasePageUtils.verifyMetaData(page);
		AddDatabasePageUtils.clickOnSaveButton(page);

		// Click on Create New App button - using appPage
		MainMenuUtils.openMainMenu(page);
		MainMenuUtils.clickOnOpenAppLibrary(page);
		AppPageUtils.clickOnCreateNewAppButton(page);
		CreateAppPopupUtils.clickOnGetStartedButton(page, appType);
		CreateAppPopupUtils.enterAppName(page, appName + timestamp);
		CreateAppPopupUtils.clickOnCreateButton(page);
		CreateAppPopupUtils.userFetchAppName(page);
		// Verify page is loaded
		DragAndDropBlocksPageUtils.verifyPage1IsVisible(page);
	}

	@AfterEach
	void tearDownEachTest(@PWPage Page page) {
		CommonUtils.deleteAppForCleanup(page, appName + timestamp);
		CommonUtils.deleteCatalogForCleanup(page, catalogName);
		logout(page);
	}

	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@Test
	@DisplayName("Validate Export Data functionality")
	public void testExportDataFunctionality(@PWPage Page page) throws Exception {
		DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Query Builder");
		NotebookPageUtils.selectDatabaseFromDropdown(page, catalogName);
		List<String> uiColumns = NotebookPageUtils.checkColumnNamesOnUI(page);
		Assertions.assertEquals(NotebookPageUtils.sortedColumnNames(REFRESHED_METADATA_COLUMNS), uiColumns,
				"columns are not matching");
		NotebookPageUtils.selectAllColumns(page);
		NotebookPageUtils.clickOnImportButton(page);
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.selectTypeFromDropdown(page, "Python");
		NotebookPageUtils.enterDataLimit(page, "20");
		NotebookPageUtils.clickOnRunCellButton(page);
		frameID = NotebookPageUtils.getFrameID(page);
		NotebookPageUtils.getNotebookOutputTableHeader(page);
		AppExportPageUtils.clickOnExportOption(page);
		boolean isExportDataSectionVisible = AppExportPageUtils.isExportDataSectionVisible(page);
		Assertions.assertTrue(isExportDataSectionVisible, "Export Data section is not visible");
		AppExportPageUtils.selectFrameForExportData(page, frameID);
		AppExportPageUtils.selectFileTypeAs(page, "csv");
		AppExportPageUtils.clickOnExportOption(page, "Create Export Button");
		boolean isFileExported = AppExportPageUtils.isExportedFileVisibleInNotebookSection(page, frameID,
				"csv");
		Assertions.assertTrue(isFileExported, "Exported file is not visible in Notebook section");

	}

	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@Test
	@DisplayName("Validate Block Filter functionality")
	public void testBlockFilterFunctionality(@PWPage Page page) throws Exception {
		// block sections; "Most Used Components" only narrows the blocks shown and has no heading of its own
		String[] blockFilters = { "Data Charts", "Element", "Input", "Layout", "Text", "Miscellaneous" };
		DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
		for (String filter : blockFilters) {
			DragAndDropBlocksPageUtils.clickOnBlocksFilterOption(page);
			DragAndDropBlocksPageUtils.clickBlockFilterMenuOption(page, filter);
			DragAndDropBlocksPageUtils.clickApplyBtn(page);
			boolean isAppliedBlockVisible = DragAndDropBlocksPageUtils.isBlockVisibleForSelectedFilter(page, filter);
			Assertions.assertTrue(isAppliedBlockVisible,"Blocks are not visible for the selected filter option: " + filter);
			DragAndDropBlocksPageUtils.clickOnBlocksFilterOption(page);
			DragAndDropBlocksPageUtils.clickClearAllBtn(page);
		}
	}

	@ResourceUploadLock(TestResources.TEST_DATABASE_ZIP)
	@Test
	@DisplayName("Validate Direct Export Data functionality")
	void testDirectExportFunctionality(@PWPage Page page) throws Exception {
		String expectedToastMessage = "Exporting data from ";
		DragAndDropBlocksPageUtils.clickOnBlockSettingsOption(page);
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		NotebookPageUtils.clickOnNotebooksOption(page);
		NotebookPageUtils.clickOnCreateNewNotebook(page);
		NotebookPageUtils.enterQueryName(page, "Test");
		NotebookPageUtils.clickOnQuerySubmitButton(page);
		NotebookPageUtils.mouseHoverOnNotebookHiddenOptions(page);
		NotebookPageUtils.clickOnHiddenNotebookOption(page, "Import Data");
		NotebookPageUtils.selectHiddenOptionDropdown(page, "Query Builder");
		NotebookPageUtils.selectDatabaseFromDropdown(page, catalogName);
		List<String> uiColumns = NotebookPageUtils.checkColumnNamesOnUI(page);
		Assertions.assertEquals(NotebookPageUtils.sortedColumnNames(REFRESHED_METADATA_COLUMNS), uiColumns,
				"columns are not matching");
		NotebookPageUtils.selectAllColumns(page);
		NotebookPageUtils.clickOnImportButton(page);
		NotebookPageUtils.deleteFirstCell(page);
		NotebookPageUtils.selectTypeFromDropdown(page, "Python");
		NotebookPageUtils.enterDataLimit(page, "20");
		NotebookPageUtils.clickOnRunCellButton(page);
		frameID = NotebookPageUtils.getFrameID(page);
		NotebookPageUtils.getNotebookOutputTableHeader(page);
		AppExportPageUtils.clickOnExportOption(page);
		boolean isExportDataSectionVisible = AppExportPageUtils.isExportDataSectionVisible(page);
		Assertions.assertTrue(isExportDataSectionVisible, "Export Data section is not visible");
		AppExportPageUtils.selectFrameForExportData(page, frameID);
		AppExportPageUtils.selectFileTypeAs(page, "tsv");
		AppExportPageUtils.setDirectExportToggle(page, "Turn ON");
		AppExportPageUtils.clickOnExportOption(page, "Export Data");
		// verify toaster message
		String actualToastMessage = AppExportPageUtils.getExportDataSuccessToastMessage(page);
		assertEquals(expectedToastMessage + frameID + "...", actualToastMessage,
				"Export data success toast message is incorrect");
		// Verify file is download in download folder
		boolean isValid = AppExportPageUtils.isDownloadedFileVisible(page, "tsv");
		Assertions.assertTrue(isValid, "Expected file format: " + "tsv" + " but got different file");
		// verify file display in notebook section
		boolean isExportedFileVisible = AppExportPageUtils.isExportedFileVisibleInNotebookSection(page, frameID,
				"tsv");
		Assertions.assertTrue(isExportedFileVisible, "Exported file is not visible in Notebook section");
	}
}