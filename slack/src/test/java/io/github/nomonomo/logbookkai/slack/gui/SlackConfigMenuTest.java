package io.github.nomonomo.logbookkai.slack.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SlackConfigMenuTest {

    @Test
    void notificationsPresentWhenHostProvidesTheClass() {
        assertTrue(SlackConfigMenu.notificationsPresent(SlackConfigMenu.class.getClassLoader()));
    }

    @Test
    void notificationsAbsentWhenClassLoaderCannotSeeHost() {
        ClassLoader isolated = new ClassLoader(null) {
        };
        assertFalse(SlackConfigMenu.notificationsPresent(isolated));
    }
}
