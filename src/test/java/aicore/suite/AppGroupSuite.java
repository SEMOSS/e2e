package aicore.suite;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/*
 * Apps, automations and the drag-and-drop app builder.
 * Part of `mvn test`, which runs each *GroupSuite in its own JVM (see the surefire configuration in pom.xml).
 */
@Suite
// every class with tests, not only the default *Test/*Tests names (e.g. CreateDragAndDropBarChart)
@IncludeClassNamePatterns(".*")
@SelectPackages({ "aicore.unit.app", "aicore.unit.automation", "aicore.unit.DragAndDrop", "aicore.unit.template" })
public class AppGroupSuite {
}
