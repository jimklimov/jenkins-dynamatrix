package org.nut.dynamatrix

import java.lang.reflect.Field
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

class DynamatrixProgressBadgeTest {

    @Test
    void testRestartAlertIsOnlyReportedAboveThreshold() {
        assertFalse(reportedTooManyRestartsForCount(1))
        assertTrue(reportedTooManyRestartsForCount(21))
    }

    private static boolean reportedTooManyRestartsForCount(int restartCount) {
        def script = new Expando()
        script.env = [NODE_NAME: 'unit-agent', BUILD_TAG: 'unit-build']
        script.echo = { Object message -> }
        script.addBadge = { Map arguments -> new Object() }

        Dynamatrix dynamatrix = new Dynamatrix(script)
        dynamatrix.countStagesExpected = 0
        restartCount.times {
            dynamatrix.countStagesIncrement('RESTARTED')
        }
        dynamatrix.updateProgressBadge(false, false, false)

        Field reportedField = Dynamatrix.getDeclaredField('reportedTooManyRestarts')
        reportedField.accessible = true
        return reportedField.getBoolean(dynamatrix)
    }
}