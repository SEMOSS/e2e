package aicore.suite;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/*
 * Documentation screenshot tests (they skip themselves on dev builds, see README).
 * Part of `mvn test`, which runs each *GroupSuite in its own JVM (see the surefire configuration in pom.xml).
 */
@Suite
// every class with tests, not only the default *Test/*Tests names (e.g. CreateDragAndDropBarChart)
@IncludeClassNamePatterns(".*")
@SelectPackages({ "aicore.unit.documentation" })
public class DocumentationGroupSuite {
}
