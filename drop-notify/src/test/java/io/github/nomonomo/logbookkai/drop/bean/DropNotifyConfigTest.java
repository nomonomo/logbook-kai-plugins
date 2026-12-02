package io.github.nomonomo.logbookkai.drop.bean;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DropNotifyConfigTest {

    @Test
    void keepDaysDefaultsToThirty() {
        DropNotifyConfig config = new DropNotifyConfig();

        assertEquals(30, config.keepDays());
    }

    @Test
    void keepDaysIsZeroWhenUnlimited() {
        DropNotifyConfig config = new DropNotifyConfig();
        config.setLogKeepDays(14);
        config.setLogKeepUnlimited(true);

        assertEquals(0, config.keepDays());
    }

    @Test
    void keepDaysReplacesNonPositiveWithDefault() {
        DropNotifyConfig config = new DropNotifyConfig();
        config.setLogKeepDays(0);

        assertEquals(DropNotifyConfig.DEFAULT_KEEP_DAYS, config.keepDays());
    }
}
