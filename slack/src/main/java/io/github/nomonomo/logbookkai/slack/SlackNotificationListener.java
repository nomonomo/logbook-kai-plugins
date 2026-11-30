package io.github.nomonomo.logbookkai.slack;

import java.util.List;

import logbook.bean.AppConfig;
import logbook.notify.BadlyDamagedAlert;
import logbook.notify.BadlyDamagedAlert.ShipNotice;
import logbook.notify.CondRecovered;
import logbook.notify.GimmickAchieved;
import logbook.notify.LastDance;
import logbook.notify.MissionConditionAlert;
import logbook.notify.MissionReturning;
import logbook.notify.MissionStarted;
import logbook.notify.NdockCompleted;
import logbook.notify.Notification;
import logbook.notify.NotificationListener;
import logbook.notify.PortSupplyCompleted;
import logbook.notify.ShipDropped;

import io.github.nomonomo.logbookkai.slack.api.SlackFormatter;
import io.github.nomonomo.logbookkai.slack.api.SlackWebhookClient;
import io.github.nomonomo.logbookkai.slack.api.SlackWebhookRequest;
import io.github.nomonomo.logbookkai.slack.bean.SlackConfig;
import io.github.nomonomo.logbookkai.slack.bean.SlackConfig.Kind;

/**
 * Slack の Incoming Webhook へ通知を送ります。遠征完了の再通知は送りません。
 */
public final class SlackNotificationListener implements NotificationListener {

    private final SlackFormatter formatter = new SlackFormatter();

    /**
     * 通知を Slack へ送ります。送らない通知では何もしません。
     *
     * @param event 通知
     */
    @Override
    public void onNotify(Notification event) {
        SlackWebhookRequest request = this.toRequest(SlackConfig.get(), event);
        if (request != null) {
            SlackWebhookClient.shared().send(request, null, null);
        }
    }

    /**
     * この通知を送るならリクエストを返します。送らないときは null です。
     *
     * @param config 設定
     * @param event 通知
     * @return リクエスト。送らないときは null
     */
    SlackWebhookRequest toRequest(SlackConfig config, Notification event) {
        if (config == null || event == null || !config.isEnable() || !hasUrl(config)) {
            return null;
        }
        Kind kind = kind(event);
        if (kind == null || !config.notifies(kind)) {
            return null;
        }
        String url = config.getIncomingWebhookUrl().trim();
        return switch (event) {
            case MissionReturning e -> this.formatter.missionReturning(url, e);
            case NdockCompleted e -> this.formatter.ndock(url, e);
            case MissionStarted e -> this.formatter.missionStarted(url, e);
            case MissionConditionAlert e -> this.formatter.missionCondition(url, e);
            case PortSupplyCompleted e -> this.formatter.portSupply(url, e);
            case CondRecovered e -> this.formatter.cond(url, e);
            case BadlyDamagedAlert e -> this.badly(url, e);
            case GimmickAchieved e -> this.formatter.gimmick(url, e);
            case LastDance e -> this.formatter.lastDance(url, e);
            case ShipDropped _ -> null;
        };
    }

    /**
     * 通知に対応する設定種別を返します。送らない通知は null です。
     *
     * @param event 通知
     * @return 種別。送らないときは null
     */
    private static Kind kind(Notification event) {
        return switch (event) {
            case MissionReturning e -> e.remind() ? null : Kind.MISSION;
            case MissionStarted _ -> Kind.MISSION_STARTED;
            case NdockCompleted _ -> Kind.NDOCK;
            case MissionConditionAlert _ -> Kind.MISSION_CONDITION;
            case PortSupplyCompleted _ -> Kind.PORT_SUPPLY;
            case CondRecovered _ -> Kind.COND;
            case BadlyDamagedAlert e -> badlyKind(e);
            case GimmickAchieved e -> e.kind() == null ? null : Kind.GIMMICK;
            case LastDance _ -> Kind.LAST_DANCE;
            case ShipDropped _ -> null;
        };
    }

    private static Kind badlyKind(BadlyDamagedAlert event) {
        if (event.phase() == null) {
            return null;
        }
        return switch (event.phase()) {
            case SORTIE -> Kind.BADLY_SORTIE;
            case ADVANCE -> Kind.BADLY_ADVANCE;
        };
    }

    private SlackWebhookRequest badly(String url, BadlyDamagedAlert event) {
        List<ShipNotice> ships = ships(event);
        if (ships.isEmpty()) {
            return null;
        }
        return this.formatter.badly(url, ships);
    }

    private static List<ShipNotice> ships(BadlyDamagedAlert event) {
        if (!AppConfig.get().isIgnoreSecondFlagship()) {
            return event.ships();
        }
        return event.ships().stream()
                .filter(ship -> !ship.secondFleetFlagship())
                .toList();
    }

    private static boolean hasUrl(SlackConfig config) {
        String url = config.getIncomingWebhookUrl();
        return url != null && !url.isBlank();
    }
}
