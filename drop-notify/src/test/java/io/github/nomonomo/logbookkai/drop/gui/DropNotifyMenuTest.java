package io.github.nomonomo.logbookkai.drop.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DropNotifyMenuTest {

    @Test
    void notificationsPresentWhenHostProvidesTheClass() {
        assertTrue(DropNotifyMenu.notificationsPresent(DropNotifyMenu.class.getClassLoader()));
    }

    @Test
    void notificationsAbsentWhenClassLoaderCannotSeeHost() {
        ClassLoader isolated = new ClassLoader(null) {
        };
        assertFalse(DropNotifyMenu.notificationsPresent(isolated));
    }
}
