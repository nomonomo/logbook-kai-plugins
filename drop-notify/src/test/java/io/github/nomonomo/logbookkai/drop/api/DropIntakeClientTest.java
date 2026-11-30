package io.github.nomonomo.logbookkai.drop.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DropIntakeClientTest {

    @Test
    void senderAppendsPluginVersion() {
        assertEquals("logbook-kai-drop-notify/1.0.0", DropIntakeClient.sender("1.0.0"));
        assertEquals("logbook-kai-drop-notify/1.0.0", DropIntakeClient.sender(" 1.0.0 "));
    }

    @Test
    void senderOmitsBlankVersion() {
        assertEquals("logbook-kai-drop-notify", DropIntakeClient.sender(null));
        assertEquals("logbook-kai-drop-notify", DropIntakeClient.sender(" "));
    }
}
