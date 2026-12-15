package aicore.utils.page.app;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;

import aicore.utils.AICorePageUtils;
import aicore.utils.CommonUtils;
import aicore.utils.waitLayer.Waits;


public class LayersPageUtils {
	private static final Logger logger = LogManager.getLogger(DragAndDropBlocksPageUtils.class);

	private static final String ADD_NEW_PAGE_ICON_XPATH = "//button[contains(@class,'layers-menu__add-layer-button')]";
	private static final String LEFT_PANE_PAGE_XPATH = "//button//span[normalize-space()='{pageName}']";
	private static final String SELECTED_PAGE_XPATH = "//div[@id='{pageName}']";
	private static final String LAYER_DROPDOWN_BLOCK_XPATH = "//li[@role='treeitem']//div//div//span//*";
	private static final String LAYER_BLOCK_INSIDE_XPATH = " //li[@role='treeitem']//*[normalize-space(.)='{layerName}']";
	private static final String LAYER_BLOCK_OUTSIDE_XPATH = " //div[@data-id='{layerName}']/..";
	private static final String LAYER_BLOCK_XPATH = "//div[contains(@data-id,'{layerName}')]//div[@role='button']";
	private static final String LAYER_BLOCK_ABOVE_XPATH = "//div[contains(@data-id,'{baseLayer}')]/preceding-sibling::div[contains(@data-id,'{reorderedLayer}')]";
	private static final String LAYER_BLOCK_BELOW_XPATH = "//div[contains(@data-id,'{baseLayer}')]/following-sibling::div[contains(@data-id,'{reorderedLayer}')]";
	private static final String LAYER_MORE_VERT_ICON_XPATH = "//div[contains(@data-id,'{layerName}')]//button[@aria-label='Layer actions']";
	private static final String DUPLICATE_LAYER_XPATH = "//*[@role='menuitem' and normalize-space()='Duplicate']";
	private static final String DELETE_LAYER_MENU_ITEM_XPATH =
	        "//*[@role='menuitem' and contains(.,'Delete')]";
	private static final String COLLAPSED_LAYER_XPATH = "//button[@aria-label='Expand']";
	
	
	
	/** Opens a left-rail panel of the app editor by its name ("Blocks", "Layers", "Variables", "Notebooks", "Files"). */
	public static void clickOnTabInLeftPanel(Page page, String tabName) {
		AppWorkbenchUtils.openPanel(page, AppWorkbenchUtils.panelIdForName(tabName));
	}

	public static void clickOnAddNewPageIcon(Page page) {
		page.locator(ADD_NEW_PAGE_ICON_XPATH).click();
	}

	public static boolean isPagePresent(Page page, String pageName) {
		PlaywrightAssertions.assertThat(page.locator(LEFT_PANE_PAGE_XPATH.replace("{pageName}", pageName)).first())
				.isVisible();
		return true;
	}

	public static boolean isUserOnPage(Page page, String pageName) {
		PlaywrightAssertions.assertThat(page.locator(SELECTED_PAGE_XPATH.replace("{pageName}", pageName))).isVisible();
		return true;
	}

	public static void clickOnPageInLeftPane(Page page, String pageName) {
		page.locator(LEFT_PANE_PAGE_XPATH.replace("{pageName}", pageName)).first().click();
	}

	public static void mouseHoverOnLayer(Page page, String layerTargetName) {
		Locator layerDropDownLocator = page.locator(LAYER_DROPDOWN_BLOCK_XPATH).first();
		Locator blockLocator = page.locator(LAYER_BLOCK_INSIDE_XPATH.replace("{layerName}", layerTargetName));
		layerDropDownLocator.click();
		if (blockLocator == null) {
			logger.error("Invalid layer name: " + layerTargetName);
			throw new IllegalArgumentException("Invalid layer name: " + layerTargetName);
		}
		blockLocator.scrollIntoViewIfNeeded();
		blockLocator.isVisible();
		blockLocator.hover();
		page.mouse().down();

	}

	public static void layerDropPosition(Page page, String layerName, String position) {
		if (position.equalsIgnoreCase("inside")) {
			Locator targetBox = page.locator(LAYER_BLOCK_INSIDE_XPATH.replace("{layerName}", layerName));
			CommonUtils.moveMouseToCenterWithMargin(page, targetBox, 10, 10);
		} else if (position.equalsIgnoreCase("outside")) {
			Locator targetBox = page.locator(LAYER_BLOCK_OUTSIDE_XPATH.replace("{layerName}", layerName));
			CommonUtils.moveMouseToCenterWithMargin(page, targetBox, 20, 10);
		}
		page.mouse().up();
	}
	public static void reorderLayerPosition(Page page, String sourceLayerName, String position,
	        String targetLayerName) {

	    Locator sourceLayer = page
	            .locator(LAYER_BLOCK_XPATH.replace("{layerName}", sourceLayerName.toLowerCase()))
	            .last();

	    Locator targetLayer = page
	            .locator(LAYER_BLOCK_XPATH.replace("{layerName}", targetLayerName.toLowerCase()))
	            .first();

	    
	    Locator expandArrow = page.locator(
	    	    "//div[@data-id='container--1']//button[@aria-label='Expand']"
	    	).first();

	 if (sourceLayerName.equalsIgnoreCase("Text") && expandArrow.isVisible()) {
	     expandArrow.click(new Locator.ClickOptions().setForce(true));
	     // the tree's chevron is relabelled "Collapse" once the container is expanded
	     AICorePageUtils.waitFor(page.locator(
	    	    "//div[@data-id='container--1']//button[@aria-label='Collapse']").first());
	 }
	 
		 AICorePageUtils.waitFor(sourceLayer);
		 AICorePageUtils.waitFor(targetLayer);

	    if (sourceLayer.count() == 0) {
	        throw new IllegalArgumentException("Source layer not found: " + sourceLayerName);
	    }

	    if (targetLayer.count() == 0) {
	        throw new IllegalArgumentException("Target layer not found: " + targetLayerName);
	    }


	    sourceLayer.scrollIntoViewIfNeeded();
	    targetLayer.scrollIntoViewIfNeeded();

	    BoundingBox source = sourceLayer.boundingBox();
	    BoundingBox target = targetLayer.boundingBox();

	    page.mouse().move(
	            source.x + source.width / 2,
	            source.y + source.height / 2);

	    page.mouse().down();

	    // no pause needed: the layers tree's MouseSensor activates on a 5px move, not after a delay

	    double dropY;
	    switch (position.toLowerCase()) {

	    case "above":
	        dropY = target.y - 5;
	        break;

	    case "below":
	        dropY = target.y + target.height + 5;
	        break;

	    case "inside":
	        dropY = target.y + (target.height / 2);
	        break;
	    case "outside":
	        dropY = target.y - 5;
	        break;
	    default:
	        throw new IllegalArgumentException("Invalid position: " + position);
	}
	    page.mouse().move(
	            target.x + (target.width / 2),
	            dropY,
	            new Mouse.MoveOptions().setSteps(40));

	    // kept: dnd-kit works out the drop position from the last pointer move asynchronously, with nothing
	    // in the DOM to wait on; let it settle before releasing
	    page.waitForTimeout(300);

	    page.mouse().up();

	    // kept: lets the tree settle after the drop (layer rows animate back into place) before callers
	    // take screenshots; the new position itself is waited for in verifyLayerPosition
	    page.waitForTimeout(500);
	}

	public static boolean verifyLayerPosition(Page page, String reorderedLayerName, String position,
			String baseLayerName) {
		String reorderedLayer = reorderedLayerName.toLowerCase();
		String baseLayer = baseLayerName.toLowerCase();
		Locator blockLocator = switch (position.toLowerCase()) {
		case "above" -> page.locator(
				LAYER_BLOCK_ABOVE_XPATH.replace("{baseLayer}", baseLayer).replace("{reorderedLayer}", reorderedLayer));
		case "below" -> page.locator(
				LAYER_BLOCK_BELOW_XPATH.replace("{baseLayer}", baseLayer).replace("{reorderedLayer}", reorderedLayer));
		case "inside" -> {
		    Locator container = page.locator("[data-block='" + baseLayer + "--1']");
		    yield container.locator("[data-block='" + reorderedLayer + "--1']");
		}
		case "outside" -> page
        .locator(LAYER_BLOCK_XPATH.replace("{layerName}", reorderedLayer))
        .first();
		default -> throw new IllegalArgumentException("Invalid position: " + position);
		};
		AICorePageUtils.waitFor(blockLocator);
		return blockLocator.isVisible();
	}

	public static void deleteLayer(Page page, String layerName) {

	    Locator moreButton = page.locator(
	            LAYER_MORE_VERT_ICON_XPATH.replace("{layerName}", layerName.toLowerCase())
	    ).first();

	    AICorePageUtils.waitFor(moreButton);

	    moreButton.click();

	    Locator deleteButton = page.locator(DELETE_LAYER_MENU_ITEM_XPATH);

	    AICorePageUtils.waitFor(deleteButton);

	    deleteButton.click();
	}

	public static void duplicateLayer(Page page, String layerName) {
		Locator moreVertIcon = page.locator(LAYER_MORE_VERT_ICON_XPATH.replace("{layerName}", layerName.toLowerCase()))
				.first();
		AICorePageUtils.waitFor(moreVertIcon);
		for (int i = 1; i <= 5; i++) {
			moreVertIcon.click();
			Locator duplicate = page.locator(DUPLICATE_LAYER_XPATH);
			AICorePageUtils.waitFor(duplicate);
			if (duplicate.isVisible()) {
				duplicate.click();
				break;
			}
		}
	}

	/** Despite its name, returns whether the layer is still shown (callers assert false after deleting it). */
	public static boolean isLayerDeleted(Page page, String layerName) {
		Locator layerActions = page.locator(LAYER_MORE_VERT_ICON_XPATH.replace("{layerName}", layerName.toLowerCase()))
				.first();
		// the layer row goes away once the delete is applied: wait (bounded) for that, then report what is shown
		try {
			layerActions.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
					.setTimeout(Waits.SHORT_TIMEOUT));
		} catch (TimeoutError e) {
			// still shown: reported below
		}
		return layerActions.isVisible();
	}

	public static boolean isLayerDuplicated(Page page, String layerName) {
		// duplicated: at least two layers match, i.e. a second one is attached
		PlaywrightAssertions.assertThat(page.locator(LAYER_BLOCK_XPATH.replace("{layerName}", layerName.toLowerCase())).nth(1))
				.isAttached();
		return true;
	}

	public static Locator layerItems(Page page) {
		expandCollapsedLayers(page);
		return page.locator("//div[@data-id]");
	}

	private static void expandCollapsedLayers(Page page) {
		Locator collapsed = page.locator(COLLAPSED_LAYER_XPATH);
		for (int i = 0; i < 5 && collapsed.count() > 0; i++) {
			collapsed.first().click();
		}
	}
}
