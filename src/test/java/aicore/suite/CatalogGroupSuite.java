package aicore.suite;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/*
 * Catalog pages: databases, models, vectors, storages, functions, guardrails.
 * Part of `mvn test`, which runs each *GroupSuite in its own JVM (see the surefire configuration in pom.xml).
 */
@Suite
// every class with tests, not only the default *Test/*Tests names (e.g. CreateDragAndDropBarChart)
@IncludeClassNamePatterns(".*")
@SelectPackages({ "aicore.unit.database", "aicore.unit.model", "aicore.unit.vector", "aicore.unit.storage", "aicore.unit.function", "aicore.unit.guardrail" })
public class CatalogGroupSuite {
}
