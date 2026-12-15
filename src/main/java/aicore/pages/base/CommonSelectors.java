package aicore.pages.base;

/*
 * Selectors for UI pieces shared across pages (toasts, dialogs, cards, delete flows).
 * Reference these instead of re-declaring the strings, so a UI change is fixed in one place.
 */
public final class CommonSelectors {

	// toasts (sonner)
	public static final String SUCCESS_TOAST_XPATH = "//li[@data-type='success']";
	/** Toast text; replace {toastMessage} */
	public static final String TOAST_MESSAGE_XPATH = "//div[text()='{toastMessage}']";

	// dialogs and cards
	public static final String DIALOG_CONTENT_XPATH = "//div[@data-slot='dialog-content']";
	public static final String CARD_XPATH = "//div[@data-slot='card']";

	// catalog index pages (Model, Database, Vector, Function, Storage, Guardrail)
	/** Search box on catalog and add-catalog pages (placeholder "Search" also matches the filter search) */
	public static final String CATALOG_SEARCH_BAR_TEST_ID = "search-bar";
	/** Search box on an add-catalog page: "search-box" (database, storage, vector, guardrail), "search-bar" (function), "model-search-bar" */
	public static final String ADD_CATALOG_SEARCH_BAR_CSS = "[data-testid='search-box'], [data-testid='search-bar'], [data-testid='model-search-bar']";
	/** "Add <catalog>" button; replace {catalog}, or use addCatalogButtonTestId */
	public static final String ADD_CATALOG_BUTTON_TEST_ID = "engineIndex-add-{catalog}-btn";

	/** Description on a catalog item's Overview tab (models show theirs above the model card instead) */
	public static final String OVERVIEW_DESCRIPTION_XPATH = "//div[@data-slot='field'][./*[@data-slot='field-label'][normalize-space()='Description']]/div";

	// engine page header "Actions" menu (Clone, Export, Restart): engineHeader-{catalog}-actions-*
	public static final String ENGINE_ACTIONS_BUTTON_CSS = "[data-testid^='engineHeader-'][data-testid$='-actions-btn']";
	/** replace {action}: clone, export, restart */
	public static final String ENGINE_ACTIONS_ITEM_CSS = "[data-testid^='engineHeader-'][data-testid$='-actions-{action}-item']";

	// delete flow on catalog/app settings pages: engines delete from Settings -> Dangerous
	// (deleteResourceCard-*), apps from the Access Control tiles (settingsTiles-*)
	public static final String DELETE_BUTTON_XPATH = "//button[contains(@data-testid,'-delete-btn')]";
	public static final String CONFIRM_DELETE_BUTTON_XPATH = "//button[contains(@data-testid,'confirmDelete-btn') or @data-testid='deleteResourceCard-confirm-btn']";

	// catalog item Settings -> Export section
	/** Engine header's "Workbench" button (vector documents, database queries, ...) */
	public static final String ENGINE_WORKBENCH_BUTTON_TEST_ID = "engine-tabs-layout--open-btn";
	public static final String ENGINE_EXPORT_BUTTON_TEST_ID = "engineExport-export-btn";

	/**
	 * Same as the UI's formatToDataTestId: drops "()" and replaces spaces with "-", e.g. "Team
	 * Permissions" -> "Team-Permissions". Use when a test id is built from display text.
	 */
	public static String formatToDataTestId(String text) {
		return text.replace("()", "").replace(" ", "-");
	}

	/** @param catalogName catalog type as shown in the UI, e.g. "Database" */
	public static String addCatalogButtonTestId(String catalogName) {
		return ADD_CATALOG_BUTTON_TEST_ID.replace("{catalog}", catalogName);
	}

	private CommonSelectors() {
	}
}
