package io.github.nomonomo.logbookkai.slack.api;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import tools.jackson.core.JacksonException;

import logbook.Messages;
import logbook.notify.BadlyDamagedAlert.ShipNotice;
import logbook.notify.CondRecovered;
import logbook.notify.GimmickAchieved;
import logbook.notify.LastDance;
import logbook.notify.MissionConditionAlert;
import logbook.notify.MissionReturning;
import logbook.notify.MissionStarted;
import logbook.notify.MissionStarted.FleetMission;
import logbook.notify.NdockCompleted;
import logbook.notify.PortSupplyCompleted;

/**
 * Slack Incoming Webhook 向けの Block Kit 本文です。色は付けません。
 */
public final class SlackFormatter {

    static final int EXPECTED_STATUS = 200;

    private static final DateTimeFormatter RETURN_AT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            .withZone(ZoneId.systemDefault());

    /**
     * テスト送信の本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @return リクエスト
     */
    public SlackWebhookRequest formatTest(String webhookUrl) {
        return this.message(webhookUrl, "テスト通知", "テスト通知です。");
    }

    /**
     * 遠征完了の本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest missionReturning(String webhookUrl, MissionReturning event) {
        String title = String.format("遠征完了 #%d", event.fleetId());
        String message = Messages.getString("mission.complete", event.fleetName());
        return this.message(webhookUrl, title, message);
    }

    /**
     * 入渠完了の本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest ndock(String webhookUrl, NdockCompleted event) {
        String title = String.format("修復完了 #%d", event.dockId());
        String message = Messages.getString("ship.ndock", event.shipName(), event.level());
        return this.message(webhookUrl, title, message);
    }

    /**
     * 遠征開始の本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest missionStarted(String webhookUrl, MissionStarted event) {
        List<SlackField> fields = new ArrayList<>();
        StringBuilder text = new StringBuilder("遠征開始");
        for (FleetMission fleet : event.fleets()) {
            fields.add(toField(fleet));
            text.append('\n').append(fleet.fleetName());
            if (!fleet.underway()) {
                text.append('\n').append("未遠征");
                continue;
            }
            text.append('\n').append(fleet.missionName())
                    .append('\n').append(formatReturnAt(fleet.returnAtMillis()));
        }
        return request(webhookUrl, SlackWebhookJson.messageWithFields(text.toString(), "遠征開始", fields));
    }

    /**
     * 母港給糧の本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest portSupply(String webhookUrl, PortSupplyCompleted event) {
        String title = String.format("母港給糧 #%d", event.fleetId());
        String message = Messages.getString("portsupply.complete", event.fleetName());
        return this.message(webhookUrl, title, message);
    }

    /**
     * 遠征条件の本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest missionCondition(String webhookUrl, MissionConditionAlert event) {
        String message = "「" + event.fleetName() + "」は「" + event.missionName() + "」の条件を満たしていません";
        return this.message(webhookUrl, "遠征警告", message);
    }

    /**
     * 疲労回復の本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest cond(String webhookUrl, CondRecovered event) {
        String message = Messages.getString("cond.recover", event.fleetName());
        return this.message(webhookUrl, "疲労抜け", message);
    }

    /**
     * 大破の本文を作ります。艦ごとの文を 1 つの通知にまとめます。
     *
     * @param webhookUrl Webhook URL
     * @param ships 通知する艦
     * @return リクエスト
     */
    public SlackWebhookRequest badly(String webhookUrl, List<ShipNotice> ships) {
        StringBuilder message = new StringBuilder();
        for (ShipNotice ship : ships) {
            if (!message.isEmpty()) {
                message.append('\n');
            }
            message.append(Messages.getString("ship.badly", ship.name(), ship.level()));
        }
        return this.message(webhookUrl, "大破警告", message.toString());
    }

    /**
     * ギミックの本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest gimmick(String webhookUrl, GimmickAchieved event) {
        String message = event.kind() == GimmickAchieved.Kind.SEA_AREA_CHANGE
                ? "海域に変化が確認されました。"
                : "ギミックの達成を確認しました。";
        return this.message(webhookUrl, "ギミック解除", message);
    }

    /**
     * ラストダンスの本文を作ります。
     *
     * @param webhookUrl Webhook URL
     * @param event 通知
     * @return リクエスト
     */
    public SlackWebhookRequest lastDance(String webhookUrl, LastDance event) {
        return this.message(webhookUrl, "ラストダンス", event.message());
    }

    /**
     * 帰還予定の表示用文字列です。フォールバックに使います。
     *
     * @param returnAtMillis 帰還予定時刻（epoch milli）。0 以下は不明
     * @return 表示文字列
     */
    static String formatReturnAt(long returnAtMillis) {
        if (returnAtMillis <= 0) {
            return "終了予定: —";
        }
        return "終了予定: " + RETURN_AT.format(Instant.ofEpochMilli(returnAtMillis));
    }

    /**
     * 帰還予定の Slack 時刻記法です。
     *
     * @param returnAtMillis 帰還予定時刻（epoch milli）。0 以下は不明
     * @return 表示文字列
     */
    static String formatSlackTimestamps(long returnAtMillis) {
        if (returnAtMillis <= 0) {
            return "終了予定: —";
        }
        long unixSeconds = returnAtMillis / 1000;
        String fallback = RETURN_AT.format(Instant.ofEpochMilli(returnAtMillis));
        return "終了予定: <!date^" + unixSeconds + "^{date_num} {time}|" + fallback + ">";
    }

    private SlackWebhookRequest message(String webhookUrl, String title, String description) {
        return request(webhookUrl, SlackWebhookJson.message(title + "\n" + description, title, description));
    }

    private static SlackField toField(FleetMission fleet) {
        if (!fleet.underway()) {
            return new SlackField(fleet.fleetName(), "未遠征");
        }
        return new SlackField(
                fleet.fleetName(),
                fleet.missionName() + "\n" + formatSlackTimestamps(fleet.returnAtMillis()));
    }

    private static SlackWebhookRequest request(String webhookUrl, SlackWebhookPayload payload) {
        try {
            return new SlackWebhookRequest(webhookUrl, SlackWebhookJson.write(payload), EXPECTED_STATUS, "Slack");
        } catch (JacksonException e) {
            throw new IllegalStateException("Slack 通知 JSON の生成に失敗しました", e);
        }
    }
}
