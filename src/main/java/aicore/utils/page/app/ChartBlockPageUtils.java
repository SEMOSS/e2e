package aicore.utils.page.app;

import aicore.utils.waitLayer.Waits;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.qameta.allure.Step;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Chart and data grid blocks on the canvas: duplicating, deleting and counting charts, area chart options, data grid columns and pagination. */
public final class ChartBlockPageUtils {

	private static final Logger logger = LogManager.getLogger(ChartBlockPageUtils.class);

	private ChartBlockPageUtils() {
	}

	private static final String COLUMN_HEADERS_XPATH = DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH + "//thead//th";

	/** delete button of a column in the grid's Block Settings column list */
	private static final String DELETE_COLUMN_BUTTON_XPATH = "//div[div/span[@title='{columnName}']]/button";

	private static final String DATA_GRID_ROWS_PER_PAGE_TEXT = "Rows per page:";

	private static final String DATA_GRID_ROWS_COUNT_XPATH = DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH + "//tbody/tr";

	private static final String DATA_GRID_INFO_XPATH = DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH
			+ "//span[normalize-space()='" + DATA_GRID_ROWS_PER_PAGE_TEXT + "']/../following-sibling::span";

	private static final String PAGINATION_DROP_DOWN_XPATH = DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH
			+ "//span[normalize-space()='" + DATA_GRID_ROWS_PER_PAGE_TEXT + "']/following-sibling::button[@role='combobox']";

	/** the grid's pager buttons have no accessible name, only chevron icons */
	private static final String DATA_GRID_PAGE_BUTTON_XPATH = DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH
			+ "//button[.//*[name()='svg' and contains(@class,'lucide-chevron-{direction}')]]";

	/** "sync columns with the frame" button of the grid's Block Settings, it has only a refresh icon */
	private static final String SYNC_FRAME_COLUMNS_BUTTON_XPATH = "//button[.//*[name()='svg' and contains(@class,'lucide-refresh-cw')]]";

	private static final String DUPLICATE_ICON_XPATH = "//button[@aria-label='Duplicate']";

	private static final String DELETE_ICON_XPATH = "//button[@aria-label='Delete'][.//*[name()='svg' and contains(@class,'lucide-trash')]]";

	private static final String CLICK_ON_AREA_CHART_VIEW_OPTIONS = "//div[@aria-label='Vega visualization']";

	private static final String DUPLICATE_TOOLTIP_MESSAGE_XPATH = "//div[contains(@class, 'MuiTooltip-tooltip') and text()='Duplicate']";

	private static final String CHART_COUNT_ON_PAGE_XPATH = "//canvas[@class='marks']";

	public static void takeChartScreenshot(Page page, String actualImagePath, String chart) {
		Locator chartLocator;
		switch (chart) {
		case "Mermaid Chart":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_MERMAID_CHART_XPATH);
			break;
		case "Color Pallette Tool":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.CHART_XPATH);
			break;
		case "Legend Chart Tool":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.CHART_XPATH);
			break;

		case "Edit X-Axix Tool":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.CHART_XPATH);
			break;

		default:
			chartLocator = page.locator(DragAndDropBlocksPageUtils.CHART_XPATH);
		}
		Path path = Paths.get(actualImagePath);
		// kept: the chart is drawn on a canvas with an entry animation; nothing in the DOM signals that it has finished
		page.waitForTimeout(4000);
		chartLocator.screenshot(new Locator.ScreenshotOptions().setPath(path));
	}

	// Duplicate and delete Area Chart
	public static void clickOnAreaChartTOViewOptions(Page page) {
		page.locator(CLICK_ON_AREA_CHART_VIEW_OPTIONS).click();
	}

	public static int getInitialcount(Page page, String blockName) {
		Locator droppedBlockLocator;
		switch (blockName) {
		case "Scatter Plot":
		case "Line Chart":
		case "Bar Chart":
		case "Bar Chart - Stacked":
		case "Pie Chart":
		case "Gantt Chart":
		case "Dendrogram Chart":
		case "World Map Chart":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.CHART_XPATH);
			break;
		case "Data Grid":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH);
			break;
		case "Area Chart":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_AREA_CHART_XPATH);
			break;
		case "Mermaid Chart":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_MERMAID_CHART_XPATH);
			break;
		default:
			logger.error("Invalid block name: " + blockName);
			throw new IllegalArgumentException("Invalid block name: " + blockName);
		}
		return droppedBlockLocator.count();
	}

	public static boolean canSeeDuplicateIcon(Page page) {
		return page.locator(DUPLICATE_ICON_XPATH).isVisible();
	}

	public static void clickOnDuplicateIcon(Page page) {
		// the selected block's toolbar shows Duplicate directly (no "More actions" menu any more)
		Locator duplicateButton = page.locator(DUPLICATE_ICON_XPATH);
		Waits.waitForElementClickable(duplicateButton);
		duplicateButton.click();
	}

	public static boolean duplicatedChartIsVisiable(Page page, int previousCount, String blockName) {
		Locator droppedBlockLocator;
		switch (blockName) {
		case "Scatter Plot":
		case "Line Chart":
		case "Bar Chart":
		case "Bar Chart - Stacked":
		case "Pie Chart":
		case "Gantt Chart":
		case "Dendrogram Chart":
		case "World Map Chart":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.CHART_XPATH);
			break;
		case "Data Grid":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH);
			break;
		case "Area Chart":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_AREA_CHART_XPATH);
			break;
		case "Mermaid Chart":
			droppedBlockLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_MERMAID_CHART_XPATH);
			break;
		default:
			logger.error("Invalid block name: " + blockName);
			throw new IllegalArgumentException("Invalid block name: " + blockName);
		}
		// Wait until chart count increases
		page.waitForCondition(() -> droppedBlockLocator.count() == previousCount + 1);
		// Scroll the newly added chart into view (last one)
		if (droppedBlockLocator.count() > 0) {
			droppedBlockLocator.last().scrollIntoViewIfNeeded();
		}
		// Re-check the updated count
		int updatedChartCount = droppedBlockLocator.count();
		return updatedChartCount == previousCount + 1;
	}

	public static boolean canSeeDeleteIcon(Page page) {
		Locator deleteIcon = page.locator(DELETE_ICON_XPATH);
		// no separate anchor: the icon is in the selection overlay, which is either shown with it (and
		// Duplicate) or not at all. Give the overlay time to appear, and report "not visible" if it does not
		try {
			deleteIcon.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
					.setTimeout(Waits.SHORT_TIMEOUT));
		} catch (TimeoutError e) {
			return false;
		}
		return deleteIcon.isVisible();
	}

	public static void clickOnDeleteIcon(Page page) {
		page.locator(DELETE_ICON_XPATH).click();
	}

	public static boolean chartIsRemoved(Page page, int previousCount, String chartName) {
		Locator chartLocator;
		switch (chartName) {
		case "Scatter Plot":
		case "Line Chart":
		case "Bar Chart":
		case "Bar Chart - Stacked":
		case "Pie Chart":
		case "Gantt Chart":
		case "Dendrogram Chart":
		case "World Map Chart":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.CHART_XPATH);
			break;
		case "Data Grid":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_DATA_GRID_BLOCK_XPATH);
			break;
		case "Area Chart":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_AREA_CHART_XPATH);
			break;
		case "Mermaid Chart":
			chartLocator = page.locator(DragAndDropBlocksPageUtils.DROPPED_MERMAID_CHART_XPATH);
			break;
		default:
			logger.error("Invalid block name: " + chartName);
			throw new IllegalArgumentException("Invalid block name: " + chartName);
		}
		// Wait until chart count decrease
		page.waitForCondition(() -> chartLocator.count() == previousCount - 1);
		int updatedChartCount = chartLocator.count(); // Count charts again
		return updatedChartCount == previousCount - 1;
	}

	public static void hoverOnDuplicateIcon(Page page) {
		page.locator(DUPLICATE_ICON_XPATH).hover();
	}

	public static boolean checkTooltipMessageOfDuplicate(Page page, String expectedresult) {
		String actualResult = page.locator(DUPLICATE_TOOLTIP_MESSAGE_XPATH).textContent();
		return actualResult != null && actualResult.contains(expectedresult);
	}

	public static void hoverOnDeleteIcon(Page page) {
		page.locator(DELETE_ICON_XPATH).hover();
	}

	public static void clickOnDuplicateIconMultipleTimes(int count, Page page) {
		for (int i = 0; i < count; i++) {
			Locator duplicateIcon = page.locator(DUPLICATE_ICON_XPATH); // Step 1: Click on Duplicate icon
			duplicateIcon.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
			int chartsBefore = page.locator(CHART_COUNT_ON_PAGE_XPATH).count();
			duplicateIcon.click();
			// Step 2: wait for the new chart
			PlaywrightAssertions.assertThat(page.locator(CHART_COUNT_ON_PAGE_XPATH)).hasCount(chartsBefore + 1);
			if (i < count - 1) {
				Locator firstChart = page.locator(CHART_COUNT_ON_PAGE_XPATH).first();

				firstChart.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
				// selecting is synchronous; the next iteration waits for the duplicate icon
				firstChart.click();
			}
		}
	}

	public static int waitForChartCount(Page page, int expectedCount) {
		Locator charts = page.locator(CHART_COUNT_ON_PAGE_XPATH);
		try {
			PlaywrightAssertions.assertThat(charts).hasCount(expectedCount,
					new LocatorAssertions.HasCountOptions().setTimeout(Waits.SHORT_TIMEOUT));
			return expectedCount;
		} catch (AssertionError e) {
			int finalCount = charts.count();
			throw new RuntimeException("Expected " + expectedCount + " charts, but found " + finalCount);
		}
	}

	public static void clickOnSyncChangesButton(Page page) {
		Locator syncButton = page.locator(SYNC_FRAME_COLUMNS_BUTTON_XPATH);
		Waits.waitForElementClickable(syncButton);
		syncButton.click();
	}

	public static List<String> checkDataGridColumnNamesOnUI(Page page) {
		Locator columnNames = page.locator(COLUMN_HEADERS_XPATH);
		columnNames.last().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
		return columnNames.allTextContents();
	}

	public static void removeColumnFromDataGrid(Page page, String columnName) {
		Locator deleteButton = page.locator(DELETE_COLUMN_BUTTON_XPATH.replace("{columnName}", columnName));
		Waits.waitForElementClickable(deleteButton);
		deleteButton.click();
	}

	/** Clicks the grid's next ("right") or previous ("left") page button and waits for the page to change */
	private static void clickDataGridPageButton(Page page, String direction) {
		Locator pageButton = page.locator(DATA_GRID_PAGE_BUTTON_XPATH.replace("{direction}", direction));
		Locator pageInfo = page.locator(DATA_GRID_INFO_XPATH);
		Waits.waitForElementClickable(pageButton);
		String before = pageInfo.textContent();
		pageButton.click();
		try {
			page.waitForCondition(() -> !pageInfo.textContent().equals(before),
					new Page.WaitForConditionOptions().setTimeout(3000));
		} catch (TimeoutError e) {
			// the editor canvas uses a click on a block that is not the selected one to select it
			logger.info("Pager click only selected the grid, clicking again");
			pageButton.click();
			page.waitForCondition(() -> !pageInfo.textContent().equals(before));
		}
	}

	public static void validatePaginationForRowsPerPageOptions(Page page, List<String> rowsPerPageOptions) {
		for (String rowsPerPage : rowsPerPageOptions) {
			page.locator(PAGINATION_DROP_DOWN_XPATH).click();
			page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(rowsPerPage).setExact(true)).click();
			int actualRowsCount = page.locator(DATA_GRID_ROWS_COUNT_XPATH).count();
			if (actualRowsCount > Integer.parseInt(rowsPerPage)) {
				throw new AssertionError(
						"Displayed record rows " + actualRowsCount + " exceed selected rows per page " + rowsPerPage);
			}
			String displayedRowsText = page.locator(DATA_GRID_INFO_XPATH).textContent().trim();
			String[] parts = displayedRowsText.split(" of ");
			String secondValue = parts[1].trim();
			int totalRows = Integer.parseInt(secondValue);
			// Calculate expected total pages
			int expectedPages = (int) Math.ceil((double) totalRows / Integer.parseInt(rowsPerPage));

			// Check forward navigation
			for (int i = 1; i < expectedPages; i++) {
				clickDataGridPageButton(page, "right");
			}
			// Check backward navigation
			for (int i = 1; i < expectedPages; i++) {
				clickDataGridPageButton(page, "left");
			}
		}
	}
}
