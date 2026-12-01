package com.mobin.htmlrunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ProjectPathValidatorTest {
    @Test
    public void acceptsNormalFileAndFolderNames() {
        assertTrue(ProjectPathValidator.isSafeSegment("index.html"));
        assertTrue(ProjectPathValidator.isSafeSegment("assets"));
        assertTrue(ProjectPathValidator.isSafeSegment("app.min.js"));
        assertTrue(ProjectPathValidator.isSafeSegment("تصویر.png"));
    }

    @Test
    public void rejectsEmptyAndDotSegments() {
        assertFalse(ProjectPathValidator.isSafeSegment(null));
        assertFalse(ProjectPathValidator.isSafeSegment(""));
        assertFalse(ProjectPathValidator.isSafeSegment("."));
        assertFalse(ProjectPathValidator.isSafeSegment(".."));
    }

    @Test
    public void rejectsPathSeparatorsAndNullBytes() {
        assertFalse(ProjectPathValidator.isSafeSegment("../secret.txt"));
        assertFalse(ProjectPathValidator.isSafeSegment("folder/file.html"));
        assertFalse(ProjectPathValidator.isSafeSegment("folder\\\\file.html"));
        assertFalse(ProjectPathValidator.isSafeSegment("image\u0000.png"));
    }
}
