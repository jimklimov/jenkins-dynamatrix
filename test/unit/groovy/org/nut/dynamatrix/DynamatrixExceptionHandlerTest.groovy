package org.nut.dynamatrix

import java.io.IOException
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import hudson.AbortException
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertSame

class DynamatrixExceptionHandlerTest {

    @Test
    void testAgentIoExceptionIsAccountedAndRethrown() {
        def script = new Expando()
        script.env = [NODE_NAME: 'unit-agent', BUILD_TAG: 'unit-build']
        script.echo = { Object message -> }

        Dynamatrix dynamatrix = new Dynamatrix(script)
        dynamatrix.enableDebugSysprint = false
        DynamatrixSingleBuildConfig dsbc = new DynamatrixSingleBuildConfig(script)
        dsbc.thisDynamatrix = dynamatrix
        dsbc.startCount = 1

        IOException exception = new IOException('Stale NFS file handle')
        Method handler = Dynamatrix.getDeclaredMethod('handleAgentIoException',
            Throwable, DynamatrixSingleBuildConfig, String, String, String)
        handler.accessible = true

        InvocationTargetException thrown = invokeHandler(handler, dynamatrix, exception,
            dsbc, 'retry-stage', '', '/images/48x48/aborted.png')

        assertSame(exception, thrown?.cause)
        assertEquals('AGENT_DISCONNECTED', dsbc.dsbcResultInterim)
        Map<String, Integer> counts = dynamatrix.getCountStages(false)
        assertEquals(1, counts.COMPLETED)
        assertEquals(1, counts.AGENT_DISCONNECTED)
    }

    @Test
    void testAbortExceptionMessageIsAccountedAndRethrown() {
        def script = new Expando()
        script.env = [NODE_NAME: 'unit-agent', BUILD_TAG: 'unit-build']
        script.echo = { Object message -> }

        Dynamatrix dynamatrix = new Dynamatrix(script)
        dynamatrix.enableDebugSysprint = false
        DynamatrixSingleBuildConfig dsbc = new DynamatrixSingleBuildConfig(script)
        dsbc.thisDynamatrix = dynamatrix

        AbortException exception = new AbortException('ciWrapSh: agent connection problem')
        Method handler = Dynamatrix.getDeclaredMethod('handleAbortException',
            AbortException, DynamatrixSingleBuildConfig, String, String, String)
        handler.accessible = true

        InvocationTargetException thrown = invokeHandler(handler, dynamatrix, exception,
            dsbc, 'retry-stage', '', '/images/48x48/aborted.png')

        assertSame(exception, thrown?.cause)
        assertEquals('AGENT_DISCONNECTED', dsbc.dsbcResultInterim)
        Map<String, Integer> counts = dynamatrix.getCountStages(false)
        assertEquals(1, counts.COMPLETED)
        assertEquals(1, counts.AGENT_DISCONNECTED)
    }

    @Test
    void testUnhandledRetryableExceptionIsAccountedAndRethrown() {
        def script = new Expando()
        script.env = [NODE_NAME: 'unit-agent', BUILD_TAG: 'unit-build']
        script.echo = { Object message -> }

        Dynamatrix dynamatrix = new Dynamatrix(script)
        dynamatrix.enableDebugSysprint = false
        DynamatrixSingleBuildConfig dsbc = new DynamatrixSingleBuildConfig(script)
        dsbc.thisDynamatrix = dynamatrix
        dsbc.startCount = 1

        IOException exception = new IOException('Stale NFS file handle')
        Method handler = Dynamatrix.getDeclaredMethod('handleUnhandledBuildException',
            Throwable, DynamatrixSingleBuildConfig, String, String, Boolean, String)
        handler.accessible = true

        InvocationTargetException thrown = null
        try {
            handler.invoke(dynamatrix, exception, dsbc, 'retry-stage', '', false, '/images/48x48/aborted.png')
        } catch (InvocationTargetException invocationException) {
            thrown = invocationException
        }

        assertSame(exception, thrown?.cause)
        assertEquals('AGENT_DISCONNECTED', dsbc.dsbcResultInterim)
        Map<String, Integer> counts = dynamatrix.getCountStages(false)
        assertEquals(1, counts.COMPLETED)
        assertEquals(1, counts.AGENT_DISCONNECTED)
    }

    private static InvocationTargetException invokeHandler(Method handler, Dynamatrix dynamatrix,
            Object... arguments) {
        try {
            handler.invoke(dynamatrix, arguments)
        } catch (InvocationTargetException invocationException) {
            return invocationException
        }
        return null
    }
}