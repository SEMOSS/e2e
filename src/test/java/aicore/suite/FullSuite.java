package aicore.suite;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/*
 * Every e2e test in one JVM, for running from the IDE. `mvn test` runs the *GroupSuite classes instead, each in its
 * own JVM so memory is released between groups (see the surefire configuration in pom.xml).
 */
@Suite
// every class with tests, not only the default *Test/*Tests names (e.g. CreateDragAndDropBarChart)
@IncludeClassNamePatterns(".*")
@SelectPackages("aicore.unit")
public class FullSuite {
}
