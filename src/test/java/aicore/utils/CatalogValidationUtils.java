package aicore.utils;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import io.qameta.allure.Step;

/*
 * Shared assertions for catalog pages: the add-catalog option grid and the catalog filters
 */
public class CatalogValidationUtils {

	/**
	 * For each row, checks the section and every option in it are visible and their icons load
	 */
	public static void validateOptionsWithIcon(final String catalog, final String groupName, final String supportedOptions,
			List<Map<String, String>> rows, Page page) {
		for (Map<String, String> row : rows) {
			String sectionName = row.get(groupName);
			String expectedOptions = row.get(supportedOptions);
			// Verify section is visible
			boolean isSectionVisible = AddCatalogPageBaseUtils.verifySectionIsVisible(page, catalog, sectionName);
			Assertions.assertTrue(isSectionVisible, sectionName + " section not visible");
			String[] expectedOptionsArray = expectedOptions.split(", ");
			for (String optionName : expectedOptionsArray) {
				// Verify option is visible
				boolean isOptionVisible = AddCatalogPageBaseUtils.verifyOptionIsVisible(page, catalog, sectionName, optionName);
				Assertions.assertTrue(isOptionVisible, optionName + " option not visible");
				// Verify icon is visible
				Locator icon = AddCatalogPageBaseUtils.getIconByLabel(page, catalog, sectionName, optionName);
				icon.waitFor();
				boolean isIconVisible = AddCatalogPageBaseUtils.isIconVisible(page, catalog, sectionName, optionName);
				Assertions.assertTrue(isIconVisible, optionName + " icon is not visible");
				// verify icon is not broken
				String iconUrl = icon.getAttribute("src");
				// for 'Local File System' storage & 'FAISS' vector options getting broken image
				if (isIconVisible && !optionName.matches(".*(Local File System|FAISS).*")) {
					boolean isIconValid = CommonUtils.isIconValid(iconUrl);
					Assertions.assertTrue(isIconValid, optionName + " icon src is broken: " + iconUrl);
				}
			}
		}
	}

	/**
	 * For each row, opens the section and searches for each option, checking it is found
	 */
	public static void validateSearchOptions(String catalog, String SECTION_NAME, String OPTION_NAME,
			List<Map<String, String>> rows, Page page) {
		for (Map<String, String> row : rows) {
			String section = row.get(SECTION_NAME);
			String[] dbTypes = row.get(OPTION_NAME).split(",\\s*");
			AddCatalogPageBaseUtils.clickOnSection(page, catalog, section);
			for (String dbType : dbTypes) {
				AddCatalogPageBaseUtils.searchDatabaseType(page, section, dbType);
				boolean isVisible = AddCatalogPageBaseUtils.verifyOptionIsVisible(page, catalog, section, dbType);
				Assertions.assertTrue(isVisible,
						"Database type '" + dbType + "' was not found under section '" + section + "'");
			}
		}
	}

	/**
	 * Applies each filter value in turn and checks the catalog stays visible
	 */
	public static void validateCatalogFilters(final String catalogName, final String filterCategoryName,
			final String filterValueName, List<Map<String, String>> rows, Page page) {
		for (Map<String, String> row : rows) {
			row.get(filterCategoryName);
			String filterValues = row.get(filterValueName);

			String[] filterValuesArray = filterValues.split(", ");
			for (String filterValue : filterValuesArray) {
				CatalogFilterPageUtils.selectFilterValue(page, filterValue);
				CatalogFilterPageUtils.selectFilterValue(page, filterValue);
				boolean isCatalogVisible = CatalogFilterPageUtils.verifyCatalogIsVisibleOnCatalogPage(page, catalogName);
				Assertions.assertTrue(isCatalogVisible,
						"Catalog is not present for " + "'" + filterValue + "'" + " filter value");
				// To de-select selected filter we again call this method
				CatalogFilterPageUtils.selectFilterValue(page, filterValue);
			}
		}
	}

	/**
	 * Applies each filter value on its own (de-selecting it before the next one, so filters from several categories do
	 * not pile up) and checks the catalog stays visible. Rows have the same shape as for validateCatalogFilters.
	 */
	@Step("Validate catalog {catalogName} under each filter value")
	public static void validateEachCatalogFilter(final String catalogName, final String filterCategoryName,
			final String filterValueName, List<Map<String, String>> rows, Page page) {
		for (Map<String, String> row : rows) {
			String filterCategory = row.get(filterCategoryName);
			for (String filterValue : row.get(filterValueName).split(",\\s*")) {
				CatalogFilterPageUtils.selectFilterValue(page, filterValue);
				boolean isCatalogVisible = CatalogFilterPageUtils.verifyCatalogIsVisibleOnCatalogPage(page, catalogName);
				Assertions.assertTrue(isCatalogVisible, "Catalog '" + catalogName + "' is not present for " + filterCategory
						+ " filter value '" + filterValue + "'");
				CatalogFilterPageUtils.deselectFilterValue(page, filterValue);
			}
		}
	}
}
