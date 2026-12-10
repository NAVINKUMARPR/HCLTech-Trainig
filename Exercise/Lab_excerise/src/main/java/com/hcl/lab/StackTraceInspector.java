package com.hcl.lab;

import java.util.Optional;

/**
 * Finds the first application-level stack frame in a supplied stack trace.
 */
public class StackTraceInspector {

    public static Optional<String> findFirstAppLine(String stackTrace, String appPackagePrefix) {
        if (stackTrace == null || appPackagePrefix == null) {
            return Optional.empty();
        }
        return stackTrace.lines()
                .map(String::trim)
                .filter(line -> line.startsWith("at " + appPackagePrefix))
                .findFirst();
    }
}
