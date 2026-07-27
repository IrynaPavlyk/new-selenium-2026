package org.example2.mod10.core;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

@Slf4j
public class RunnerExtensions implements AfterTestExecutionCallback {
    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        boolean failed = context.getExecutionException().isPresent();
        String testName = context.getDisplayName();
        if (failed) {
            context.getExecutionException().ifPresent(ex ->
                    log.warn("Test '{}' failed with exception: {}", testName, ex.getMessage()));
        } else {
            log.info("Test {} passed", testName);
        }
        context.getTestInstance().ifPresent(instance -> {
            if (instance instanceof TestRunner runner) {
                runner.isTestSuccessful = !failed;
            }
        });
    }

}
