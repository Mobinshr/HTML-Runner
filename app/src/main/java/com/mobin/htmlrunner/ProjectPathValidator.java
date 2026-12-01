package com.mobin.htmlrunner;

/**
 * Validates one decoded path segment before it is resolved inside a user-selected project tree.
 */
final class ProjectPathValidator {
    private ProjectPathValidator() {
    }

    static boolean isSafeSegment(String segment) {
        return segment != null
                && !segment.isEmpty()
                && !segment.equals(".")
                && !segment.equals("..")
                && segment.indexOf('/') < 0
                && segment.indexOf('\\') < 0
                && segment.indexOf('\u0000') < 0;
    }
}
