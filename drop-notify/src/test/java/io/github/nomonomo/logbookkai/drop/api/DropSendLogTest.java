package io.github.nomonomo.logbookkai.drop.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.UnknownHostException;

import org.junit.jupiter.api.Test;

class DropSendLogTest {

    @Test
    void statusMessageKeepsCodeAndBody() {
        assertEquals("status=204 [{\"v\":1}]", DropSendLog.statusMessage(204, "[{\"v\":1}]"));
        assertEquals("status=400 [{\"v\":1}]", DropSendLog.statusMessage(400, "[{\"v\":1}]"));
    }

    @Test
    void failureMessageUsesExceptionNameOnly() {
        assertEquals("status=- error=UnknownHostException [{\"v\":1}]",
                DropSendLog.failureMessage(UnknownHostException.class, "[{\"v\":1}]"));
        assertEquals("status=- error=Exception [{\"v\":1}]", DropSendLog.failureMessage(null, "[{\"v\":1}]"));
    }
}
