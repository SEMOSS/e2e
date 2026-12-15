package aicore.suite;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

import aicore.unit.SourceHygieneTests;

/*
 * Home, settings, notifications, playground, and the checks on the test sources themselves.
 * Part of `mvn test`, which runs each *GroupSuite in its own JVM (see the surefire configuration in pom.xml).
 */
@Suite
// every class with tests, not only the default *Test/*Tests names (e.g. CreateDragAndDropBarChart)
@IncludeClassNamePatterns(".*")
@SelectPackages({ "aicore.unit.home", "aicore.unit.settings", "aicore.unit.notifications", "aicore.unit.playground" })
@SelectClasses(SourceHygieneTests.class)
public class PlatformGroupSuite {
}
