package io.github.nomonomo.logbookkai.slack.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import logbook.notify.GimmickAchieved;
import logbook.notify.LastDance;
import logbook.notify.MissionReturning;
import logbook.notify.MissionStarted;
import logbook.notify.MissionStarted.FleetMission;
import logbook.plugin.PluginContainer;

class SlackFormatterTest {

    private final SlackFormatter formatter = new SlackFormatter();

    /**
     * リソース文言を読む前に、プラグインのクラスローダを用意します。
     */
    @BeforeAll
    static void initPluginContainer() {
        PluginContainer.getInstance().init(List.of());
    }

    @Test
    void missionReturningUsesHeaderAndSection() {
        SlackWebhookRequest request = this.formatter.missionReturning(
                "https://example.invalid/hook",
                new MissionReturning(2, "第二艦隊", "海上護衛任務", false));

        assertEquals(200, request.expectedStatus());
        assertEquals("Slack", request.channelName());
        assertTrue(request.body().contains("遠征完了 #2"));
        assertTrue(request.body().contains("第二艦隊"));
        assertTrue(request.body().contains("\"type\":\"header\""));
        assertTrue(request.body().contains("\"type\":\"section\""));
        assertFalse(request.body().contains("\"color\""));
    }

    @Test
    void missionStartedUsesSlackDateTokens() {
        long returnAt = 1_700_000_000_000L;
        SlackWebhookRequest request = this.formatter.missionStarted(
                "https://example.invalid/hook",
                new MissionStarted(List.of(
                        new FleetMission(2, "第二艦隊", "海上護衛任務", true, returnAt),
                        new FleetMission(3, "第三艦隊", "", false, 0L))));

        assertTrue(request.body().contains("遠征開始"));
        assertTrue(request.body().contains("海上護衛任務"));
        assertTrue(request.body().contains("未遠征"));
        assertTrue(request.body().contains("<!date^1700000000^{date_num} {time}|"));
        assertTrue(request.body().contains(SlackFormatter.formatReturnAt(returnAt)));
        assertEquals("終了予定: —", SlackFormatter.formatSlackTimestamps(0L));
        assertFalse(request.body().contains("\"color\""));
    }

    @Test
    void gimmickUsesHeaderAndSection() {
        SlackWebhookRequest request = this.formatter.gimmick(
                "https://example.invalid/hook",
                new GimmickAchieved(GimmickAchieved.Kind.ACHIEVED));

        assertTrue(request.body().contains("ギミック解除"));
        assertTrue(request.body().contains("ギミックの達成を確認しました。"));
        assertTrue(request.body().contains("\"type\":\"header\""));
        assertTrue(request.body().contains("\"type\":\"section\""));
        assertFalse(request.body().contains("\"color\""));
    }

    @Test
    void lastDanceUsesHeaderAndSection() {
        SlackWebhookRequest request = this.formatter.lastDance(
                "https://example.invalid/hook",
                new LastDance("北方海域", 400, 200, 200, 300));

        assertTrue(request.body().contains("ラストダンス"));
        assertTrue(request.body().contains("北方海域 次の出撃でゲージを割り切れます。（残 200 / ボス最大 300）"));
        assertTrue(request.body().contains("\"type\":\"header\""));
        assertTrue(request.body().contains("\"type\":\"section\""));
        assertFalse(request.body().contains("\"color\""));
    }
}
