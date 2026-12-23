package aicore.unit.app.DragAndDrop.layers;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.microsoft.playwright.Page;
import aicore.utils.AbstractPlaywrightTestBase;
import aicore.utils.CommonUtils;
import aicore.utils.annotations.PWPage;
import aicore.utils.page.app.CreateAppPopupUtils;
import aicore.utils.page.app.DragAndDropBlocksPageUtils;
import aicore.utils.page.app.LayersPageUtils;
import aicore.utils.page.app.TemplateCreationUtils;

public class CreateAndValidateLayers extends AbstractPlaywrightTestBase {
		
	private String appName;
	private String secondAppName;

	
	@BeforeEach
	void setup(@PWPage Page page) {
		loginNativeAdmin(page);
		appName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
		verifyAppCreated(page);
	}
	
	@AfterEach
	void tearDown(@PWPage Page page) {
		CommonUtils.deleteAppForCleanup(page, appName);
		CommonUtils.deleteAppForCleanup(page, secondAppName);
	    logout(page);
	}
	
	private void verifyAppCreated(Page page) {
	    String fetchedName = CreateAppPopupUtils.userFetchAppName(page);
	    Assertions.assertFalse(fetchedName.isEmpty(), "Fetched App Name is Empty");
	}
	
	private void verifyPagePresent(Page page, String pageName) {
	    Assertions.assertTrue(
	            LayersPageUtils.isPagePresent(page, pageName),
	            "Expected page '" + pageName + "' is not present in the Pages section.");
	}
	
	private void verifyUserOnPage(Page page, String pageName) {
	    Assertions.assertTrue(
	            LayersPageUtils.isUserOnPage(page, pageName),
	            "Expected user is not on page '" + pageName + "'.");
	}
	
	private void verifyLayerCount(Page page, int expected) {
        assertThat(LayersPageUtils.layerItems(page)).hasCount(expected);
    }
	
	private void verifyLayerDeleted(Page page, String layerName) {
	    Assertions.assertTrue(
	            LayersPageUtils.isLayerDeleted(page, layerName),
	            "Expected layer '" + layerName + "' to be deleted.");
	}
	
	private void verifyLayerPosition(
	        Page page,
	        String reorderedLayer,
	        String position,
	        String baseLayer) {

	    Assertions.assertTrue(
	            LayersPageUtils.verifyLayerPosition(
	                    page,
	                    reorderedLayer,
	                    position,
	                    baseLayer),
	            "Expected '" + reorderedLayer + "' to appear "
	                    + position + " '" + baseLayer + "'.");
	}
	
	/**
	 * Replaces three tests that each logged in and created an app: ReordeLayers_test and
	 * CreateAndValidateMultiplePages_test now share the first app (pages are added after the layers are reordered),
	 * DeleteDuplicateLayers_test gets a second app of its own (its layer locators expect a page with only its own
	 * blocks). The two parts run in order; the first failure ends the test.
	 */
	@Test
	@DisplayName("Layers: reorder layers (above / inside / outside), create and switch between pages, then duplicate "
			+ "and delete layers in a second app")
	public void Layers_test(@PWPage Page page) {
		reorderLayersThenCreateAndValidateMultiplePages(page);
		deleteDuplicateLayersInNewApp(page);
	}

	private void reorderLayersThenCreateAndValidateMultiplePages(Page page) {
		// reorder layers
		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, "Scatter Plot");
		DragAndDropBlocksPageUtils.blockDropPosition(page, "Scatter Plot");
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, "Logs");
		DragAndDropBlocksPageUtils.blockDropPosition(page, "Logs");
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, "Link");
		DragAndDropBlocksPageUtils.blockDropPosition(page, "Link");
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		LayersPageUtils.reorderLayerPosition(page, "E-chart", "above", "Link");
		verifyLayerPosition(page, "E-chart", "above", "Link");
		LayersPageUtils.reorderLayerPosition(page, "Link", "inside", "Container");
		verifyLayerPosition(page, "Link", "inside", "Container");
		LayersPageUtils.reorderLayerPosition(page, "Text", "outside", "Container");
		verifyLayerPosition(page, "Text", "outside", "Container");
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);

		// create and validate multiple pages
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		verifyPagePresent(page, "/page-1");
		LayersPageUtils.clickOnAddNewPageIcon(page);
		verifyPagePresent(page, "/page-2");
		LayersPageUtils.clickOnAddNewPageIcon(page);
		verifyPagePresent(page, "/page-3");
		DragAndDropBlocksPageUtils.selectPage(page, "page-1");
		verifyUserOnPage(page, "page-1");
		DragAndDropBlocksPageUtils.selectPage(page, "page-2");
		verifyUserOnPage(page, "page-2");
		DragAndDropBlocksPageUtils.selectPage(page, "page-3");
		verifyUserOnPage(page, "page-3");
	}

	private void deleteDuplicateLayersInNewApp(Page page) {
		secondAppName = TemplateCreationUtils.createDragAndDropApp(page, "Drag and Drop");
		verifyAppCreated(page);

		DragAndDropBlocksPageUtils.clickOnBlocksOption(page);
		DragAndDropBlocksPageUtils.mouseHoverOnBlock(page, "Scatter Plot");
		DragAndDropBlocksPageUtils.blockDropPosition(page, "Scatter Plot");
		LayersPageUtils.clickOnTabInLeftPanel(page, "Layers");
		int layersBefore = LayersPageUtils.layerItems(page).count();
		LayersPageUtils.duplicateLayer(page, "E-chart");
		verifyLayerCount(page, layersBefore + 1);
		LayersPageUtils.deleteLayer(page, "Container");
		verifyLayerDeleted(page, "Container");
		DragAndDropBlocksPageUtils.clickOnSaveAppButton(page);
	}
}
