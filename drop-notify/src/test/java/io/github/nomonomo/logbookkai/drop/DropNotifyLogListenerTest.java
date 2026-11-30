package io.github.nomonomo.logbookkai.drop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import logbook.notify.ShipDropped;
import logbook.notify.ShipDropped.DroppedItem;

import io.github.nomonomo.logbookkai.drop.bean.DropNotifyConfig;

class DropNotifyLogListenerTest {

    @Test
    void writesIntakeDropData() {
        ShipDropped dropped = new ShipDropped(
                1,
                5,
                11,
                1,
                0,
                -1,
                0,
                "S",
                List.of(1501),
                List.of(1505, 1502),
                "2026-01-02T12:34:56Z",
                "w11t.kancolle-server.com",
                List.of(new DroppedItem(68, 12, null), new DroppedItem(54, 1, 3)));

        assertEquals(
                "{\"v\":1,\"mid\":15,\"cno\":11,\"efm\":1,\"mlv\":0,\"sid\":-1,\"ocnt\":0,\"rank\":\"S\","
                        + "\"es1\":[1501],\"es2\":[1505,1502],\"dt\":\"2026-01-02T12:34:56Z\",\"srv\":\"11\","
                        + "\"its\":[{\"id\":68,\"ocnt\":12},{\"id\":54,\"ocnt\":1,\"cnt\":3}]}",
                DropNotifyLogListener.toJson(dropped));
    }

    @Test
    void requestBodyIsOneElementArrayWhenEnabled() {
        ShipDropped dropped = new ShipDropped(
                1,
                5,
                11,
                1,
                0,
                -1,
                0,
                "S",
                List.of(1501),
                List.of(1505, 1502),
                "2026-01-02T12:34:56Z",
                "w11t.kancolle-server.com",
                List.of(new DroppedItem(68, 12, null), new DroppedItem(54, 1, 3)));
        DropNotifyConfig config = new DropNotifyConfig();
        config.setEnable(true);

        assertEquals("[" + DropNotifyLogListener.toJson(dropped) + "]",
                DropNotifyLogListener.toBody(config, dropped));
    }

    @Test
    void doesNotSendWhenDisabledOrShipIdIsMinusTwo() {
        DropNotifyConfig config = new DropNotifyConfig();
        ShipDropped dropped = new ShipDropped(
                1, 5, 11, 1, 0, -1, 0, "S", List.of(1501), null,
                "2026-01-02T12:34:56Z", "w11t.kancolle-server.com", null);

        assertNull(DropNotifyLogListener.toBody(config, dropped));
        assertNull(DropNotifyLogListener.toBody(null, dropped));

        config.setEnable(true);
        ShipDropped blocked = new ShipDropped(
                1, 5, 11, 1, 0, -2, 0, "S", List.of(1501), null,
                "2026-01-02T12:34:56Z", "w11t.kancolle-server.com", null);
        assertNull(DropNotifyLogListener.toBody(config, blocked));
    }

    @Test
    void serverIdDropsLeadingZeroAndRejectsOutOfRange() {
        assertEquals("5", DropNotifyLogListener.serverId("w05t.kancolle-server.com"));
        assertEquals("20", DropNotifyLogListener.serverId("W20T.kancolle-server.com"));
        assertEquals("", DropNotifyLogListener.serverId("w21t.kancolle-server.com"));
        assertEquals("", DropNotifyLogListener.serverId("203.104.209.71"));
    }
}
