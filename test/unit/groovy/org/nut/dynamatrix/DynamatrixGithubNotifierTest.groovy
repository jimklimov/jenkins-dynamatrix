package org.nut.dynamatrix

import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*

class DynamatrixGithubNotifierTest {

    @Test
    void testGithubBranchUrlSupportsCommonRemoteFormats() {
        String expected = 'https://github.com/networkupstools/nut/tree/mergetrain/20261123'

        assertEquals(expected, DynamatrixGithubNotifier.githubBranchUrl(
            'https://github.com/networkupstools/nut.git', 'mergetrain/20261123'))
        assertEquals(expected, DynamatrixGithubNotifier.githubBranchUrl(
            'git@github.com:networkupstools/nut.git', 'mergetrain/20261123'))
        assertEquals(expected, DynamatrixGithubNotifier.githubBranchUrl(
            'ssh://git@github.com/networkupstools/nut.git', 'mergetrain/20261123'))
    }

    @Test
    void testGithubBranchUrlRejectsMissingOrNonGithubInputs() {
        assertNull(DynamatrixGithubNotifier.githubBranchUrl(
            'https://gitlab.com/networkupstools/nut.git', 'master'))
        assertNull(DynamatrixGithubNotifier.githubBranchUrl(
            'https://github.com/networkupstools/nut.git', ' '))
        assertNull(DynamatrixGithubNotifier.githubBranchUrl(null, 'master'))
    }
}