package org.nut.dynamatrix

import java.nio.file.DirectoryIteratorException
import java.nio.file.FileSystemException
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull

class UtilsRetryableExceptionTest {

    @Test
    void testStaleNfsDirectoryIteratorExceptionIsRetryable() {
        Throwable exception = new DirectoryIteratorException(new FileSystemException(
            "/home/abuild/jenkins-donutci-openbsd-65-amd64/workspace/nut_nut_PR-3798@tmp/durable-e779f91c",
            null,
            "Stale NFS file handle"
        ))

        assertEquals("AGENT_DISCONNECTED", Utils.retryableExceptionVerdict(exception))
    }

    @Test
    void testDirectoryIteratorExceptionIsRetryable() {
        Throwable exception = new DirectoryIteratorException(new java.io.IOException("Directory read failed"))

        assertEquals("AGENT_DISCONNECTED", Utils.retryableExceptionVerdict(exception))
    }

    @Test
    void testUnknownExceptionHasNoRetryVerdict() {
        assertNull(Utils.retryableExceptionVerdict(new IllegalStateException("unexpected application error")))
    }
}