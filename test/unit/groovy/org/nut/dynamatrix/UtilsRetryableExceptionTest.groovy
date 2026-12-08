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
    void testInterruptedExceptionWithoutRemotingSetupStackIsNotRetryable() {
        assertNull(Utils.retryableExceptionVerdict(new InterruptedException()))
    }

    @Test
    void testFileMonitoringSetupInterruptionIsRetryable() {
        InterruptedException exception = new InterruptedException()
        exception.setStackTrace([
            new StackTraceElement('hudson.remoting.Request', 'call', 'Request.java', 179),
            new StackTraceElement('hudson.remoting.Channel', 'call', 'Channel.java', 1107),
            new StackTraceElement('hudson.FilePath', 'act', 'FilePath.java', 1245),
            new StackTraceElement('hudson.FilePath', 'mkdirs', 'FilePath.java', 1425),
            new StackTraceElement('org.jenkinsci.plugins.durabletask.FileMonitoringTask$FileMonitoringController',
                'setupControlDir', 'FileMonitoringTask.java', 309),
            new StackTraceElement('org.jenkinsci.plugins.durabletask.BourneShellScript',
                'launchWithCookie', 'BourneShellScript.java', 140),
            new StackTraceElement('org.jenkinsci.plugins.workflow.steps.durable_task.DurableTaskStep$Execution',
                'start', 'DurableTaskStep.java', 330)
        ] as StackTraceElement[])

        assertEquals("AGENT_DISCONNECTED", Utils.retryableExceptionVerdict(exception))
    }

    @Test
    void testDurableTaskScriptWriteInterruptionIsRetryable() {
        InterruptedException exception = new InterruptedException()
        exception.setStackTrace([
            new StackTraceElement('hudson.remoting.Request', 'call', 'Request.java', 179),
            new StackTraceElement('hudson.remoting.Channel', 'call', 'Channel.java', 1107),
            new StackTraceElement('hudson.FilePath', 'act', 'FilePath.java', 1245),
            new StackTraceElement('hudson.FilePath', 'act', 'FilePath.java', 1234),
            new StackTraceElement('hudson.FilePath', 'write', 'FilePath.java', 2552),
            new StackTraceElement('org.jenkinsci.plugins.durabletask.BourneShellScript',
                'launchWithCookie', 'BourneShellScript.java', 145),
            new StackTraceElement('org.jenkinsci.plugins.durabletask.FileMonitoringTask',
                'launch', 'FileMonitoringTask.java', 132),
            new StackTraceElement('org.jenkinsci.plugins.workflow.steps.durable_task.DurableTaskStep$Execution',
                'start', 'DurableTaskStep.java', 330)
        ] as StackTraceElement[])

        assertEquals("AGENT_DISCONNECTED", Utils.retryableExceptionVerdict(exception))
    }

    @Test
    void testDurableTaskAgentInfoInterruptionIsRetryable() {
        InterruptedException exception = new InterruptedException()
        exception.setStackTrace([
            new StackTraceElement('hudson.remoting.Request', 'call', 'Request.java', 179),
            new StackTraceElement('hudson.remoting.Channel', 'call', 'Channel.java', 1107),
            new StackTraceElement('hudson.FilePath', 'act', 'FilePath.java', 1245),
            new StackTraceElement('hudson.FilePath', 'act', 'FilePath.java', 1234),
            new StackTraceElement('org.jenkinsci.plugins.durabletask.FileMonitoringTask',
                'getAgentInfo', 'FileMonitoringTask.java', 205),
            new StackTraceElement('org.jenkinsci.plugins.durabletask.BourneShellScript',
                'launchWithCookie', 'BourneShellScript.java', 125),
            new StackTraceElement('org.jenkinsci.plugins.durabletask.FileMonitoringTask',
                'launch', 'FileMonitoringTask.java', 132),
            new StackTraceElement('org.jenkinsci.plugins.workflow.steps.durable_task.DurableTaskStep$Execution',
                'start', 'DurableTaskStep.java', 330)
        ] as StackTraceElement[])

        assertEquals("AGENT_DISCONNECTED", Utils.retryableExceptionVerdict(exception))
    }

    @Test
    void testUnknownExceptionHasNoRetryVerdict() {
        assertNull(Utils.retryableExceptionVerdict(new IllegalStateException("unexpected application error")))
    }
}