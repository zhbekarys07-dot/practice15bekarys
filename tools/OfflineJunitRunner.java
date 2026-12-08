import org.junit.jupiter.engine.JupiterTestEngine;
import org.junit.platform.engine.*;
import org.junit.platform.engine.discovery.DiscoverySelectors;

import java.util.*;

/** Runs the actual JUnit Jupiter engine when Maven's Surefire dependencies are unavailable. */
public final class OfflineJunitRunner {
    private static int passed;
    private static int failed;
    private static int skipped;

    public static void main(String[] args) {
        ConfigurationParameters configuration = new ConfigurationParameters() {
            public Optional<String> get(String key) { return Optional.empty(); }
            public Optional<Boolean> getBoolean(String key) { return Optional.empty(); }
            public int size() { return 0; }
            public Set<String> keySet() { return Set.of(); }
        };
        List<DiscoverySelector> selectors = List.of(
                DiscoverySelectors.selectClass("kz.practice15.catalog.ProductTest"),
                DiscoverySelectors.selectClass("kz.practice15.catalog.ProductServiceTest"),
                DiscoverySelectors.selectClass("kz.practice15.catalog.CsvStorageTest"),
                DiscoverySelectors.selectClass("kz.practice15.catalog.MainTest"));
        EngineDiscoveryRequest request = new EngineDiscoveryRequest() {
            public <T extends DiscoverySelector> List<T> getSelectorsByType(Class<T> type) {
                return selectors.stream().filter(type::isInstance).map(type::cast).toList();
            }
            public <T extends DiscoveryFilter<?>> List<T> getFiltersByType(Class<T> type) {
                return List.of();
            }
            public ConfigurationParameters getConfigurationParameters() { return configuration; }
        };
        EngineExecutionListener listener = new EngineExecutionListener() {
            public void executionSkipped(TestDescriptor descriptor, String reason) {
                if (descriptor.isTest()) {
                    skipped++;
                    System.out.println("SKIP " + descriptor.getDisplayName() + ": " + reason);
                }
            }
            public void executionFinished(TestDescriptor descriptor, TestExecutionResult result) {
                if (descriptor.isTest()) {
                    if (result.getStatus() == TestExecutionResult.Status.SUCCESSFUL) {
                        passed++;
                        System.out.println("PASS " + descriptor.getUniqueId());
                    } else {
                        failed++;
                        System.out.println("FAIL " + descriptor.getUniqueId());
                        result.getThrowable().ifPresent(error -> error.printStackTrace(System.out));
                    }
                } else if (result.getStatus() != TestExecutionResult.Status.SUCCESSFUL) {
                    failed++;
                    System.out.println("CONTAINER FAILURE " + descriptor.getUniqueId());
                    result.getThrowable().ifPresent(error -> error.printStackTrace(System.out));
                }
            }
        };
        JupiterTestEngine engine = new JupiterTestEngine();
        TestDescriptor root = engine.discover(request, UniqueId.forEngine(engine.getId()));
        System.out.println("JUnit Jupiter engine 5.10.2; direct engine execution (not Maven Surefire)");
        engine.execute(new ExecutionRequest(root, listener, configuration));
        System.out.printf("Tests run: %d, Passed: %d, Failures: %d, Skipped: %d%n",
                passed + failed + skipped, passed, failed, skipped);
        if (failed != 0 || passed == 0 || skipped != 0) {
            System.exit(1);
        }
    }
}
